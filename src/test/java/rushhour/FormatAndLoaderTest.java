package rushhour;

import org.junit.jupiter.api.Test;
import rushhour.io.BoardFormat;
import rushhour.io.BoardRenderer;
import rushhour.io.DefaultLevel;
import rushhour.io.LevelFormatException;
import rushhour.io.LevelLoader;
import rushhour.model.Board;
import rushhour.model.Direction;
import rushhour.model.Move;
import rushhour.model.Orientation;
import rushhour.model.Player;
import rushhour.model.Vehicle;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FormatAndLoaderTest {

    @Test
    public void defaultLevelIsValidAndHasTheStandardSize() {
        Board board = DefaultLevel.create();
        assertEquals(6, board.getRows());
        assertEquals(12, board.getCols());
        assertEquals(Direction.RIGHT, board.getExit(Player.HUMAN));
        assertEquals(Direction.LEFT, board.getExit(Player.MACHINE));
        assertTrue(board.getVehicle('A').isPresent());
        assertTrue(board.getVehicle('B').isPresent());
        for (Vehicle v : board.getVehicles()) {
            assertTrue(v.length() >= 2 && v.length() <= 3);
        }
        assertTrue(board.winner().isEmpty());
        assertTrue(board.legalMoves().size() > 10);
    }

    @Test
    public void textRoundTripKeepsTheBoard() {
        Board board = DefaultLevel.create();
        assertEquals(board, BoardFormat.parseText(BoardFormat.toText(board)));
        assertEquals(TestBoards.small(), BoardFormat.parseText(BoardFormat.toText(TestBoards.small())));
    }

    @Test
    public void parsedVehiclesHaveCorrectGeometry() {
        Board board = TestBoards.small();
        Vehicle c = board.getVehicle('c').orElseThrow();
        assertEquals(Orientation.HORIZONTAL, c.orientation());
        assertEquals(2, c.length());
        Vehicle d = board.getVehicle('d').orElseThrow();
        assertEquals(Orientation.VERTICAL, d.orientation());
        assertEquals(1, d.row());
        assertEquals(4, d.col());
    }

    @Test
    public void exitLinesAreOptionalAndOverridable() {
        Board defaults = BoardFormat.parseText("2 4\nAA..\n..BB\n");
        assertEquals(Direction.RIGHT, defaults.getExit(Player.HUMAN));
        assertEquals(Direction.LEFT, defaults.getExit(Player.MACHINE));
        Board custom = BoardFormat.parseText("2 4\nexit a left\nEXIT B RIGHT\n..AA\nBB..\n");
        assertEquals(Direction.LEFT, custom.getExit(Player.HUMAN));
        assertEquals(Direction.RIGHT, custom.getExit(Player.MACHINE));
    }

    @Test
    public void commentsAndBlankLinesAreIgnored() {
        Board board = BoardFormat.parseText("# my level\n\n2 4\n\nAA..\n# middle\n..BB\n");
        assertEquals(2, board.getRows());
    }

    @Test
    public void invalidLevelsAreRejected() {
        assertBad("");
        assertBad("2\nAA..\n..BB");
        assertBad("x y\nAA..\n..BB");
        assertBad("2 4\nAA..");
        assertBad("2 4\nAA...\n..BB");
        assertBad("2 4\nAA..\n..B.");
        assertBad("2 4\nA.A.\n..BB");
        assertBad("2 4\nAAA.\n.BB.\n".replace("AAA.", "AA.A"));
        assertBad("3 3\nAA.\nA.B\n.BB");
        assertBad("2 5\nAAAA.\n.BB..");
        assertBad("2 4\nAA..\n..BB\nEXIT");
        assertBad("2 4\nEXIT C LEFT\nAA..\n..BB");
        assertBad("2 4\nEXIT A SIDEWAYS\nAA..\n..BB");
        assertBad("2 4\nEXIT A UP\nAA..\n..BB");
        assertBad("2 4\n??..\n..BB");
    }

    @Test
    public void writingAFinishedBoardIsRefused() {
        Board finished = TestBoards.open().apply(new Move('A', Direction.RIGHT, 4));
        assertThrows(IllegalStateException.class, () -> BoardFormat.toText(finished));
    }

    private static void assertBad(String text) {
        assertThrows(LevelFormatException.class, () -> BoardFormat.parseText(text), text);
    }

    @Test
    public void loaderReadsATextFile() throws IOException {
        Path file = Files.createTempFile("level", ".txt");
        try {
            Files.writeString(file, TestBoards.SMALL, StandardCharsets.UTF_8);
            assertEquals(TestBoards.small(), LevelLoader.load(file));
            assertEquals(TestBoards.small(), LevelLoader.loadOrDefault(file));
        } finally {
            Files.deleteIfExists(file);
        }
    }

    @Test
    public void loaderRejectsOtherExtensionsAndMissingFiles() throws IOException {
        Path xml = Files.createTempFile("level", ".xml");
        try {
            assertThrows(LevelFormatException.class, () -> LevelLoader.load(xml));
        } finally {
            Files.deleteIfExists(xml);
        }
        Path missing = Path.of("definitely-missing-level.txt");
        assertThrows(LevelFormatException.class, () -> LevelLoader.load(missing));
    }

    @Test
    public void loaderFallsBackToTheDefaultLevel() throws IOException {
        assertEquals(DefaultLevel.create(), LevelLoader.loadOrDefault(null));
        assertEquals(DefaultLevel.create(), LevelLoader.loadOrDefault(Path.of("definitely-missing-level.txt")));
        Path broken = Files.createTempFile("level", ".txt");
        try {
            Files.write(broken, List.of("not a level"));
            assertEquals(DefaultLevel.create(), LevelLoader.loadOrDefault(broken));
        } finally {
            Files.deleteIfExists(broken);
        }
    }

    @Test
    public void rendererShowsLettersNumbersAndCells() {
        String text = BoardRenderer.render(TestBoards.small().toGrid());
        String[] lines = text.split("\n");
        assertEquals("    a b c d e f ", lines[0]);
        assertEquals(" 1  c c . . . . ", lines[1]);
        assertEquals(" 2  A A . . d . ", lines[2]);
        assertEquals(5, lines.length);
    }
}
