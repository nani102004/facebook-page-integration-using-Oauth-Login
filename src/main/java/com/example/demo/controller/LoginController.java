package com.example.demo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.example.demo.constant.SecurityConstants.LOGIN_ENDPOINT_PREFIX;

@RestController
@RequestMapping(LOGIN_ENDPOINT_PREFIX)
public class LoginController {

    @GetMapping("/user")
    public String oldUserDashboard() {
        return "Welcome back, User! Dashboard loaded.";
    }

    // 4) Old Admin endpoint
    @GetMapping("/admin")
    public String oldAdminDashboard() {
        return "Welcome back, Admin! Admin dashboard loaded.";
    }

}
