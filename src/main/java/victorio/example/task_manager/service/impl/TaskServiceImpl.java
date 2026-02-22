package victorio.example.task_manager.service.impl;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import victorio.example.task_manager.dto.request.TaskCreateRequest;
import victorio.example.task_manager.dto.response.TaskResponse;
import victorio.example.task_manager.mapper.TaskMapper;
import victorio.example.task_manager.repository.TaskRepository;
import victorio.example.task_manager.repository.UserRepository;
import victorio.example.task_manager.service.TaskService;

@Service
@AllArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final TaskMapper taskMapper;

    @Override
    public TaskResponse createTask(TaskCreateRequest request){

    };

    @Override
    public TaskResponse getAllTasks();

    @Override
    public TaskResponse getAllTasks();

    @Override
    public TaskResponse getAllTasks();
}
