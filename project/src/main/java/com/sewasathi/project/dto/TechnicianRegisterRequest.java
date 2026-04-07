package com.sewasathi.project.dto;

import lombok.Data;

@Data
public class TechnicianRegisterRequest {
    private String fullName;          // Technician's full name
    private String email;             // User email
    private String phone;             // Technician phone
    private String citizenshipImage;  // Path/URL to citizenship image
    private String panImage;          // Path/URL to PAN image
    private String address;           // User address
    private String password;          // Optional: if you want to set custom password
}