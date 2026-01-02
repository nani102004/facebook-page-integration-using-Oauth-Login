package com.example.demo.configuration;

import com.example.demo.constant.OAuthConstants;
import com.example.demo.constant.OAuthProvider;
import com.example.demo.util.OAuthUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;

import static org.springframework.security.oauth2.core.ClientAuthenticationMethod.CLIENT_SECRET_POST;

@Slf4j
@Configuration
public class OAuth2ClientConfig {

    private final OAuthUtil oAuthUtil;

    public OAuth2ClientConfig(OAuthUtil oAuthUtil) {
        this.oAuthUtil = oAuthUtil;
    }

    @Bean
    public ClientRegistrationRepository clientRegistrationRepository() {
        try {
            final ClientRegistration google = getGoogleClientRegistration();
            final ClientRegistration linkedin = getLinkedinClientRegistration();
            final ClientRegistration facebook = getFacebookClientRegistration();
            log.info("OAuth2 configured: Google={}, LinkedIn={}",
                    google.getClientId().substring(0, 20) + "...",
                    linkedin.getClientId().substring(0, 20) + "...");

            return new InMemoryClientRegistrationRepository(google, linkedin,facebook);
        } catch (Exception e) {
            log.error("OAuth2 client registration failed", e);
            throw new IllegalStateException("OAuth2 configuration error", e);
        }
    }

    private  ClientRegistration getGoogleClientRegistration() {
        return ClientRegistration
                .withRegistrationId(OAuthProvider.GOOGLE.getRegistrationId())
                .clientId(oAuthUtil.getClientId(OAuthProvider.GOOGLE))
                .clientSecret(oAuthUtil.getClientSecret(OAuthProvider.GOOGLE))
                .scope(
                        OAuthConstants.SCOPE_OPENID,
                        OAuthConstants.SCOPE_PROFILE,
                        OAuthConstants.SCOPE_EMAIL
                )
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .authorizationUri(OAuthConstants.GoogleOAuthConstants.AUTHORIZATION_URI)
                .tokenUri(OAuthConstants.GoogleOAuthConstants.TOKEN_URI)
                .userInfoUri(OAuthConstants.GoogleOAuthConstants.USER_INFO_URI)
                .jwkSetUri(OAuthConstants.GoogleOAuthConstants.JWK_SET_URI)
                .userNameAttributeName(OAuthConstants.USER_NAME_ATTRIBUTE)
                .redirectUri(OAuthConstants.REDIRECT_URI_TEMPLATE)
                .clientName(OAuthConstants.GoogleOAuthConstants.CLIENT_NAME)
                .build();
    }

    private ClientRegistration getFacebookClientRegistration() {
        return ClientRegistration
                .withRegistrationId(OAuthProvider.FACEBOOK.getRegistrationId())
                .clientId(oAuthUtil.getClientId(OAuthProvider.FACEBOOK))
                .clientSecret(oAuthUtil.getClientSecret(OAuthProvider.FACEBOOK))
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUri(OAuthConstants.REDIRECT_URI_TEMPLATE)
                .scope(
                        OAuthConstants.FacebookOAuthConstants.APP_PUBLIC_PROFILE,
                        OAuthConstants.FacebookOAuthConstants.PAGES_SHOW_LIST,
                        OAuthConstants.FacebookOAuthConstants.PAGES_READ_ENGAGEMEMT,
                        OAuthConstants.FacebookOAuthConstants.PAGES_MANAGE_POSTS
                )
                .authorizationUri(OAuthConstants.FacebookOAuthConstants.AUTHORIZATION_URI)
                .tokenUri(OAuthConstants.FacebookOAuthConstants.TOKEN_URI)
                .userInfoUri(OAuthConstants.FacebookOAuthConstants.USER_INFO_URI)
                .userNameAttributeName(OAuthConstants.FacebookOAuthConstants.USER_NAME_ID)
                .clientName(OAuthConstants.FacebookOAuthConstants.CLIENT_NAME)
                .build();
    }

    private  ClientRegistration getLinkedinClientRegistration() {
        return ClientRegistration.withRegistrationId(OAuthProvider.LINKEDIN.getRegistrationId())
                .clientId(oAuthUtil.getClientId(OAuthProvider.LINKEDIN))
                .clientSecret(oAuthUtil.getClientSecret(OAuthProvider.LINKEDIN))
                .scope(
                        OAuthConstants.SCOPE_OPENID,
                        OAuthConstants.SCOPE_PROFILE,
                        OAuthConstants.SCOPE_EMAIL
                )
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .authorizationUri(OAuthConstants.LinkedinOAuthConstants.AUTHORIZATION_URI)
                .tokenUri(OAuthConstants.LinkedinOAuthConstants.TOKEN_URI)
                .userInfoUri(OAuthConstants.LinkedinOAuthConstants.USER_INFO_URI)
                .jwkSetUri(OAuthConstants.LinkedinOAuthConstants.JWK_SET_URI)
                .userNameAttributeName(OAuthConstants.USER_NAME_ATTRIBUTE)
                .redirectUri(OAuthConstants.REDIRECT_URI_TEMPLATE)
                .clientName(OAuthConstants.LinkedinOAuthConstants.CLIENT_NAME)
                .clientAuthenticationMethod(CLIENT_SECRET_POST)
                .build();
    }
}


