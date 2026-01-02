package com.example.demo.service;

import com.example.demo.constant.CookieConstants;
import com.example.demo.model.ddb.UserProfile;
import jakarta.servlet.http.Cookie;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static com.example.demo.constant.EndpointConstants.FORWARD_SLASH;
import static com.example.demo.constant.JwtConstants.ACCESS_TOKEN_TIMEOUT_SECONDS;

@Slf4j
@Service
public class AuthenticationService {

    private final JwtService jwtService;
    private final UserProfileService userProfileService;

    @Autowired
    public AuthenticationService(final JwtService jwtService,
                                 final UserProfileService userProfileService) {
        this.jwtService = jwtService;
        this.userProfileService = userProfileService;
    }

    public Cookie createAccessTokenCookie(final UserProfile userProfile) {
        final String accessToken = jwtService.generateAccessToken(userProfile.getUserId(), userProfile.getUserRoles());
        final Cookie accessTokenCookie = new Cookie(CookieConstants.ACCESS_TOKEN_COOKIE_NAME, accessToken);
        accessTokenCookie.setHttpOnly(true);
//        accessTokenCookie.setSecure(true);
        accessTokenCookie.setPath(FORWARD_SLASH);
        accessTokenCookie.setMaxAge((int) ACCESS_TOKEN_TIMEOUT_SECONDS);
        return accessTokenCookie;
    }


}
