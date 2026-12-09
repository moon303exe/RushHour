package rushhour.io;

import rushhour.model.Board;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Loads levels from files.
 */
public final class LevelLoader {

    private static final Logger LOG = Logger.getLogger(LevelLoader.class.getName());

    /**
     * Utility class, not instantiable.
     */
    private LevelLoader() {
    }

    /**
     * Loads a level from a .txt file.
     *
     * @param path the file
     * @return the board
     * @throws LevelFormatException if the file cannot be read, is not a .txt file or has an invalid content
     */
    public static Board load(Path path) {
        String name = path.getFileName().toString().toLowerCase();
        if (!name.endsWith(".txt")) {
            throw new LevelFormatException("Only .txt level files are supported: " + path);
        }
        try {
            List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
            Board board = BoardFormat.parse(lines);
            LOG.info("Level loaded from " + path);
            return board;
        } catch (IOException e) {
            LOG.log(Level.SEVERE, "Cannot read level file " + path, e);
            throw new LevelFormatException("Cannot read file " + path + ": " + e.getMessage(), e);
        }
    }

    /**
     * Loads a level, or falls back to the default level when no valid file is given.
     *
     * @param path the file, may be null
     * @return the loaded board or the default board
     */
    public static Board loadOrDefault(Path path) {
        if (path == null) {
            LOG.info("No level file given, using the default level");
            return DefaultLevel.create();
        }
        try {
            return load(path);
        } catch (LevelFormatException e) {
            LOG.log(Level.WARNING, "Invalid level file, using the default level: " + e.getMessage());
            return DefaultLevel.create();
        }
    }
}
