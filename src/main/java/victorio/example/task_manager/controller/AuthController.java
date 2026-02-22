package victorio.example.task_manager.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import victorio.example.task_manager.dto.request.LoginRequest;
import victorio.example.task_manager.dto.request.RefreshTokenRequest;
import victorio.example.task_manager.dto.request.RegisterRequest;
import victorio.example.task_manager.dto.response.AuthResponse;
import victorio.example.task_manager.service.AuthService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        AuthResponse registeredUser = authService.register(request);
        return ResponseEntity.ok(registeredUser);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        AuthResponse loginUser = authService.login(request);
        return ResponseEntity.ok(loginUser);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refreshToken(@RequestBody RefreshTokenRequest request) {
        AuthResponse refreshedToken = authService.refreshToken(request);
        return ResponseEntity.ok(refreshedToken);
    }

    //review
    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        // In stateless JWT, logout is handled client-side by removing the token
        // For enhanced security, implement token blacklisting here
        return ResponseEntity.noContent().build();
    }
}
