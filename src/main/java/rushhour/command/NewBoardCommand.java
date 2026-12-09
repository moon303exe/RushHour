package rushhour.command;

import rushhour.app.AppContext;
import rushhour.app.Mode;
import rushhour.logic.BoardEditor;

/**
 * NEW rows cols: starts an empty board in the editor.
 */
public class NewBoardCommand implements Command {

    private final int rows;
    private final int cols;

    /**
     * Creates the command.
     *
     * @param rows number of rows
     * @param cols number of columns
     */
    public NewBoardCommand(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
    }

    /**
     * Replaces the editor board with an empty one.
     *
     * @param context the application state
     */
    @Override
    public void execute(AppContext context) {
        context.requireMode(Mode.EDIT);
        context.setEditor(new BoardEditor(rows, cols));
        context.showBoard();
    }
}
