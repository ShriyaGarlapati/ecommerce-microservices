package com.ecommerce.order_service.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OrderHealthController {

    @GetMapping("/health-check")
    public String health() {
        return "Order Service is up";
    }
}
