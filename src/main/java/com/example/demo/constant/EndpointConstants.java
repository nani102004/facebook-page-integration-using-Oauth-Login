package com.example.demo.constant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import static com.example.demo.constant.SecurityConstants.*;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class EndpointConstants {

    public static final String FORWARD_SLASH = "/";


    //Registration
    public static final String USER_REGISTRATION_PATH =  REGISTER_ENDPOINT_PREFIX + USER_ENDPOINT_PREFIX;
    public static final String ADMIN_REGISTRATION_PATH =  REGISTER_ENDPOINT_PREFIX + ADMIN_ENDPOINT_PREFIX;


}
