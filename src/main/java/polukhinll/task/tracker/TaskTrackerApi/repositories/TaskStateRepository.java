package polukhinll.task.tracker.TaskTrackerApi.repositories;


import org.springframework.data.jpa.repository.JpaRepository;
import polukhinll.task.tracker.TaskTrackerApi.entities.ProjectEntity;
import polukhinll.task.tracker.TaskTrackerApi.entities.TaskStateEntity;
import java.util.Optional;

public interface TaskStateRepository extends JpaRepository<TaskStateEntity, Long> {
    Optional<TaskStateEntity> findByIdAndProject(Long taskStateId, ProjectEntity project);
}
