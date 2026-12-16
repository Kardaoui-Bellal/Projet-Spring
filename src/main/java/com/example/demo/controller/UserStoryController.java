package com.example.demo.controller;

import com.example.demo.dto.UserStoryDTO;
import com.example.demo.entity.Priorite;
import com.example.demo.entity.StatutItem;
import com.example.demo.service.UserStoriesService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user-stories")
@RequiredArgsConstructor
public class UserStoryController {

    private final UserStoriesService userStoriesService;

    @PostMapping
    public ResponseEntity<UserStoryDTO> createUserStory(@RequestBody UserStoryDTO dto) {
        return new ResponseEntity<>(userStoriesService.createUserStory(dto), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<UserStoryDTO>> getAllUserStories() {
        return ResponseEntity.ok(userStoriesService.getAllUserStories());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserStoryDTO> getUserStoryById(@PathVariable Long id) {
        return ResponseEntity.ok(userStoriesService.getUserStoryById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserStoryDTO> updateUserStory(@PathVariable Long id, @RequestBody UserStoryDTO dto) {
        return ResponseEntity.ok(userStoriesService.updateUserStory(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUserStory(@PathVariable Long id) {
        userStoriesService.deleteUserStory(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/epic/{epicId}")
    public ResponseEntity<UserStoryDTO> assignEpic(@PathVariable Long id, @PathVariable Long epicId) {
        return ResponseEntity.ok(userStoriesService.assignEpic(id, epicId));
    }

    @DeleteMapping("/{id}/epic")
    public ResponseEntity<UserStoryDTO> removeEpic(@PathVariable Long id) {
        return ResponseEntity.ok(userStoriesService.removeEpic(id));
    }

    @PatchMapping("/{id}/acceptance-criteria")
    public ResponseEntity<UserStoryDTO> updateAcceptanceCriteria(
            @PathVariable Long id,
            @RequestBody String criteresAcceptation) {
        return ResponseEntity.ok(userStoriesService.updateAcceptanceCriteria(id, criteresAcceptation));
    }

    @PatchMapping("/{id}/statut")
    public ResponseEntity<UserStoryDTO> updateStatus(@PathVariable Long id, @RequestParam StatutItem statut) {
        return ResponseEntity.ok(userStoriesService.updateStatus(id, statut));
    }

    @PatchMapping("/{id}/priorite")
    public ResponseEntity<UserStoryDTO> updatePriority(@PathVariable Long id, @RequestParam Priorite priorite) {
        return ResponseEntity.ok(userStoriesService.updatePriority(id, priorite));
    }

    @GetMapping("/product-backlog/{productBacklogId}/prioritized")
    public ResponseEntity<List<UserStoryDTO>> getPrioritizedStories(@PathVariable Long productBacklogId) {
        return ResponseEntity.ok(userStoriesService.getStoriesByProductBacklogOrderedByPriority(productBacklogId));
    }
}