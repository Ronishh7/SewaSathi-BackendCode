package com.sewasathi.project.dto;

import lombok.Data;

import java.util.List;

@Data
public class TechnicianRequest {
    private String name;
    private String email;
    private String phone;
    private List<String> specializations;
    private String status;
}