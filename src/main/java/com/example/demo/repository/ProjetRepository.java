package com.example.demo.repository;

import com.example.demo.entity.Projet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjetRepository extends JpaRepository<Projet, Long> {
    @Query("SELECT DISTINCT p FROM Projet p JOIN p.membres m WHERE m.user.id = :userId")
    List<Projet> findByMembreUserId(@Param("userId") Long userId);
}