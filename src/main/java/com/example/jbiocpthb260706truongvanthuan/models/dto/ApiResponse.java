package com.example.jbiocpthb260706truongvanthuan.models.dto;

public record ApiResponse<T>(
        boolean success,
        String message,
        T data,
        Object errors,
        int httpStatus
) {
    public static <T> ApiResponse<T> success(String message, T data, int status) {
        return new ApiResponse<>(true, message, data, null, status);
    }

    public static ApiResponse<Void> failure(String message, Object errors, int status) {
        return new ApiResponse<>(false, message, null, errors, status);
    }
}
