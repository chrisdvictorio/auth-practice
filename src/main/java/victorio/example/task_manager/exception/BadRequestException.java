package victorio.example.task_manager.exception;

/**
 * Exception thrown when client sends invalid request data.
 * Results in HTTP 400 status code.
 */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}