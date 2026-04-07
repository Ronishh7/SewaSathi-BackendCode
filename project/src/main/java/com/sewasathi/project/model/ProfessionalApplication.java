package com.sewasathi.project.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "professional_applications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProfessionalApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private String fullName;
    private String email;
    private String phone;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String serviceTypes;  // Comma-separated or JSON array

    private String experience;
    private String address;

    // Document uploads as base64 or file paths
    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String panCardImage;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String citizenshipImage1;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String citizenshipImage2;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private ApplicationStatus status = ApplicationStatus.PENDING;

    private LocalDateTime submittedDate;
    private LocalDateTime reviewedDate;
    private String rejectionReason;

    @PrePersist
    protected void onCreate() {
        submittedDate = LocalDateTime.now();
    }
}
