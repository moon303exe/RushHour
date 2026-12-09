package rushhour.command;

/**
 * Signals that a command is unknown, malformed or not allowed in the current mode.
 */
public class CommandException extends RuntimeException {

    /**
     * Creates the exception.
     *
     * @param message the text shown to the user
     */
    public CommandException(String message) {
        super(message);
    }
}
