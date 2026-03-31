package com.banking.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ApiResponse<T> {

    private int status;
    private String message;
    private T data;
    private LocalDateTime timestamp;

    public static <T> ApiResponse<T> success(String message, T data) {
        ApiResponse<T> res = new ApiResponse<>();
        res.status = 200;
        res.message = message;
        res.data = data;
        res.timestamp = LocalDateTime.now();
        return res;
    }

    public static <T> ApiResponse<T> created(String message, T data) {
        ApiResponse<T> res = new ApiResponse<>();
        res.status = 201;
        res.message = message;
        res.data = data;
        res.timestamp = LocalDateTime.now();
        return res;
    }

    public static <T> ApiResponse<T> error(int status, String message) {
        ApiResponse<T> res = new ApiResponse<>();
        res.status = status;
        res.message = message;
        res.data = null;
        res.timestamp = LocalDateTime.now();
        return res;
    }
}