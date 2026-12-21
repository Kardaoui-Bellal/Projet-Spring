package com.example.demo.repository;

import com.example.demo.entity.ProjetMembre;
import com.example.demo.entity.RoleProjet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProjetMembreRepository extends JpaRepository<ProjetMembre, Long> {
    List<ProjetMembre> findByProjetId(Long projetId);
    List<ProjetMembre> findByUserId(Long userId);
    Optional<ProjetMembre> findByProjetIdAndUserId(Long projetId, Long userId);
    boolean existsByProjetIdAndUserId(Long projetId, Long userId);
    boolean existsByUser_IdAndProjet_IdAndRole(Long userId, Long projetId, RoleProjet role);
    void deleteByProjetIdAndUserId(Long projetId, Long userId);
}