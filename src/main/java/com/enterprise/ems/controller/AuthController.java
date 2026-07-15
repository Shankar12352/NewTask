package com.enterprise.ems.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.enterprise.ems.dto.*;
import com.enterprise.ems.service.AuthService;

/**
 * Controller handling user authentication, registration, token refresh, and session termination.
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "Authentication", description = "Endpoints for user registration, authentication, token refresh, and logout")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    private final AuthService authService;

    // Constructor Injection (Safe, explicit, follows SOLID principles)
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Authenticates a user with username and password, returning JWT access and refresh tokens.
     */
    @PostMapping("/login")
    @Operation(summary = "Authenticate user credentials", description = "Validates username and password and generates access and refresh tokens.")
    public ResponseEntity<ApiResponse<JwtResponse>> loginUser(@Valid @RequestBody LoginRequest loginRequest) {
        logger.info("Received request to login user: {}", loginRequest.getUsername());
        ApiResponse<JwtResponse> response = authService.authenticateUser(loginRequest);
        return ResponseEntity.ok(response);
    }

    /**
     * Registers a new user account with default or requested roles.
     */
    @PostMapping("/register")
    @Operation(summary = "Register a new user account", description = "Creates a user account in the system. Roles defaults to 'ROLE_USER' if omitted.")
    public ResponseEntity<ApiResponse<String>> registerUser(@Valid @RequestBody RegisterRequest registerRequest) {
        logger.info("Received request to register user: {}", registerRequest.getUsername());
        ApiResponse<String> response = authService.registerUser(registerRequest);
        return ResponseEntity.ok(response);
    }

    /**
     * Cycles an expired access token using a valid, non-expired refresh token.
     */
    @PostMapping("/refreshtoken")
    @Operation(summary = "Refresh expired access token", description = "Processes refresh token to generate a new active JWT access token.")
    public ResponseEntity<ApiResponse<JwtResponse>> refreshJwtToken(@Valid @RequestBody TokenRefreshRequest request) {
        logger.info("Received request to refresh access token using refresh token");
        ApiResponse<JwtResponse> response = authService.refreshToken(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Terminates a user session and invalidates their refresh token.
     */
    @PostMapping("/logout/{userId}")
    @Operation(summary = "Logout user and invalidate session", description = "Removes active refresh token session for the given user from the database.")
    public ResponseEntity<ApiResponse<String>> logoutUser(@PathVariable Long userId) {
        logger.info("Received request to logout user with ID: {}", userId);
        ApiResponse<String> response = authService.logoutUser(userId);
        return ResponseEntity.ok(response);
    }
}
