package com.metropolitan.it355.ispit.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Entity
@Table(name = "courts")
@Data
public class Court {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    @NotBlank
    private String number; // human-friendly court number or name

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @NotNull
    private CourtType courtType;

    @Column(nullable = false)
    private boolean hasLights;

    private String description;
}














