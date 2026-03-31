package com.sewasathi.project.util;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {
    private String message;
    private T data;
    private boolean success = true;

    // existing constructor
    public ApiResponse(String message, T data) {
        this.message = message;
        this.data = data;
    }

    // NEW constructor to match your service calls
    public ApiResponse(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }
}