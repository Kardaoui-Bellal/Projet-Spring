package com.example.demo.controller;

import com.example.demo.dto.ProjetDTO;
import com.example.demo.service.ProjetService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projets")
@RequiredArgsConstructor
public class ProjetController {

    private final ProjetService projetService;

    @PostMapping
    public ResponseEntity<ProjetDTO> createProjet(@RequestBody ProjetDTO dto) {
        return new ResponseEntity<>(projetService.createProjet(dto), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<ProjetDTO>> getAllProjets() {
        return ResponseEntity.ok(projetService.getAllProjets());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjetDTO> getProjetById(@PathVariable Long id) {
        return ResponseEntity.ok(projetService.getProjetById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjetDTO> updateProjet(@PathVariable Long id, @RequestBody ProjetDTO dto) {
        return ResponseEntity.ok(projetService.updateProjet(id, dto));
    }

    @PostMapping("/{projetId}/users/{userId}")
    public ResponseEntity<ProjetDTO> assignUser(@PathVariable Long projetId, @PathVariable Long userId) {
        return ResponseEntity.ok(projetService.assignUserToProjet(projetId, userId));
    }

    @DeleteMapping("/{projetId}/users/{userId}")
    public ResponseEntity<ProjetDTO> removeUser(@PathVariable Long projetId, @PathVariable Long userId) {
        return ResponseEntity.ok(projetService.removeUserFromProjet(projetId, userId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProjet(@PathVariable Long id) {
        projetService.deleteProjet(id);
        return ResponseEntity.noContent().build();
    }
}