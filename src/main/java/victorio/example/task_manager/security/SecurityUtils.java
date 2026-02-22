package victorio.example.task_manager.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import victorio.example.task_manager.security.userdetails.CustomUserDetails;

import java.util.Optional;

/**
 * Utility class for common security operations.
 * Provides methods to access currently authenticated user information.
 */
public class SecurityUtils {

    private SecurityUtils() {
        // Private constructor to prevent instantiation
    }

    /**
     * Gets the currently authenticated user's ID.
     * Returns empty Optional if no user is authenticated.
     */
    public static Optional<Long> getCurrentUserId() {
        return getCurrentUserDetails()
                .map(CustomUserDetails::getId);
    }

    /**
     * Gets the currently authenticated user's email.
     * Returns empty Optional if no user is authenticated.
     */
    public static Optional<String> getCurrentUserEmail() {
        return getCurrentUserDetails()
                .map(UserDetails::getUsername);
    }

    /**
     * Gets the currently authenticated user's CustomUserDetails.
     * Returns empty Optional if no user is authenticated.
     */
    public static Optional<CustomUserDetails> getCurrentUserDetails() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null &&
                authentication.getPrincipal() instanceof CustomUserDetails) {
            return Optional.of((CustomUserDetails) authentication.getPrincipal());
        }

        return Optional.empty();
    }

    /**
     * Gets the current Authentication object.
     * Returns empty Optional if no authentication exists.
     */
    public static Optional<Authentication> getCurrentAuthentication() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return Optional.ofNullable(authentication);
    }

    /**
     * Checks if the current user has a specific role.
     */
    public static boolean hasRole(String role) {
        return getCurrentAuthentication()
                .map(auth -> auth.getAuthorities().stream()
                        .anyMatch(authority -> authority.getAuthority().equals(role)))
                .orElse(false);
    }

    /**
     * Checks if the current user is authenticated.
     */
    public static boolean isAuthenticated() {
        return getCurrentAuthentication()
                .map(Authentication::isAuthenticated)
                .orElse(false);
    }
}
