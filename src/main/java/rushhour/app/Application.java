package rushhour.app;

import rushhour.command.Command;
import rushhour.command.CommandException;
import rushhour.command.CommandFactory;
import rushhour.db.BoardRepository;
import rushhour.db.RepositoryException;
import rushhour.logic.BoardEditor;
import rushhour.logic.MoveStrategy;
import rushhour.model.Board;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The command interface: reads lines, turns them into commands and executes them until EXIT.
 */
public class Application {

    private static final Logger LOG = Logger.getLogger(Application.class.getName());

    private final BufferedReader in;
    private final AppContext context;

    /**
     * Creates the application.
     *
     * @param in source of the user's lines
     * @param out where messages are printed
     * @param repository where boards are saved
     * @param strategy the machine's strategy
     * @param initialBoard the board the editor starts with
     */
    public Application(BufferedReader in, PrintStream out, BoardRepository repository, MoveStrategy strategy,
                       Board initialBoard) {
        this.in = in;
        this.context = new AppContext(BoardEditor.from(initialBoard), repository, strategy, out);
    }

    /**
     * Returns the context, mainly for tests.
     *
     * @return the application state
     */
    public AppContext getContext() {
        return context;
    }

    /**
     * Runs the read-execute loop until EXIT or the end of the input.
     *
     * @throws IOException if reading the input fails
     */
    public void run() throws IOException {
        LOG.info("Application started");
        context.println("Rush Hour for two. Type HELP for the commands.");
        context.showBoard();
        while (context.isRunning()) {
            String line = in.readLine();
            if (line == null) {
                break;
            }
            if (line.isBlank()) {
                continue;
            }
            handle(line);
        }
        LOG.info("Application ended");
    }

    /**
     * Executes one input line and reports errors to the user instead of stopping.
     *
     * @param line the line to execute
     */
    void handle(String line) {
        try {
            Command command = CommandFactory.create(line);
            command.execute(context);
        } catch (CommandException | IllegalArgumentException | IllegalStateException | RepositoryException e) {
            LOG.log(Level.WARNING, "Command failed: " + line + " -> " + e.getMessage());
            context.println("Error: " + e.getMessage());
        }
    }
}
