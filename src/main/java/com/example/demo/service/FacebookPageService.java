package com.example.demo.service;

import com.example.demo.configuration.AppConfig;
import com.example.demo.model.ddb.FacebookAccount;
import com.example.demo.model.ddb.UserProfile;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class FacebookPageService {


    private final AppConfig appConfig;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final UserProfileService userProfileService;
    private final FacebookAccountService facebookAccountService;  // NEW

    public FacebookPageService(AppConfig appConfig, UserProfileService userProfileService,
                               FacebookAccountService facebookAccountService,  // NEW
                               RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.appConfig = appConfig;
        this.userProfileService = userProfileService;
        this.facebookAccountService = facebookAccountService;  // NEW
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    // Get all user pages with names and tokens
    public Map<String, Object> getUserPages(String userId) {
        UserProfile userProfile = userProfileService.getUserProfileOrException(userId);
        List<FacebookAccount> fbAccounts = facebookAccountService.findByUserProfile(userProfile);

        Map<String, Object> pages = new HashMap<>();
        pages.put("userId", userId);
        pages.put("accountsCount", fbAccounts.size());

        List<Map<String, String>> allPages = fbAccounts.stream()
                .flatMap(fb -> getPagesFromAccount(fb).stream())
                .collect(Collectors.toList());

        pages.put("pages", allPages);
        return pages;
    }

    // POST new post to specific page
    public Map<String, Object> createPagePostFeed(String userId, String pageId, Map<String, Object> postData) {
        String pageToken = getPageToken(userId, pageId);

        if (pageToken == null) {
            throw new IllegalArgumentException("Page not found or no access token");
        }

        String url = "https://graph.facebook.com/v18.0/" + pageId + "/feed";
        Map<String, Object> request = new HashMap<>(postData);
        request.put("access_token", pageToken);

        ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Post creation failed: " + response.getStatusCode());
        }

        Map<String, Object> result = new HashMap<>();
        result.put("postId", response.getBody().get("id"));
        result.put("pageId", pageId);
        result.put("message", "Post created successfully");

        log.info("Created post {} on page {} for user {}",
                response.getBody().get("id"), pageId, userId);

        return result;
    }

    public Map<String, Object> createPagePostImage(String userId, String pageId, Map<String, Object> postData) {
        String pageToken = getPageToken(userId, pageId);

        if (pageToken == null) {
            throw new IllegalArgumentException("Page not found or no access token");
        }

        String url = "https://graph.facebook.com/v18.0/" + pageId + "/photos";
        Map<String, Object> request = new HashMap<>(postData);
        request.put("access_token", pageToken);

        ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Post creation failed: " + response.getStatusCode());
        }

        Map<String, Object> result = new HashMap<>();
        result.put("postId", response.getBody().get("id"));
        result.put("pageId", pageId);
        result.put("message", "Post created successfully");

        log.info("Created post {} on page {} for user {}",
                response.getBody().get("id"), pageId, userId);

        return result;
    }

    // GET posts from specific page
    public Map<String, Object> getPagePosts(String userId, String pageId, int limit) {
        String pageToken = getPageToken(userId, pageId);

        if (pageToken == null) {
            throw new IllegalArgumentException("Page not found or no access token");
        }

        String url = UriComponentsBuilder
                .fromUriString("https://graph.facebook.com/v18.0/" + pageId + "/posts")
                .queryParam("access_token", pageToken)
                .queryParam("fields", "id,message,created_time,permalink_url")
                .queryParam("limit", limit)
                .toUriString();

        ResponseEntity<PagePostResponse> response = restTemplate.getForEntity(url, PagePostResponse.class);

        Map<String, Object> result = new HashMap<>();
        result.put("pageId", pageId);
        result.put("posts", response.getBody() != null ? response.getBody().getData() : List.of());

        return result;
    }

    // DELETE specific post from page
    public Map<String, Object> deletePagePost(String userId, String pageId, String postId) {
        String pageToken = getPageToken(userId, pageId);

        if (pageToken == null) {
            throw new IllegalArgumentException("Page not found or no access token");
        }

        String url = "https://graph.facebook.com/v18.0/" + postId;
        restTemplate.getForObject(url + "?access_token=" + pageToken, Map.class);

        Map<String, Object> result = new HashMap<>();
        result.put("postId", postId);
        result.put("pageId", pageId);
        result.put("message", "Post deleted successfully");

        log.info("Deleted post {} from page {} for user {}", postId, pageId, userId);

        return result;
    }

    private List<Map<String, String>> getPagesFromAccount(FacebookAccount fbAccount) {
        return parsePageTokens(fbAccount.getPageAccessTokensJson()).entrySet().stream()
                .map(entry -> {
                    Map<String, String> page = new HashMap<>();
                    page.put("pageId", entry.getKey());
                    page.put("pageName", getPageName(entry.getKey(), entry.getValue()));
                    page.put("accessToken", entry.getValue().substring(0, 20) + "...");
                    page.put("accountId", fbAccount.getId().toString());
                    return page;
                })
                .collect(Collectors.toList());
    }

    private Map<String, String> parsePageTokens(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, String>>() {});
        } catch (Exception e) {
            log.warn("Failed to parse page tokens");
            return new HashMap<>();
        }
    }

    private String getPageToken(String userId, String pageId) {
        List<FacebookAccount> fbAccounts = facebookAccountService.findByUserId(userId);
        for (FacebookAccount fb : fbAccounts) {
            Map<String, String> pageTokens = parsePageTokens(fb.getPageAccessTokensJson());
            String token = pageTokens.get(pageId);
            if (token != null) return token;
        }
        throw new IllegalArgumentException("Page " + pageId + " not found or no access token");
    }

    private String getPageName(String pageId, String pageToken) {
        try {
            String url = "https://graph.facebook.com/v18.0/" + pageId + "?fields=name&access_token=" + pageToken;
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            return (String) response.getBody().get("name");
        } catch (Exception e) {
            return pageId;
        }
    }

    // Response classes
    @Data
    public static class PagePostResponse {
        private List<Map<String, Object>> data;
    }
}
