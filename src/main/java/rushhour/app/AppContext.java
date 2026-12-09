package rushhour.app;

import rushhour.command.CommandException;
import rushhour.db.BoardRepository;
import rushhour.io.BoardRenderer;
import rushhour.logic.BoardEditor;
import rushhour.logic.Game;
import rushhour.logic.MoveStrategy;
import rushhour.model.Player;

import java.io.PrintStream;

/**
 * The shared state the commands work on: the editor, the running game, the mode, the database and the output.
 */
public class AppContext {

    private BoardEditor editor;
    private Game game;
    private Mode mode = Mode.EDIT;
    private boolean running = true;
    private final BoardRepository repository;
    private final MoveStrategy strategy;
    private final PrintStream out;

    /**
     * Creates the context in editor mode.
     *
     * @param editor the editor holding the starting board
     * @param repository where boards are saved
     * @param strategy the machine's strategy
     * @param out where messages are printed
     */
    public AppContext(BoardEditor editor, BoardRepository repository, MoveStrategy strategy, PrintStream out) {
        this.editor = editor;
        this.repository = repository;
        this.strategy = strategy;
        this.out = out;
    }

    /**
     * Returns the board editor.
     *
     * @return the editor
     */
    public BoardEditor getEditor() {
        return editor;
    }

    /**
     * Replaces the board editor.
     *
     * @param editor the new editor
     */
    public void setEditor(BoardEditor editor) {
        this.editor = editor;
    }

    /**
     * Returns the running game.
     *
     * @return the game, or null in editor mode
     */
    public Game getGame() {
        return game;
    }

    /**
     * Sets the running game.
     *
     * @param game the game, or null to leave play mode
     */
    public void setGame(Game game) {
        this.game = game;
    }

    /**
     * Returns the current mode.
     *
     * @return edit or play
     */
    public Mode getMode() {
        return mode;
    }

    /**
     * Sets the current mode.
     *
     * @param mode the new mode
     */
    public void setMode(Mode mode) {
        this.mode = mode;
    }

    /**
     * Tells whether the application loop should continue.
     *
     * @return true until EXIT is entered
     */
    public boolean isRunning() {
        return running;
    }

    /**
     * Stops the application loop.
     */
    public void stop() {
        running = false;
    }

    /**
     * Returns the board storage.
     *
     * @return the repository
     */
    public BoardRepository getRepository() {
        return repository;
    }

    /**
     * Returns the machine's strategy.
     *
     * @return the strategy
     */
    public MoveStrategy getStrategy() {
        return strategy;
    }

    /**
     * Prints a line.
     *
     * @param text the text
     */
    public void println(String text) {
        out.println(text);
    }

    /**
     * Checks that the application is in a mode.
     *
     * @param expected the required mode
     * @throws CommandException if the application is in another mode
     */
    public void requireMode(Mode expected) {
        if (mode != expected) {
            throw new CommandException(expected == Mode.EDIT
                    ? "This command works only in the editor. Finish the game first or use EDIT."
                    : "This command works only during a game. Use START first.");
        }
    }

    /**
     * Prints the board of the current mode with its exits.
     */
    public void showBoard() {
        if (mode == Mode.EDIT) {
            println(BoardRenderer.render(editor.toGrid()));
            println("Exit of A: " + editor.getExit(Player.HUMAN) + ", exit of B: " + editor.getExit(Player.MACHINE));
        } else {
            println(BoardRenderer.render(game.getBoard().toGrid()));
        }
    }
}
