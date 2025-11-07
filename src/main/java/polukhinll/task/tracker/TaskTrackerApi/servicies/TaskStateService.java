package polukhinll.task.tracker.TaskTrackerApi.servicies;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import polukhinll.task.tracker.TaskTrackerApi.entities.TaskStateEntity;
import polukhinll.task.tracker.TaskTrackerApi.exceptions.TaskStateNotFoundException;
import polukhinll.task.tracker.TaskTrackerApi.repositories.TaskStateRepository;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Service
public class TaskStateService {

    TaskStateRepository taskStateRepository;

    public TaskStateEntity getTaskStateOrThrow(Long taskStateId) {
        return taskStateRepository.findById(taskStateId)
                .orElseThrow(() -> new TaskStateNotFoundException(String.format("task state with id %d doesn't exist")));
    }

    public void edit(TaskStateEntity taskState, String name) {

    }
}
