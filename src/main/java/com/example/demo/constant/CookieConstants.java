package com.example.demo.constant;


import com.google.common.collect.ImmutableMap;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Map;

import static com.example.demo.constant.EndpointConstants.FORWARD_SLASH;


@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CookieConstants {


    public static final String ACCESS_TOKEN_COOKIE_NAME = "ACCESS-TOKEN";
    public static final String ROLE_COOKIE_NAME = "ROLE-COOKIE";
    public static Map<String, String> TOKEN_COOKIES_NAME_PATH_MAP = ImmutableMap.of(

            ACCESS_TOKEN_COOKIE_NAME, FORWARD_SLASH,
            ROLE_COOKIE_NAME, FORWARD_SLASH
    );
}

