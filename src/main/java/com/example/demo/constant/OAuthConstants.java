package com.example.demo.constant;


import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class OAuthConstants {

    public static final String REDIRECT_URI_TEMPLATE = "{baseUrl}/login/oauth2/code/{registrationId}";
    public static final String SCOPE_OPENID = "openid";
    public static final String SCOPE_PROFILE = "profile";
    public static final String SCOPE_EMAIL = "email";
    public static final String USER_NAME_ATTRIBUTE = "sub";

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class GoogleOAuthConstants {
        public static final String CLIENT_NAME = "Google";
        public static final String REGISTRATION_ID = "google";
        public static final String AUTHORIZATION_URI = "https://accounts.google.com/o/oauth2/auth";
        public static final String TOKEN_URI = "https://oauth2.googleapis.com/token";
        public static final String USER_INFO_URI = "https://www.googleapis.com/oauth2/v3/userinfo";
        public static final String JWK_SET_URI = "https://www.googleapis.com/oauth2/v3/certs";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class LinkedinOAuthConstants {
        public static final String CLIENT_NAME = "Linkedin";
        public static final String REGISTRATION_ID = "linkedin";
        public static final String AUTHORIZATION_URI = "https://www.linkedin.com/oauth/v2/authorization";
        public static final String TOKEN_URI = "https://www.linkedin.com/oauth/v2/accessToken";
        public static final String USER_INFO_URI = "https://api.linkedin.com/v2/me";
        public static final String JWK_SET_URI = "https://www.linkedin.com/oauth/openid/jwks";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class FacebookOAuthConstants {
        public static final String CLIENT_NAME = "Facebook";
        public static final String REGISTRATION_ID = "facebook";
        public static final String AUTHORIZATION_URI = "https://www.facebook.com/v18.0/dialog/oauth";
        public static final String TOKEN_URI = "https://graph.facebook.com/v18.0/oauth/access_token";
        public static final String USER_INFO_URI = "https://graph.facebook.com/v18.0/me?fields=id,name,email,first_name,last_name";
        public static final String USER_NAME_ID= "id";
        public static final String APP_PUBLIC_PROFILE = "public_profile";
        public static final String PAGES_SHOW_LIST = "pages_show_list";
        public static final String PAGES_READ_ENGAGEMEMT = "pages_read_engagement";
        public static final String PAGES_MANAGE_POSTS = "pages_manage_posts";
    }

}

