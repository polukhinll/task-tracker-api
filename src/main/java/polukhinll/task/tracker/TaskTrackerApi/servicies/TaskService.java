package polukhinll.task.tracker.TaskTrackerApi.servicies;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import polukhinll.task.tracker.TaskTrackerApi.entities.ProjectEntity;
import polukhinll.task.tracker.TaskTrackerApi.entities.TaskEntity;
import polukhinll.task.tracker.TaskTrackerApi.entities.TaskStateEntity;
import polukhinll.task.tracker.TaskTrackerApi.exceptions.task.TaskNotFoundException;
import polukhinll.task.tracker.TaskTrackerApi.repositories.TaskRepository;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Service
public class TaskService {

    TaskRepository taskRepository;

    TaskStateService taskStateService;

    ProjectService projectService;

    public TaskEntity getTaskOrThrow(Long projectId, Long taskStateId, Long taskId) {
        ProjectEntity project = projectService.getProjectOrThrow(projectId);
        TaskStateEntity taskState = taskStateService.getTaskStateForProjectOrThrow(taskStateId, project);
        return taskRepository.findByIdAndTaskState(taskId, taskState)
                .orElseThrow(() -> new TaskNotFoundException(String.format("task with id %d doesn't exist", taskId)));
    }

    public void editTaskName(TaskEntity task, String name) {
        task.setName(name);
    }

    public void editTaskDescription(TaskEntity task, String description) {
        task.setDescription(description);
    }
}
