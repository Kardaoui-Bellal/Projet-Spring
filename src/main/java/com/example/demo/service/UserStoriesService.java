package com.example.demo.service;

import com.example.demo.dto.UserStoryDTO;
import com.example.demo.entity.Epic;
import com.example.demo.entity.Priorite;
import com.example.demo.entity.ProductBacklog;
import com.example.demo.entity.StatutItem;
import com.example.demo.entity.UserStory;
import com.example.demo.repository.EpicRepository;
import com.example.demo.repository.ProductBacklogRepository;
import com.example.demo.repository.UserStoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UserStoriesService {

    private static final String USER_STORY_NOT_FOUND = "UserStory introuvable avec l'id : ";
    private static final String PRODUCT_BACKLOG_NOT_FOUND = "ProductBacklog introuvable avec l'id : ";
    private static final String EPIC_NOT_FOUND = "Epic introuvable avec l'id : ";

    private final UserStoryRepository userStoryRepository;
    private final ProductBacklogRepository productBacklogRepository;
    private final EpicRepository epicRepository;

    // 1. إضافة User Story (مع ربط اختياري بـ ProductBacklog و Epic ومعايير قبول وحالة وأولوية)
    public UserStoryDTO createUserStory(UserStoryDTO dto) {
        ProductBacklog productBacklog = null;
        if (dto.getProductBacklogId() != null) {
            productBacklog = productBacklogRepository.findById(dto.getProductBacklogId())
                    .orElseThrow(() -> new RuntimeException(PRODUCT_BACKLOG_NOT_FOUND + dto.getProductBacklogId()));
        }

        Epic epic = null;
        if (dto.getEpicId() != null) {
            epic = epicRepository.findById(dto.getEpicId())
                    .orElseThrow(() -> new RuntimeException(EPIC_NOT_FOUND + dto.getEpicId()));
        }

        UserStory story = UserStory.builder()
                .titre(dto.getTitre())
                .description(dto.getDescription())
                .criteresAcceptation(dto.getCriteresAcceptation())
                .priorite(dto.getPriorite())
                .statut(dto.getStatut() != null ? dto.getStatut() : StatutItem.TO_DO)
                .productBacklog(productBacklog)
                .epic(epic)
                .build();

        return toDTO(userStoryRepository.save(story));
    }

    @Transactional(readOnly = true)
    public List<UserStoryDTO> getAllUserStories() {
        return userStoryRepository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserStoryDTO getUserStoryById(Long id) {
        UserStory story = userStoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(USER_STORY_NOT_FOUND + id));
        return toDTO(story);
    }

    // تعديل User Story
    public UserStoryDTO updateUserStory(Long id, UserStoryDTO dto) {
        UserStory story = userStoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(USER_STORY_NOT_FOUND + id));

        if (dto.getTitre() != null) {
            story.setTitre(dto.getTitre());
        }
        if (dto.getDescription() != null) {
            story.setDescription(dto.getDescription());
        }
        if (dto.getCriteresAcceptation() != null) {
            story.setCriteresAcceptation(dto.getCriteresAcceptation());
        }
        if (dto.getPriorite() != null) {
            story.setPriorite(dto.getPriorite());
        }
        if (dto.getStatut() != null) {
            story.setStatut(dto.getStatut());
        }
        if (dto.getProductBacklogId() != null) {
            ProductBacklog pb = productBacklogRepository.findById(dto.getProductBacklogId())
                    .orElseThrow(() -> new RuntimeException(PRODUCT_BACKLOG_NOT_FOUND + dto.getProductBacklogId()));
            story.setProductBacklog(pb);
        }
        if (dto.getEpicId() != null) {
            Epic epic = epicRepository.findById(dto.getEpicId())
                    .orElseThrow(() -> new RuntimeException(EPIC_NOT_FOUND + dto.getEpicId()));
            story.setEpic(epic);
        }

        return toDTO(userStoryRepository.save(story));
    }

    // حذف User Story
    public void deleteUserStory(Long id) {
        UserStory story = userStoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(USER_STORY_NOT_FOUND + id));
        userStoryRepository.delete(story);
    }

    // 2. ربط أو فك ربط User Story بـ Epic
    public UserStoryDTO assignEpic(Long userStoryId, Long epicId) {
        UserStory story = userStoryRepository.findById(userStoryId)
                .orElseThrow(() -> new RuntimeException(USER_STORY_NOT_FOUND + userStoryId));
        Epic epic = epicRepository.findById(epicId)
                .orElseThrow(() -> new RuntimeException(EPIC_NOT_FOUND + epicId));
        story.setEpic(epic);
        return toDTO(userStoryRepository.save(story));
    }

    public UserStoryDTO removeEpic(Long userStoryId) {
        UserStory story = userStoryRepository.findById(userStoryId)
                .orElseThrow(() -> new RuntimeException(USER_STORY_NOT_FOUND + userStoryId));
        story.setEpic(null);
        return toDTO(userStoryRepository.save(story));
    }

    // 3. تحديث معايير القبول (Critères d'acceptation)
    public UserStoryDTO updateAcceptanceCriteria(Long userStoryId, String criteresAcceptation) {
        UserStory story = userStoryRepository.findById(userStoryId)
                .orElseThrow(() -> new RuntimeException(USER_STORY_NOT_FOUND + userStoryId));
        story.setCriteresAcceptation(criteresAcceptation);
        return toDTO(userStoryRepository.save(story));
    }

    // 4. تحديث حالة User Story (To Do, In Progress, Done...)
    public UserStoryDTO updateStatus(Long userStoryId, StatutItem statut) {
        UserStory story = userStoryRepository.findById(userStoryId)
                .orElseThrow(() -> new RuntimeException(USER_STORY_NOT_FOUND + userStoryId));
        story.setStatut(statut);
        return toDTO(userStoryRepository.save(story));
    }

    // 5. تحديد الأولوية وعرض قصص Product Backlog مرتبة حسب الأولوية
    public UserStoryDTO updatePriority(Long userStoryId, Priorite priorite) {
        UserStory story = userStoryRepository.findById(userStoryId)
                .orElseThrow(() -> new RuntimeException(USER_STORY_NOT_FOUND + userStoryId));
        story.setPriorite(priorite);
        return toDTO(userStoryRepository.save(story));
    }

    @Transactional(readOnly = true)
    public List<UserStoryDTO> getStoriesByProductBacklogOrderedByPriority(Long productBacklogId) {
        if (!productBacklogRepository.existsById(productBacklogId)) {
            throw new RuntimeException(PRODUCT_BACKLOG_NOT_FOUND + productBacklogId);
        }
        return userStoryRepository.findByProductBacklogIdOrderByPrioriteAsc(productBacklogId).stream()
                .map(this::toDTO)
                .toList();
    }

    private UserStoryDTO toDTO(UserStory story) {
        return UserStoryDTO.builder()
                .id(story.getId())
                .titre(story.getTitre())
                .description(story.getDescription())
                .criteresAcceptation(story.getCriteresAcceptation())
                .priorite(story.getPriorite())
                .statut(story.getStatut())
                .productBacklogId(story.getProductBacklog() != null ? story.getProductBacklog().getId() : null)
                .epicId(story.getEpic() != null ? story.getEpic().getId() : null)
                .build();
    }
}