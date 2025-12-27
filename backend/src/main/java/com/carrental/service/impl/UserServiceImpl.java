package com.carrental.service.impl;

import com.carrental.dto.request.RegisterRequest;
import com.carrental.dto.request.UserUpdateRequest;
import com.carrental.dto.response.UserResponse;
import com.carrental.entity.Role;
import com.carrental.entity.User;
import com.carrental.exception.BusinessException;
import com.carrental.exception.ResourceNotFoundException;
import com.carrental.repository.UserRepository;
import com.carrental.service.UserService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, 
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User registerUser(RegisterRequest request) {
        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Un compte avec cet email existe déjà");
        }

        // Check if phone already exists
        if (userRepository.existsByTelephone(request.getTelephone())) {
            throw new BusinessException("Un compte avec ce numéro de téléphone existe déjà");
        }

        User user = new User();
        user.setNom(request.getNom());
        user.setPrenom(request.getPrenom());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setTelephone(request.getTelephone());
        user.setAdresse(request.getAdresse());
        user.setRole(Role.USER);
        user.setEnabled(true);

        return userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", "id", id));
        return new UserResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", "email", email));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(UserResponse::new)
                .collect(Collectors.toList());
    }

    @Override
    public UserResponse updateUser(Long id, UserUpdateRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", "id", id));

        // Check if new phone conflicts with another user
        if (!user.getTelephone().equals(request.getTelephone())) {
            userRepository.findByTelephone(request.getTelephone())
                    .ifPresent(existingUser -> {
                        if (!existingUser.getId().equals(id)) {
                            throw new BusinessException("Ce numéro de téléphone est déjà utilisé par un autre compte");
                        }
                    });
        }

        user.setNom(request.getNom());
        user.setPrenom(request.getPrenom());
        user.setTelephone(request.getTelephone());
        user.setAdresse(request.getAdresse());

        User updatedUser = userRepository.save(user);
        return new UserResponse(updatedUser);
    }

    @Override
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", "id", id));

        // Check if user has active reservations
        boolean hasActiveReservations = user.getReservations().stream()
                .anyMatch(r -> r.getStatut() == com.carrental.entity.ReservationStatus.CONFIRMEE ||
                              r.getStatut() == com.carrental.entity.ReservationStatus.EN_ATTENTE);
        
        if (hasActiveReservations) {
            throw new BusinessException("Impossible de supprimer un utilisateur avec des réservations actives");
        }

        userRepository.delete(user);
    }

    @Override
    public UserResponse updateUserRole(Long id, Role role) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", "id", id));

        user.setRole(role);
        User updatedUser = userRepository.save(user);
        return new UserResponse(updatedUser);
    }

    @Override
    public UserResponse updateUserStatus(Long id, boolean enabled) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", "id", id));

        user.setEnabled(enabled);
        User updatedUser = userRepository.save(user);
        return new UserResponse(updatedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getCurrentUserProfile() {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", "email", currentUsername));
        return new UserResponse(user);
    }

    @Override
    public UserResponse updateCurrentUser(UserUpdateRequest request) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", "email", currentUsername));

        // Check if new phone conflicts with another user
        if (!user.getTelephone().equals(request.getTelephone())) {
            userRepository.findByTelephone(request.getTelephone())
                    .ifPresent(existingUser -> {
                        if (!existingUser.getId().equals(user.getId())) {
                            throw new BusinessException("Ce numéro de téléphone est déjà utilisé par un autre compte");
                        }
                    });
        }

        user.setNom(request.getNom());
        user.setPrenom(request.getPrenom());
        user.setTelephone(request.getTelephone());
        user.setAdresse(request.getAdresse());

        User updatedUser = userRepository.save(user);
        return new UserResponse(updatedUser);
    }

    @Override
    public void changePassword(String oldPassword, String newPassword) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", "email", currentUsername));

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("L'ancien mot de passe est incorrect");
        }

        if (newPassword.length() < 6) {
            throw new BusinessException("Le nouveau mot de passe doit contenir au moins 6 caractères");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> searchUsers(String keyword) {
        return userRepository.searchUsers(keyword).stream()
                .map(UserResponse::new)
                .collect(Collectors.toList());
    }
}