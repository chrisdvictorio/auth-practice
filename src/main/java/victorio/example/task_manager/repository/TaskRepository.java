package victorio.example.task_manager.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import victorio.example.task_manager.entity.Task;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
}
