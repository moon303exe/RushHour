package rushhour.db;

/**
 * Signals that saving or loading a board failed.
 */
public class RepositoryException extends RuntimeException {

    /**
     * Creates the exception.
     *
     * @param message what went wrong
     */
    public RepositoryException(String message) {
        super(message);
    }

    /**
     * Creates the exception with a cause.
     *
     * @param message what went wrong
     * @param cause the underlying error
     */
    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }
}
