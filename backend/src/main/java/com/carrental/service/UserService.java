package com.carrental.service;

import com.carrental.dto.request.RegisterRequest;
import com.carrental.dto.request.UserUpdateRequest;
import com.carrental.dto.response.UserResponse;
import com.carrental.entity.Role;
import com.carrental.entity.User;
import java.util.List;

public interface UserService {
    User registerUser(RegisterRequest request);
    UserResponse getUserById(Long id);
    User getUserByEmail(String email);
    List<UserResponse> getAllUsers();
    UserResponse updateUser(Long id, UserUpdateRequest request);
    void deleteUser(Long id);
    UserResponse updateUserRole(Long id, Role role);
    UserResponse updateUserStatus(Long id, boolean enabled);
    UserResponse getCurrentUserProfile();
    UserResponse updateCurrentUser(UserUpdateRequest request);
    void changePassword(String oldPassword, String newPassword);
    List<UserResponse> searchUsers(String keyword);
}