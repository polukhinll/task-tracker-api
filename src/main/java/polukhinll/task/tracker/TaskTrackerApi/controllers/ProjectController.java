package polukhinll.task.tracker.TaskTrackerApi.controllers;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import polukhinll.task.tracker.TaskTrackerApi.dto.ProjectDto;
import polukhinll.task.tracker.TaskTrackerApi.dto.TaskStateDto;
import polukhinll.task.tracker.TaskTrackerApi.entities.ProjectEntity;
import polukhinll.task.tracker.TaskTrackerApi.exceptions.BadRequestException;
import polukhinll.task.tracker.TaskTrackerApi.exceptions.ProjectErrorResponse;
import polukhinll.task.tracker.TaskTrackerApi.exceptions.ProjectNotFoundException;
import polukhinll.task.tracker.TaskTrackerApi.factories.ProjectDtoFactory;
import polukhinll.task.tracker.TaskTrackerApi.factories.TaskStateDtoFactory;
import polukhinll.task.tracker.TaskTrackerApi.repositories.ProjectRepository;
import polukhinll.task.tracker.TaskTrackerApi.servicies.ProjectService;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RestController
@Transactional
@RequestMapping("/projects")
public class ProjectController {

    ProjectRepository projectRepository;

    ProjectService projectService;

    ProjectDtoFactory projectDtoFactory;

    TaskStateDtoFactory taskStateDtoFactory;

    @GetMapping()
    public List<ProjectDto> fetchProjects(
            @RequestParam(value = "prefix_name", required = false) Optional<String> optionalPrefixName) { // необязательное поле в url
        // проверяем, пустой ли префикс, если да, то Optional.Empty()
        optionalPrefixName = optionalPrefixName.filter(prefixName -> !prefixName.trim().isEmpty());

        Stream<ProjectEntity> projectStream = optionalPrefixName
                .map(projectRepository::streamAllByNameStartsWithIgnoreCase) // если есть префикс, то ищем проекты начинающиеся на префикс
                .orElseGet(projectRepository::streamAllBy); // если нет префикса, то возвращаем все проекты

        return projectStream
                .map(projectDtoFactory::convertToProjectDto) // превращаем entity to Dto
                .toList(); // оборачиваем в List и возвращаем
    }

    @PostMapping("/create")
    public ProjectDto createProject(@RequestParam String name) {

        projectRepository.findByName(name)
                .ifPresent(projectEntity -> {
                    throw new BadRequestException(String.format("project %s is already exist", name));
                });

        ProjectEntity entity = ProjectEntity.builder().name(name).build();
        projectRepository.save(entity);
        return projectDtoFactory.convertToProjectDto(entity);
    }

    @PatchMapping("/edit/{project_id}")
    public ProjectDto editProject(@PathVariable("project_id") Long projectId,
                                  @RequestParam String name) {
        ProjectEntity project = projectService.getProjectOrThrow(projectId);

        project.setName(name);
        projectRepository.save(project);
        return projectDtoFactory.convertToProjectDto(project);
    }

    @DeleteMapping("/delete/{project_id}")
    public ResponseEntity<String> deleteProject(@PathVariable("project_id") Long projectId) {
        ProjectEntity project = projectService.getProjectOrThrow(projectId);

        projectRepository.delete(project);
        return ResponseEntity.ok("project deleted successfully");
    }

    @GetMapping("/task-states/{project_id}")
    public List<TaskStateDto> getTaskStates(@PathVariable("project_id") Long projectId) {
        ProjectEntity project = projectService.getProjectOrThrow(projectId);
        return project.getTaskStates()
                .stream()
                .map(taskStateDtoFactory::convertToTaskStateDto)
                .toList();
    }
}
