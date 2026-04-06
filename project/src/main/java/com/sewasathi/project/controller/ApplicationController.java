package com.sewasathi.project.controller;

import com.sewasathi.project.dto.ProfessionalApplicationRequest;
import com.sewasathi.project.dto.ProfessionalApplicationResponse;
import com.sewasathi.project.model.ApplicationStatus;
import com.sewasathi.project.service.ApplicationService;
import com.sewasathi.project.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
@CrossOrigin(origins = "http://localhost:5173")
@RequiredArgsConstructor
public class ApplicationController {

    private static final Logger logger = LoggerFactory.getLogger(ApplicationController.class);

    private final ApplicationService applicationService;

    /**
     * Submit a professional application (User endpoint)
     */
    @PostMapping("/submit")
    public ResponseEntity<ApiResponse<ProfessionalApplicationResponse>> submitApplication(
            @RequestParam Long userId,
            @RequestBody ProfessionalApplicationRequest request) {

        logger.info("POST /api/applications/submit - User: {}", userId);

        try {
            ProfessionalApplicationResponse response = applicationService.submitApplication(userId, request);
            return ResponseEntity.ok(
                    new ApiResponse<>(true, "Application submitted successfully", response)
            );
        } catch (RuntimeException e) {
            logger.error("Error submitting application: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * Get all applications (Admin endpoint)
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<ProfessionalApplicationResponse>>> getAllApplications() {
        logger.info("GET /api/applications/all");

        try {
            List<ProfessionalApplicationResponse> applications = applicationService.getAllApplications();
            return ResponseEntity.ok(
                    new ApiResponse<>(true, "Applications fetched successfully", applications)
            );
        } catch (Exception e) {
            logger.error("Error fetching applications: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "Error fetching applications", null));
        }
    }

    /**
     * Get applications by status (Admin endpoint)
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<ProfessionalApplicationResponse>>> getApplicationsByStatus(
            @PathVariable String status) {

        logger.info("GET /api/applications/status/{}", status);

        try {
            ApplicationStatus appStatus = ApplicationStatus.valueOf(status.toUpperCase());
            List<ProfessionalApplicationResponse> applications = applicationService
                    .getApplicationsByStatus(appStatus);
            return ResponseEntity.ok(
                    new ApiResponse<>(true, "Applications fetched successfully", applications)
            );
        } catch (IllegalArgumentException e) {
            logger.error("Invalid status: {}", status);
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, "Invalid status: " + status, null));
        } catch (Exception e) {
            logger.error("Error fetching applications: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(false, "Error fetching applications", null));
        }
    }

    /**
     * Get single application by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProfessionalApplicationResponse>> getApplicationById(
            @PathVariable Long id) {

        logger.info("GET /api/applications/{}", id);

        try {
            ProfessionalApplicationResponse application = applicationService.getApplicationById(id);
            return ResponseEntity.ok(
                    new ApiResponse<>(true, "Application fetched successfully", application)
            );
        } catch (RuntimeException e) {
            logger.error("Error fetching application: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * Get user's application
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<ProfessionalApplicationResponse>> getUserApplication(
            @PathVariable Long userId) {

        logger.info("GET /api/applications/user/{}", userId);

        try {
            ProfessionalApplicationResponse application = applicationService.getUserApplication(userId);
            return ResponseEntity.ok(
                    new ApiResponse<>(true, "Application fetched successfully", application)
            );
        } catch (RuntimeException e) {
            logger.error("Error fetching user application: {}", e.getMessage());
            if (e.getMessage().equals("APPLICATION_NOT_FOUND")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ApiResponse<>(false, "No application found for this user", null));
            }
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * Approve an application (Admin endpoint)
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<ProfessionalApplicationResponse>> approveApplication(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> request) {

        logger.info("PUT /api/applications/{}/approve", id);

        try {
            String adminNotes = request != null ? request.get("adminNotes") : "";
            ProfessionalApplicationResponse response = applicationService.approveApplication(id, adminNotes);
            return ResponseEntity.ok(
                    new ApiResponse<>(true, "Application approved and user promoted to provider", response)
            );
        } catch (RuntimeException e) {
            logger.error("Error approving application: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * Reject an application (Admin endpoint)
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<ProfessionalApplicationResponse>> rejectApplication(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {

        logger.info("PUT /api/applications/{}/reject", id);

        try {
            String rejectionReason = request.get("rejectionReason");
            if (rejectionReason == null || rejectionReason.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse<>(false, "Rejection reason is required", null));
            }

            ProfessionalApplicationResponse response = applicationService
                    .rejectApplication(id, rejectionReason);
            return ResponseEntity.ok(
                    new ApiResponse<>(true, "Application rejected", response)
            );
        } catch (RuntimeException e) {
            logger.error("Error rejecting application: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }

    /**
     * Delete an application (Admin endpoint)
     */
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteApplication(@PathVariable Long id) {
        logger.info("DELETE /api/applications/{}", id);

        try {
            applicationService.deleteApplication(id);
            return ResponseEntity.ok(
                    new ApiResponse<>(true, "Application deleted successfully", null)
            );
        } catch (RuntimeException e) {
            logger.error("Error deleting application: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse<>(false, e.getMessage(), null));
        }
    }
}
