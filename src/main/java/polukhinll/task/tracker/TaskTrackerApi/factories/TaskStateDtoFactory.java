package polukhinll.task.tracker.TaskTrackerApi.factories;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import polukhinll.task.tracker.TaskTrackerApi.dto.TaskStateDto;
import polukhinll.task.tracker.TaskTrackerApi.entities.TaskStateEntity;

@Component
public class TaskStateDtoFactory {

    private final ModelMapper modelMapper;

    public TaskStateDtoFactory(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    public TaskStateDto convertToTaskStateDto(TaskStateEntity entity) {
        return modelMapper.map(entity, TaskStateDto.class);
    }
}
