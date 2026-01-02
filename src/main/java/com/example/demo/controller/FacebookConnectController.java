package com.example.demo.controller;

import com.example.demo.context.UserContextProvider;
import com.example.demo.exception.InvalidInputException;
import com.example.demo.service.AuthenticationService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

import static com.example.demo.constant.SecurityConstants.FACEBOOK_SOCIAL_PAGES;

@RestController
@RequestMapping(FACEBOOK_SOCIAL_PAGES)
@Slf4j
public class FacebookConnectController {

    public static final String FB_CONNECT_USER_ID = "FB_CONNECT_USER_ID";
    public static final String FB_CONNECT_ROLE = "FB_CONNECT_ROLE";


    @GetMapping("/connect")
    public void connectFacebookPages(@RequestParam String role,
                                     HttpServletRequest request,
                                     HttpServletResponse response) throws IOException {

        // User already authenticated via Google/LinkedIn JWT
        if (SecurityContextHolder.getContext().getAuthentication() == null ||
                !SecurityContextHolder.getContext().getAuthentication().isAuthenticated()) {
            throw new InvalidInputException("User must be logged in first");
        }

        // Logged-in userId from your JWT-based auth
        String userId = UserContextProvider.getUserIdOrException();

        // Store for the upcoming OAuth callback
        request.getSession(true).setAttribute(FB_CONNECT_USER_ID, userId);
        request.getSession(true).setAttribute(FB_CONNECT_ROLE, role);

        // Redirect to Facebook OAuth authorize endpoint
        response.sendRedirect("/oauth2/authorization/facebook");
    }
}
