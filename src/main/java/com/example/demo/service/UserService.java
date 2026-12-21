package com.example.demo.service;

import com.example.demo.dto.UserDTO;
import com.example.demo.entity.ProjetMembre;
import com.example.demo.entity.RoleProjet;
import com.example.demo.entity.User;
import com.example.demo.repository.ProjetMembreRepository;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private static final String USER_NOT_FOUND = "User introuvable avec l'id : ";

    private final UserRepository userRepository;
    private final ProjetMembreRepository projetMembreRepository;

    public UserDTO createUser(UserDTO dto) {
        User user = User.builder()
                .nomComplet(dto.getNomComplet())
                .email(dto.getEmail())
                .password(dto.getPassword())
                .build();

        return toDTO(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public List<UserDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(USER_NOT_FOUND + id));
        return toDTO(user);
    }

    public UserDTO updateUser(Long id, UserDTO dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(USER_NOT_FOUND + id));

        if (dto.getNomComplet() != null) {
            user.setNomComplet(dto.getNomComplet());
        }
        if (dto.getEmail() != null) {
            user.setEmail(dto.getEmail());
        }
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            user.setPassword(dto.getPassword());
        }

        return toDTO(userRepository.save(user));
    }

    public UserDTO updateUserRoleInProjet(Long userId, Long projetId, RoleProjet role) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException(USER_NOT_FOUND + userId));

        ProjetMembre membre = projetMembreRepository.findByProjetIdAndUserId(projetId, userId)
                .orElseThrow(() -> new RuntimeException(
                        "Membre introuvable pour userId=" + userId + " et projetId=" + projetId
                ));
        membre.setRole(role);
        projetMembreRepository.save(membre);

        return toDTO(user);
    }

    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(USER_NOT_FOUND + id));
        userRepository.delete(user);
    }

    private UserDTO toDTO(User user) {
        List<ProjetMembre> membres = user.getMembres() == null ? List.of() : user.getMembres();
        List<Long> projetIds = membres.stream()
                .filter(m -> m.getProjet() != null)
                .map(m -> m.getProjet().getId())
                .distinct()
                .toList();

        return UserDTO.builder()
                .id(user.getId())
                .nomComplet(user.getNomComplet())
                .email(user.getEmail())
                .projetIds(projetIds)
                .build();
    }
}