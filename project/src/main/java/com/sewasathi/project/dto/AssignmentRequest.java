package com.sewasathi.project.dto;

import lombok.Data;

@Data
public class AssignmentRequest {
    private Long bookingId;
    private Long technicianId;
    private String status; // PENDING, IN_PROGRESS, COMPLETED
}