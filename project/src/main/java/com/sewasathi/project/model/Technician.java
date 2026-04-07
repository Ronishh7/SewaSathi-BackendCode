package com.sewasathi.project.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
public class Technician {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String email;
    private String phone;
    private String citizenshipImage;
    private String panImage;

    @Enumerated(EnumType.STRING)
    private UserStatus status;  // Enum, not String

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}