package com.sewasathi.project.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String email;// ✅ Changed from username to email
    private String username;
    private String password;
}