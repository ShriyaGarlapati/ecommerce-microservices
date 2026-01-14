package com.ecommerce.user_service.controller;

import com.ecommerce.user_service.dto.*;
import com.ecommerce.user_service.dto.AuthRequest;
import com.ecommerce.user_service.entity.User;
import com.ecommerce.user_service.repository.UserRepository;
import com.ecommerce.user_service.security.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Handles registration, login, and current user profile.
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    // ========== 1) REGISTER ==========

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody UserRequest request) {

        System.out.println(">>> Hitting /api/users/register");

        // Check if email already exists (and not soft-deleted)
        userRepository.findByEmailAndDeletedAtIsNull(request.getEmail())
                .ifPresent(u -> {
                    throw new IllegalArgumentException("Email is already in use");
                });

        // Build new User entity
        User user = User.builder()
                .email(request.getEmail())
                .tenantId(UUID.randomUUID())          // <-- make sure this line exists

                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phone(request.getPhone())
                .role(User.Role.CUSTOMER)
                .status(User.Status.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .emailVerified(false).phoneVerified(false).failedLoginAttempts(0).build();

        User saved = userRepository.save(user);

        return ResponseEntity
                .created(URI.create("/api/users/" + saved.getId()))
                .body(UserResponse.fromEntity(saved));
    }

    // ========== 2) LOGIN ==========

    @PostMapping("/auth/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {

        System.out.println("Hitting the login endpoint");
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

            UserDetails principal = (UserDetails) authentication.getPrincipal();

            // Extra claims for JWT (useful for other microservices)
            Map<String, Object> claims = new HashMap<>();
            claims.put("roles", principal.getAuthorities());
            // Optionally add tenantId and userId if needed

            String token = jwtUtil.generateToken(principal, claims);

            return ResponseEntity.ok(new AuthResponse(token, "Bearer"));

        } catch (BadCredentialsException ex) {
            return ResponseEntity.status(401).build();
        }
    }

    // ========== 3) CURRENT USER PROFILE ==========

    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(@AuthenticationPrincipal UserDetails currentUser) {

        // currentUser.getUsername() is the email (from CustomUserDetailsService)
        User user = userRepository.findByEmailAndDeletedAtIsNull(currentUser.getUsername())
                .orElseThrow(() -> new IllegalStateException("User not found"));

        return ResponseEntity.ok(UserResponse.fromEntity(user));
    }
    @GetMapping("/auth/health")
    public String health() {
        return "User Service is up";
    }

}
