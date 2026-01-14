package com.ecommerce.api_gateway.config;

import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RouterValidator {

    // Endpoints that DO NOT require JWT (user-service auth + health)
    private static final List<String> OPEN_API_ENDPOINTS = List.of(
            "/api/users/auth/login",
            "/api/users/register",
            "/api/users/auth/refresh",
            "/api/users/auth/health",
            "/actuator"
    );

    public boolean isSecured(ServerHttpRequest request) {
        String path = request.getURI().getPath();
        return OPEN_API_ENDPOINTS.stream().noneMatch(path::startsWith);
    }
}
