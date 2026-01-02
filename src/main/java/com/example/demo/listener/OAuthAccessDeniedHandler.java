package com.example.demo.listener;
import com.example.demo.constant.SecurityConstants;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

import static com.example.demo.constant.EndpointConstants.USER_REGISTRATION_PATH;
import static com.example.demo.constant.EndpointConstants.ADMIN_REGISTRATION_PATH;
import static com.example.demo.constant.SecurityConstants.USER_ENDPOINT_PREFIX;
import static com.example.demo.constant.SecurityConstants.ADMIN_ENDPOINT_PREFIX;

@Slf4j
@Component
public class OAuthAccessDeniedHandler implements AccessDeniedHandler {

    @Override
    public void handle(final HttpServletRequest request, final HttpServletResponse response,
                       final AccessDeniedException accessDeniedException) throws IOException {
        final Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        final String requestURI = request.getRequestURI();
        log.warn("OAuth access denied: {} {} (user: {})",
                request.getMethod(), requestURI,
                auth != null ? auth.getName() : "anonymous");
        if (auth != null) {
            if (requestURI.startsWith(USER_ENDPOINT_PREFIX)) {
                response.sendRedirect(USER_REGISTRATION_PATH);
                return;
            } else if (requestURI.startsWith(ADMIN_ENDPOINT_PREFIX)) {
                response.sendRedirect(ADMIN_REGISTRATION_PATH);
                return;
            }
        }
        response.sendRedirect(SecurityConstants.AUTH_ENDPOINT_PREFIX + "/login");
    }
}

