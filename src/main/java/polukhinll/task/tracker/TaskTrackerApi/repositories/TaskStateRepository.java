package polukhinll.task.tracker.TaskTrackerApi.repositories;


import org.springframework.data.jpa.repository.JpaRepository;
import polukhinll.task.tracker.TaskTrackerApi.entities.TaskStateEntity;

public interface TaskStateRepository extends JpaRepository<TaskStateEntity, Long> {
}
