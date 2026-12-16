package com.example.demo.service;

import com.example.demo.dto.TaskDTO;
import com.example.demo.entity.SprintBacklog;
import com.example.demo.entity.StatutItem;
import com.example.demo.entity.Task;
import com.example.demo.entity.UserStory;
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
public class TasksService {

    private static final String TASK_NOT_FOUND = "Task introuvable avec l'id : ";
    private static final String USER_STORY_NOT_FOUND = "UserStory introuvable avec l'id : ";
    private static final String SPRINT_NOT_FOUND = "SprintBacklog introuvable avec l'id : ";

    private final TaskRepository taskRepository;
    private final UserStoryRepository userStoryRepository;
    private final SprintBacklogRepository sprintBacklogRepository;

    // 1. Créer une Task associée à une UserStory (et optionnellement à un SprintBacklog)
    public TaskDTO createTask(TaskDTO dto) {
        UserStory userStory = null;
        if (dto.getUserStoryId() != null) {
            userStory = userStoryRepository.findById(dto.getUserStoryId())
                    .orElseThrow(() -> new RuntimeException(USER_STORY_NOT_FOUND + dto.getUserStoryId()));
        }

        SprintBacklog sprintBacklog = null;
        if (dto.getSprintBacklogId() != null) {
            sprintBacklog = sprintBacklogRepository.findById(dto.getSprintBacklogId())
                    .orElseThrow(() -> new RuntimeException(SPRINT_NOT_FOUND + dto.getSprintBacklogId()));
        }

        Task task = Task.builder()
                .titre(dto.getTitre())
                .description(dto.getDescription())
                .statut(dto.getStatut() != null ? dto.getStatut() : StatutItem.TO_DO)
                .userStory(userStory)
                .sprintBacklog(sprintBacklog)
                .build();

        return toDTO(taskRepository.save(task));
    }

    @Transactional(readOnly = true)
    public List<TaskDTO> getAllTasks() {
        return taskRepository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public TaskDTO getTaskById(Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException(TASK_NOT_FOUND + taskId));
        return toDTO(task);
    }

    @Transactional(readOnly = true)
    public List<TaskDTO> getTasksByUserStory(Long userStoryId) {
        if (!userStoryRepository.existsById(userStoryId)) {
            throw new RuntimeException(USER_STORY_NOT_FOUND + userStoryId);
        }
        return taskRepository.findByUserStoryId(userStoryId).stream()
                .map(this::toDTO)
                .toList();
    }

    // Modifier une Task (titre, description, statut, rattachement UserStory / SprintBacklog)
    public TaskDTO updateTask(Long taskId, TaskDTO dto) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException(TASK_NOT_FOUND + taskId));

        if (dto.getTitre() != null) {
            task.setTitre(dto.getTitre());
        }
        if (dto.getDescription() != null) {
            task.setDescription(dto.getDescription());
        }
        if (dto.getStatut() != null) {
            task.setStatut(dto.getStatut());
        }
        if (dto.getUserStoryId() != null) {
            UserStory userStory = userStoryRepository.findById(dto.getUserStoryId())
                    .orElseThrow(() -> new RuntimeException(USER_STORY_NOT_FOUND + dto.getUserStoryId()));
            task.setUserStory(userStory);
        }
        if (dto.getSprintBacklogId() != null) {
            SprintBacklog sprint = sprintBacklogRepository.findById(dto.getSprintBacklogId())
                    .orElseThrow(() -> new RuntimeException(SPRINT_NOT_FOUND + dto.getSprintBacklogId()));
            task.setSprintBacklog(sprint);
        }

        return toDTO(taskRepository.save(task));
    }

    // 2. Suivi / mise à jour du statut d'une Task (TO_DO, IN_PROGRESS, DONE)
    public TaskDTO updateTaskStatus(Long taskId, StatutItem statut) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException(TASK_NOT_FOUND + taskId));
        task.setStatut(statut);
        return toDTO(taskRepository.save(task));
    }

    public void deleteTask(Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException(TASK_NOT_FOUND + taskId));
        taskRepository.delete(task);
    }

    private TaskDTO toDTO(Task task) {
        return TaskDTO.builder()
                .id(task.getId())
                .titre(task.getTitre())
                .description(task.getDescription())
                .statut(task.getStatut())
                .userStoryId(task.getUserStory() != null ? task.getUserStory().getId() : null)
                .sprintBacklogId(task.getSprintBacklog() != null ? task.getSprintBacklog().getId() : null)
                .build();
    }
}