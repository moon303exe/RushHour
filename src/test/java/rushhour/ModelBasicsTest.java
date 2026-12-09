package rushhour;

import org.junit.jupiter.api.Test;
import rushhour.model.Coordinates;
import rushhour.model.Direction;
import rushhour.model.Move;
import rushhour.model.Orientation;
import rushhour.model.Player;
import rushhour.model.Position;
import rushhour.model.Vehicle;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ModelBasicsTest {

    @Test
    public void directionParsesShortAndLongNames() {
        assertEquals(Direction.UP, Direction.parse("u"));
        assertEquals(Direction.DOWN, Direction.parse("Down"));
        assertEquals(Direction.LEFT, Direction.parse(" L "));
        assertEquals(Direction.RIGHT, Direction.parse("RIGHT"));
    }

    @Test
    public void directionRejectsUnknownText() {
        assertThrows(IllegalArgumentException.class, () -> Direction.parse("north"));
        assertThrows(IllegalArgumentException.class, () -> Direction.parse(null));
    }

    @Test
    public void directionOppositeAndAxis() {
        for (Direction d : Direction.values()) {
            assertEquals(d, d.opposite().opposite());
            assertEquals(d.getOrientation(), d.opposite().getOrientation());
            assertEquals(0, d.getRowDelta() + d.opposite().getRowDelta());
            assertEquals(0, d.getColDelta() + d.opposite().getColDelta());
        }
        assertEquals(List.of(Direction.LEFT, Direction.RIGHT), Direction.along(Orientation.HORIZONTAL));
        assertEquals(List.of(Direction.UP, Direction.DOWN), Direction.along(Orientation.VERTICAL));
    }

    @Test
    public void orientationParsesCodes() {
        assertEquals(Orientation.HORIZONTAL, Orientation.parse("h"));
        assertEquals(Orientation.VERTICAL, Orientation.parse("V"));
        assertEquals("H", Orientation.HORIZONTAL.code());
        assertEquals("V", Orientation.VERTICAL.code());
        assertThrows(IllegalArgumentException.class, () -> Orientation.parse("x"));
    }

    @Test
    public void coordinatesConvertBothWays() {
        assertEquals(new Position(2, 2), Coordinates.parse("c3"));
        assertEquals(new Position(0, 0), Coordinates.parse("A1"));
        assertEquals(new Position(11, 25), Coordinates.parse("z12"));
        assertEquals("c3", Coordinates.format(new Position(2, 2)));
        assertEquals("l6", Coordinates.format(new Position(5, 11)));
        assertEquals("d", Coordinates.columnLabel(3));
    }

    @Test
    public void coordinatesRejectBadText() {
        assertThrows(IllegalArgumentException.class, () -> Coordinates.parse("c0"));
        assertThrows(IllegalArgumentException.class, () -> Coordinates.parse("33"));
        assertThrows(IllegalArgumentException.class, () -> Coordinates.parse("c"));
        assertThrows(IllegalArgumentException.class, () -> Coordinates.parse(null));
        assertTrue(Coordinates.isCell("b12"));
        assertFalse(Coordinates.isCell("A"));
        assertFalse(Coordinates.isCell(null));
    }

    @Test
    public void positionSteps() {
        assertEquals(new Position(3, 5), new Position(3, 2).step(Direction.RIGHT, 3));
        assertEquals(new Position(1, 2), new Position(3, 2).step(Direction.UP, 2));
    }

    @Test
    public void vehicleCellsAndLeadingCell() {
        Vehicle h = new Vehicle('x', 1, 2, 3, Orientation.HORIZONTAL);
        assertEquals(List.of(new Position(1, 2), new Position(1, 3), new Position(1, 4)), h.cells());
        assertEquals(new Position(1, 4), h.leadingCell(Direction.RIGHT));
        assertEquals(new Position(1, 2), h.leadingCell(Direction.LEFT));
        Vehicle v = new Vehicle('y', 0, 0, 2, Orientation.VERTICAL);
        assertEquals(new Position(1, 0), v.leadingCell(Direction.DOWN));
        assertEquals(new Position(0, 0), v.leadingCell(Direction.UP));
    }

    @Test
    public void vehicleMovesAlongItsAxisOnly() {
        Vehicle h = new Vehicle('x', 1, 2, 2, Orientation.HORIZONTAL);
        Vehicle moved = h.moved(Direction.LEFT, 2);
        assertEquals(0, moved.col());
        assertEquals(1, moved.row());
        assertEquals(h.length(), moved.length());
        assertThrows(IllegalArgumentException.class, () -> h.moved(Direction.UP, 1));
    }

    @Test
    public void vehicleValidatesItsData() {
        assertThrows(IllegalArgumentException.class, () -> new Vehicle('.', 0, 0, 2, Orientation.HORIZONTAL));
        assertThrows(IllegalArgumentException.class, () -> new Vehicle('x', 0, 0, 1, Orientation.HORIZONTAL));
        assertThrows(IllegalArgumentException.class, () -> new Vehicle('x', 0, 0, 4, Orientation.HORIZONTAL));
        assertThrows(IllegalArgumentException.class, () -> new Vehicle('x', -1, 0, 2, Orientation.HORIZONTAL));
        assertThrows(IllegalArgumentException.class, () -> new Vehicle('x', 0, -1, 2, Orientation.HORIZONTAL));
        assertThrows(IllegalArgumentException.class, () -> new Vehicle('x', 0, 0, 2, null));
    }

    @Test
    public void heroDetectionByIdentifier() {
        assertTrue(new Vehicle('A', 0, 0, 2, Orientation.HORIZONTAL).isHero());
        assertTrue(new Vehicle('B', 0, 0, 2, Orientation.HORIZONTAL).isHero());
        assertFalse(new Vehicle('a', 0, 0, 2, Orientation.HORIZONTAL).isHero());
    }

    @Test
    public void playersAndHeroes() {
        assertEquals('A', Player.HUMAN.heroId());
        assertEquals('B', Player.MACHINE.heroId());
        assertEquals(Player.MACHINE, Player.HUMAN.opponent());
        assertEquals(Player.HUMAN, Player.MACHINE.opponent());
        assertEquals(Player.HUMAN, Player.ownerOf('A'));
        assertEquals(Player.MACHINE, Player.ownerOf('B'));
        assertNull(Player.ownerOf('c'));
    }

    @Test
    public void moveValidationAndText() {
        assertEquals("A RIGHT 2", new Move('A', Direction.RIGHT, 2).toString());
        assertThrows(IllegalArgumentException.class, () -> new Move('A', Direction.RIGHT, 0));
        assertThrows(IllegalArgumentException.class, () -> new Move('A', null, 1));
    }
}
