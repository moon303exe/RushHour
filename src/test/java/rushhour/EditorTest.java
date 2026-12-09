package rushhour;

import org.junit.jupiter.api.Test;
import rushhour.logic.BoardEditor;
import rushhour.model.Board;
import rushhour.model.Direction;
import rushhour.model.Orientation;
import rushhour.model.Player;
import rushhour.model.Vehicle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class EditorTest {

    private static BoardEditor complete() {
        BoardEditor editor = new BoardEditor(3, 6);
        editor.addVehicle(new Vehicle('A', 0, 0, 2, Orientation.HORIZONTAL));
        editor.addVehicle(new Vehicle('B', 2, 4, 2, Orientation.HORIZONTAL));
        return editor;
    }

    @Test
    public void startsEmptyWithDefaultExits() {
        BoardEditor editor = new BoardEditor(3, 4);
        assertEquals(3, editor.getRows());
        assertEquals(4, editor.getCols());
        assertEquals(Direction.RIGHT, editor.getExit(Player.HUMAN));
        assertEquals(Direction.LEFT, editor.getExit(Player.MACHINE));
        assertEquals("....", new String(editor.toGrid()[0]));
    }

    @Test
    public void rejectsBadSizes() {
        assertThrows(IllegalArgumentException.class, () -> new BoardEditor(0, 4));
        assertThrows(IllegalArgumentException.class, () -> new BoardEditor(4, 27));
        assertThrows(IllegalArgumentException.class, () -> new BoardEditor(100, 4));
    }

    @Test
    public void addedVehiclesAppearInTheGrid() {
        BoardEditor editor = complete();
        editor.addVehicle(new Vehicle('c', 1, 2, 2, Orientation.VERTICAL));
        assertEquals("AA....", new String(editor.toGrid()[0]));
        assertEquals("..c...", new String(editor.toGrid()[1]));
    }

    @Test
    public void rejectsOverlapOutsideAndDuplicates() {
        BoardEditor editor = complete();
        assertThrows(IllegalArgumentException.class,
                () -> editor.addVehicle(new Vehicle('c', 0, 1, 2, Orientation.VERTICAL)));
        assertThrows(IllegalArgumentException.class,
                () -> editor.addVehicle(new Vehicle('c', 0, 5, 2, Orientation.HORIZONTAL)));
        assertThrows(IllegalArgumentException.class,
                () -> editor.addVehicle(new Vehicle('c', 2, 0, 2, Orientation.VERTICAL)));
        editor.addVehicle(new Vehicle('c', 1, 0, 2, Orientation.HORIZONTAL));
        assertThrows(IllegalArgumentException.class,
                () -> editor.addVehicle(new Vehicle('c', 1, 3, 2, Orientation.HORIZONTAL)));
    }

    @Test
    public void removeFreesTheCells() {
        BoardEditor editor = complete();
        editor.removeVehicle('A');
        assertEquals("......", new String(editor.toGrid()[0]));
        assertThrows(IllegalArgumentException.class, () -> editor.removeVehicle('A'));
    }

    @Test
    public void toBoardNeedsBothHeroes() {
        BoardEditor editor = new BoardEditor(3, 6);
        editor.addVehicle(new Vehicle('A', 0, 0, 2, Orientation.HORIZONTAL));
        assertThrows(IllegalArgumentException.class, editor::toBoard);
        editor.addVehicle(new Vehicle('B', 2, 4, 2, Orientation.HORIZONTAL));
        Board board = editor.toBoard();
        assertEquals(2, board.getVehicles().size());
    }

    @Test
    public void exitMustFitTheHeroAxis() {
        BoardEditor editor = complete();
        editor.setExit(Player.HUMAN, Direction.UP);
        assertThrows(IllegalArgumentException.class, editor::toBoard);
        editor.setExit(Player.HUMAN, Direction.LEFT);
        assertEquals(Direction.LEFT, editor.toBoard().getExit(Player.HUMAN));
    }

    @Test
    public void editorFromBoardCopiesEverything() {
        BoardEditor editor = BoardEditor.from(TestBoards.small());
        assertEquals(TestBoards.small(), editor.toBoard());
        editor.removeVehicle('c');
        assertEquals(4, TestBoards.small().getVehicles().size());
    }
}
