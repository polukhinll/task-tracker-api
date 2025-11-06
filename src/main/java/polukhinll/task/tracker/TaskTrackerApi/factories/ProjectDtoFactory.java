package polukhinll.task.tracker.TaskTrackerApi.factories;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import polukhinll.task.tracker.TaskTrackerApi.dto.ProjectDto;
import polukhinll.task.tracker.TaskTrackerApi.entities.ProjectEntity;

@Component
public class ProjectDtoFactory {

    private final ModelMapper modelMapper;

    public ProjectDtoFactory(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    public ProjectDto convertToProjectDto(ProjectEntity projectEntity) {
        return modelMapper.map(projectEntity, ProjectDto.class);
    }
}
