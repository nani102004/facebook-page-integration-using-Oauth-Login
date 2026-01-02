package com.example.demo.util;

import com.example.demo.configuration.AppConfig;
import com.example.demo.constant.OAuthProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class OAuthUtil {

    private final AppConfig appConfig;


    public OAuthUtil(final AppConfig appConfig) {
        this.appConfig = appConfig;
    }

    public String getClientId(final OAuthProvider provider) {
        return switch (provider) {
            case GOOGLE -> appConfig.getOauthGoogleClientId();
            case LINKEDIN -> appConfig.getOauthLinkedinClientId();
            case FACEBOOK -> appConfig.getOauthFacebookClientId();
            // Add more providers as needed
            default -> null;
        };
    }

    public String getClientSecret(final OAuthProvider provider) {
        return switch (provider) {
            case GOOGLE -> appConfig.getOauthGoogleClientSecret();
            case LINKEDIN -> appConfig.getOauthLinkedinClientSecret();
            case FACEBOOK -> appConfig.getOauthFacebookClientSecret();
            // Add more providers as needed
            default -> null;
        };
    }
}
