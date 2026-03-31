package com.sewasathi.project.dto;

import lombok.Data;

import java.util.List;

@Data
public class TechnicianRegisterRequest {

    private String fullName;
    private String email;
    private String password;
    private String phone;
    private String address;
    private List<String> specialization;
    private String citizenshipImage;
    private String panImage;
}