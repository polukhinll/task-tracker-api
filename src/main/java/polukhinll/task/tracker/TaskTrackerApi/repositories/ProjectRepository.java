package polukhinll.task.tracker.TaskTrackerApi.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import polukhinll.task.tracker.TaskTrackerApi.dto.ProjectDto;
import polukhinll.task.tracker.TaskTrackerApi.entities.ProjectEntity;

import java.util.Optional;
import java.util.stream.Stream;

public interface ProjectRepository extends JpaRepository<ProjectEntity, Long> {
    Optional<ProjectEntity> findByName(String name);

    Stream<ProjectEntity> streamAllBy();

    Stream<ProjectEntity> streamAllByNameStartsWithIgnoreCase(String prefix);
}
