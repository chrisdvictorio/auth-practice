package victorio.example.task_manager.service;

import victorio.example.task_manager.dto.request.ChangePasswordRequest;
import victorio.example.task_manager.dto.request.UserUpdateRequest;
import victorio.example.task_manager.dto.response.UserResponse;

import java.util.List;

public interface UserService {
    UserResponse getCurrentUser();
    List<UserResponse> getAllUsers();
    UserResponse getUserById(Long userId);
    UserResponse updateUser(Long userId, UserUpdateRequest request);
    void changePassword(Long userId, ChangePasswordRequest request);
    UserResponse toggleUserStatus(Long userId, boolean enabled);
    UserResponse toggleUserLock(Long userId, boolean locked);
    void deleteUser(Long userId);
}
