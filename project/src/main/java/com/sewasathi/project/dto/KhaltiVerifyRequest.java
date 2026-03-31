package com.sewasathi.project.dto;

import lombok.Data;

@Data
public class KhaltiVerifyRequest {
    private Long bookingId;
    private Double amount;
    private String token; // Khalti transaction token
}