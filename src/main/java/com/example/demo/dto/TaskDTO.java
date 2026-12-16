package com.example.demo.dto;

import com.example.demo.entity.StatutItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskDTO {
    private Long id;
    private String titre;
    private String description;
    private StatutItem statut;
    private Long userStoryId;
    private Long sprintBacklogId;
}