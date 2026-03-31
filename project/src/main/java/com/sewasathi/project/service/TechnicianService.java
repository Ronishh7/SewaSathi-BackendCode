package com.sewasathi.project.service;

import com.sewasathi.project.dto.TechnicianRequest;
import com.sewasathi.project.model.Technician;
import com.sewasathi.project.repository.TechnicianRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TechnicianService {

    private final TechnicianRepository technicianRepository;

    // CREATE
    public Technician createTechnician(TechnicianRequest request) {
        Technician tech = new Technician();
        tech.setName(request.getName());
        tech.setEmail(request.getEmail());
        tech.setPhone(request.getPhone());
        tech.setSpecializations(
                request.getSpecializations()
                        .stream()
                        .map(String::trim)
                        .collect(Collectors.toList())
        );
        tech.setStatus(request.getStatus());
        return technicianRepository.save(tech);
    }

    // READ all
    public List<Technician> getAllTechnicians() {
        return technicianRepository.findAll();
    }

    // READ by ID
    public Technician getTechnicianById(Long id) {
        return technicianRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Technician not found"));
    }

    // UPDATE
    public Technician updateTechnician(Long id, TechnicianRequest request) {
        Technician tech = getTechnicianById(id);
        tech.setName(request.getName());
        tech.setEmail(request.getEmail());
        tech.setPhone(request.getPhone());
        tech.setSpecializations(
                request.getSpecializations()
                        .stream()
                        .map(String::trim)
                        .collect(Collectors.toList())
        );
        tech.setStatus(request.getStatus());
        return technicianRepository.save(tech);
    }

    // DELETE
    public void deleteTechnician(Long id) {
        technicianRepository.deleteById(id);
    }
}