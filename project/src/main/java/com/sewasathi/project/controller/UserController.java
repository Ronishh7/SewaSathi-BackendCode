package com.sewasathi.project.controller;

import com.sewasathi.project.dto.TechnicianRegisterRequest;
import com.sewasathi.project.model.User;
import com.sewasathi.project.service.UserService;
import com.sewasathi.project.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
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

        var response = userService.registerTechnician(request);

        if (!response.isSuccess()) {
            return ResponseEntity.badRequest().body(response);
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/verify")
    public ResponseEntity<?> verifyUser(@RequestParam String token) {
        return ResponseEntity.ok(userService.verifyUser(token));
    }

    // ✅ Pass logged-in admin user from authentication
    @PutMapping("/approve-technician/{id}")
    public ResponseEntity<?> approveTechnician(@PathVariable Long id, Authentication authentication) {

        System.out.println("Logged in username: " + authentication.getName());

        String username = authentication.getName();
        User adminUser = userService.findByUsername(username);

        System.out.println("DB Username: " + adminUser.getUsername());
        System.out.println("DB Role: " + adminUser.getRole());
        System.out.println("DB Status: " + adminUser.getStatus());

        ApiResponse<User> response = userService.approveTechnician(id, adminUser);

        if (!response.isSuccess()) {
            return ResponseEntity.status(403).body(response);
        }

        return ResponseEntity.ok(response);
    }
}