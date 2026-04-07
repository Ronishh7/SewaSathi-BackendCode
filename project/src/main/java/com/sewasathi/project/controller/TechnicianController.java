package com.sewasathi.project.controller;

import com.sewasathi.project.dto.TechnicianRegisterRequest;
import com.sewasathi.project.dto.TechnicianRequest;
import com.sewasathi.project.model.Technician;
import com.sewasathi.project.service.TechnicianService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/technicians")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TechnicianController {

    private final TechnicianService technicianService;

    // REGISTER Technician
    @PostMapping("/register")
    public ResponseEntity<Technician> registerTechnician(@RequestBody TechnicianRegisterRequest request) {
        Technician technician = technicianService.registerTechnician(request);
        return ResponseEntity.ok(technician);
    }

    // GET all
    @GetMapping
    public ResponseEntity<List<Technician>> getAllTechnicians() {
        return ResponseEntity.ok(technicianService.getAllTechnicians());
    }

    // GET by ID
    @GetMapping("/{id}")
    public ResponseEntity<Technician> getTechnicianById(@PathVariable Long id) {
        return ResponseEntity.ok(technicianService.getTechnicianById(id));
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<Technician> updateTechnician(@PathVariable Long id, @RequestBody TechnicianRequest request) {
        return ResponseEntity.ok(technicianService.updateTechnician(id, request));
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteTechnician(@PathVariable Long id) {
        technicianService.deleteTechnician(id);
        return ResponseEntity.ok("Technician deleted successfully");
    }
}