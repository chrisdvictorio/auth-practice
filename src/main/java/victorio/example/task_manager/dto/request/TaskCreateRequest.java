package victorio.example.task_manager.dto.request;

import victorio.example.task_manager.entity.enums.TaskDifficulty;
import victorio.example.task_manager.entity.enums.TaskStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskCreateRequest {
    private String title;
    private String description;
    private TaskDifficulty difficulty;
    private TaskStatus status;
}
