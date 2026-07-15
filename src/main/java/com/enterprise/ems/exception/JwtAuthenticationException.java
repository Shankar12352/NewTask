package com.enterprise.ems.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Custom runtime exception thrown when JWT token refresh logic fails,
 * such as when a refresh token has expired or is invalid.
 * Maps to HTTP Status 403 (Forbidden).
 */
@ResponseStatus(value = HttpStatus.FORBIDDEN)
public class JwtAuthenticationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public JwtAuthenticationException(String token, String message) {
        super(String.format("Failed for [%s]: %s", token, message));
    }

    public JwtAuthenticationException(String message) {
        super(message);
    }
}
