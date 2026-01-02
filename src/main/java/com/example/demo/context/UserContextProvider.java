package com.example.demo.context;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class UserContextProvider {

    public static String getUserIdOrException() {
        return getUserId().orElseThrow(() ->
                new IllegalStateException("No authenticated user found in the security context"));
    }

    public static Optional<String> getUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserDetails userDetails)) {
            return Optional.empty();
        }
        return Optional.of(userDetails.getUsername());
    }
}
