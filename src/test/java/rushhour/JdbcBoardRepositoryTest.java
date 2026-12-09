package rushhour;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import rushhour.db.JdbcBoardRepository;
import rushhour.db.RepositoryException;
import rushhour.io.DefaultLevel;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class JdbcBoardRepositoryTest {

    private static final AtomicInteger COUNTER = new AtomicInteger();

    private JdbcBoardRepository repository;

    @BeforeEach
    public void createFreshDatabase() {
        repository = new JdbcBoardRepository("jdbc:h2:mem:rushhourtest" + COUNTER.incrementAndGet()
                + ";DB_CLOSE_DELAY=-1", "sa", "");
    }

    @Test
    public void newDatabaseHasNoBoards() {
        assertTrue(repository.listNames().isEmpty());
        assertTrue(repository.find("none").isEmpty());
    }

    @Test
    public void boardSurvivesASaveAndLoad() {
        repository.save("small", TestBoards.small());
        repository.save("default", DefaultLevel.create());
        assertEquals(TestBoards.small(), repository.find("small").orElseThrow());
        assertEquals(DefaultLevel.create(), repository.find("default").orElseThrow());
        assertEquals(List.of("small", "default"), repository.listNames());
    }

    @Test
    public void savingTheSameNameReplacesTheRow() {
        repository.save("x", TestBoards.small());
        repository.save("x", TestBoards.open());
        assertEquals(TestBoards.open(), repository.find("x").orElseThrow());
        assertEquals(1, repository.listNames().size());
    }

    @Test
    public void invalidNamesAreRefused() {
        assertThrows(RepositoryException.class, () -> repository.save("", TestBoards.small()));
        assertThrows(RepositoryException.class, () -> repository.save(null, TestBoards.small()));
        assertThrows(RepositoryException.class, () -> repository.save("n".repeat(41), TestBoards.small()));
    }

    @Test
    public void unreachableDatabaseGivesARepositoryException() {
        assertThrows(RepositoryException.class,
                () -> new JdbcBoardRepository("jdbc:nonexistent:db", "sa", ""));
    }
}
