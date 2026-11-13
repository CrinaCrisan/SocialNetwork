package service;

/**
 * Thrown when a service operation can't be done
 * (e.g. a user doesn't exist or two users are already friends).
 */
public class ServiceException extends RuntimeException {
    /**
     * Creates the exception.
     *
     * @param message the description of the problem
     */
    public ServiceException(String message) {
        super(message);
    }
}
