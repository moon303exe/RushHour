package rushhour.db;

import rushhour.model.Board;

import java.util.List;
import java.util.Optional;

/**
 * Storage of edited boards under a name.
 */
public interface BoardRepository {

    /**
     * Saves a board; an existing board with the same name is replaced.
     *
     * @param name the name of the saved board
     * @param board the board to save
     * @throws RepositoryException if the storage fails
     */
    void save(String name, Board board);

    /**
     * Loads a saved board.
     *
     * @param name the name of the saved board
     * @return the board, or empty if there is none with that name
     * @throws RepositoryException if the storage fails
     */
    Optional<Board> find(String name);

    /**
     * Lists the names of all saved boards.
     *
     * @return the names in the order they were first saved
     * @throws RepositoryException if the storage fails
     */
    List<String> listNames();
}
