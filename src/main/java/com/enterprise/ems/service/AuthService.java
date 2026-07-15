package com.enterprise.ems.service;

import com.enterprise.ems.dto.*;

/**
 * Service interface defining authorization and session management actions.
 */
public interface AuthService {

    /**
     * Authenticates user credentials and returns access/refresh tokens.
     *
     * @param loginRequest Login credentials
     * @return ApiResponse containing the authentication session details
     */
    ApiResponse<JwtResponse> authenticateUser(LoginRequest loginRequest);

    /**
     * Registers a new user with BCrypt hashed credentials.
     *
     * @param registerRequest Registration details
     * @return ApiResponse detailing registration status
     */
    ApiResponse<String> registerUser(RegisterRequest registerRequest);

    /**
     * Cycles expired access tokens using a valid refresh token.
     *
     * @param request TokenRefreshRequest payload
     * @return ApiResponse containing new access/refresh tokens
     */
    ApiResponse<JwtResponse> refreshToken(TokenRefreshRequest request);

    /**
     * Revokes active refresh token sessions for the given user.
     *
     * @param userId The user record identifier
     * @return ApiResponse detailing logout status
     */
    ApiResponse<String> logoutUser(Long userId);
}
