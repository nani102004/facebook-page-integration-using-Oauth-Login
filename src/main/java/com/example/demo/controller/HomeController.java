package com.example.demo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.example.demo.constant.SecurityConstants.PUBLIC_ENDPOINT_PREFIX;

@RestController
@RequestMapping(PUBLIC_ENDPOINT_PREFIX)
public class HomeController {

    @GetMapping("/")
    public String index() {
        return "Welcome to ReferSure V1!";
    }

    @GetMapping("/home")
    public String home() {
        return "Welcome to Home Page V2!";
    }

}
