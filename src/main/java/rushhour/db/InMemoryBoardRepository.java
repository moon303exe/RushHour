package rushhour.db;

import rushhour.io.BoardFormat;
import rushhour.model.Board;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * A repository that keeps boards in memory; used when no database is available and in tests.
 */
public class InMemoryBoardRepository implements BoardRepository {

    private final Map<String, String> store = new LinkedHashMap<>();

    /**
     * Saves a board as level text.
     *
     * @param name the name of the saved board
     * @param board the board to save
     */
    @Override
    public void save(String name, Board board) {
        store.put(name, BoardFormat.toText(board));
    }

    /**
     * Loads a saved board.
     *
     * @param name the name of the saved board
     * @return the board, or empty if there is none with that name
     */
    @Override
    public Optional<Board> find(String name) {
        return Optional.ofNullable(store.get(name)).map(BoardFormat::parseText);
    }

    /**
     * Lists the saved names.
     *
     * @return the names in insertion order
     */
    @Override
    public List<String> listNames() {
        return new ArrayList<>(store.keySet());
    }
}
