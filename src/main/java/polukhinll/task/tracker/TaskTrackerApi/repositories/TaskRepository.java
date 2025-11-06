package polukhinll.task.tracker.TaskTrackerApi.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import polukhinll.task.tracker.TaskTrackerApi.entities.TaskEntity;

public interface TaskRepository extends JpaRepository<TaskEntity, Long> {

}
