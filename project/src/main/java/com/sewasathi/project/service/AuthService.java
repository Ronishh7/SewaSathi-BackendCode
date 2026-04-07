package com.sewasathi.project.service;

import com.sewasathi.project.dto.LoginRequest;
import com.sewasathi.project.dto.RegisterRequest;
import com.sewasathi.project.model.Role;
import com.sewasathi.project.model.User;
import com.sewasathi.project.model.UserStatus;
import com.sewasathi.project.repository.UserRepository;
import com.sewasathi.project.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    /** ---------------- USER/ADMIN LOGIN ---------------- **/
    public Map<String, Object> login(LoginRequest request) {
        logger.info("Login attempt for: {}", request.getUsername());

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Invalid username or password"));

        // Check password
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            logger.warn("Invalid password for: {}", request.getUsername());
            throw new RuntimeException("Invalid username or password");
        }

        // Check account is active
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new RuntimeException("Account not active");
        }

        // Generate JWT token
        String token = jwtUtil.generateToken(user.getUsername());

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("id", user.getId());
        response.put("username", user.getUsername());
        response.put("fullName", user.getFullName());
        response.put("email", user.getEmail());
        response.put("phone", user.getPhone());
        response.put("address", user.getAddress());
        response.put("role", user.getRole().name());  // ROLE_USER or ROLE_ADMIN
        response.put("status", user.getStatus().name());

        logger.info("Login successful for: {} with role {}", user.getId(), user.getRole());

        return response;
    }

    /** ---------------- USER REGISTRATION ---------------- **/
    public Map<String, Object> register(RegisterRequest request) {
        logger.info("Registering user: {}", request.getEmail());

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already taken");
        }

        String hashedPassword = passwordEncoder.encode(request.getPassword());

        User user = User.builder()
                .username(request.getUsername())
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(hashedPassword)
                .phone(request.getPhone())
                .address(request.getAddress())
                .role(Role.ROLE_USER)
                .status(UserStatus.ACTIVE)  // ✅ Changed from PENDING to ACTIVE so users can login immediately
                .build();

        userRepository.save(user);
        logger.info("User registered: {}", user.getId());

        // ✅ Generate JWT token with role
        String token = jwtUtil.generateTokenWithRole(user.getUsername(), user.getRole().name());

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("id", user.getId());
        response.put("username", user.getUsername());
        response.put("fullName", user.getFullName());
        response.put("email", user.getEmail());
        response.put("phone", user.getPhone());
        response.put("address", user.getAddress());
        response.put("role", user.getRole().name());
        response.put("status", user.getStatus().name());
        response.put("message", "Registration successful. You can now login!");

        return response;
    }
<<<<<<< HEAD

    /** ---------------- VERIFY USER ---------------- **/
    public String verifyUser(String token) {
        String username = jwtUtil.extractUsername(token);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);

        return "User verified successfully";
=======
    public Map<String, Object> login(LoginRequest request) {
        logger.info("Login attempt for: {}", request.getEmail());

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("EMAIL_NOT_FOUND"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            logger.warn("Invalid password for: {}", request.getEmail());
            throw new RuntimeException("INVALID_PASSWORD");
        }

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new RuntimeException("ACCOUNT_NOT_ACTIVE");
        }

        // ✅ Generate JWT token with role included
        String token = jwtUtil.generateTokenWithRole(user.getUsername(), user.getRole().name());

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("id", user.getId());
        response.put("username", user.getUsername());
        response.put("fullName", user.getFullName());
        response.put("email", user.getEmail());
        response.put("phone", user.getPhone());
        response.put("address", user.getAddress());
        response.put("role", user.getRole().name());
        response.put("status", user.getStatus().name());

        logger.info("Login successful for: {}", user.getId());

        return response;
>>>>>>> 110e644dd96bc2ad659c1e32478eb5225bcf233d
    }

    public Map<String, Object> registerAdmin(RegisterRequest request) {
        logger.info("Registering admin: {}", request.getEmail());

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already taken");
        }

        String hashedPassword = passwordEncoder.encode(request.getPassword());

        User admin = User.builder()
                .username(request.getUsername())
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(hashedPassword)
                .phone(request.getPhone())
                .address(request.getAddress())
                .role(Role.ROLE_ADMIN)
                .status(UserStatus.ACTIVE)  // Admin accounts are active immediately
                .build();

        userRepository.save(admin);
        logger.info("Admin registered: {}", admin.getId());

        // ✅ Generate JWT token with role included
        String token = jwtUtil.generateTokenWithRole(admin.getUsername(), admin.getRole().name());

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("id", admin.getId());
        response.put("username", admin.getUsername());
        response.put("fullName", admin.getFullName());
        response.put("email", admin.getEmail());
        response.put("phone", admin.getPhone());
        response.put("address", admin.getAddress());
        response.put("role", admin.getRole().name());
        response.put("status", admin.getStatus().name());
        response.put("message", "Admin account created successfully");

        return response;
    }

    // ✅ NEW: Refresh user info from database
    public Map<String, Object> refreshUserInfo(Long userId) {
        logger.info("Refreshing user info for: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("USER_NOT_FOUND"));

        // ✅ Generate new token with current role
        String newToken = jwtUtil.generateTokenWithRole(user.getUsername(), user.getRole().name());

        Map<String, Object> response = new HashMap<>();
        response.put("token", newToken);
        response.put("id", user.getId());
        response.put("username", user.getUsername());
        response.put("fullName", user.getFullName());
        response.put("email", user.getEmail());
        response.put("phone", user.getPhone());
        response.put("address", user.getAddress());
        response.put("role", user.getRole().name());
        response.put("status", user.getStatus().name());
        response.put("message", "User info refreshed successfully");

        logger.info("✅ User info refreshed with new role: {} for user: {}", user.getRole().name(), userId);

        return response;
    }
}