package com.example.demo.controller;

import com.example.demo.dto.EpicsDTO;
import com.example.demo.dto.UserStoryDTO;
import com.example.demo.service.EpicsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/epics")
@RequiredArgsConstructor
public class EpicController {

    private final EpicsService epicsService;

    @PostMapping
    public ResponseEntity<EpicsDTO> createEpic(@RequestBody EpicsDTO dto) {
        return new ResponseEntity<>(epicsService.createEpic(dto), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<EpicsDTO>> getAllEpics() {
        return ResponseEntity.ok(epicsService.getAllEpics());
    }

    @GetMapping("/{epicId}")
    public ResponseEntity<EpicsDTO> getEpicById(@PathVariable Long epicId) {
        return ResponseEntity.ok(epicsService.getEpicById(epicId));
    }

    @PutMapping("/{epicId}")
    public ResponseEntity<EpicsDTO> updateEpic(@PathVariable Long epicId, @RequestBody EpicsDTO dto) {
        return ResponseEntity.ok(epicsService.updateEpic(epicId, dto));
    }

    @DeleteMapping("/{epicId}")
    public ResponseEntity<Void> deleteEpic(@PathVariable Long epicId) {
        epicsService.deleteEpic(epicId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{epicId}/user-stories")
    public ResponseEntity<List<UserStoryDTO>> getUserStoriesByEpic(@PathVariable Long epicId) {
        return ResponseEntity.ok(epicsService.getUserStoriesByEpic(epicId));
    }

    @PatchMapping("/{epicId}/user-stories/{userStoryId}")
    public ResponseEntity<UserStoryDTO> linkUserStory(@PathVariable Long epicId, @PathVariable Long userStoryId) {
        return ResponseEntity.ok(epicsService.linkUserStoryToEpic(epicId, userStoryId));
    }

    @DeleteMapping("/user-stories/{userStoryId}/unlink")
    public ResponseEntity<UserStoryDTO> unlinkUserStory(@PathVariable Long userStoryId) {
        return ResponseEntity.ok(epicsService.unlinkUserStoryFromEpic(userStoryId));
    }
}