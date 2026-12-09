package rushhour.command;

import rushhour.app.AppContext;
import rushhour.app.Mode;

/**
 * EDIT: leaves the game and returns to the editor with the starting board.
 */
public class EditCommand implements Command {

    /**
     * Switches back to editor mode.
     *
     * @param context the application state
     */
    @Override
    public void execute(AppContext context) {
        context.setGame(null);
        context.setMode(Mode.EDIT);
        context.println("Back in the editor.");
        context.showBoard();
    }
}
