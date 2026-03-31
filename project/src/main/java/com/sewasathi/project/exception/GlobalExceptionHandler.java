package com.sewasathi.project.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntime(RuntimeException ex) {
        Map<String, Object> resp = new HashMap<>();
        resp.put("data", ex.getMessage());
        resp.put("message", "An error occurred");
        resp.put("success", false);
        return ResponseEntity.badRequest().body(resp);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleException(Exception ex) {
        Map<String, Object> resp = new HashMap<>();
        resp.put("data", ex.getMessage());
        resp.put("message", "An error occurred");
        resp.put("success", false);
        return ResponseEntity.status(500).body(resp);
    }
}