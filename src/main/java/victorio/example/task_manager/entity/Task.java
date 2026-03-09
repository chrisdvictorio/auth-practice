package victorio.example.task_manager.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import victorio.example.task_manager.entity.enums.TaskDifficulty;
import victorio.example.task_manager.entity.enums.TaskStatus;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor
@Table(name = "tasks")
public class Task {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter
    @Column(unique = true, nullable = false)
    private String title;

    @Setter
    private String description;

    @Setter
    @Enumerated(EnumType.STRING)
    private TaskDifficulty difficulty;

    @Setter
    @Enumerated(EnumType.STRING)
    private TaskStatus status = TaskStatus.PENDING;

    //review
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @CreationTimestamp
    @Column(updatable = false, nullable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Builder
    private Task(String title, String description, TaskDifficulty difficulty, TaskStatus status, User owner){
        this.title = title;
        this.description = description;
        this.difficulty = difficulty;
        this.status = status != null ? status : TaskStatus.PENDING;
        this.owner = owner;
    }
}
