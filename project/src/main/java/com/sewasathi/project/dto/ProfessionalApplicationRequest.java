package com.sewasathi.project.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProfessionalApplicationRequest {
    private String fullName;
    private String email;
    private String phone;
    private String serviceTypes;  // Comma-separated or JSON array string
    private String experience;
    private String address;
    private String panCardImage;  // Base64
    private String citizenshipImage1;  // Base64
    private String citizenshipImage2;  // Base64
}
