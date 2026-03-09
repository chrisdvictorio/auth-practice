package victorio.example.task_manager.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import victorio.example.task_manager.dto.request.LoginRequest;
import victorio.example.task_manager.dto.request.RefreshTokenRequest;
import victorio.example.task_manager.dto.request.RegisterRequest;
import victorio.example.task_manager.dto.response.AuthResponse;
import victorio.example.task_manager.entity.Role;
import victorio.example.task_manager.entity.User;
import victorio.example.task_manager.entity.enums.RoleType;
import victorio.example.task_manager.exception.BadRequestException;
import victorio.example.task_manager.exception.ResourceNotFoundException;
import victorio.example.task_manager.repository.RoleRepository;
import victorio.example.task_manager.repository.UserRepository;
import victorio.example.task_manager.security.jwt.JwtTokenProvider;
import victorio.example.task_manager.security.userdetails.CustomUserDetails;
import victorio.example.task_manager.service.AuthService;

/**
 * Implementation of AuthService.
 * Handles user authentication, registration, and token management.
 *
 * Key Features:
 * - User registration with password encoding
 * - JWT token generation (access + refresh tokens)
 * - Token refresh mechanism
 * - Role assignment (default: ROLE_USER)
 *
 * @author Task Manager Team
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    /**
     * Register a new user account.
     *
     * Process:
     * 1. Check if email already exists
     * 2. Create new User entity
     * 3. Encode password with BCrypt
     * 4. Assign default ROLE_USER
     * 5. Save user to database
     * 6. Generate JWT tokens
     * 7. Return AuthResponse with tokens and user info
     *
     * @param request Registration details
     * @return AuthResponse with JWT tokens
     * @throws BadRequestException if email already exists
     */
    @Override
    public AuthResponse register(RegisterRequest request) {
        log.info("Attempting to register new user with email: {}", request.getEmail());

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("Registration failed: Email already exists - {}", request.getEmail());
            throw new BadRequestException("Email address already in use");
        }

        // Create new user entity
        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword())) // Encode password
                .enabled(true)
                .locked(false)
                .build();

        // Assign default USER role
        Role userRole = roleRepository.findByName(RoleType.ROLE_USER)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "name", "ROLE_USER"));
        user.addRole(userRole);

        // Save user to database
        User savedUser = userRepository.save(user);
        log.info("New user registered successfully with ID: {} and email: {}",
                savedUser.getId(), savedUser.getEmail());

        // Create authentication object for token generation
        CustomUserDetails userDetails = new CustomUserDetails(savedUser);
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities()
        );

        // Generate JWT tokens
        String accessToken = jwtTokenProvider.generateAccessToken(authentication);
        String refreshToken = jwtTokenProvider.generateRefreshToken(authentication);

        log.debug("Generated tokens for user: {}", savedUser.getEmail());

        // Build and return response
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(3600L) // 1 hour in seconds
                .userId(savedUser.getId())
                .email(savedUser.getEmail())
                .firstName(savedUser.getFirstName())
                .lastName(savedUser.getLastName())
                .build();
    }

    /**
     * Authenticate user and generate JWT tokens.
     *
     * Process:
     * 1. Authenticate credentials using AuthenticationManager
     * 2. Extract authenticated user details
     * 3. Generate access token (1 hour expiry)
     * 4. Generate refresh token (7 days expiry)
     * 5. Return tokens with user information
     *
     * @param request Login credentials
     * @return AuthResponse with JWT tokens
     * @throws BadCredentialsException if credentials are invalid
     */
    @Override
    public AuthResponse login(LoginRequest request) {
        log.info("Login attempt for email: {}", request.getEmail());

        // Authenticate user credentials
        // This will throw BadCredentialsException if credentials are invalid
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        // Extract user details from authentication
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        log.info("User authenticated successfully: {} (ID: {})",
                userDetails.getUsername(), userDetails.getId());

        // Generate JWT tokens
        String accessToken = jwtTokenProvider.generateAccessToken(authentication);
        String refreshToken = jwtTokenProvider.generateRefreshToken(authentication);

        log.debug("Generated tokens for user: {}", userDetails.getUsername());

        // Build and return response
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(3600L) // 1 hour in seconds
                .userId(userDetails.getId())
                .email(userDetails.getUsername())
                .firstName(userDetails.getUser().getFirstName())
                .lastName(userDetails.getUser().getLastName())
                .build();
    }

    /**
     * Refresh access token using refresh token.
     *
     * Process:
     * 1. Validate refresh token
     * 2. Extract user ID from token
     * 3. Load user from database
     * 4. Generate new access token
     * 5. Generate new refresh token
     * 6. Return new tokens
     *
     * @param request Refresh token request
     * @return AuthResponse with new tokens
     * @throws BadRequestException if refresh token is invalid
     */
    @Override
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();
        log.info("Token refresh attempt");

        // Validate refresh token
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            log.warn("Token refresh failed: Invalid or expired refresh token");
            throw new BadRequestException("Invalid or expired refresh token");
        }

        // Extract user ID from token
        Long userId = jwtTokenProvider.getUserIdFromToken(refreshToken);
        log.debug("Refreshing token for user ID: {}", userId);

        // Load user from database with roles
        User user = userRepository.findByIdWithRoles(userId)
                .orElseThrow(() -> {
                    log.error("Token refresh failed: User not found with ID: {}", userId);
                    return new ResourceNotFoundException("User", "id", userId);
                });

        // Check if user is enabled and not locked
        if (!user.isEnabled()) {
            log.warn("Token refresh failed: User account is disabled - {}", user.getEmail());
            throw new BadRequestException("User account is disabled");
        }

        if (user.isLocked()) {
            log.warn("Token refresh failed: User account is locked - {}", user.getEmail());
            throw new BadRequestException("User account is locked");
        }

        // Generate new tokens
        CustomUserDetails userDetails = new CustomUserDetails(user);
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities()
        );

        String newAccessToken = jwtTokenProvider.generateAccessToken(authentication);
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(authentication);

        log.info("Tokens refreshed successfully for user: {}", user.getEmail());

        // Build and return response
        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .expiresIn(3600L) // 1 hour in seconds
                .userId(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .build();
    }
}
