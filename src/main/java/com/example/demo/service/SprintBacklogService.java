package com.example.demo.service;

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
public class SprintBacklogService {

    private static final String SPRINT_NOT_FOUND = "SprintBacklog introuvable avec l'id : ";
    private static final String USER_STORY_NOT_FOUND = "UserStory introuvable avec l'id : ";
    private static final String TASK_NOT_FOUND = "Task introuvable avec l'id : ";

    private final SprintBacklogRepository sprintBacklogRepository;
    private final UserStoryRepository userStoryRepository;
    private final TaskRepository taskRepository;

    // 1. إنشاء وإدارة السبرينتات (Sprint 1, Sprint 2...)
    public SprintBacklog createSprintBacklog(String nom) {
        SprintBacklog sprint = SprintBacklog.builder()
                .nom(nom)
                .build();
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

    public SprintBacklog updateSprintName(Long sprintId, String nouveauNom) {
        SprintBacklog sprint = sprintBacklogRepository.findById(sprintId)
                .orElseThrow(() -> new RuntimeException(SPRINT_NOT_FOUND + sprintId));
        sprint.setNom(nouveauNom);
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

    // 2. اختيار User Story من Product Backlog وضمها إلى Sprint Backlog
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

    // 3. إدارة المهام (Tasks) المرتبطة بـ User Story داخل Sprint Backlog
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

    // 4. متابعة حالة (Statut: TO_DO, IN_PROGRESS, DONE) الـ UserStory والـ Task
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