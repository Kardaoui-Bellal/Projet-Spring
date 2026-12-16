package com.example.demo.service;

import com.example.demo.dto.UserDTO;
import com.example.demo.entity.Projet;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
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

    public UserDTO createUser(UserDTO dto) {
        User user = User.builder()
                .nomComplet(dto.getNomComplet())
                .email(dto.getEmail())
                .role(dto.getRole() != null ? dto.getRole() : Role.DEVELOPER)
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
        if (dto.getRole() != null) {
            user.setRole(dto.getRole());
        }

        return toDTO(userRepository.save(user));
    }

    public UserDTO updateUserRole(Long id, Role role) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(USER_NOT_FOUND + id));
        user.setRole(role);
        return toDTO(userRepository.save(user));
    }

    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(USER_NOT_FOUND + id));
        if (user.getProjets() != null) {
            user.getProjets().forEach(projet -> projet.getUsers().remove(user));
        }
        userRepository.delete(user);
    }

    private UserDTO toDTO(User user) {
        List<Long> projetIds = user.getProjets() == null ? List.of() :
                user.getProjets().stream()
                        .map(Projet::getId)
                        .toList();

        return UserDTO.builder()
                .id(user.getId())
                .nomComplet(user.getNomComplet())
                .email(user.getEmail())
                .role(user.getRole())
                .projetIds(projetIds)
                .build();
    }
}