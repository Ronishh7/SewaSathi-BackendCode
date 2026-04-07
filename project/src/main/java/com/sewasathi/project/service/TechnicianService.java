package com.sewasathi.project.service;

import com.sewasathi.project.dto.TechnicianRegisterRequest;
import com.sewasathi.project.dto.TechnicianRequest;
import com.sewasathi.project.model.*;
import com.sewasathi.project.repository.TechnicianRepository;
import com.sewasathi.project.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TechnicianService {

    private final UserRepository userRepository;
    private final TechnicianRepository technicianRepository;
    private final PasswordEncoder passwordEncoder;

    // REGISTER Technician (User + Technician)
    @Transactional
    public Technician registerTechnician(TechnicianRegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        // 1️⃣ Create User
        User user = new User();
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setUsername(request.getEmail().split("@")[0]);
        user.setRole(Role.ROLE_TECHNICIAN);
        user.setStatus(UserStatus.NOT_ACTIVE);
        user.setVerificationToken(UUID.randomUUID().toString());
        user.setTokenExpiry(LocalDateTime.now().plusDays(1));

        // ✅ Set default password
        String defaultPassword = "Temp@123";
        user.setPassword(passwordEncoder.encode(defaultPassword));

        user = userRepository.save(user);

        // 2️⃣ Create Technician
        Technician technician = new Technician();
        technician.setUser(user);
        technician.setName(request.getFullName());
        technician.setEmail(request.getEmail());
        technician.setPhone(request.getPhone());
        technician.setCitizenshipImage(request.getCitizenshipImage());
        technician.setPanImage(request.getPanImage());
        technician.setStatus(UserStatus.NOT_ACTIVE);

        return technicianRepository.save(technician);
    }

    // GET all
    public List<Technician> getAllTechnicians() {
        return technicianRepository.findAll();
    }

    // GET by ID
    public Technician getTechnicianById(Long id) {
        return technicianRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Technician not found with ID: " + id));
    }

    // UPDATE Technician
    @Transactional
    public Technician updateTechnician(Long id, TechnicianRequest request) {
        Technician tech = technicianRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Technician not found"));

        tech.setName(request.getFullName());
        tech.setPhone(request.getPhone());
        tech.setCitizenshipImage(request.getCitizenshipImage());
        tech.setPanImage(request.getPanImage());

        if (request.getStatus() != null) {
            tech.setStatus(UserStatus.valueOf(request.getStatus()));
        }

        return technicianRepository.save(tech);
    }

    // DELETE Technician
    public void deleteTechnician(Long id) {
        if (!technicianRepository.existsById(id)) {
            throw new RuntimeException("Technician not found with ID: " + id);
        }
        technicianRepository.deleteById(id);
    }
}