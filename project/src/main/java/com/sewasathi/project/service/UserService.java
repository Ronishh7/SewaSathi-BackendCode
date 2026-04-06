package com.sewasathi.project.service;

import com.sewasathi.project.dto.TechnicianRegisterRequest;
import com.sewasathi.project.model.Role;
import com.sewasathi.project.model.Technician;
import com.sewasathi.project.model.User;
import com.sewasathi.project.model.UserStatus;
import com.sewasathi.project.repository.TechnicianRepository;
import com.sewasathi.project.repository.UserRepository;
import com.sewasathi.project.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final TechnicianRepository technicianRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public ApiResponse<User> registerTechnician(TechnicianRegisterRequest request) {

        // ✅ FIXED: Use request.getEmail() - matches your DTO
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            return new ApiResponse<>("Email already exists", null, false);
        }

        // ✅ FIXED: Use request.getEmail() everywhere
        User user = User.builder()
                .username(request.getEmail())           // ✅ email as username
                .fullName(request.getFullName())
                .email(request.getEmail())              // ✅ Matches DTO
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .address(request.getAddress())
                .role(Role.ROLE_TECHNICIAN)
                .status(UserStatus.NOT_ACTIVE)
                .build();

        // Generate token
        String token = UUID.randomUUID().toString();
        user.setVerificationToken(token);
        user.setTokenExpiry(LocalDateTime.now().plusHours(24));

        user = userRepository.save(user);

        // Create Technician - ✅ FIXED: Use correct getters
        Technician technician = new Technician();
        technician.setUser(user);
        technician.setCitizenshipImage(request.getCitizenshipImage());
        technician.setPanImage(request.getPanImage());
        // ✅ FIXED: specialization → specializations (List)
        // technician.setSpecializations(request.getSpecialization());
        technician.setStatus("NOT_ACTIVE");

        technicianRepository.save(technician);

        // Send email - ✅ FIXED: Use request.getEmail()
        String verifyLink = "http://localhost:8080/api/users/verify?token=" + token;
        emailService.sendEmail(
                request.getEmail(),  // ✅ Fixed
                "Verify Email - Sewa Sathi",
                "Click: " + verifyLink
        );

        return new ApiResponse<>("Technician registered! Verify email & wait for admin.", user, true);
    }

    public ApiResponse<User> verifyUser(String token) {
        User user = userRepository.findByVerificationToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid token"));

        if (user.getTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Token expired");
        }

        user.setStatus(UserStatus.PENDING);
        user.setVerificationToken(null);
        user.setTokenExpiry(null);

        userRepository.save(user);

        return new ApiResponse<>("Email verified! Waiting admin approval.", user, true);
    }

    public ApiResponse<User> approveTechnician(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole() != Role.ROLE_TECHNICIAN) {
            return new ApiResponse<>("Not a technician", null, false);
        }

        user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);

        return new ApiResponse<>("Technician approved!", user, true);
    }

    /**
     * Get user profile by ID
     * Returns the user with current role and status
     */
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("USER_NOT_FOUND"));
    }

    /**
     * Get all users from the database
     * Admin only - returns all users regardless of role
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Get users filtered by role
     * Returns all users with the specified role (CUSTOMER, PROVIDER, etc.)
     */
    public List<User> getUsersByRole(Role role) {
        return userRepository.findByRole(role);
    }

    /**
     * Delete a user by ID
     * Admin only - permanently deletes a user from the database
     */
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("USER_NOT_FOUND");
        }
        userRepository.deleteById(id);
    }
}