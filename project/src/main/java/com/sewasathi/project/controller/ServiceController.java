package com.sewasathi.project.controller;

import com.sewasathi.project.model.Sewa;
import com.sewasathi.project.service.ServiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/services")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ServiceController {

    private final ServiceService serviceService;

    @GetMapping
    public ResponseEntity<List<Sewa>> getAllServices() {
        return ResponseEntity.ok(serviceService.getAllServices());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Sewa> getServiceById(@PathVariable Long id) {
        return ResponseEntity.ok(serviceService.getServiceById(id));
    }

    @PostMapping
    public ResponseEntity<Sewa> createService(@RequestBody Sewa sewa) {
        return ResponseEntity.ok(serviceService.createService(sewa));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Sewa> updateService(@PathVariable Long id, @RequestBody Sewa sewa) {
        return ResponseEntity.ok(serviceService.updateService(id, sewa));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteService(@PathVariable Long id) {
        serviceService.deleteService(id);
        return ResponseEntity.ok("Service deleted successfully");
    }
}