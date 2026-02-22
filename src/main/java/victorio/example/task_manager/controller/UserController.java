package victorio.example.task_manager.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import victorio.example.task_manager.dto.request.ChangePasswordRequest;
import victorio.example.task_manager.dto.request.UserUpdateRequest;
import victorio.example.task_manager.dto.response.UserResponse;
import victorio.example.task_manager.service.UserService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(){
        UserResponse currentUser = userService.getCurrentUser();
        return ResponseEntity.ok(currentUser);
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getAllUsers(){
        List<UserResponse> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        UserResponse user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(@PathVariable Long id, @RequestBody UserUpdateRequest request){
        UserResponse updatedUser = userService.updateUser(id, request);
        return ResponseEntity.ok(updatedUser);
    }

    @PostMapping("/{id}/change-password")
    public ResponseEntity<UserResponse> changePassword(@PathVariable Long id, ChangePasswordRequest request){
        userService.changePassword(id, request);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/${id}/toggle-status")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<UserResponse> toggleUserStatus(@PathVariable Long id, @RequestParam boolean enabled){
        UserResponse response = userService.toggleUserStatus(id, enabled);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/${id}/toggle-lock")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<UserResponse> toggleUserLock(@PathVariable Long id, @RequestParam boolean locked){
        UserResponse response = userService.toggleUserLock(id, locked);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
