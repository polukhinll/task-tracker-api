package polukhinll.task.tracker.TaskTrackerApi.factories;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import polukhinll.task.tracker.TaskTrackerApi.dto.TaskDto;
import polukhinll.task.tracker.TaskTrackerApi.entities.TaskEntity;

@Component
public class TaskDtoFactory {

    private final ModelMapper modelMapper;

    public TaskDtoFactory(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    public TaskDto convertToTaskDto(TaskEntity entity) {
        return modelMapper.map(entity, TaskDto.class);
    }
}
