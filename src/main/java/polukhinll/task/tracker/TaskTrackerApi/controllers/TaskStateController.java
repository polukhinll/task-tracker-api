package polukhinll.task.tracker.TaskTrackerApi.controllers;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.config.Task;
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
import java.util.Optional;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RestController
@Transactional
@RequestMapping("/api/projects/{project_id}/task-states")
public class TaskStateController {

    TaskStateRepository taskStateRepository;

    TaskStateService taskStateService;

    TaskStateDtoFactory taskStateDtoFactory;

    ProjectService projectService;

    @GetMapping
    public List<TaskStateDto> getTaskStates(@PathVariable("project_id") Long projectId) {
        ProjectEntity project = projectService.getProjectOrThrow(projectId);
        return project.getTaskStates()
                .stream()
                .map(taskStateDtoFactory::convertToTaskStateDto)
                .toList();
    }

    @PostMapping
    public TaskStateDto createTaskState(@PathVariable("project_id") Long projectId,
                                        @RequestParam("name") String taskStateName) {
        ProjectEntity project = projectService.getProjectOrThrow(projectId);

        Optional<TaskStateEntity> optionalAnotherTaskState = taskStateService.createAnotherTaskState(project, taskStateName);

        TaskStateEntity taskState = taskStateRepository.saveAndFlush(
                TaskStateEntity.builder()
                        .name(taskStateName)
                        .project(project)
                        .build()
        );

        optionalAnotherTaskState
                .ifPresent(anotherTaskState -> {             // если нашелся, то связываем новый
                                                                           // task state с последним
                    taskState.setLeftTaskState(anotherTaskState);          // если не нашелся, то это
                                                                           // первый task state
                    anotherTaskState.setRightTaskState(taskState);

                    taskStateRepository.saveAndFlush(anotherTaskState);
                });

        final TaskStateEntity savedTaskState = taskStateRepository.saveAndFlush(taskState);

        return taskStateDtoFactory.convertToTaskStateDto(savedTaskState);
    }

    @PatchMapping("/{task_state_id}")
    public TaskStateDto editTaskState(@PathVariable("project_id") Long projectId,
                                      @PathVariable("task_state_id") Long taskStateId,
                                      @RequestParam("name") String name) {
        projectService.checkProjectOrThrow(projectId);
        TaskStateEntity taskState = taskStateService.getTaskStateOrThrow(taskStateId);
        taskState.setName(name);
        taskStateRepository.save(taskState);
        return taskStateDtoFactory.convertToTaskStateDto(taskState);
    }

    @DeleteMapping("/{task_state_id}")
    public ResponseEntity<Void> deleteTaskState(@PathVariable("project_id") Long projectId,
                                                  @PathVariable("task_state_id") Long taskStateId) {

        projectService.checkProjectOrThrow(projectId);

        TaskStateEntity taskState = taskStateService.getTaskStateOrThrow(taskStateId);

        if (taskState.getRightTaskState() != null) {
            TaskStateEntity leftTaskState = taskState.getLeftTaskState();
            TaskStateEntity rightTaskState = taskState.getRightTaskState();
            leftTaskState.setRightTaskState(taskState.getRightTaskState());
            rightTaskState.setLeftTaskState(taskState.getLeftTaskState());
            taskStateRepository.save(leftTaskState);
            taskStateRepository.save(rightTaskState);
        } else {
            if (taskState.getLeftTaskState() != null) {
                TaskStateEntity leftTaskState = taskState.getLeftTaskState();
                leftTaskState.setRightTaskState(null);
                taskStateRepository.save(leftTaskState);
            }
        }

        taskStateRepository.delete(taskState);
        return ResponseEntity.noContent().build();
    }
}
