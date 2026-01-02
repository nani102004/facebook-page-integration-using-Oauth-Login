package com.example.demo.service;

import com.example.demo.configuration.AppConfig;
import com.example.demo.model.ddb.FacebookAccount;
import com.example.demo.model.ddb.UserProfile;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class FacebookTokenService {

    private final RestTemplate restTemplate;
    private final AppConfig appConfig;
    private final UserProfileService userProfileService;
    private final ObjectMapper objectMapper;
    private final OAuth2AuthorizedClientService authorizedClientService;
    private final FacebookAccountService facebookAccountService;

    @Autowired
    public FacebookTokenService(AppConfig appConfig, UserProfileService userProfileService,ObjectMapper objectMapper, OAuth2AuthorizedClientService authorizedClientService,FacebookAccountService facebookAccountService) {
        this.appConfig = appConfig;
        this.userProfileService = userProfileService;
        this.authorizedClientService = authorizedClientService;
        this.restTemplate = new RestTemplate();
        this.objectMapper = objectMapper;
        this.facebookAccountService = facebookAccountService;
    }

    public UserProfile exchangeAndStoreFacebookTokens(String clientRegistrationId, String principalName,String userId) {
        try {
            // 🔥 FIXED: DIRECT ACCESS (Spring Security OAuth2 token)
            OAuth2AuthorizedClient authorizedClient = authorizedClientService.loadAuthorizedClient(
                    clientRegistrationId, principalName);

            if (authorizedClient == null || authorizedClient.getAccessToken() == null) {
                throw new IllegalStateException("Facebook OAuth2AuthorizedClient not available");
            }

            String shortUserToken = authorizedClient.getAccessToken().getTokenValue();

            if (shortUserToken == null || shortUserToken.isEmpty()) {
                log.error("No access token found in OAuth2AuthenticationToken");
                throw new IllegalStateException("Facebook access token not available");
            }

            log.debug("Exchanging Facebook tokens for user: {}", userId);

            // 2. Exchange short → long-lived user token (60 days)
            String longUserToken = exchangeShortForLongToken(shortUserToken);

            // 3. Get user's Facebook Pages + long-lived page tokens
            Map<String, String> pageTokens = getUserPagesWithTokens(longUserToken);

            // 4. Update UserProfile
            UserProfile userProfile = userProfileService.getUserProfileOrException(userId);

            FacebookAccount fbAccount = FacebookAccount.builder()
                    .userProfile(userProfile)
                    .facebookUserId(principalName)
                    .userAccessTokenShort(shortUserToken)
                    .userAccessTokenLong(longUserToken).pageAccessTokensJson(objectMapper.writeValueAsString(pageTokens))
                    .tokenExpiresAt(LocalDateTime.now().plusHours(60))
                    .build();

            facebookAccountService.saveOrUpdate(fbAccount);

            log.info("Successfully stored Facebook tokens for user: {} ({} pages)",
                    userId, pageTokens.size());
            return userProfileService.updateUserProfile(userProfile);
        }
        catch (Exception e) {
            log.error("Failed to exchange Facebook tokens for user: {}", userId, e);
            throw new RuntimeException("Facebook token exchange failed", e);
        }
    }

    private String exchangeShortForLongToken(String shortToken) {
        String url = UriComponentsBuilder
                .fromUriString("https://graph.facebook.com/v18.0/oauth/access_token")
                .queryParam("grant_type", "fb_exchange_token")
                .queryParam("client_id", appConfig.getOauthFacebookClientId())
                .queryParam("client_secret", appConfig.getOauthFacebookClientSecret())
                .queryParam("fb_exchange_token", shortToken)
                .toUriString();

        try {
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new IllegalStateException("Token exchange failed: " + response.getStatusCode());
            }

            Object tokenObj = response.getBody().get("access_token");
            String longToken = tokenObj instanceof String ? (String) tokenObj : null;

            if (longToken == null || longToken.isBlank()) {
                throw new IllegalStateException("Long-lived token not received");
            }
            return longToken;

        } catch (HttpClientErrorException e) {
            log.error("Facebook token exchange error: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("Facebook token exchange failed", e);
        }
    }

    private Map<String, String> getUserPagesWithTokens(String longUserToken) {
        String url = UriComponentsBuilder
                .fromUriString("https://graph.facebook.com/v18.0/me/accounts")
                .queryParam("access_token", longUserToken)
                .queryParam("fields", "id,name,access_token")
                .toUriString();

        try {
            ResponseEntity<PageResponse> response = restTemplate.getForEntity(url, PageResponse.class);
            if (!response.getStatusCode().is2xxSuccessful()) {
                log.warn("Failed to fetch Facebook pages: {}", response.getStatusCode());
                return new HashMap<>();
            }

            PageResponse body = response.getBody();
            if (body == null || body.getData() == null) {
                return new HashMap<>();
            }

            Map<String, String> pageTokens = new HashMap<>();
            body.getData().forEach(page -> {
                if (page.getId() != null && page.getAccessToken() != null) {
                    pageTokens.put(page.getId(), page.getAccessToken());
                }
            });
            return pageTokens;

        } catch (Exception e) {
            log.error("Failed to fetch Facebook pages", e);
            return new HashMap<>();
        }
    }

    // Record for Facebook /me/accounts response
    @Data
    public static class PageResponse {
        private List<PageData> data;

        @Data
        public static class PageData {
            private String id;
            private String name;

            @JsonProperty("access_token")
            private String accessToken;
        }
    }
}
