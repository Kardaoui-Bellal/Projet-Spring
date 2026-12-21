package com.example.demo.dto;

import com.example.demo.entity.RoleProjet;

public record ProjetMembreDTO(
        Long id,
        Long projetId,
        Long userId,
        String nomComplet,
        RoleProjet role
) {}