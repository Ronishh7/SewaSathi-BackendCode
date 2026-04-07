package com.sewasathi.project.controller;

import com.sewasathi.project.dto.AssignmentRequest;
import com.sewasathi.project.model.Assignment;
import com.sewasathi.project.service.AssignmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/assignment")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AssignmentController {

    private final AssignmentService assignmentService;

    // CREATE
    @PostMapping
    public ResponseEntity<?> createAssignment(@RequestBody AssignmentRequest request) {
        try {
            Assignment assignment = assignmentService.createAssignment(request);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "data", assignment,
                    "message", "Assignment created successfully"
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    // GET all
    @GetMapping
    public ResponseEntity<List<Assignment>> getAllAssignments() {
        return ResponseEntity.ok(assignmentService.getAllAssignments());
    }

    // GET by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getAssignmentById(@PathVariable Long id) {
        try {
            Assignment assignment = assignmentService.getAssignmentById(id);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "data", assignment
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    // GET by Technician
    @GetMapping("/technician/{techId}")
    public ResponseEntity<List<Assignment>> getAssignmentsByTechnician(@PathVariable Long techId) {
        return ResponseEntity.ok(assignmentService.getAssignmentsByTechnician(techId));
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<?> updateAssignment(@PathVariable Long id, @RequestBody AssignmentRequest request) {
        try {
            Assignment assignment = assignmentService.updateAssignment(id, request);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "data", assignment,
                    "message", "Assignment updated successfully"
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAssignment(@PathVariable Long id) {
        try {
            assignmentService.deleteAssignment(id);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Assignment deleted successfully"
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }
}