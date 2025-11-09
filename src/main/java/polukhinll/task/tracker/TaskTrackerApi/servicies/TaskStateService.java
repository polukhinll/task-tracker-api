package polukhinll.task.tracker.TaskTrackerApi.servicies;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import polukhinll.task.tracker.TaskTrackerApi.entities.ProjectEntity;
import polukhinll.task.tracker.TaskTrackerApi.entities.TaskStateEntity;
import polukhinll.task.tracker.TaskTrackerApi.exceptions.BadRequestException;
import polukhinll.task.tracker.TaskTrackerApi.exceptions.task_state.TaskStateNotFoundException;
import polukhinll.task.tracker.TaskTrackerApi.repositories.TaskStateRepository;

import java.util.Optional;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Service
public class TaskStateService {

    TaskStateRepository taskStateRepository;

    public TaskStateEntity getTaskStateOrThrow(Long taskStateId) {
        return taskStateRepository.findById(taskStateId)
                .orElseThrow(() -> new TaskStateNotFoundException(
                        String.format("task state with id %d doesn't exist", taskStateId)));
    }

    public Optional<TaskStateEntity> createAnotherTaskState(ProjectEntity project, String taskStateName) {
        Optional<TaskStateEntity> optionalAnotherTaskState = Optional.empty();

        for (TaskStateEntity taskState: project.getTaskStates()) {

            if (taskState.getName().equalsIgnoreCase(taskStateName)) {
                throw new BadRequestException(String.format("Task state %s already exists.", taskStateName));
            }

            if (taskState.getRightTaskState() == null) {
                optionalAnotherTaskState = Optional.of(taskState);
                break;
            }
        }

        return optionalAnotherTaskState;
    }

    public Optional<TaskStateEntity> getAnotherTaskState(ProjectEntity project) {
        Optional<TaskStateEntity> optionalAnotherTaskState = Optional.empty();

        for (TaskStateEntity taskState : project.getTaskStates()) {

            if (taskState.getRightTaskState() == null) {
                optionalAnotherTaskState = Optional.of(taskState);
                break;
            }
        }

        return optionalAnotherTaskState;
    }

    public void checkTaskStateOrThrow(Long taskStateId) {
        if (taskStateRepository.findById(taskStateId).isEmpty()) {
            throw new TaskStateNotFoundException(String.format("task state with id %d doesn't exist", taskStateId));
        }
    }

    public TaskStateEntity getTaskStateForProjectOrThrow(Long taskStateId, ProjectEntity project) {
        return taskStateRepository.findByIdAndProject(taskStateId, project)
                .orElseThrow(() -> new TaskStateNotFoundException(
                        String.format("Task state with id %d doesn't exist in project", taskStateId)));
    }
}
