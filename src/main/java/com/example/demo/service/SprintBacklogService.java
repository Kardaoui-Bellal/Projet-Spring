package com.example.demo.service;

import com.example.demo.dto.SprintBacklogsDTO;
import com.example.demo.entity.Projet;
import com.example.demo.entity.SprintBacklog;
import com.example.demo.entity.StatutItem;
import com.example.demo.entity.Task;
import com.example.demo.entity.UserStory;
import com.example.demo.repository.ProjetRepository;
import com.example.demo.repository.SprintBacklogRepository;
import com.example.demo.repository.TaskRepository;
import com.example.demo.repository.UserStoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SprintBacklogService {

    private static final String SPRINT_NOT_FOUND = "SprintBacklog introuvable avec l'id : ";
    private static final String USER_STORY_NOT_FOUND = "UserStory introuvable avec l'id : ";
    private static final String TASK_NOT_FOUND = "Task introuvable avec l'id : ";
    private static final String PROJET_NOT_FOUND = "Projet introuvable avec l'id : ";

    private final SprintBacklogRepository sprintBacklogRepository;
    private final ProjetRepository projetRepository;
    private final UserStoryRepository userStoryRepository;
    private final TaskRepository taskRepository;

    public SprintBacklog createSprintBacklog(SprintBacklogsDTO dto) {
        if (dto == null || dto.getNom() == null || dto.getNom().isBlank()) {
            throw new IllegalArgumentException("Le nom du sprint est obligatoire.");
        }

        SprintBacklog sprint = SprintBacklog.builder()
                .nom(dto.getNom().trim())
                .objectif(dto.getObjectif())
                .dateDebut(dto.getDateDebut())
                .dateFin(dto.getDateFin())
                .build();

        if (dto.getProjetId() != null) {
            Projet projet = projetRepository.findById(dto.getProjetId())
                    .orElseThrow(() -> new RuntimeException(PROJET_NOT_FOUND + dto.getProjetId()));
            sprint.setProjet(projet);
        }

        return sprintBacklogRepository.save(sprint);
    }

    @Transactional(readOnly = true)
    public List<SprintBacklog> getAllSprintBacklogs() {
        return sprintBacklogRepository.findAll();
    }

    @Transactional(readOnly = true)
    public SprintBacklog getSprintBacklogById(Long sprintId) {
        return sprintBacklogRepository.findById(sprintId)
                .orElseThrow(() -> new RuntimeException(SPRINT_NOT_FOUND + sprintId));
    }

    public SprintBacklog updateSprintName(Long sprintId, SprintBacklogsDTO dto) {
        SprintBacklog sprint = sprintBacklogRepository.findById(sprintId)
                .orElseThrow(() -> new RuntimeException(SPRINT_NOT_FOUND + sprintId));

        if (dto.getNom() != null && !dto.getNom().isBlank()) {
            sprint.setNom(dto.getNom().trim());
        }
        if (dto.getObjectif() != null) {
            sprint.setObjectif(dto.getObjectif());
        }
        if (dto.getDateDebut() != null) {
            sprint.setDateDebut(dto.getDateDebut());
        }
        if (dto.getDateFin() != null) {
            sprint.setDateFin(dto.getDateFin());
        }
        if (dto.getProjetId() != null) {
            Projet projet = projetRepository.findById(dto.getProjetId())
                    .orElseThrow(() -> new RuntimeException(PROJET_NOT_FOUND + dto.getProjetId()));
            sprint.setProjet(projet);
        }

        return sprintBacklogRepository.save(sprint);
    }

    public void deleteSprintBacklog(Long sprintId) {
        SprintBacklog sprint = sprintBacklogRepository.findById(sprintId)
                .orElseThrow(() -> new RuntimeException(SPRINT_NOT_FOUND + sprintId));
        if (sprint.getUserStories() != null) {
            sprint.getUserStories().forEach(us -> us.setSprintBacklog(null));
        }
        if (sprint.getTasks() != null) {
            sprint.getTasks().forEach(task -> task.setSprintBacklog(null));
        }
        sprintBacklogRepository.delete(sprint);
    }

    public UserStory addUserStoryToSprint(Long sprintId, Long userStoryId) {
        SprintBacklog sprint = sprintBacklogRepository.findById(sprintId)
                .orElseThrow(() -> new RuntimeException(SPRINT_NOT_FOUND + sprintId));
        UserStory userStory = userStoryRepository.findById(userStoryId)
                .orElseThrow(() -> new RuntimeException(USER_STORY_NOT_FOUND + userStoryId));

        userStory.setSprintBacklog(sprint);
        if (userStory.getStatut() == null) {
            userStory.setStatut(StatutItem.TO_DO);
        }
        return userStoryRepository.save(userStory);
    }

    public UserStory removeUserStoryFromSprint(Long userStoryId) {
        UserStory userStory = userStoryRepository.findById(userStoryId)
                .orElseThrow(() -> new RuntimeException(USER_STORY_NOT_FOUND + userStoryId));
        userStory.setSprintBacklog(null);
        return userStoryRepository.save(userStory);
    }

    public Task addTaskToUserStoryInSprint(Long sprintId, Long userStoryId, Task task) {
        SprintBacklog sprint = sprintBacklogRepository.findById(sprintId)
                .orElseThrow(() -> new RuntimeException(SPRINT_NOT_FOUND + sprintId));
        UserStory userStory = userStoryRepository.findById(userStoryId)
                .orElseThrow(() -> new RuntimeException(USER_STORY_NOT_FOUND + userStoryId));

        task.setUserStory(userStory);
        task.setSprintBacklog(sprint);
        if (task.getStatut() == null) {
            task.setStatut(StatutItem.TO_DO);
        }
        return taskRepository.save(task);
    }

    @Transactional(readOnly = true)
    public List<Task> getTasksByUserStory(Long userStoryId) {
        return taskRepository.findByUserStoryId(userStoryId);
    }

    @Transactional(readOnly = true)
    public List<Task> getTasksBySprint(Long sprintId) {
        return taskRepository.findBySprintBacklogId(sprintId);
    }

    public void deleteTask(Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException(TASK_NOT_FOUND + taskId));
        taskRepository.delete(task);
    }

    public UserStory updateUserStoryStatus(Long userStoryId, StatutItem statut) {
        UserStory userStory = userStoryRepository.findById(userStoryId)
                .orElseThrow(() -> new RuntimeException(USER_STORY_NOT_FOUND + userStoryId));
        userStory.setStatut(statut);
        return userStoryRepository.save(userStory);
    }

    public Task updateTaskStatus(Long taskId, StatutItem statut) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException(TASK_NOT_FOUND + taskId));
        task.setStatut(statut);
        return taskRepository.save(task);
    }
}