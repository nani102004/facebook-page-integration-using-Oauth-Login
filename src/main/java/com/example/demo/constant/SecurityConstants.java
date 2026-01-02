package com.example.demo.constant;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class SecurityConstants {
    public static final String API_VERSION = "v1";
    public static final String API_ENDPOINT_PREFIX = "/api/" + API_VERSION;
    public static final String PUBLIC_ENDPOINT_PREFIX = API_ENDPOINT_PREFIX + "/public";
    public static final String AUTH_ENDPOINT_PREFIX = API_ENDPOINT_PREFIX + "/auth";
    public static final String USER_ENDPOINT_PREFIX = API_ENDPOINT_PREFIX + "/user";
    public static final String ADMIN_ENDPOINT_PREFIX = API_ENDPOINT_PREFIX + "/admin";
    public static final String LOGIN_ENDPOINT_PREFIX = API_ENDPOINT_PREFIX + "/login";
    public static final String ONBOARD_ENDPOINT_PREFIX = API_ENDPOINT_PREFIX + "/boarding";
    public static final String REGISTER_ENDPOINT_PREFIX = API_ENDPOINT_PREFIX + "/register";
    public static final String OAUTH_AUTHORIZATION_ENDPOINT_PREFIX = "/oauth2/authorization";
    public static final String OAUTH_REDIRECTION_ENDPOINT_PREFIX = "/login/oauth2/code";
    public static final String MATCH_ALL_PATTERN = "/**";
    public static final String WILDCARD_PATTERN = "/*";
    public static final String FACEBOOK_PAGES_PREFIX = API_ENDPOINT_PREFIX + "/facebook/pages";
    public static final String SOCIAL_PAGES_PREFIX = API_ENDPOINT_PREFIX + "/social";
    public static final String FACEBOOK_SOCIAL_PAGES = SOCIAL_PAGES_PREFIX + "/facebook";

}
