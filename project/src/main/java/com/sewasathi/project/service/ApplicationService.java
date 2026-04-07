package com.sewasathi.project.service;

import com.sewasathi.project.dto.ProfessionalApplicationRequest;
import com.sewasathi.project.dto.ProfessionalApplicationResponse;
import com.sewasathi.project.model.*;
import com.sewasathi.project.repository.ProfessionalApplicationRepository;
import com.sewasathi.project.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private static final Logger logger = LoggerFactory.getLogger(ApplicationService.class);

    private final ProfessionalApplicationRepository applicationRepository;
    private final UserRepository userRepository;

    /**
     * Submit a professional application
     */
    @Transactional
    public ProfessionalApplicationResponse submitApplication(
            Long userId,
            ProfessionalApplicationRequest request) {

        logger.info("Submitting professional application for user: {}", userId);

        // Check if user exists
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("USER_NOT_FOUND"));

        // Check if user already has a pending application
        if (applicationRepository.existsByUserAndStatus(user, ApplicationStatus.PENDING)) {
            throw new RuntimeException("USER_ALREADY_HAS_PENDING_APPLICATION");
        }

        // Check if user already has an approved application
        if (applicationRepository.existsByUserAndStatus(user, ApplicationStatus.APPROVED)) {
            throw new RuntimeException("USER_ALREADY_PROVIDER");
        }

        // Create new application
        ProfessionalApplication application = ProfessionalApplication.builder()
                .user(user)
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .serviceTypes(request.getServiceTypes())
                .experience(request.getExperience())
                .address(request.getAddress())
                .panCardImage(request.getPanCardImage())
                .citizenshipImage1(request.getCitizenshipImage1())
                .citizenshipImage2(request.getCitizenshipImage2())
                .status(ApplicationStatus.PENDING)
                .build();

        application = applicationRepository.save(application);
        logger.info("Professional application submitted: {}", application.getId());

        return mapToResponse(application);
    }

    /**
     * Get all applications (for admin)
     */
    public List<ProfessionalApplicationResponse> getAllApplications() {
        logger.info("Fetching all professional applications");
        List<ProfessionalApplication> applications = applicationRepository.findAllByOrderBySubmittedDateDesc();
        return applications.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get applications by status
     */
    public List<ProfessionalApplicationResponse> getApplicationsByStatus(ApplicationStatus status) {
        logger.info("Fetching applications with status: {}", status);
        List<ProfessionalApplication> applications = applicationRepository
                .findByStatusOrderBySubmittedDateDesc(status);
        return applications.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get application by ID
     */
    public ProfessionalApplicationResponse getApplicationById(Long id) {
        logger.info("Fetching application: {}", id);
        ProfessionalApplication application = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("APPLICATION_NOT_FOUND"));
        return mapToResponse(application);
    }

    /**
     * Get application for current user
     */
    public ProfessionalApplicationResponse getUserApplication(Long userId) {
        logger.info("Fetching application for user: {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("USER_NOT_FOUND"));
        
        ProfessionalApplication application = applicationRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("APPLICATION_NOT_FOUND"));
        
        return mapToResponse(application);
    }

    /**
     * Approve an application and promote user to provider
     * Sets: status=APPROVED, user.role=PROVIDER, user.status=ACTIVE
     */
    @Transactional
    public ProfessionalApplicationResponse approveApplication(Long applicationId, String adminNotes) {
        logger.info("Approving application: {}", applicationId);

        ProfessionalApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("APPLICATION_NOT_FOUND"));

        // Check if not already approved
        if (application.getStatus() == ApplicationStatus.APPROVED) {
            throw new RuntimeException("APPLICATION_ALREADY_APPROVED");
        }

        // ✅ Update application status
        application.setStatus(ApplicationStatus.APPROVED);
        application.setReviewedDate(LocalDateTime.now());
        applicationRepository.save(application);

        // ✅ Promote user to ROLE_PROVIDER and set STATUS to ACTIVE
        User user = application.getUser();
        user.setRole(Role.ROLE_PROVIDER);
        user.setStatus(UserStatus.ACTIVE);  // ✅ FIX: User must be ACTIVE
        userRepository.save(user);

        logger.info("✅ Application approved: Application={}, User={}, NewRole={}", 
                    applicationId, user.getId(), user.getRole());

        return mapToResponse(application);
    }

    /**
     * Reject an application
     */
    @Transactional
    public ProfessionalApplicationResponse rejectApplication(
            Long applicationId,
            String rejectionReason) {

        logger.info("Rejecting application: {}", applicationId);

        ProfessionalApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("APPLICATION_NOT_FOUND"));

        // Check if not already rejected
        if (application.getStatus() == ApplicationStatus.REJECTED) {
            throw new RuntimeException("APPLICATION_ALREADY_REJECTED");
        }

        // Update application status
        application.setStatus(ApplicationStatus.REJECTED);
        application.setRejectionReason(rejectionReason);
        application.setReviewedDate(LocalDateTime.now());

        applicationRepository.save(application);
        logger.info("Application rejected: {}", applicationId);

        return mapToResponse(application);
    }

    /**
     * Delete an application
     */
    @Transactional
    public void deleteApplication(Long applicationId) {
        logger.info("Deleting application: {}", applicationId);

        if (!applicationRepository.existsById(applicationId)) {
            throw new RuntimeException("APPLICATION_NOT_FOUND");
        }

        applicationRepository.deleteById(applicationId);
        logger.info("Application deleted: {}", applicationId);
    }

    /**
     * Map entity to DTO
     */
    private ProfessionalApplicationResponse mapToResponse(ProfessionalApplication application) {
        User user = application.getUser();
        ProfessionalApplicationResponse.UserDto userDto = ProfessionalApplicationResponse.UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .address(user.getAddress())
                .role(user.getRole().toString())
                .status(user.getStatus().toString())
                .build();

        return ProfessionalApplicationResponse.builder()
                .id(application.getId())
                .userId(application.getUser().getId())
                .user(userDto)
                .fullName(application.getFullName())
                .email(application.getEmail())
                .phone(application.getPhone())
                .serviceTypes(application.getServiceTypes())
                .experience(application.getExperience())
                .address(application.getAddress())
                .panCardImage(application.getPanCardImage())
                .citizenshipImage1(application.getCitizenshipImage1())
                .citizenshipImage2(application.getCitizenshipImage2())
                .status(application.getStatus().name())
                .submittedDate(application.getSubmittedDate())
                .reviewedDate(application.getReviewedDate())
                .rejectionReason(application.getRejectionReason())
                .build();
    }
}
