package com.sewasathi.project.controller;

import com.sewasathi.project.dto.TechnicianRegisterRequest;
import com.sewasathi.project.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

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
}