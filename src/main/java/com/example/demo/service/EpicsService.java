package com.example.demo.service;

import com.example.demo.dto.EpicsDTO;
import com.example.demo.dto.UserStoryDTO;
import com.example.demo.entity.Epic;
import com.example.demo.entity.UserStory;
import com.example.demo.repository.EpicRepository;
import com.example.demo.repository.UserStoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class EpicsService {

    private static final String EPIC_NOT_FOUND = "Epic introuvable avec l'id : ";
    private static final String USER_STORY_NOT_FOUND = "UserStory introuvable avec l'id : ";

    private final EpicRepository epicRepository;
    private final UserStoryRepository userStoryRepository;

    public EpicsDTO createEpic(EpicsDTO dto) {
        Epic epic = Epic.builder()
                .titre(dto.getTitre())
                .description(dto.getDescription())
                .build();
        return toEpicDTO(epicRepository.save(epic));
    }

    @Transactional(readOnly = true)
    public List<EpicsDTO> getAllEpics() {
        return epicRepository.findAll().stream()
                .map(this::toEpicDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public EpicsDTO getEpicById(Long epicId) {
        Epic epic = epicRepository.findById(epicId)
                .orElseThrow(() -> new RuntimeException(EPIC_NOT_FOUND + epicId));
        return toEpicDTO(epic);
    }

    public EpicsDTO updateEpic(Long epicId, EpicsDTO dto) {
        Epic epic = epicRepository.findById(epicId)
                .orElseThrow(() -> new RuntimeException(EPIC_NOT_FOUND + epicId));
        epic.setTitre(dto.getTitre());
        epic.setDescription(dto.getDescription());
        return toEpicDTO(epicRepository.save(epic));
    }

    public void deleteEpic(Long epicId) {
        Epic epic = epicRepository.findById(epicId)
                .orElseThrow(() -> new RuntimeException(EPIC_NOT_FOUND + epicId));
        List<UserStory> linkedStories = userStoryRepository.findByEpicId(epicId);
        linkedStories.forEach(story -> story.setEpic(null));
        userStoryRepository.saveAll(linkedStories);
        epicRepository.delete(epic);
    }

    public UserStoryDTO linkUserStoryToEpic(Long epicId, Long userStoryId) {
        Epic epic = epicRepository.findById(epicId)
                .orElseThrow(() -> new RuntimeException(EPIC_NOT_FOUND + epicId));
        UserStory story = userStoryRepository.findById(userStoryId)
                .orElseThrow(() -> new RuntimeException(USER_STORY_NOT_FOUND + userStoryId));
        story.setEpic(epic);
        return toUserStoryDTO(userStoryRepository.save(story));
    }

    public UserStoryDTO unlinkUserStoryFromEpic(Long userStoryId) {
        UserStory story = userStoryRepository.findById(userStoryId)
                .orElseThrow(() -> new RuntimeException(USER_STORY_NOT_FOUND + userStoryId));
        story.setEpic(null);
        return toUserStoryDTO(userStoryRepository.save(story));
    }

    @Transactional(readOnly = true)
    public List<UserStoryDTO> getUserStoriesByEpic(Long epicId) {
        if (!epicRepository.existsById(epicId)) {
            throw new RuntimeException(EPIC_NOT_FOUND + epicId);
        }
        return userStoryRepository.findByEpicId(epicId).stream()
                .map(this::toUserStoryDTO)
                .toList();
    }

    private EpicsDTO toEpicDTO(Epic epic) {
        return EpicsDTO.builder()
                .id(epic.getId())
                .titre(epic.getTitre())
                .description(epic.getDescription())
                .build();
    }

    private UserStoryDTO toUserStoryDTO(UserStory story) {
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