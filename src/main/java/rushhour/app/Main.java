package rushhour.app;

import rushhour.db.BoardRepository;
import rushhour.db.InMemoryBoardRepository;
import rushhour.db.JdbcBoardRepository;
import rushhour.db.RepositoryException;
import rushhour.io.LevelLoader;
import rushhour.logic.RandomMoveStrategy;
import rushhour.model.Board;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Entry point. Optional argument: path of a .txt level file; without a valid file the default level is used.
 */
public final class Main {

    private static final Logger LOG = Logger.getLogger(Main.class.getName());
    private static final String DB_URL = "jdbc:h2:./rushhour-db";

    /**
     * Utility class, not instantiable.
     */
    private Main() {
    }

    /**
     * Starts the program.
     *
     * @param args optional level file path
     * @throws IOException if reading the standard input fails
     */
    public static void main(String[] args) throws IOException {
        LoggingConfig.configure();
        Board board = LevelLoader.loadOrDefault(args.length > 0 ? Path.of(args[0]) : null);
        BoardRepository repository = createRepository();
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        new Application(in, System.out, repository, new RandomMoveStrategy(), board).run();
    }

    /**
     * Opens the H2 database, or falls back to memory if it is not available.
     *
     * @return the repository to use
     */
    private static BoardRepository createRepository() {
        try {
            return new JdbcBoardRepository(DB_URL, "sa", "");
        } catch (RepositoryException e) {
            LOG.log(Level.SEVERE, "Database unavailable, boards are kept in memory only", e);
            System.out.println("Warning: database unavailable, boards are kept in memory only.");
            return new InMemoryBoardRepository();
        }
    }
}
