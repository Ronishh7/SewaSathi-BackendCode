package com.sewasathi.project.controller;

import com.sewasathi.project.dto.LoginRequest;
import com.sewasathi.project.dto.RegisterRequest;
import com.sewasathi.project.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;

    // ------------------ VERIFY USER ------------------
    @GetMapping("/verify")
    public ResponseEntity<?> verifyUser(@RequestParam String token) {
        return ResponseEntity.ok(authService.verifyUser(token));
    }

    // ------------------ REGISTER USER ------------------
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody RegisterRequest request) {
        try {
            return ResponseEntity.ok(authService.register(request));
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }



    // ------------------ LOGIN USER ------------------
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            return ResponseEntity.ok(authService.login(request));
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("data", e.getMessage());
            error.put("success", false);
            error.put("message", "An error occurred");
            return ResponseEntity.ok(error);
        }
    }
}