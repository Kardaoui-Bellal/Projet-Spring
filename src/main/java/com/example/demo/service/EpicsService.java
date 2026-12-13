package com.example.demo.service;

import com.example.demo.dto.EpicsDTO;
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
public class EpicsService {
    /*public EpicsService createProductBacklog(EpicsService dto) {


        EpicsService pb = EpicsService.builder()
                .toString(dto.getTitre())
                .build();
        EpicsService saved = EpicsServiceRepository.save(pb);
        dto.setId(saved.getId());
        return dto;}

    private static Object builder() {
    }
 */
}

