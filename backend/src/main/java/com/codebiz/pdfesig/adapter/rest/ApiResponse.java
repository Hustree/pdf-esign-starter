package com.codebiz.pdfesig.adapter.rest;

/**
 * Universal envelope for JSON API responses. Either {@code data} is non-null (success)
 * or {@code error} is non-null (failure), never both.
 *
 * @param data  the success payload
 * @param error the error payload
 */
public record ApiResponse<T>(T data, ApiError error) {

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(data, null);
    }

    public static <T> ApiResponse<T> failure(String code, String message) {
        return new ApiResponse<>(null, new ApiError(code, message));
    }
}
