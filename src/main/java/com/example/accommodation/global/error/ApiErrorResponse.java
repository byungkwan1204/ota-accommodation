package com.example.accommodation.global.error;

public record ApiErrorResponse(
        String message
) {
    public static ApiErrorResponse of(String message) {
        return new ApiErrorResponse(message);
    }
}
