package polukhinll.task.tracker.TaskTrackerApi.exceptions.task;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class TaskExceptionHandler {

    @ExceptionHandler(TaskNotFoundException.class)
    public ResponseEntity<TaskErrorResponse> exceptionHandler(TaskNotFoundException ex) {
        TaskErrorResponse taskErrorResponse = new TaskErrorResponse(
                ex.getMessage(),
                System.currentTimeMillis()
        );

        return new ResponseEntity<>(taskErrorResponse, HttpStatus.NOT_FOUND);
    }
}
