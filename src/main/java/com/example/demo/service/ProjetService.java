package com.example.demo.service;

import com.example.demo.dto.ProjetDTO;
import com.example.demo.entity.ProductBacklog;
import com.example.demo.entity.Projet;
import com.example.demo.entity.User;
import com.example.demo.repository.ProductBacklogRepository;
import com.example.demo.repository.ProjetRepository;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProjetService {

    private static final String PROJET_NOT_FOUND = "Projet introuvable avec l'id : ";
    private static final String USER_NOT_FOUND = "User introuvable avec l'id : ";
    private static final String PB_NOT_FOUND = "ProductBacklog introuvable avec l'id : ";

    private final ProjetRepository projetRepository;
    private final UserRepository userRepository;
    private final ProductBacklogRepository productBacklogRepository;

    public ProjetDTO createProjet(ProjetDTO dto) {
        ProductBacklog productBacklog;
        if (dto.getProductBacklogId() != null) {
            productBacklog = productBacklogRepository.findById(dto.getProductBacklogId())
                    .orElseThrow(() -> new RuntimeException(PB_NOT_FOUND + dto.getProductBacklogId()));
        } else {
            productBacklog = productBacklogRepository.save(
                    ProductBacklog.builder()
                            .nom("Backlog - " + dto.getNom())
                            .build()
            );
        }

        List<User> users = new ArrayList<>();
        if (dto.getUserIds() != null && !dto.getUserIds().isEmpty()) {
            for (Long userId : dto.getUserIds()) {
                User user = userRepository.findById(userId)
                        .orElseThrow(() -> new RuntimeException(USER_NOT_FOUND + userId));
                users.add(user);
            }
        }

        Projet projet = Projet.builder()
                .nom(dto.getNom())
                .description(dto.getDescription())
                .dateDebut(dto.getDateDebut())
                .dateFin(dto.getDateFin())
                .productBacklog(productBacklog)
                .users(users)
                .build();

        return toDTO(projetRepository.save(projet));
    }

    @Transactional(readOnly = true)
    public List<ProjetDTO> getAllProjets() {
        return projetRepository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProjetDTO getProjetById(Long id) {
        Projet projet = projetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(PROJET_NOT_FOUND + id));
        return toDTO(projet);
    }

    public ProjetDTO updateProjet(Long id, ProjetDTO dto) {
        Projet projet = projetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(PROJET_NOT_FOUND + id));

        if (dto.getNom() != null) {
            projet.setNom(dto.getNom());
        }
        if (dto.getDescription() != null) {
            projet.setDescription(dto.getDescription());
        }
        if (dto.getDateDebut() != null) {
            projet.setDateDebut(dto.getDateDebut());
        }
        if (dto.getDateFin() != null) {
            projet.setDateFin(dto.getDateFin());
        }
        if (dto.getProductBacklogId() != null) {
            ProductBacklog pb = productBacklogRepository.findById(dto.getProductBacklogId())
                    .orElseThrow(() -> new RuntimeException(PB_NOT_FOUND + dto.getProductBacklogId()));
            projet.setProductBacklog(pb);
        }
        if (dto.getUserIds() != null) {
            List<User> users = dto.getUserIds().stream()
                    .map(userId -> userRepository.findById(userId)
                            .orElseThrow(() -> new RuntimeException(USER_NOT_FOUND + userId)))
                    .toList();
            projet.setUsers(new ArrayList<>(users));
        }

        return toDTO(projetRepository.save(projet));
    }

    public ProjetDTO assignUserToProjet(Long projetId, Long userId) {
        Projet projet = projetRepository.findById(projetId)
                .orElseThrow(() -> new RuntimeException(PROJET_NOT_FOUND + projetId));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException(USER_NOT_FOUND + userId));

        if (!projet.getUsers().contains(user)) {
            projet.getUsers().add(user);
        }
        return toDTO(projetRepository.save(projet));
    }

    public ProjetDTO removeUserFromProjet(Long projetId, Long userId) {
        Projet projet = projetRepository.findById(projetId)
                .orElseThrow(() -> new RuntimeException(PROJET_NOT_FOUND + projetId));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException(USER_NOT_FOUND + userId));

        projet.getUsers().remove(user);
        return toDTO(projetRepository.save(projet));
    }

    public void deleteProjet(Long id) {
        Projet projet = projetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(PROJET_NOT_FOUND + id));
        projetRepository.delete(projet);
    }

    private ProjetDTO toDTO(Projet projet) {
        List<Long> userIds = projet.getUsers() == null ? List.of() :
                projet.getUsers().stream()
                        .map(User::getId)
                        .toList();

        return ProjetDTO.builder()
                .id(projet.getId())
                .nom(projet.getNom())
                .description(projet.getDescription())
                .dateDebut(projet.getDateDebut())
                .dateFin(projet.getDateFin())
                .productBacklogId(projet.getProductBacklog() != null ? projet.getProductBacklog().getId() : null)
                .userIds(userIds)
                .build();
    }
}