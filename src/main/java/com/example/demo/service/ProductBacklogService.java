package com.example.demo.service;

import com.example.demo.dto.ProductBacklogDTO;
import com.example.demo.dto.UserStoryDTO;
import com.example.demo.entity.Epic;
import com.example.demo.entity.ProductBacklog;
import com.example.demo.entity.Projet;
import com.example.demo.entity.Priorite;
import com.example.demo.entity.StatutItem;
import com.example.demo.entity.UserStory;
import com.example.demo.repository.EpicRepository;
import com.example.demo.repository.ProductBacklogRepository;
import com.example.demo.repository.ProjetRepository;
import com.example.demo.repository.UserStoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductBacklogService {

    private final ProductBacklogRepository productBacklogRepository;
    private final ProjetRepository projetRepository;
    private final UserStoryRepository userStoryRepository;
    private final EpicRepository epicRepository;

    public ProductBacklogDTO createProductBacklog(ProductBacklogDTO dto) {
        if (dto.getProjetId() == null) {
            throw new IllegalArgumentException("projetId est obligatoire pour créer un ProductBacklog");
        }

        Projet projet = projetRepository.findById(dto.getProjetId())
                .orElseThrow(() -> new RuntimeException("Projet introuvable avec l'id : " + dto.getProjetId()));

        ProductBacklog pb = projet.getProductBacklog();
        if (pb != null) {
            if (dto.getNom() != null && !dto.getNom().isBlank()) {
                pb.setNom(dto.getNom().trim());
            }
        } else {
            pb = ProductBacklog.builder()
                    .nom(dto.getNom() != null ? dto.getNom().trim() : "Product Backlog")
                    .projet(projet)
                    .build();
            projet.attachProductBacklog(pb);
        }

        ProductBacklog saved = productBacklogRepository.save(pb);
        return mapToBacklogDTO(saved);
    }

    @Transactional(readOnly = true)
    public List<ProductBacklogDTO> getAllProductBacklogs() {
        return productBacklogRepository.findAll().stream()
                .map(this::mapToBacklogDTO)
                .collect(Collectors.toList());
    }

    public void deleteProductBacklog(Long id) {
        productBacklogRepository.deleteById(id);
    }

    public UserStoryDTO addUserStoryToBacklog(Long backlogId, UserStoryDTO dto) {
        ProductBacklog pb = productBacklogRepository.findById(backlogId)
                .orElseThrow(() -> new RuntimeException("ProductBacklog introuvable"));

        UserStory us = UserStory.builder()
                .titre(dto.getTitre())
                .description(dto.getDescription())
                .criteresAcceptation(dto.getCriteresAcceptation())
                .priorite(dto.getPriorite())
                .statut(dto.getStatut() != null ? dto.getStatut() : StatutItem.TO_DO)
                .productBacklog(pb)
                .build();

        if (dto.getEpicId() != null) {
            Epic epic = epicRepository.findById(dto.getEpicId())
                    .orElseThrow(() -> new RuntimeException("Epic introuvable"));
            us.setEpic(epic);
        }

        return mapToDTO(userStoryRepository.save(us));
    }

    public UserStoryDTO updateUserStory(Long userStoryId, UserStoryDTO dto) {
        UserStory us = userStoryRepository.findById(userStoryId)
                .orElseThrow(() -> new RuntimeException("UserStory introuvable"));

        if (dto.getTitre() != null) us.setTitre(dto.getTitre());
        if (dto.getDescription() != null) us.setDescription(dto.getDescription());
        if (dto.getCriteresAcceptation() != null) us.setCriteresAcceptation(dto.getCriteresAcceptation());
        if (dto.getPriorite() != null) us.setPriorite(dto.getPriorite());
        if (dto.getStatut() != null) us.setStatut(dto.getStatut());

        if (dto.getEpicId() != null) {
            Epic epic = epicRepository.findById(dto.getEpicId())
                    .orElseThrow(() -> new RuntimeException("Epic introuvable"));
            us.setEpic(epic);
        }

        return mapToDTO(userStoryRepository.save(us));
    }

    public void deleteUserStory(Long userStoryId) {
        userStoryRepository.deleteById(userStoryId);
    }

    public UserStoryDTO prioritizeUserStory(Long userStoryId, Priorite priorite) {
        UserStory us = userStoryRepository.findById(userStoryId)
                .orElseThrow(() -> new RuntimeException("UserStory introuvable"));
        us.setPriorite(priorite);
        return mapToDTO(userStoryRepository.save(us));
    }

    public UserStoryDTO linkUserStoryToEpic(Long userStoryId, Long epicId) {
        UserStory us = userStoryRepository.findById(userStoryId)
                .orElseThrow(() -> new RuntimeException("UserStory introuvable"));
        Epic epic = epicRepository.findById(epicId)
                .orElseThrow(() -> new RuntimeException("Epic introuvable"));

        us.setEpic(epic);
        return mapToDTO(userStoryRepository.save(us));
    }

    @Transactional(readOnly = true)
    public ProductBacklogDTO getProductBacklogById(Long id) {
        ProductBacklog pb = productBacklogRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("ProductBacklog introuvable avec l'id : " + id));
        return mapToBacklogDTO(pb);
    }

    public ProductBacklogDTO updateProductBacklog(Long id, ProductBacklogDTO dto) {
        ProductBacklog pb = productBacklogRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("ProductBacklog introuvable avec l'id : " + id));

        if (dto.getNom() != null && !dto.getNom().isBlank()) {
            pb.setNom(dto.getNom().trim());
        }

        ProductBacklog saved = productBacklogRepository.save(pb);
        return mapToBacklogDTO(saved);
    }

    private ProductBacklogDTO mapToBacklogDTO(ProductBacklog pb) {
        ProductBacklogDTO dto = new ProductBacklogDTO();
        dto.setId(pb.getId());
        dto.setNom(pb.getNom());
        if (pb.getProjet() != null) {
            dto.setProjetId(pb.getProjet().getId());
        }
        return dto;
    }

    private UserStoryDTO mapToDTO(UserStory us) {
        UserStoryDTO dto = new UserStoryDTO();
        dto.setId(us.getId());
        dto.setTitre(us.getTitre());
        dto.setDescription(us.getDescription());
        dto.setCriteresAcceptation(us.getCriteresAcceptation());
        dto.setPriorite(us.getPriorite());
        dto.setStatut(us.getStatut());
        if (us.getProductBacklog() != null) dto.setProductBacklogId(us.getProductBacklog().getId());
        if (us.getEpic() != null) dto.setEpicId(us.getEpic().getId());
        return dto;
    }

}