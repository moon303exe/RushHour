package rushhour.io;

/**
 * Signals that a level description could not be read.
 */
public class LevelFormatException extends IllegalArgumentException {

    /**
     * Creates the exception.
     *
     * @param message what is wrong with the level
     */
    public LevelFormatException(String message) {
        super(message);
    }

    /**
     * Creates the exception with a cause.
     *
     * @param message what is wrong with the level
     * @param cause the underlying error
     */
    public LevelFormatException(String message, Throwable cause) {
        super(message, cause);
    }
}
