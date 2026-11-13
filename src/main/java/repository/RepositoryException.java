package repository;

/**
 * Thrown when a repository can't read or write its data
 * (for example a file can't be accessed or a line has a wrong format).
 * It is unchecked and it wraps the original exception (exception chaining).
 */
public class RepositoryException extends RuntimeException {
    /**
     * Creates the exception with a message.
     *
     * @param message the description of the problem
     */
    public RepositoryException(String message) {
        super(message);
    }


    /**
     * Creates the exception with a message and the original cause.
     *
     * @param message the description of the problem
     * @param cause   the original exception that was wrapped
     */
    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }
}
