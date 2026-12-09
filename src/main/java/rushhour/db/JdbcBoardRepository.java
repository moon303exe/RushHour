package rushhour.db;

import rushhour.io.BoardFormat;
import rushhour.model.Board;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Stores boards in a relational database through JDBC. The table is created from {@code rushhour_schema.sql} on
 * construction. The board is stored as its level text.
 */
public class JdbcBoardRepository implements BoardRepository {

    private static final Logger LOG = Logger.getLogger(JdbcBoardRepository.class.getName());
    private static final int MAX_NAME_LENGTH = 40;

    private final String url;
    private final String user;
    private final String password;

    /**
     * Connects to the database and creates the table when it does not exist.
     *
     * @param url JDBC url, for example jdbc:h2:./rushhour-db
     * @param user the database user
     * @param password the database password
     * @throws RepositoryException if the database cannot be reached or the schema cannot be created
     */
    public JdbcBoardRepository(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
        initSchema();
    }

    /**
     * Runs the statements of the schema script.
     *
     * @throws RepositoryException if the script is missing or a statement fails
     */
    private void initSchema() {
        try (InputStream in = JdbcBoardRepository.class.getResourceAsStream("/rushhour_schema.sql")) {
            if (in == null) {
                throw new RepositoryException("Schema script rushhour_schema.sql not found");
            }
            String script = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            try (Connection connection = connect(); Statement statement = connection.createStatement()) {
                for (String sql : script.split(";")) {
                    if (!sql.isBlank()) {
                        statement.execute(sql);
                    }
                }
            }
            LOG.info("Database ready at " + url);
        } catch (IOException | SQLException e) {
            LOG.log(Level.SEVERE, "Cannot initialise the database", e);
            throw new RepositoryException("Cannot initialise the database: " + e.getMessage(), e);
        }
    }

    /**
     * Opens a connection.
     *
     * @return a new connection
     * @throws SQLException if connecting fails
     */
    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /**
     * Saves a board, replacing a board with the same name, in one transaction.
     *
     * @param name the name, 1 to 40 characters
     * @param board the board to save
     * @throws RepositoryException if the name is invalid or the database fails
     */
    @Override
    public void save(String name, Board board) {
        if (name == null || name.isBlank() || name.length() > MAX_NAME_LENGTH) {
            throw new RepositoryException("The name must have 1 to " + MAX_NAME_LENGTH + " characters");
        }
        try (Connection connection = connect()) {
            connection.setAutoCommit(false);
            try (PreparedStatement delete = connection.prepareStatement("DELETE FROM SAVED_BOARD WHERE NAME = ?");
                 PreparedStatement insert = connection.prepareStatement(
                         "INSERT INTO SAVED_BOARD (NAME, ROW_COUNT, COL_COUNT, DESCRIPTION) VALUES (?, ?, ?, ?)")) {
                delete.setString(1, name);
                delete.executeUpdate();
                insert.setString(1, name);
                insert.setInt(2, board.getRows());
                insert.setInt(3, board.getCols());
                insert.setString(4, BoardFormat.toText(board));
                insert.executeUpdate();
                connection.commit();
                LOG.info("Board saved as " + name);
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Cannot save board " + name, e);
            throw new RepositoryException("Cannot save the board: " + e.getMessage(), e);
        }
    }

    /**
     * Loads a saved board.
     *
     * @param name the name of the saved board
     * @return the board, or empty if there is none with that name
     * @throws RepositoryException if the database fails
     */
    @Override
    public Optional<Board> find(String name) {
        try (Connection connection = connect();
             PreparedStatement select = connection.prepareStatement(
                     "SELECT DESCRIPTION FROM SAVED_BOARD WHERE NAME = ?")) {
            select.setString(1, name);
            try (ResultSet rs = select.executeQuery()) {
                if (rs.next()) {
                    LOG.info("Board " + name + " loaded");
                    return Optional.of(BoardFormat.parseText(rs.getString("DESCRIPTION")));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Cannot load board " + name, e);
            throw new RepositoryException("Cannot load the board: " + e.getMessage(), e);
        }
    }

    /**
     * Lists the names of the saved boards ordered by id.
     *
     * @return the names
     * @throws RepositoryException if the database fails
     */
    @Override
    public List<String> listNames() {
        List<String> names = new ArrayList<>();
        try (Connection connection = connect();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery("SELECT NAME FROM SAVED_BOARD ORDER BY ID")) {
            while (rs.next()) {
                names.add(rs.getString("NAME"));
            }
            return names;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Cannot list boards", e);
            throw new RepositoryException("Cannot list the boards: " + e.getMessage(), e);
        }
    }
}
