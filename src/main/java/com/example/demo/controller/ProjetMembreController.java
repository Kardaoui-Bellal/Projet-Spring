package com.example.demo.controller;

import com.example.demo.dto.ProjetMembreDTO;
import com.example.demo.entity.RoleProjet;
import com.example.demo.service.ProjetMembreService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ProjetMembreController {

    private final ProjetMembreService membreService;

    public record AssignRoleRequest(Long userId, RoleProjet role) {}

    @PostMapping("/projets/{projetId}/membres")
    public ResponseEntity<ProjetMembreDTO> assignRole(
            @PathVariable Long projetId,
            @RequestBody AssignRoleRequest request
    ) {
        ProjetMembreDTO dto = membreService.assignOrUpdateRole(projetId, request.userId(), request.role());
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @GetMapping("/projets/{projetId}/membres")
    public List<ProjetMembreDTO> listProjetMembres(@PathVariable Long projetId) {
        return membreService.getMembresByProjet(projetId);
    }

    @GetMapping("/users/{userId}/projets-roles")
    public List<ProjetMembreDTO> listUserProjets(@PathVariable Long userId) {
        return membreService.getProjetsByUser(userId);
    }

    @DeleteMapping("/projets/{projetId}/membres/{userId}")
    public ResponseEntity<Void> removeMembre(@PathVariable Long projetId, @PathVariable Long userId) {
        membreService.removeMembre(projetId, userId);
        return ResponseEntity.noContent().build();
    }
}