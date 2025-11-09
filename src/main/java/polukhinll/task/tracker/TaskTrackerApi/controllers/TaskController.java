package polukhinll.task.tracker.TaskTrackerApi.controllers;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import polukhinll.task.tracker.TaskTrackerApi.dto.TaskDto;
import polukhinll.task.tracker.TaskTrackerApi.entities.ProjectEntity;
import polukhinll.task.tracker.TaskTrackerApi.entities.TaskEntity;
import polukhinll.task.tracker.TaskTrackerApi.entities.TaskStateEntity;
import polukhinll.task.tracker.TaskTrackerApi.exceptions.BadRequestException;
import polukhinll.task.tracker.TaskTrackerApi.factories.TaskDtoFactory;
import polukhinll.task.tracker.TaskTrackerApi.repositories.TaskRepository;
import polukhinll.task.tracker.TaskTrackerApi.repositories.TaskStateRepository;
import polukhinll.task.tracker.TaskTrackerApi.servicies.ProjectService;
import polukhinll.task.tracker.TaskTrackerApi.servicies.TaskService;
import polukhinll.task.tracker.TaskTrackerApi.servicies.TaskStateService;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RestController
@RequestMapping("/api/projects/{project_id}/task-states/{task_state_id}/tasks")
public class TaskController {

    TaskRepository taskRepository;

    TaskService taskService;

    TaskDtoFactory taskDtoFactory;

    TaskStateService taskStateService;

    ProjectService projectService;

    @Transactional(readOnly = true)
    @GetMapping
    public List<TaskDto> getTasks(@PathVariable("project_id") Long projectId,
                                  @PathVariable("task_state_id") Long taskStateId) {
        projectService.checkProjectOrThrow(projectId);
        TaskStateEntity taskState = taskStateService.getTaskStateOrThrow(taskStateId);

        return taskState.getTasks().stream()
                .map(taskDtoFactory::convertToTaskDto).toList();
    }

    @Transactional
    @PostMapping
    public TaskDto createTask(@PathVariable("project_id") Long projectId,
                              @PathVariable("task_state_id") Long taskStateId,
                              @RequestParam("name") String taskName,
                              @RequestParam(value = "description", required = false) String taskDescription) {

        ProjectEntity project = projectService.getProjectOrThrow(projectId);
        TaskStateEntity taskState = taskStateService.getTaskStateForProjectOrThrow(taskStateId, project);

        taskRepository.findByNameAndTaskState(taskName, taskState).ifPresent(
                taskEntity -> {
                    throw new BadRequestException(String.format("task %s already exist", taskName));
                }
        );

        TaskEntity task = TaskEntity.builder().name(taskName).taskState(taskState).build();

        if (taskDescription != null) task.setDescription(taskDescription);

        taskRepository.save(task);
        return taskDtoFactory.convertToTaskDto(task);
    }

    // изменение должно быть или по имени, или по описанию, или и то и то
    @Transactional
    @PatchMapping("/{task_id}")
    public TaskDto editTask(@PathVariable("project_id") Long projectId,
                            @PathVariable("task_state_id") Long taskStateId,
                            @PathVariable("task_id") Long taskId,
                            @RequestParam(value = "name", required = false) String taskName,
                            @RequestParam(value = "description", required = false) String taskDescription) {

        TaskEntity task = taskService.getTaskOrThrow(projectId, taskStateId, taskId);

        if (taskName == null && taskDescription == null) {
            throw new BadRequestException("task name or description must be not empty");
        }

        if (taskName != null) {
            task.setName(taskName);
        }
        if (taskDescription != null) {
                task.setDescription(taskDescription);
        }
        return taskDtoFactory.convertToTaskDto(task);
    }

    @Transactional
    @DeleteMapping("/{task_id}")
    public ResponseEntity<Void> deleteTask(@PathVariable("project_id") Long projectId,
                                             @PathVariable("task_state_id") Long taskStateId,
                                             @PathVariable("task_id") Long taskId) {
        TaskEntity task = taskService.getTaskOrThrow(projectId, taskStateId, taskId);
        taskRepository.delete(task);
        return ResponseEntity.noContent().build();
    }
}
