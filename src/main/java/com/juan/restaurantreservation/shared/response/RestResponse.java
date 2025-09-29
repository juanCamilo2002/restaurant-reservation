package com.juan.restaurantreservation.shared.response;

import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RestResponse<T> {
    private LocalDateTime timestamp;
    private int status;
    private String message;
    private T data;

    public static <T> RestResponse<T> success(T data, String message, int status) {
        return RestResponse.<T>builder()
                .timestamp(LocalDateTime.now())
                .status(status)
                .message(message)
                .data(data)
                .build();
    }

    public static <T> RestResponse<T> success(T data, String message) {
        return  success(data, message, 200);
    }

    public static <T> RestResponse<T> error(int status, String message, T details) {
        return RestResponse.<T>builder()
                .timestamp(LocalDateTime.now())
                .status(status)
                .message(message)
                .data(details)
                .build();
    }
}
