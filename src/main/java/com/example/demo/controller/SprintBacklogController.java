package com.example.demo.controller;

import com.example.demo.entity.SprintBacklog;
import com.example.demo.entity.StatutItem;
import com.example.demo.entity.Task;
import com.example.demo.entity.UserStory;
import com.example.demo.service.SprintBacklogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sprint-backlogs")
@RequiredArgsConstructor
public class SprintBacklogController {

    private final SprintBacklogService sprintBacklogService;

    @PostMapping
    public ResponseEntity<SprintBacklog> createSprint(@RequestParam String nom) {
        return new ResponseEntity<>(sprintBacklogService.createSprintBacklog(nom), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<SprintBacklog>> getAllSprints() {
        return ResponseEntity.ok(sprintBacklogService.getAllSprintBacklogs());
    }

    @GetMapping("/{sprintId}")
    public ResponseEntity<SprintBacklog> getSprintById(@PathVariable Long sprintId) {
        return ResponseEntity.ok(sprintBacklogService.getSprintBacklogById(sprintId));
    }

    @PutMapping("/{sprintId}")
    public ResponseEntity<SprintBacklog> updateSprintName(@PathVariable Long sprintId, @RequestParam String nom) {
        return ResponseEntity.ok(sprintBacklogService.updateSprintName(sprintId, nom));
    }

    @DeleteMapping("/{sprintId}")
    public ResponseEntity<Void> deleteSprint(@PathVariable Long sprintId) {
        sprintBacklogService.deleteSprintBacklog(sprintId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{sprintId}/user-stories/{userStoryId}")
    public ResponseEntity<UserStory> addUserStoryToSprint(@PathVariable Long sprintId, @PathVariable Long userStoryId) {
        return ResponseEntity.ok(sprintBacklogService.addUserStoryToSprint(sprintId, userStoryId));
    }

    @DeleteMapping("/user-stories/{userStoryId}")
    public ResponseEntity<UserStory> removeUserStoryFromSprint(@PathVariable Long userStoryId) {
        return ResponseEntity.ok(sprintBacklogService.removeUserStoryFromSprint(userStoryId));
    }

    @PostMapping("/{sprintId}/user-stories/{userStoryId}/tasks")
    public ResponseEntity<Task> addTaskToUserStory(
            @PathVariable Long sprintId,
            @PathVariable Long userStoryId,
            @RequestBody Task task) {
        return new ResponseEntity<>(sprintBacklogService.addTaskToUserStoryInSprint(sprintId, userStoryId, task), HttpStatus.CREATED);
    }

    @GetMapping("/user-stories/{userStoryId}/tasks")
    public ResponseEntity<List<Task>> getTasksByUserStory(@PathVariable Long userStoryId) {
        return ResponseEntity.ok(sprintBacklogService.getTasksByUserStory(userStoryId));
    }

    @GetMapping("/{sprintId}/tasks")
    public ResponseEntity<List<Task>> getTasksBySprint(@PathVariable Long sprintId) {
        return ResponseEntity.ok(sprintBacklogService.getTasksBySprint(sprintId));
    }

    @DeleteMapping("/tasks/{taskId}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long taskId) {
        sprintBacklogService.deleteTask(taskId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/user-stories/{userStoryId}/statut")
    public ResponseEntity<UserStory> updateUserStoryStatus(
            @PathVariable Long userStoryId,
            @RequestParam StatutItem statut) {
        return ResponseEntity.ok(sprintBacklogService.updateUserStoryStatus(userStoryId, statut));
    }

    @PatchMapping("/tasks/{taskId}/statut")
    public ResponseEntity<Task> updateTaskStatus(
            @PathVariable Long taskId,
            @RequestParam StatutItem statut) {
        return ResponseEntity.ok(sprintBacklogService.updateTaskStatus(taskId, statut));
    }
}