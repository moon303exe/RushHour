package rushhour;

import org.junit.jupiter.api.Test;
import rushhour.io.BoardFormat;
import rushhour.model.Board;
import rushhour.model.Direction;
import rushhour.model.Move;
import rushhour.model.Orientation;
import rushhour.model.Player;
import rushhour.model.Position;
import rushhour.model.Successor;
import rushhour.model.Vehicle;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BoardTest {

    private static final Map<Player, Direction> EXITS = Map.of(Player.HUMAN, Direction.RIGHT,
            Player.MACHINE, Direction.LEFT);

    private static Vehicle hero(char id, int row, int col) {
        return new Vehicle(id, row, col, 2, Orientation.HORIZONTAL);
    }

    private static Board build(int rows, int cols, Vehicle... vehicles) {
        return new Board(rows, cols, List.of(vehicles), EXITS, EnumSet.noneOf(Player.class));
    }

    @Test
    public void rejectsInvalidSizes() {
        Vehicle a = hero('A', 0, 0);
        Vehicle b = hero('B', 1, 0);
        assertThrows(IllegalArgumentException.class, () -> build(0, 5, a, b));
        assertThrows(IllegalArgumentException.class, () -> build(5, 0, a, b));
        assertThrows(IllegalArgumentException.class, () -> build(100, 5, a, b));
        assertThrows(IllegalArgumentException.class, () -> build(5, 27, a, b));
    }

    @Test
    public void rejectsOverlappingVehicles() {
        assertThrows(IllegalArgumentException.class,
                () -> build(3, 5, hero('A', 0, 0), hero('B', 1, 0), new Vehicle('c', 0, 1, 2, Orientation.VERTICAL)));
    }

    @Test
    public void rejectsVehicleOutsideTheBoard() {
        assertThrows(IllegalArgumentException.class, () -> build(3, 3, hero('A', 0, 2), hero('B', 1, 0)));
        assertThrows(IllegalArgumentException.class,
                () -> build(3, 3, hero('A', 0, 0), hero('B', 1, 0), new Vehicle('c', 2, 2, 2, Orientation.VERTICAL)));
    }

    @Test
    public void rejectsDuplicateIds() {
        assertThrows(IllegalArgumentException.class,
                () -> build(4, 4, hero('A', 0, 0), hero('B', 1, 0), hero('c', 2, 0), hero('c', 3, 0)));
    }

    @Test
    public void rejectsMissingHero() {
        assertThrows(IllegalArgumentException.class, () -> build(3, 3, hero('A', 0, 0)));
        assertThrows(IllegalArgumentException.class, () -> build(3, 3, hero('B', 0, 0)));
    }

    @Test
    public void rejectsExitOnWrongAxis() {
        Map<Player, Direction> bad = Map.of(Player.HUMAN, Direction.UP, Player.MACHINE, Direction.LEFT);
        assertThrows(IllegalArgumentException.class, () -> new Board(3, 3, List.of(hero('A', 0, 0), hero('B', 1, 0)),
                bad, EnumSet.noneOf(Player.class)));
    }

    @Test
    public void rejectsMissingExit() {
        Map<Player, Direction> partial = Map.of(Player.HUMAN, Direction.RIGHT);
        assertThrows(IllegalArgumentException.class, () -> new Board(3, 3, List.of(hero('A', 0, 0), hero('B', 1, 0)),
                partial, EnumSet.noneOf(Player.class)));
    }

    @Test
    public void verticalHeroNeedsVerticalExit() {
        Map<Player, Direction> exits = Map.of(Player.HUMAN, Direction.DOWN, Player.MACHINE, Direction.LEFT);
        Board board = new Board(4, 4, List.of(new Vehicle('A', 0, 0, 2, Orientation.VERTICAL), hero('B', 3, 1)),
                exits, EnumSet.noneOf(Player.class));
        assertEquals(Direction.DOWN, board.getExit(Player.HUMAN));
        assertEquals(2, board.freeCells(board.getVehicle('A').orElseThrow(), Direction.DOWN));
        assertTrue(board.legalMoves().contains(new Move('A', Direction.DOWN, 3)));
    }

    @Test
    public void escapedHeroMustNotBeOnTheBoard() {
        assertThrows(IllegalArgumentException.class, () -> new Board(3, 3, List.of(hero('A', 0, 0), hero('B', 1, 0)),
                EXITS, EnumSet.of(Player.HUMAN)));
    }

    @Test
    public void gettersDescribeTheBoard() {
        Board board = TestBoards.small();
        assertEquals(4, board.getRows());
        assertEquals(6, board.getCols());
        assertEquals(4, board.getVehicles().size());
        assertEquals(Direction.RIGHT, board.getExit(Player.HUMAN));
        assertEquals(Direction.LEFT, board.getExits().get(Player.MACHINE));
        assertTrue(board.getVehicle('d').isPresent());
        assertFalse(board.getVehicle('z').isPresent());
        assertEquals('d', board.vehicleAt(2, 4).orElseThrow().id());
        assertFalse(board.vehicleAt(0, 5).isPresent());
        assertFalse(board.vehicleAt(-1, 0).isPresent());
        assertFalse(board.vehicleAt(0, 6).isPresent());
        assertTrue(board.winner().isEmpty());
        assertFalse(board.hasEscaped(Player.HUMAN));
        assertTrue(board.getEscaped().isEmpty());
    }

    @Test
    public void gridCopyIsIndependent() {
        Board board = TestBoards.small();
        char[][] grid = board.toGrid();
        assertEquals('c', grid[0][0]);
        assertEquals('.', grid[0][5]);
        grid[0][0] = 'z';
        assertEquals('c', board.toGrid()[0][0]);
    }

    @Test
    public void freeCellsStopAtBlockersAndBorders() {
        Board board = TestBoards.small();
        Vehicle a = board.getVehicle('A').orElseThrow();
        Vehicle c = board.getVehicle('c').orElseThrow();
        Vehicle d = board.getVehicle('d').orElseThrow();
        assertEquals(2, board.freeCells(a, Direction.RIGHT));
        assertEquals(0, board.freeCells(a, Direction.LEFT));
        assertEquals(4, board.freeCells(c, Direction.RIGHT));
        assertEquals(1, board.freeCells(d, Direction.UP));
        assertEquals(1, board.freeCells(d, Direction.DOWN));
    }

    @Test
    public void legalMovesAreCountedForEveryVehicleAndDistance() {
        Board board = TestBoards.small();
        List<Move> moves = board.legalMoves();
        assertEquals(13, moves.size());
        assertTrue(moves.contains(new Move('c', Direction.RIGHT, 4)));
        assertTrue(moves.contains(new Move('A', Direction.RIGHT, 2)));
        assertFalse(moves.contains(new Move('A', Direction.RIGHT, 3)));
        assertTrue(moves.contains(new Move('B', Direction.LEFT, 2)));
        assertTrue(moves.contains(new Move('B', Direction.RIGHT, 3)));
        assertEquals(new HashSet<>(moves).size(), moves.size());
    }

    @Test
    public void slideMovesTheVehicleAndLeavesTheOriginalUnchanged() {
        Board board = TestBoards.small();
        Board next = board.apply(new Move('c', Direction.RIGHT, 3));
        assertEquals(3, next.getVehicle('c').orElseThrow().col());
        assertEquals(0, board.getVehicle('c').orElseThrow().col());
        assertEquals('.', next.toGrid()[0][0]);
        assertEquals('c', next.toGrid()[0][4]);
    }

    @Test
    public void slidingBackRestoresTheBoard() {
        Board board = TestBoards.small();
        Board there = board.apply(new Move('d', Direction.UP, 1));
        Board back = there.apply(new Move('d', Direction.DOWN, 1));
        assertEquals(board, back);
        assertEquals(board.hashCode(), back.hashCode());
        assertNotEquals(board, there);
    }

    @Test
    public void vehiclesCannotJumpOrLeaveTheBoard() {
        Board board = TestBoards.small();
        assertThrows(IllegalArgumentException.class, () -> board.apply(new Move('A', Direction.RIGHT, 3)));
        assertThrows(IllegalArgumentException.class, () -> board.apply(new Move('c', Direction.RIGHT, 5)));
        assertThrows(IllegalArgumentException.class, () -> board.apply(new Move('c', Direction.LEFT, 1)));
        assertThrows(IllegalArgumentException.class, () -> board.apply(new Move('d', Direction.UP, 2)));
    }

    @Test
    public void vehiclesCannotMoveAcrossTheirAxis() {
        Board board = TestBoards.small();
        assertThrows(IllegalArgumentException.class, () -> board.apply(new Move('c', Direction.DOWN, 1)));
        assertThrows(IllegalArgumentException.class, () -> board.apply(new Move('d', Direction.LEFT, 1)));
    }

    @Test
    public void unknownVehicleIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> TestBoards.small().apply(new Move('z', Direction.LEFT, 1)));
    }

    @Test
    public void heroLeavesThroughItsExitAndWins() {
        Board board = TestBoards.open();
        Board after = board.apply(new Move('A', Direction.RIGHT, 4));
        assertEquals(Player.HUMAN, after.winner().orElseThrow());
        assertTrue(after.hasEscaped(Player.HUMAN));
        assertFalse(after.getVehicle('A').isPresent());
        assertFalse(after.hasEscaped(Player.MACHINE));
    }

    @Test
    public void longerSlideThroughTheExitAlsoLeaves() {
        Board after = TestBoards.open().apply(new Move('A', Direction.RIGHT, 9));
        assertEquals(Player.HUMAN, after.winner().orElseThrow());
    }

    @Test
    public void heroStandingAtTheBorderIsNotYetOutUntilItSlidesOnce() {
        Board atBorder = TestBoards.open().apply(new Move('A', Direction.RIGHT, 3));
        assertTrue(atBorder.winner().isEmpty());
        assertTrue(atBorder.getVehicle('A').isPresent());
        Board out = atBorder.apply(new Move('A', Direction.RIGHT, 1));
        assertEquals(Player.HUMAN, out.winner().orElseThrow());
    }

    @Test
    public void machineHeroLeavesThroughTheLeftExit() {
        Board after = TestBoards.open().apply(new Move('B', Direction.LEFT, 2));
        assertEquals(Player.MACHINE, after.winner().orElseThrow());
    }

    @Test
    public void anyPlayerMayPushAHeroOutThroughItsOwnExit() {
        Board after = TestBoards.open().apply(new Move('B', Direction.LEFT, 2));
        assertTrue(after.hasEscaped(Player.MACHINE));
        assertFalse(after.hasEscaped(Player.HUMAN));
    }

    @Test
    public void heroCannotLeaveThroughTheWrongSide() {
        Board board = TestBoards.open();
        assertThrows(IllegalArgumentException.class, () -> board.apply(new Move('A', Direction.LEFT, 1)));
        assertThrows(IllegalArgumentException.class, () -> board.apply(new Move('B', Direction.RIGHT, 4)));
    }

    @Test
    public void neutralVehicleCannotLeaveTheBoard() {
        Board board = BoardFormat.parseText("""
                3 5
                AA...
                cc...
                .BB..
                """);
        assertThrows(IllegalArgumentException.class, () -> board.apply(new Move('c', Direction.RIGHT, 4)));
        assertThrows(IllegalArgumentException.class, () -> board.apply(new Move('c', Direction.LEFT, 1)));
    }

    @Test
    public void blockedHeroCannotLeave() {
        Board board = BoardFormat.parseText("""
                3 5
                AA.dd
                .....
                .BB..
                """);
        assertFalse(board.canExit(board.getVehicle('A').orElseThrow(), Direction.RIGHT));
        assertThrows(IllegalArgumentException.class, () -> board.apply(new Move('A', Direction.RIGHT, 9)));
    }

    @Test
    public void exitMoveIsListedOnlyWhenThePathIsOpen() {
        Board open = TestBoards.open();
        assertTrue(open.legalMoves().contains(new Move('A', Direction.RIGHT, 4)));
        assertFalse(open.legalMoves().contains(new Move('A', Direction.RIGHT, 5)));
        Board blocked = TestBoards.small();
        assertFalse(blocked.legalMoves().contains(new Move('A', Direction.RIGHT, 3)));
    }

    @Test
    public void successorsAreDistinctBoardsOneForEachLegalMove() {
        Board board = TestBoards.small();
        List<Successor> successors = board.successors();
        assertEquals(board.legalMoves().size(), successors.size());
        Set<Board> boards = new HashSet<>();
        for (Successor s : successors) {
            assertTrue(boards.add(s.board()));
            assertEquals(s.board(), board.apply(s.move()));
        }
    }

    @Test
    public void successorsIncludeTheWinningStates() {
        List<Successor> successors = TestBoards.open().successors();
        long wins = successors.stream().filter(s -> s.board().winner().isPresent()).count();
        assertEquals(2, wins);
    }

    @Test
    public void finishedBoardKeepsPlayingNeutralVehiclesOnly() {
        Board board = BoardFormat.parseText("""
                3 5
                AA...
                cc...
                .BB..
                """);
        Board after = board.apply(new Move('A', Direction.RIGHT, 4));
        List<Move> moves = after.legalMoves();
        assertTrue(moves.stream().noneMatch(m -> m.vehicleId() == 'A'));
        assertThrows(IllegalArgumentException.class, () -> after.apply(new Move('A', Direction.RIGHT, 1)));
    }

    @Test
    public void equalityIgnoresIdentityAndConsidersContent() {
        assertEquals(TestBoards.small(), TestBoards.small());
        assertNotEquals(TestBoards.small(), TestBoards.open());
        assertNotEquals(TestBoards.small(), "text");
        List<Vehicle> vehicles = new ArrayList<>(TestBoards.small().getVehicles());
        Board other = new Board(4, 6, vehicles, Map.of(Player.HUMAN, Direction.RIGHT, Player.MACHINE, Direction.LEFT),
                EnumSet.noneOf(Player.class));
        assertEquals(TestBoards.small(), other);
        Board differentExit = new Board(4, 6, vehicles, Map.of(Player.HUMAN, Direction.RIGHT,
                Player.MACHINE, Direction.RIGHT), EnumSet.noneOf(Player.class));
        assertNotEquals(TestBoards.small(), differentExit);
        assertEquals(new Position(0, 0), new Position(0, 0));
    }

    @Test
    public void vehicleListIsReadOnly() {
        assertThrows(UnsupportedOperationException.class, () -> TestBoards.small().getVehicles().clear());
        assertThrows(UnsupportedOperationException.class, () -> TestBoards.small().getExits().clear());
        assertThrows(UnsupportedOperationException.class, () -> TestBoards.small().getEscaped().clear());
    }
}
