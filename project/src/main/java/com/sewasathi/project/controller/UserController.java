package com.sewasathi.project.controller;

import com.sewasathi.project.dto.TechnicianRegisterRequest;
import com.sewasathi.project.model.User;
import com.sewasathi.project.model.Role;
import com.sewasathi.project.service.UserService;
import com.sewasathi.project.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:5173")
@RequiredArgsConstructor
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;

    @PostMapping("/register-technician")
    public ResponseEntity<?> registerTechnician(@RequestBody TechnicianRegisterRequest request) {
        return ResponseEntity.ok(userService.registerTechnician(request));
    }

    @GetMapping("/verify")
    public ResponseEntity<?> verifyUser(@RequestParam String token) {
        return ResponseEntity.ok(userService.verifyUser(token));
    }

    @PutMapping("/approve-technician/{id}")
    public ResponseEntity<?> approveTechnician(@PathVariable Long id) {
        return ResponseEntity.ok(userService.approveTechnician(id));
    }

    /**
     * Get user profile by ID
     * This endpoint allows users to fetch their current profile information
     * including role and status (used after approval to fetch updated role)
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<User>> getUserProfile(@PathVariable Long id) {
        logger.info("GET /api/users/{} - Fetching user profile", id);
        try {
            User user = userService.getUserById(id);
            return ResponseEntity.ok(
                    new ApiResponse<>(true, "User profile fetched successfully", user)
            );
        } catch (RuntimeException e) {
            logger.error("Error fetching user profile: {}", e.getMessage());
            return ResponseEntity.status(404)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * Get all users - Admin endpoint
     * Returns all users with their roles
     */
    @GetMapping("/admin/all")
    public ResponseEntity<ApiResponse<List<User>>> getAllUsers() {
        logger.info("GET /api/users/admin/all - Fetching all users");
        try {
            List<User> users = userService.getAllUsers();
            return ResponseEntity.ok(
                    new ApiResponse<>(true, "All users fetched successfully", users)
            );
        } catch (Exception e) {
            logger.error("Error fetching all users: {}", e.getMessage());
            return ResponseEntity.status(500)
                    .body(new ApiResponse<>(false, "Error fetching users", null));
        }
    }

    /**
     * Get users by role - Admin endpoint
     * Returns users filtered by role (CUSTOMER, PROVIDER, ADMIN)
     */
    @GetMapping("/admin/by-role/{role}")
    public ResponseEntity<ApiResponse<List<User>>> getUsersByRole(@PathVariable String role) {
        logger.info("GET /api/users/admin/by-role/{} - Fetching users by role", role);
        try {
            Role userRole = Role.valueOf("ROLE_" + role.toUpperCase());
            List<User> users = userService.getUsersByRole(userRole);
            return ResponseEntity.ok(
                    new ApiResponse<>(true, "Users fetched successfully", users)
            );
        } catch (IllegalArgumentException e) {
            logger.error("Invalid role: {}", role);
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Invalid role: " + role, null));
        } catch (Exception e) {
            logger.error("Error fetching users by role: {}", e.getMessage());
            return ResponseEntity.status(500)
                    .body(new ApiResponse<>(false, "Error fetching users", null));
        }
    }

    /**
     * Delete a user - Admin endpoint
     * Permanently removes a user from the database
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        logger.info("DELETE /api/users/{} - Deleting user", id);
        try {
            userService.deleteUser(id);
            return ResponseEntity.ok(
                    new ApiResponse<>(true, "User deleted successfully", null)
            );
        } catch (RuntimeException e) {
            logger.error("Error deleting user: {}", e.getMessage());
            return ResponseEntity.status(404)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        } catch (Exception e) {
            logger.error("Error deleting user: {}", e.getMessage());
            return ResponseEntity.status(500)
                    .body(new ApiResponse<>(false, "Error deleting user", null));
        }
    }
}