package rushhour.command;

import rushhour.app.AppContext;
import rushhour.app.Mode;
import rushhour.logic.BoardEditor;
import rushhour.model.Board;

/**
 * LOAD name: loads a saved board from the database into the editor.
 */
public class LoadCommand implements Command {

    private final String name;

    /**
     * Creates the command.
     *
     * @param name the saved name
     */
    public LoadCommand(String name) {
        this.name = name;
    }

    /**
     * Loads the board into the editor.
     *
     * @param context the application state
     */
    @Override
    public void execute(AppContext context) {
        context.requireMode(Mode.EDIT);
        Board board = context.getRepository().find(name)
                .orElseThrow(() -> new CommandException("There is no saved board named " + name));
        context.setEditor(BoardEditor.from(board));
        context.println("Loaded " + name);
        context.showBoard();
    }
}
