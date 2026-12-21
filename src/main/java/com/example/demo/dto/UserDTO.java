package com.example.demo.dto;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
    private Long id;
    private String nomComplet;
    private String email;
    private String password;

    @Builder.Default
    private List<Long> projetIds = new ArrayList<>();
}