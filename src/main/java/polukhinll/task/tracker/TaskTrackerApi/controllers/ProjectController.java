package polukhinll.task.tracker.TaskTrackerApi.controllers;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import polukhinll.task.tracker.TaskTrackerApi.dto.ProjectDto;
import polukhinll.task.tracker.TaskTrackerApi.entities.ProjectEntity;
import polukhinll.task.tracker.TaskTrackerApi.exceptions.BadRequestException;
import polukhinll.task.tracker.TaskTrackerApi.exceptions.ProjectErrorResponse;
import polukhinll.task.tracker.TaskTrackerApi.exceptions.ProjectNotFoundException;
import polukhinll.task.tracker.TaskTrackerApi.factories.ProjectDtoFactory;
import polukhinll.task.tracker.TaskTrackerApi.repositories.ProjectRepository;

import java.net.http.HttpResponse;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RestController
@Transactional
@RequestMapping("/project")
public class ProjectController {

    ProjectRepository projectRepository;

    ProjectDtoFactory projectDtoFactory;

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
        ProjectEntity project = projectRepository
                .findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException("project with this id doesn't exist"));

        project.setName(name);
        projectRepository.save(project);
        return projectDtoFactory.convertToProjectDto(project);
    }

    @DeleteMapping("/delete/{project_id}")
    public ResponseEntity<String> deleteProject(@PathVariable("project_id") Long projectId) {
        ProjectEntity project = projectRepository
                .findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException("project with this id doesn't exist"));

        projectRepository.delete(project);
        return ResponseEntity.ok("project deleted successfully");
    }
}
