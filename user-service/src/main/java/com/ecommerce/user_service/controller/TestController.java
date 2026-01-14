package com.ecommerce.userservice.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/hello")
    public String hello() {
        return "User Service is running! ✅";
    }

    @GetMapping("/health")
    public String health() {
        return "User Service healthy! 💚";
    }
}
