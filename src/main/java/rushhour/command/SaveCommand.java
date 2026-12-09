package rushhour.command;

import rushhour.app.AppContext;
import rushhour.app.Mode;
import rushhour.model.Board;

/**
 * SAVE name: stores the edited board, or the current position during a game, in the database.
 */
public class SaveCommand implements Command {

    private final String name;

    /**
     * Creates the command.
     *
     * @param name the name to save under
     */
    public SaveCommand(String name) {
        this.name = name;
    }

    /**
     * Saves the board.
     *
     * @param context the application state
     */
    @Override
    public void execute(AppContext context) {
        Board board = context.getMode() == Mode.EDIT ? context.getEditor().toBoard() : context.getGame().getBoard();
        context.getRepository().save(name, board);
        context.println("Saved as " + name);
    }
}
