package com.sewasathi.project.service;

import com.sewasathi.project.config.EmailConfig;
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
                .status(UserStatus.PENDING)
                .build();

        userRepository.save(user);
        logger.info("User registered: {}", user.getId());

        // Generate JWT token for email verification
        String token = jwtUtil.generateToken(user.getUsername());

        // Create verification link
        String verificationLink = "http://localhost:8080/api/auth/verify?token=" + token;

        // Send verification email
        EmailConfig.sendMail(
                user.getEmail(),
                "Verify Your SewaSathi Account",
                "Hello " + user.getFullName() + ",\n\n" +
                        "Thank you for registering in SewaSathi.\n" +
                        "Please click the link below to verify your account:\n\n" +
                        verificationLink + "\n\n" +
                        "If you did not register, please ignore this email.\n\n" +
                        "SewaSathi Team"
        );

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
        response.put("message", "Registration successful. Please verify your email.");

        return response;
    }

    /** ---------------- VERIFY USER ---------------- **/
    public String verifyUser(String token) {
        String username = jwtUtil.extractUsername(token);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);

        return "User verified successfully";
    }
}