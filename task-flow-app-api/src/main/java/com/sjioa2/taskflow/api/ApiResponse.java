package com.sjioa2.taskflow.api;

import org.jspecify.annotations.Nullable;

public record ApiResponse<T>(boolean success, String message, @Nullable T data) {
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data);
    }

    public static ApiResponse<Void> success(String message) {
        return new ApiResponse<>(true, message, null);
    }
}
