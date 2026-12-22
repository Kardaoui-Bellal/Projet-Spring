package com.example.demo.controller;

import com.example.demo.dto.ProductBacklogDTO;
import com.example.demo.dto.UserStoryDTO;
import com.example.demo.entity.Priorite;
import com.example.demo.service.ProductBacklogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/product-backlogs")
@RequiredArgsConstructor
public class ProductBacklogController {

    private final ProductBacklogService productBacklogService;

    @PostMapping
    public ResponseEntity<ProductBacklogDTO> create(@RequestBody ProductBacklogDTO dto) {
        return new ResponseEntity<>(productBacklogService.createProductBacklog(dto), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<ProductBacklogDTO>> getAll() {
        return ResponseEntity.ok(productBacklogService.getAllProductBacklogs());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        productBacklogService.deleteProductBacklog(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductBacklogDTO> update(
            @PathVariable Long id,
            @RequestBody ProductBacklogDTO dto) {
        return ResponseEntity.ok(productBacklogService.updateProductBacklog(id, dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductBacklogDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(productBacklogService.getProductBacklogById(id));
    }

    @PostMapping("/{backlogId}/user-stories")
    public ResponseEntity<UserStoryDTO> addUserStory(
            @PathVariable Long backlogId,
            @RequestBody UserStoryDTO dto) {
        return new ResponseEntity<>(productBacklogService.addUserStoryToBacklog(backlogId, dto), HttpStatus.CREATED);
    }

    @PutMapping("/user-stories/{userStoryId}")
    public ResponseEntity<UserStoryDTO> updateUserStory(
            @PathVariable Long userStoryId,
            @RequestBody UserStoryDTO dto) {
        return ResponseEntity.ok(productBacklogService.updateUserStory(userStoryId, dto));
    }

    @DeleteMapping("/user-stories/{userStoryId}")
    public ResponseEntity<Void> deleteUserStory(@PathVariable Long userStoryId) {
        productBacklogService.deleteUserStory(userStoryId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/user-stories/{userStoryId}/prioritize")
    public ResponseEntity<UserStoryDTO> prioritizeUserStory(
            @PathVariable Long userStoryId,
            @RequestParam Priorite priorite) {
        return ResponseEntity.ok(productBacklogService.prioritizeUserStory(userStoryId, priorite));
    }

    @PatchMapping("/user-stories/{userStoryId}/link-epic/{epicId}")
    public ResponseEntity<UserStoryDTO> linkToEpic(
            @PathVariable Long userStoryId,
            @PathVariable Long epicId) {
        return ResponseEntity.ok(productBacklogService.linkUserStoryToEpic(userStoryId, epicId));
    }
}