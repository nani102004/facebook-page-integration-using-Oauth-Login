package com.example.demo.controller;

import com.example.demo.constant.CookieConstants;
import com.example.demo.constant.OAuthProvider;
import com.example.demo.exception.InvalidInputException;
import com.example.demo.model.UserRole;
import com.example.demo.service.AuthenticationService;
import com.example.demo.util.CookieUtil;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.EnumUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import static com.example.demo.constant.CookieConstants.ROLE_COOKIE_NAME;
import static com.example.demo.constant.EndpointConstants.FORWARD_SLASH;
import static com.example.demo.constant.SecurityConstants.AUTH_ENDPOINT_PREFIX;

@RestController
@RequestMapping(AUTH_ENDPOINT_PREFIX)
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    @Autowired
    public AuthenticationController(final AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @GetMapping("/login/{providerId}")
    public void loginGoogle(@RequestParam(name = "role", required = true) final String role,
                            @PathVariable final String providerId,
                            final HttpServletResponse response) throws IOException {

        if (OAuthProvider.fromRegistrationId(providerId) == null) {
            throw new InvalidInputException("Invalid provider passed - " + providerId);
        }

        if (!providerId.equals("google") && !providerId.equals("linkedin")) {
            throw new InvalidInputException("Invalid provider passed - " + providerId);
        }

        if (!isValidRole(role)) {
            throw new InvalidInputException("Invalid role: " + role);
        }

        setRoleInCookie(role, response);
        response.sendRedirect("/oauth2/authorization/" + providerId);
    }

    private void setRoleInCookie(final String role, final HttpServletResponse response) {
        if (!isValidRole(role)) {
            return;
        }
        final Cookie roleCookie = new Cookie(ROLE_COOKIE_NAME, role);
        roleCookie.setHttpOnly(true);
//        roleCookie.setSecure(true);
        roleCookie.setPath(FORWARD_SLASH);
        roleCookie.setMaxAge((int) TimeUnit.MINUTES.toSeconds(1));
        response.addCookie(roleCookie);
    }

    private static boolean isValidRole(final String role) {
        return EnumUtils.getEnum(UserRole.class, role.toUpperCase()) != null;
    }

}
