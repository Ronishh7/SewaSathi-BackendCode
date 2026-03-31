package com.sewasathi.project.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "technicians")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Technician {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String email;
    private String phone;

    @ElementCollection
    private List<String> specializations; // e.g., plumbing, electrical

    private String status; // ACTIVE, INACTIVE

    private String citizenshipImage;
    private String panImage;

    // Add relationship to User
    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;
}