package com.example.demo.service;

import com.example.demo.dto.ProjetDTO;
import com.example.demo.dto.ProjetMembreDTO;
import com.example.demo.entity.ProductBacklog;
import com.example.demo.entity.Projet;
import com.example.demo.entity.ProjetMembre;
import com.example.demo.entity.RoleProjet;
import com.example.demo.entity.User;
import com.example.demo.repository.ProductBacklogRepository;
import com.example.demo.repository.ProjetRepository;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
        Projet projet = Projet.builder()
                .nom(dto.getNom())
                .description(dto.getDescription())
                .dateDebut(dto.getDateDebut())
                .dateFin(dto.getDateFin())
                .build();

        if (dto.getMembres() != null && !dto.getMembres().isEmpty()) {
            syncMembres(projet, dto.getMembres(), false);
        }

        Projet saved = projetRepository.save(projet);

        ProductBacklog productBacklog;
        if (dto.getProductBacklogId() != null) {
            productBacklog = productBacklogRepository.findById(dto.getProductBacklogId())
                    .orElseThrow(() -> new RuntimeException(PB_NOT_FOUND + dto.getProductBacklogId()));
            productBacklog.setProjet(saved);
        } else {
            productBacklog = ProductBacklog.builder()
                    .nom("Backlog - " + saved.getNom())
                    .projet(saved)
                    .build();
        }

        saved.attachProductBacklog(productBacklog);
        productBacklogRepository.save(productBacklog);

        return toDTO(saved);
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
            pb.setProjet(projet);
            projet.attachProductBacklog(pb);
        }
        if (dto.getMembres() != null) {
            syncMembres(projet, dto.getMembres(), true);
        }

        return toDTO(projetRepository.save(projet));
    }

    public ProjetDTO assignUserToProjet(Long projetId, Long userId) {
        Projet projet = projetRepository.findById(projetId)
                .orElseThrow(() -> new RuntimeException(PROJET_NOT_FOUND + projetId));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException(USER_NOT_FOUND + userId));

        boolean alreadyMember = projet.getMembres().stream()
                .anyMatch(m -> m.getUser() != null && userId.equals(m.getUser().getId()));

        if (!alreadyMember) {
            ProjetMembre membre = ProjetMembre.builder()
                    .projet(projet)
                    .user(user)
                    .role(RoleProjet.DEVELOPER)
                    .build();
            projet.addMembre(membre);
            projetRepository.save(projet);
        }

        return toDTO(projet);
    }

    public ProjetDTO removeUserFromProjet(Long projetId, Long userId) {
        Projet projet = projetRepository.findById(projetId)
                .orElseThrow(() -> new RuntimeException(PROJET_NOT_FOUND + projetId));

        List<ProjetMembre> toRemove = projet.getMembres().stream()
                .filter(m -> m.getUser() != null && userId.equals(m.getUser().getId()))
                .toList();

        for (ProjetMembre membre : toRemove) {
            projet.removeMembre(membre);
        }

        projetRepository.save(projet);
        return toDTO(projet);
    }

    public void deleteProjet(Long id) {
        Projet projet = projetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(PROJET_NOT_FOUND + id));
        projetRepository.delete(projet);
    }

    private void syncMembres(Projet projet, List<ProjetMembreDTO> requestedMembres, boolean replaceExisting) {
        if (replaceExisting) {
            projet.getMembres().clear();
        }

        for (ProjetMembreDTO mDto : requestedMembres) {
            Long userId = mDto.userId();
            if (userId == null) {
                continue;
            }
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException(USER_NOT_FOUND + userId));

            RoleProjet role = mDto.role() != null ? mDto.role() : RoleProjet.DEVELOPER;

            ProjetMembre existing = projet.getMembres().stream()
                    .filter(m -> m.getUser() != null && userId.equals(m.getUser().getId()))
                    .findFirst()
                    .orElse(null);

            if (existing != null) {
                existing.setRole(role);
            } else {
                ProjetMembre membre = ProjetMembre.builder()
                        .projet(projet)
                        .user(user)
                        .role(role)
                        .build();
                projet.addMembre(membre);
            }
        }
    }

    private ProjetDTO toDTO(Projet projet) {
        List<ProjetMembreDTO> membreDTOs = projet.getMembres() == null
                ? List.of()
                : projet.getMembres().stream()
                .map(m -> {
                    User user = m.getUser();
                    Long projetId = m.getProjet() != null ? m.getProjet().getId() : projet.getId();
                    return new ProjetMembreDTO(
                            m.getId(),
                            projetId,
                            user != null ? user.getId() : null,
                            user != null ? user.getNomComplet() : null,
                            m.getRole()
                    );
                })
                .toList();

        return ProjetDTO.builder()
                .id(projet.getId())
                .nom(projet.getNom())
                .description(projet.getDescription())
                .dateDebut(projet.getDateDebut())
                .dateFin(projet.getDateFin())
                .productBacklogId(projet.getProductBacklog() != null ? projet.getProductBacklog().getId() : null)
                .membres(membreDTOs)
                .build();
    }
}