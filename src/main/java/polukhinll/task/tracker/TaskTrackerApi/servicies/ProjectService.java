package polukhinll.task.tracker.TaskTrackerApi.servicies;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import polukhinll.task.tracker.TaskTrackerApi.entities.ProjectEntity;
import polukhinll.task.tracker.TaskTrackerApi.exceptions.project.ProjectNotFoundException;
import polukhinll.task.tracker.TaskTrackerApi.repositories.ProjectRepository;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Service
public class ProjectService {

    ProjectRepository projectRepository;

    public ProjectEntity getProjectOrThrow(long projectId) {
        return projectRepository
                .findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException("project with this id doesn't exist"));
    }

    public void checkProjectOrThrow(Long projectId) {
        if (projectRepository.findById(projectId).isEmpty()) {
            throw new ProjectNotFoundException("project with this id doesn't exist");
        }
    }
}
