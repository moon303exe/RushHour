package rushhour.command;

import rushhour.app.AppContext;

/**
 * EXIT or QUIT: ends the program.
 */
public class ExitCommand implements Command {

    /**
     * Stops the application loop.
     *
     * @param context the application state
     */
    @Override
    public void execute(AppContext context) {
        context.println("Goodbye.");
        context.stop();
    }
}
