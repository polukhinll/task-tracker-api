package polukhinll.task.tracker.TaskTrackerApi.exceptions.task_state;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import polukhinll.task.tracker.TaskTrackerApi.exceptions.BadRequestException;


@ControllerAdvice
public class TaskStateExceptionHandler {

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<TaskStateErrorResponse> handleException(BadRequestException ex) {
        TaskStateErrorResponse taskStateErrorResponse = new TaskStateErrorResponse(
                ex.getMessage(),
                System.currentTimeMillis()
        );

        return new ResponseEntity<>(taskStateErrorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(TaskStateNotFoundException.class)
    public ResponseEntity<TaskStateErrorResponse> handleException(TaskStateNotFoundException ex) {
        TaskStateErrorResponse taskStateErrorResponse = new TaskStateErrorResponse(
                ex.getMessage(),
                System.currentTimeMillis()
        );

        return new ResponseEntity<>(taskStateErrorResponse, HttpStatus.NOT_FOUND);
    }
}
