package com.example.demo.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class SprintBacklogsDTO {
    private Long id;
    private String nom;
    private String objectif;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private Long projetId;
}