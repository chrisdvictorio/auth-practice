package victorio.example.task_manager.mapper;

import org.springframework.stereotype.Component;
import victorio.example.task_manager.dto.response.TaskResponse;
import victorio.example.task_manager.entity.Task;

@Component
public class TaskMapper {
    public TaskResponse toResponse(Task task) {
        if (task == null) {
            return null;
        }

        return TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .difficulty(task.getDifficulty())
                .status(task.getStatus())
                .ownerId(task.getOwner().getId())
                .ownerEmail(task.getOwner().getEmail())
                .ownerName(task.getOwner().getFullName())
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .build();
    }
}
