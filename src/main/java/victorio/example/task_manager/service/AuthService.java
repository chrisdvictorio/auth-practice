package victorio.example.task_manager.service;

import victorio.example.task_manager.dto.request.LoginRequest;
import victorio.example.task_manager.dto.request.RefreshTokenRequest;
import victorio.example.task_manager.dto.request.RegisterRequest;
import victorio.example.task_manager.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse refreshToken(RefreshTokenRequest request);
}
