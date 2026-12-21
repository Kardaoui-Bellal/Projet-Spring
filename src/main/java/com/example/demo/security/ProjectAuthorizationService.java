package com.example.demo.security;

import com.example.demo.entity.RoleProjet;
import com.example.demo.repository.ProjetMembreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProjectAuthorizationService {

    private final ProjetMembreRepository membreRepository;

    public boolean hasRole(Long userId, Long projetId, RoleProjet role) {
        return membreRepository.existsByUser_IdAndProjet_IdAndRole(userId, projetId, role);
    }

    public boolean hasAnyRole(Long userId, Long projetId, RoleProjet... roles) {
        for (RoleProjet role : roles) {
            if (hasRole(userId, projetId, role)) {
                return true;
            }
        }
        return false;
    }

    public void checkScrumMaster(Long userId, Long projetId) {
        if (!hasRole(userId, projetId, RoleProjet.SCRUM_MASTER)) {
            throw new AccessDeniedException("Seul le Scrum Master de ce projet peut effectuer cette action.");
        }
    }

    public void checkScrumMasterOrProductOwner(Long userId, Long projetId) {
        if (!hasAnyRole(userId, projetId, RoleProjet.SCRUM_MASTER, RoleProjet.PRODUCT_OWNER)) {
            throw new AccessDeniedException("Action réservée au Scrum Master ou au Product Owner de ce projet.");
        }
    }
}