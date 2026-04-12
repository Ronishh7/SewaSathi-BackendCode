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
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    /** ---------------- USER REGISTRATION ---------------- **/
    public Map<String, Object> register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already taken");
        }

        String verificationToken = UUID.randomUUID().toString();

        User user = User.builder()
                .username(request.getUsername())
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .address(request.getAddress())
                .role(Role.ROLE_USER)
                .status(UserStatus.PENDING) // pending until verified
                .verificationToken(verificationToken)
                .build();

        userRepository.save(user);
        logger.info("User registered with ID: {}", user.getId());

        // Send verification email
        String verifyLink = "http://localhost:8080/api/auth/verify?token=" + verificationToken;
        String subject = "Verify Your SewaSathi Account";
        String body = "Hi " + user.getFullName() + ",\n\n" +
                "Please click the link below to verify your account:\n" +
                verifyLink + "\n\nThank you!";
        EmailConfig.sendMail(user.getEmail(), subject, body);
        logger.info("Verification email sent to: {}", user.getEmail());

        Map<String, Object> response = new HashMap<>();
        response.put("id", user.getId());
        response.put("username", user.getUsername());
        response.put("email", user.getEmail());
        response.put("status", user.getStatus().name());
        response.put("message", "Registration successful! Please verify your email.");
        return response;
    }

    /** ---------------- EMAIL VERIFICATION ---------------- **/
    public String verifyUser(String token) {
        User user = userRepository.findByVerificationToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid verification token"));

        user.setStatus(UserStatus.ACTIVE);
        user.setVerificationToken(null);
        userRepository.save(user);

        logger.info("User verified: {}", user.getEmail());
        return "Email verified successfully! You can now login.";
    }

    /** ---------------- USER / ADMIN LOGIN ---------------- **/
    public Map<String, Object> login(LoginRequest request) {
        User user;

        // If username is provided -> admin login
        if (request.getUsername() != null && !request.getUsername().isEmpty()) {
            user = userRepository.findByUsername(request.getUsername())
                    .orElseThrow(() -> new RuntimeException("USERNAME_NOT_FOUND"));

            // Ensure only admins can login with username
            if (user.getRole() != Role.ROLE_ADMIN) {
                throw new RuntimeException("Unauthorized: Only admin can login with username");
            }
        } else {
            // Normal user login with email
            user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new RuntimeException("EMAIL_NOT_FOUND"));

            // Ensure only users can login with email
            if (user.getRole() != Role.ROLE_USER) {
                throw new RuntimeException("Unauthorized: Use username to login as admin");
            }
        }

        // Check password
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("INVALID_PASSWORD");
        }

        // Check account status
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new RuntimeException("Please verify your email first");
        }

        // Generate JWT token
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

        logger.info("{} logged in successfully", user.getRole().name());
        return response;
    }

}