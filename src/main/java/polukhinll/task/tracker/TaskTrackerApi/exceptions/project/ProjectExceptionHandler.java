package polukhinll.task.tracker.TaskTrackerApi.exceptions.project;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import polukhinll.task.tracker.TaskTrackerApi.exceptions.BadRequestException;

@ControllerAdvice
public class ProjectExceptionHandler {

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ProjectErrorResponse> handleException(BadRequestException ex) {
        ProjectErrorResponse projectErrorResponse = new ProjectErrorResponse(
                ex.getMessage(),
                System.currentTimeMillis()
        );

        return new ResponseEntity<>(projectErrorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ProjectNotFoundException.class)
    public ResponseEntity<ProjectErrorResponse> handleException(ProjectNotFoundException ex) {
        ProjectErrorResponse projectErrorResponse = new ProjectErrorResponse(
                ex.getMessage(),
                System.currentTimeMillis()
        );

        return new ResponseEntity<>(projectErrorResponse, HttpStatus.NOT_FOUND);
    }
}
