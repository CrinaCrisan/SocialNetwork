package domain.validators;

/**
 * Thrown when an entity does not respect the validation rules.
 */
public class ValidationException extends RuntimeException {
    /**
     * Creates the exception.
     *
     * @param message the description of the validation errors
     */
    public ValidationException(String message) {
        super(message);
    }
}
