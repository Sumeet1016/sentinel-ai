package com.SentinelAI.sentinelai.common.response;

import java.time.Instant;

public record ApiResponse<T>(
        boolean success,
        String message,
        T data,
        Instant time
) {
    public static <T> ApiResponse<T> success(
            String message,
            T data
    ){
        return new ApiResponse<>(
                true,
                message,
                data,
                Instant.now()
        );
    }

    public static <T> ApiResponse<T> failure(String message){
        return new ApiResponse<>(
                false,
                message,
                null,
                Instant.now()
        );
    }

    public static <T> ApiResponse<T> successError(String message){
        return failure(message);
    }
}
