package rushhour.command;

import rushhour.app.AppContext;

/**
 * Command design pattern: one user action packaged as an object that can be executed against the application.
 */
public interface Command {

    /**
     * Performs the action.
     *
     * @param context the application state and output
     * @throws CommandException if the command is not allowed now
     * @throws IllegalArgumentException if its arguments are invalid
     */
    void execute(AppContext context);
}
