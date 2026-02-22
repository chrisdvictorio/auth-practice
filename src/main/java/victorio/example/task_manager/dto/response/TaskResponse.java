package victorio.example.task_manager.dto.response;

import lombok.Builder;
import lombok.Getter;
import victorio.example.task_manager.entity.enums.TaskDifficulty;
import victorio.example.task_manager.entity.enums.TaskStatus;

import java.time.LocalDateTime;

@Getter
public class TaskResponse {
    private final Long id;
    private final String title;
    private final String description;
    private final TaskDifficulty difficulty;
    private final TaskStatus status;
    private final Long ownerId;
    private final String ownerEmail;
    private final String ownerName;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    @Builder
    private TaskResponse(Long id, String title, String description, TaskDifficulty difficulty, TaskStatus status, Long ownerId, String ownerEmail, String ownerName, LocalDateTime createdAt, LocalDateTime updatedAt){
        this.id = id;
        this.title = title;
        this.description = description;
        this.difficulty = difficulty;
        this.status = status;
        this.ownerId = ownerId;
        this.ownerEmail = ownerEmail;
        this.ownerName = ownerName;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
}
