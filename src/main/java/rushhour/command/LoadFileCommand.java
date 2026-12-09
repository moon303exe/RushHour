package rushhour.command;

import rushhour.app.AppContext;
import rushhour.app.Mode;
import rushhour.io.LevelLoader;
import rushhour.logic.BoardEditor;

import java.nio.file.Path;

/**
 * LOADFILE path: loads a level file into the editor.
 */
public class LoadFileCommand implements Command {

    private final String path;

    /**
     * Creates the command.
     *
     * @param path path of the .txt level file
     */
    public LoadFileCommand(String path) {
        this.path = path;
    }

    /**
     * Loads the file into the editor.
     *
     * @param context the application state
     */
    @Override
    public void execute(AppContext context) {
        context.requireMode(Mode.EDIT);
        context.setEditor(BoardEditor.from(LevelLoader.load(Path.of(path))));
        context.showBoard();
    }
}
