package polukhinll.task.tracker.TaskTrackerApi.controllers;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import polukhinll.task.tracker.TaskTrackerApi.dto.ProjectDto;
import polukhinll.task.tracker.TaskTrackerApi.entities.ProjectEntity;
import polukhinll.task.tracker.TaskTrackerApi.exceptions.BadRequestException;
import polukhinll.task.tracker.TaskTrackerApi.exceptions.ProjectErrorResponse;
import polukhinll.task.tracker.TaskTrackerApi.factories.ProjectDtoFactory;
import polukhinll.task.tracker.TaskTrackerApi.repositories.ProjectRepository;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RestController
@Transactional
public class ProjectController {

    ProjectRepository projectRepository;

    ProjectDtoFactory projectDtoFactory;

    @PostMapping("/api/projects")
    public ProjectDto create(@RequestParam String name) {

        projectRepository.findByName(name)
                .ifPresent(projectEntity -> {
                    throw new BadRequestException(String.format("project %s is already exist", name));
                });

        ProjectEntity entity = ProjectEntity.builder().name(name).build();
        projectRepository.save(entity);
        return projectDtoFactory.convertToProjectDto(entity);
    }
}
