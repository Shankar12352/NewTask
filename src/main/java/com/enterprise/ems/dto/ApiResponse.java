package com.enterprise.ems.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

/**
 * Unified API Response wrapper.
 * Guarantees a consistent JSON envelope for all successful and error REST responses.
 *
 * @param <T> The payload type
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL) // Omit data from JSON if it is null
public class ApiResponse<T> {

    private boolean success;
    private String message;
    private T data;

    /**
     * Helper to build a successful response containing data.
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .build();
    }

    /**
     * Helper to build a successful response without any data payload.
     */
    public static <T> ApiResponse<T> success(String message) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .build();
    }

    /**
     * Helper to build an error response.
     */
    public static <T> ApiResponse<T> error(String message) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .build();
    }
}
