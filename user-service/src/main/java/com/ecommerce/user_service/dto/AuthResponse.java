package com.ecommerce.user_service.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * DTO returned when a user successfully logs in.
 */
@Getter
@AllArgsConstructor
public class AuthResponse {

    private String accessToken;
    private String tokenType; // e.g., "Bearer"
}
