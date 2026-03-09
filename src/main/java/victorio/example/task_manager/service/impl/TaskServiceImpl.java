package victorio.example.task_manager.service.impl;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import victorio.example.task_manager.dto.request.TaskCreateRequest;
import victorio.example.task_manager.dto.request.TaskUpdateRequest;
import victorio.example.task_manager.dto.response.TaskResponse;
import victorio.example.task_manager.entity.Task;
import victorio.example.task_manager.entity.User;
import victorio.example.task_manager.entity.enums.TaskStatus;
import victorio.example.task_manager.exception.ForbiddenException;
import victorio.example.task_manager.exception.ResourceNotFoundException;
import victorio.example.task_manager.mapper.TaskMapper;
import victorio.example.task_manager.repository.TaskRepository;
import victorio.example.task_manager.repository.UserRepository;
import victorio.example.task_manager.security.SecurityUtils;
import victorio.example.task_manager.service.TaskService;

import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final TaskMapper taskMapper;

    @Override
    public TaskResponse createTask(TaskCreateRequest request){
        Long userId = SecurityUtils.getCurrentUserId().orElseThrow(() -> new ForbiddenException("User not authenticated"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .difficulty(request.getDifficulty())
                .status(request.getStatus() != null ? request.getStatus() : TaskStatus.PENDING)
                .owner(user)
                .build();

        Task savedTask = taskRepository.save(task);
        log.info("Task created with ID: {} by user: {}", savedTask.getId(), userId);

        return taskMapper.toResponse(savedTask);
    }

    @Override
    public List<TaskResponse> getAllTasks(){
        List<Task> tasks = taskRepository.findAll();

        return tasks.stream()
                .map(taskMapper::toResponse)
                .toList();
    };

    @Override
    public TaskResponse getTaskById(Long taskId){
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));

        validateTaskAccess(task);

        return taskMapper.toResponse(task);
    }

    @Override
    public TaskResponse updateTask(Long taskId, TaskUpdateRequest request){
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));

        validateTaskAccess(task);

        if (request.getTitle() != null) {
            task.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            task.setDescription(request.getDescription());
        }
        if (request.getDifficulty() != null){
            task.setDifficulty(request.getDifficulty());
        }
        if (request.getStatus() != null) {
            task.setStatus(request.getStatus());
        }

        Task updatedTask = taskRepository.save(task);
        log.info("Task updated with ID: {}", taskId);

        return taskMapper.toResponse(updatedTask);
    }

    @Override
    public void deleteTask(Long taskId){
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", taskId));

        validateTaskAccess(task);

        taskRepository.delete(task);
        log.info("Task deleted with ID: {}", taskId);
    }

    private void validateTaskAccess(Task task) {
        Long currentUserId = SecurityUtils.getCurrentUserId()
                .orElseThrow(() -> new ForbiddenException("User not authenticated"));

        boolean isAdmin = SecurityUtils.hasRole("ROLE_ADMIN");
        boolean isOwner = task.getOwner().getId().equals(currentUserId);

        if (!isOwner && !isAdmin) {
            throw new ForbiddenException("You don't have permission to access this task");
        }
    }
}
