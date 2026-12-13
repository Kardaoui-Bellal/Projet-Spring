package com.example.demo.dto;

import com.example.demo.entity.StatutItem;
import lombok.Data;

@Data
public class TaskDTO {
    private Long id;
    private String titre;
    private String descrition;
    private StatutItem statut;
}