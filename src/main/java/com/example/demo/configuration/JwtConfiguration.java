package com.example.demo.configuration;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class JwtConfiguration {

    private final AppConfig appConfig;

    @Autowired
    public JwtConfiguration(final AppConfig appConfig) {
        this.appConfig = appConfig;
    }

    @Bean
    public String jwtSecretKey() {
        final String jwtSecretKey = appConfig.getJwtSecretKey();
        if (jwtSecretKey == null || jwtSecretKey.trim().isEmpty()) {
            log.error("JWT secret key is missing or empty in AppConfig");
            throw new IllegalStateException("JWT secret key configuration is required");
        }
        log.debug("JWT secret key loaded successfully from AppConfig (length: {})", jwtSecretKey.length());
        return jwtSecretKey;
    }
}
