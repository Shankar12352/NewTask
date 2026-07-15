package com.enterprise.ems.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * DTO returned after successful user authentication.
 * Delivers the JWT access token, token type, refresh token, and user session context.
 */
@Getter
@Setter
public class JwtResponse {
    private String token;
    private String type = "Bearer";
    private String refreshToken;
    private Long id;
    private String username;
    private String email;
    private List<String> roles;

    // Parameterized constructor
    public JwtResponse(String accessToken, String refreshToken, Long id, String username, String email, List<String> roles) {
        this.token = accessToken;
        this.refreshToken = refreshToken;
        this.id = id;
        this.username = username;
        this.email = email;
        this.roles = roles;
    }
}
