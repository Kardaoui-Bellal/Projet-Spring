package com.example.demo.service;

import com.example.demo.dto.ProductBacklogDTO;
import com.example.demo.dto.UserStoryDTO;
import com.example.demo.entity.*;
import com.example.demo.repository.EpicRepository;
import com.example.demo.repository.ProductBacklogRepository;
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
    private final UserStoryRepository userStoryRepository;
    private final EpicRepository epicRepository;

    public ProductBacklogDTO createProductBacklog(ProductBacklogDTO dto) {
        ProductBacklog pb = ProductBacklog.builder()
                .nom(dto.getNom())
                .build();
        ProductBacklog saved = productBacklogRepository.save(pb);
        dto.setId(saved.getId());
        return dto;
    }

    public List<ProductBacklogDTO> getAllProductBacklogs() {
        return productBacklogRepository.findAll().stream().map(pb -> {
            ProductBacklogDTO dto = new ProductBacklogDTO();
            dto.setId(pb.getId());
            dto.setNom(pb.getNom());
            return dto;
        }).collect(Collectors.toList());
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

        us.setTitre(dto.getTitre());
        us.setDescription(dto.getDescription());
        us.setCriteresAcceptation(dto.getCriteresAcceptation());
        if (dto.getPriorite() != null) us.setPriorite(dto.getPriorite());
        if (dto.getStatut() != null) us.setStatut(dto.getStatut());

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