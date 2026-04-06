package com.sewasathi.project.controller;

import com.sewasathi.project.dto.LoginRequest;
import com.sewasathi.project.dto.RegisterRequest;
import com.sewasathi.project.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;

    @GetMapping("/verify")
    public ResponseEntity<?> verifyUser(@RequestParam String token) {
        return ResponseEntity.ok(authService.verifyUser(token));
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody RegisterRequest request) {
        try {
            Map<String, Object> response = authService.register(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            Map<String, Object> response = authService.login(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("data", e.getMessage());
            error.put("success", false);
            error.put("message", "An error occurred");
            return ResponseEntity.ok(error);  // ✅ Match your error format
        }
    }

    @PostMapping("/admin/register")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> registerAdmin(@RequestBody RegisterRequest request) {
        try {
            Map<String, Object> response = authService.registerAdmin(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * ✅ NEW: Refresh user info endpoint
     * Used after user role changes (e.g., after approval to PROVIDER)
     * Returns updated user data and new JWT token with updated role
     */
    @PostMapping("/refresh")
    public ResponseEntity<Map<String, Object>> refreshUserInfo(@RequestParam Long userId) {
        try {
            Map<String, Object> response = authService.refreshUserInfo(userId);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("data", e.getMessage());
            return ResponseEntity.status(404).body(error);
        }
    }
}