package com.example.demo.service;

import com.example.demo.dto.ProjetMembreDTO;
import com.example.demo.entity.Projet;
import com.example.demo.entity.ProjetMembre;
import com.example.demo.entity.RoleProjet;
import com.example.demo.entity.User;
import com.example.demo.repository.ProjetMembreRepository;
import com.example.demo.repository.ProjetRepository;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProjetMembreService {

    private final ProjetMembreRepository membreRepository;
    private final ProjetRepository projetRepository;
    private final UserRepository userRepository;

    public ProjetMembreDTO assignOrUpdateRole(Long projetId, Long userId, RoleProjet role) {
        Projet projet = projetRepository.findById(projetId)
                .orElseThrow(() -> new RuntimeException("Projet introuvable avec l'id : " + projetId));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User introuvable avec l'id : " + userId));

        ProjetMembre membre = membreRepository.findByProjetIdAndUserId(projetId, userId)
                .map(existing -> {
                    existing.setRole(role);
                    return existing;
                })
                .orElseGet(() -> ProjetMembre.builder()
                        .projet(projet)
                        .user(user)
                        .role(role)
                        .build());

        return toDTO(membreRepository.save(membre));
    }

    @Transactional(readOnly = true)
    public List<ProjetMembreDTO> getMembresByProjet(Long projetId) {
        return membreRepository.findByProjetId(projetId).stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProjetMembreDTO> getProjetsByUser(Long userId) {
        return membreRepository.findByUserId(userId).stream()
                .map(this::toDTO)
                .toList();
    }

    public void removeMembre(Long projetId, Long userId) {
        membreRepository.deleteByProjetIdAndUserId(projetId, userId);
    }

    private ProjetMembreDTO toDTO(ProjetMembre membre) {
        return new ProjetMembreDTO(
                membre.getId(),
                membre.getProjet().getId(),
                membre.getUser().getId(),
                membre.getUser().getNomComplet(),
                membre.getRole()
        );
    }
}