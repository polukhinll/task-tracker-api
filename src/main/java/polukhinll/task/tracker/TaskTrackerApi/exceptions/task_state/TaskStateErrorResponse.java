package polukhinll.task.tracker.TaskTrackerApi.exceptions.task_state;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TaskStateErrorResponse {
    private String message;
    private Long timeStamp;
}
