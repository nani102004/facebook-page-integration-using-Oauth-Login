package com.example.demo.configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@Getter
@Setter
@ConfigurationProperties(prefix = "app")

public class AppConfig {
    private long jwtTimeout;
    private String senderEmail;
    private String webURL;
    private String webDomain;
    private String oauthLinkedinClientId;
    private String oauthLinkedinClientSecret;
    private String oauthGoogleClientId;
    private String oauthGoogleClientSecret;
    private String oauthFacebookClientId;
    private String oauthFacebookClientSecret;
    private String jwtSecretKey;

    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

}
