package com.example.demo.dto;

import com.example.demo.entity.Priorite;
import com.example.demo.entity.StatutItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserStoryDTO {
    private Long id;
    private String titre;
    private String description;
    private String criteresAcceptation;
    private Priorite priorite;
    private StatutItem statut;
    private Long productBacklogId;
    private Long epicId;
}