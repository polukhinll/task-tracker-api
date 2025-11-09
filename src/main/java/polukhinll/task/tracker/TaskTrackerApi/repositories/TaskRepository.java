package polukhinll.task.tracker.TaskTrackerApi.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import polukhinll.task.tracker.TaskTrackerApi.entities.TaskEntity;
import polukhinll.task.tracker.TaskTrackerApi.entities.TaskStateEntity;

import java.util.Optional;

public interface TaskRepository extends JpaRepository<TaskEntity, Long> {
    Optional<TaskEntity> findByNameAndTaskState(String name, TaskStateEntity taskState);
    Optional<TaskEntity> findByIdAndTaskState(Long taskId, TaskStateEntity taskState);
}
