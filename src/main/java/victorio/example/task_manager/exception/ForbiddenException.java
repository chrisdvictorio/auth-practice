package victorio.example.task_manager.exception;

/**
 * Exception thrown when a user is authenticated but not authorized to access a resource.
 * Results in HTTP 403 status code.
 */
public class ForbiddenException extends RuntimeException{
    public ForbiddenException(String message) {
        super(message);
    }
}
