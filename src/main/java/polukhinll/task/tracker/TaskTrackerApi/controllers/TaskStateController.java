package polukhinll.task.tracker.TaskTrackerApi.controllers;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import polukhinll.task.tracker.TaskTrackerApi.dto.TaskDto;
import polukhinll.task.tracker.TaskTrackerApi.dto.TaskStateDto;
import polukhinll.task.tracker.TaskTrackerApi.entities.ProjectEntity;
import polukhinll.task.tracker.TaskTrackerApi.entities.TaskStateEntity;
import polukhinll.task.tracker.TaskTrackerApi.exceptions.BadRequestException;
import polukhinll.task.tracker.TaskTrackerApi.factories.TaskDtoFactory;
import polukhinll.task.tracker.TaskTrackerApi.factories.TaskStateDtoFactory;
import polukhinll.task.tracker.TaskTrackerApi.repositories.TaskStateRepository;
import polukhinll.task.tracker.TaskTrackerApi.servicies.ProjectService;
import polukhinll.task.tracker.TaskTrackerApi.servicies.TaskStateService;

import java.util.List;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RestController
@Transactional
@RequestMapping("/task-states")
public class TaskStateController {

    TaskStateRepository taskStateRepository;

    TaskStateService taskStateService;

    TaskStateDtoFactory taskStateDtoFactory;

    TaskDtoFactory taskDtoFactory;

    ProjectService projectService;


    @PostMapping("/create/{project_id}")
    public TaskStateDto createTaskState(@PathVariable("project_id") Long projectId, @RequestParam("name") String name) {
        ProjectEntity project = projectService.getProjectOrThrow(projectId);

        if (!project.getTaskStates().stream().filter(taskState ->
                taskState.getName().equals(name)).toList().isEmpty()) {
            throw new BadRequestException(String.format("taskState %s already exist", name));
        }

        TaskStateEntity taskState = TaskStateEntity.builder()
                .name(name)
                .ordinal((long) (project.getTaskStates().size() + 1))
                .build(); // что-то придумать с ordinal
        taskStateRepository.save(taskState);
        return taskStateDtoFactory.convertToTaskStateDto(taskState);
    }

    // меняю имя потом нужно ordinal
    @PatchMapping("/edit/{task_state_id}")
    public TaskStateDto editTaskState(@PathVariable("task_state_id") Long taskStateId,
                                      @RequestParam("name") String name) {
        // сменить не только на name, но и на ordinal
        TaskStateEntity taskState = taskStateService.getTaskStateOrThrow(taskStateId);
        taskStateService.edit(taskState, name);
        taskStateRepository.save(taskState);
        return taskStateDtoFactory.convertToTaskStateDto(taskState);
    }

    @DeleteMapping("/delete/{task_state_id}")
    public ResponseEntity<String> deleteTaskState(@PathVariable("task_state_id") Long taskStateId) {
        TaskStateEntity taskState = taskStateService.getTaskStateOrThrow(taskStateId);

        taskStateRepository.delete(taskState);
        // передвигаем ordinal на -1
        return ResponseEntity.ok("taskState delete successfully");
    }

    @GetMapping("/tasks/{task_state_id}")
    public List<TaskDto> getTasks(@PathVariable("task_state_id") Long taskStateId) {
        TaskStateEntity taskState = taskStateService.getTaskStateOrThrow(taskStateId);

        // как возвратить список в порядке ordinal
        return taskState.getTasks().stream()
                .map(taskDtoFactory::convertToTaskDto).toList();
    }
}
