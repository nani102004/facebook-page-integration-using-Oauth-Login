package com.example.demo.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.example.demo.constant.SecurityConstants.USER_ENDPOINT_PREFIX;

@Slf4j
@RestController
@RequestMapping(USER_ENDPOINT_PREFIX)
public class UserController {
    @GetMapping("/dashboard")
    public String candidateHome() {
        return "Welcome to Candidate Dashboard!";
    }
}
