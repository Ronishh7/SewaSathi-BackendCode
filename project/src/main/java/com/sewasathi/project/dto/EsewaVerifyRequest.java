package com.sewasathi.project.dto;

import lombok.Data;

@Data
public class EsewaVerifyRequest {
    private Long bookingId;
    private Double amount;
    private String refId; // Esewa transaction ID
}