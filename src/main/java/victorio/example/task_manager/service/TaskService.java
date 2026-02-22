package victorio.example.task_manager.service;

import victorio.example.task_manager.dto.request.TaskCreateRequest;
import victorio.example.task_manager.dto.request.TaskUpdateRequest;
import victorio.example.task_manager.dto.response.TaskResponse;

import java.util.List;

public interface TaskService {
    TaskResponse createTask(TaskCreateRequest request);
    List<TaskResponse> getAllTasks();
    TaskResponse getTaskById(Long taskId);
    TaskResponse updateTask(Long taskId, TaskUpdateRequest request);
    public void deleteTask(Long taskId);
}
