package com.example.demo.listener;

import com.example.demo.model.ddb.UserProfile;
import com.example.demo.model.UserRole;
import com.example.demo.service.AuthenticationService;
import com.example.demo.service.FacebookTokenService;
import com.example.demo.service.UserProfileService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.EnumUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;
import java.util.Date;
import java.util.concurrent.atomic.AtomicReference;

import static com.example.demo.constant.CookieConstants.ROLE_COOKIE_NAME;
import static com.example.demo.constant.EndpointConstants.FORWARD_SLASH;
import static com.example.demo.constant.OAuthConstants.SCOPE_EMAIL;
import static com.example.demo.constant.SecurityConstants.LOGIN_ENDPOINT_PREFIX;
import static com.example.demo.constant.SecurityConstants.ONBOARD_ENDPOINT_PREFIX;
import static com.example.demo.util.CookieUtil.getCookieValueFromRequest;

import static com.example.demo.controller.FacebookConnectController.FB_CONNECT_USER_ID;
import static com.example.demo.controller.FacebookConnectController.FB_CONNECT_ROLE;

@Slf4j
@Component
public class OAuthSuccessHandler implements AuthenticationSuccessHandler {

    private final AuthenticationService authenticationService;
    private final UserProfileService userProfileService;
    private final FacebookTokenService facebookTokenService;

    @Autowired
    public OAuthSuccessHandler(final AuthenticationService authenticationService,
                               final UserProfileService userProfileService,
                               final FacebookTokenService facebookTokenService) {
        this.authenticationService = authenticationService;
        this.userProfileService = userProfileService;
        this.facebookTokenService = facebookTokenService;
    }

    @Override
    public void onAuthenticationSuccess(final HttpServletRequest request,
                                        final HttpServletResponse response,
                                        final Authentication authentication) throws IOException {

        if (!(authentication instanceof OAuth2AuthenticationToken)) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unsupported authentication type");
            return;
        }

        final OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;
        final String provider = oauthToken.getAuthorizedClientRegistrationId();
        final UserRole stateRole = getRoleFromCookie(request);

        // ✅ Special handling: Facebook is ONLY for page connection (not sign-in)
        if ("facebook".equalsIgnoreCase(provider)) {
            handleFacebookConnect(request, response, oauthToken);
            return;
        }

        String emailId = oauthToken.getPrincipal().getAttribute(SCOPE_EMAIL);
        if (emailId == null) {
            emailId = oauthToken.getName(); // fallback
        }

        // --- Existing behavior for Google / LinkedIn sign-in ---
        final AtomicReference<Boolean> newUser = new AtomicReference<>(false);
        final UserProfile userProfile = getOrCreateUserProfile(emailId, newUser, oauthToken);

//        Date now = Instant.now();
//
//        userProfile.setUpdatedAt(now);
        userProfileService.updateUserProfile(userProfile);

        response.addCookie(authenticationService.createAccessTokenCookie(userProfile));

       sendRedirectBasedOnUserAndRole(response,newUser,stateRole,userProfile);
    }

    private void sendRedirectBasedOnUserAndRole(final HttpServletResponse response,
                                                final AtomicReference<Boolean> newUser,
                                                final UserRole stateRole,
                                                final UserProfile userProfile) throws IOException {

//        String webURL = appConfig.getWebURL();
        boolean isNewUser = newUser.get();

        // If new user OR no roles assigned → onboarding
        if (isNewUser) {
            String path = stateRole != null ? generateRolePath(stateRole) : "/user";
            response.sendRedirect( ONBOARD_ENDPOINT_PREFIX + path);
            return;
        }

        // Existing user with roles → go to their dashboard
        UserRole primaryRole = stateRole != null ? stateRole : userProfile.getUserRoles().iterator().next();
        response.sendRedirect(LOGIN_ENDPOINT_PREFIX + generateRolePath(primaryRole));
    }

    private void handleFacebookConnect(HttpServletRequest request,
                                       HttpServletResponse response,
                                       OAuth2AuthenticationToken oauthToken) throws IOException {

        Object sessionUserIdObj = request.getSession(false) != null
                ? request.getSession(false).getAttribute(FB_CONNECT_USER_ID)
                : null;

        if (sessionUserIdObj == null) {
            log.warn("Facebook connect callback without session userId");
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Facebook connect session expired. Try again.");
            return;
        }

        String userId = sessionUserIdObj.toString();
        String role = request.getSession(false).getAttribute(FB_CONNECT_ROLE) != null
                ? request.getSession(false).getAttribute(FB_CONNECT_ROLE).toString()
                : null;

        // Clear session attributes (one-time)
        request.getSession(false).removeAttribute(FB_CONNECT_USER_ID);
        request.getSession(false).removeAttribute(FB_CONNECT_ROLE);

        // ✅ Link facebook tokens to existing user profile
        UserProfile updated = facebookTokenService.exchangeAndStoreFacebookTokens(
                "facebook",
                oauthToken.getName(),
                userId
        );

        // Typically user already has your JWT cookies from Google/LinkedIn.

        // Redirect back to app page after successful connection
        if (role != null) {
            UserRole parsedRole = EnumUtils.getEnum(UserRole.class, role.toUpperCase());
            if (parsedRole != null) {
                System.out.println(LOGIN_ENDPOINT_PREFIX + generateRolePath(parsedRole));
                response.sendRedirect(LOGIN_ENDPOINT_PREFIX + generateRolePath(parsedRole));
                return;
            }
        }
        System.out.println(LOGIN_ENDPOINT_PREFIX + "/user");
        response.sendRedirect(LOGIN_ENDPOINT_PREFIX + "/user");
    }

    @Transactional
    private UserProfile getOrCreateUserProfile(final String emailId,
                                               final AtomicReference<Boolean> newUser,
                                               final OAuth2AuthenticationToken oauthToken) {
        String oauthProvider = oauthToken.getAuthorizedClientRegistrationId();

        return userProfileService.getUserProfileFromEmail(emailId)
                .orElseGet(() -> {
                    newUser.set(true);
                    userProfileService.createMinimalUserProfile(emailId, oauthToken,oauthProvider);
                    return userProfileService.getUserProfileFromEmail(emailId).orElseThrow(
                            () -> new IllegalStateException("Failed to create profile for new user with email " + emailId)
                    );
                });
    }

    private UserRole getRoleFromCookie(final HttpServletRequest request) {
        final String role = getCookieValueFromRequest(request, ROLE_COOKIE_NAME);
        return EnumUtils.getEnum(UserRole.class, role);
    }

    private String generateRolePath(final UserRole userRole) {
        return FORWARD_SLASH + userRole.name().toLowerCase();
    }

}

