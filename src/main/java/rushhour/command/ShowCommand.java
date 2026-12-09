package rushhour.command;

import rushhour.app.AppContext;

/**
 * SHOW: prints the board.
 */
public class ShowCommand implements Command {

    /**
     * Prints the board of the current mode.
     *
     * @param context the application state
     */
    @Override
    public void execute(AppContext context) {
        context.showBoard();
    }
}
