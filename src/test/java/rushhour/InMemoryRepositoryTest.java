package rushhour;

import org.junit.jupiter.api.Test;
import rushhour.db.InMemoryBoardRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class InMemoryRepositoryTest {

    @Test
    public void savedBoardCanBeFoundAndListed() {
        InMemoryBoardRepository repository = new InMemoryBoardRepository();
        assertTrue(repository.listNames().isEmpty());
        repository.save("one", TestBoards.small());
        repository.save("two", TestBoards.open());
        assertEquals(TestBoards.small(), repository.find("one").orElseThrow());
        assertEquals(java.util.List.of("one", "two"), repository.listNames());
        assertTrue(repository.find("three").isEmpty());
    }

    @Test
    public void savingTheSameNameReplacesTheBoard() {
        InMemoryBoardRepository repository = new InMemoryBoardRepository();
        repository.save("one", TestBoards.small());
        repository.save("one", TestBoards.open());
        assertEquals(TestBoards.open(), repository.find("one").orElseThrow());
        assertEquals(1, repository.listNames().size());
    }
}
