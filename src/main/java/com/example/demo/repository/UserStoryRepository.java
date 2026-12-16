package com.example.demo.repository;

import com.example.demo.entity.UserStory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserStoryRepository extends JpaRepository<UserStory, Long> {
    List<UserStory> findByProductBacklogId(Long productBacklogId);
    List<UserStory> findByProductBacklogIdOrderByPrioriteAsc(Long productBacklogId);
    List<UserStory> findByEpicId(Long epicId);
}