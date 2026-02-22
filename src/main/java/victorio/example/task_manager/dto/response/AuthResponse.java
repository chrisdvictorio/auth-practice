package victorio.example.task_manager.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
public class AuthResponse {
    private final String accessToken;
    private final String refreshToken;
    private final String tokenType;
    private final Long expiresIn;
    private final Long userId;
    private final String email;
    private final String firstName;
    private final String lastName;

    @Builder
    public AuthResponse(String accessToken, String refreshToken, String tokenType, Long expiresIn, Long userId, String email, String firstName, String lastName) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.tokenType = tokenType;
        this.expiresIn = expiresIn;
        this.userId = userId;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
    }
}
