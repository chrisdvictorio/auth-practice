package victorio.example.task_manager.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import victorio.example.task_manager.dto.response.UserResponse;
import victorio.example.task_manager.mapper.UserMapper;
import victorio.example.task_manager.repository.UserRepository;
import victorio.example.task_manager.service.UserService;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser() {
        log.debug("Getting current user profile");

        Long userId = SecurityUtils.getCurrentUserId()
                .orElseThrow(() -> new ForbiddenException("User not authenticated"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        log.debug("Retrieved current user: {}", user.getEmail());
        return userMapper.toResponse(user);
    }
}
