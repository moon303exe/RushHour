package rushhour;

import org.junit.jupiter.api.Test;
import rushhour.io.BoardFormat;
import rushhour.logic.Game;
import rushhour.logic.MoveStrategy;
import rushhour.logic.RandomMoveStrategy;
import rushhour.model.Board;
import rushhour.model.Direction;
import rushhour.model.Move;
import rushhour.model.Player;
import rushhour.model.Successor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GameAndStrategyTest {

    private static final MoveStrategy FIRST = options -> options.get(0);

    @Test
    public void humanMovesFirstAndTurnsAlternate() {
        Game game = new Game(TestBoards.small());
        assertEquals(Player.HUMAN, game.getTurn());
        game.humanMove(new Move('c', Direction.RIGHT, 1));
        assertEquals(Player.MACHINE, game.getTurn());
        game.machineMove(FIRST);
        assertEquals(Player.HUMAN, game.getTurn());
        assertEquals(2, game.getHistory().size());
        assertFalse(game.isOver());
        assertTrue(game.getWinner().isEmpty());
    }

    @Test
    public void movesOutOfTurnAreRefused() {
        Game game = new Game(TestBoards.small());
        assertThrows(IllegalStateException.class, () -> game.machineMove(FIRST));
        game.humanMove(new Move('c', Direction.RIGHT, 1));
        assertThrows(IllegalStateException.class, () -> game.humanMove(new Move('c', Direction.RIGHT, 1)));
    }

    @Test
    public void illegalMoveKeepsTheTurnAndTheBoard() {
        Game game = new Game(TestBoards.small());
        Board before = game.getBoard();
        assertThrows(IllegalArgumentException.class, () -> game.humanMove(new Move('A', Direction.RIGHT, 5)));
        assertEquals(Player.HUMAN, game.getTurn());
        assertEquals(before, game.getBoard());
        assertTrue(game.getHistory().isEmpty());
    }

    @Test
    public void humanWinsByLeavingThroughItsExit() {
        Game game = new Game(TestBoards.open());
        game.humanMove(new Move('A', Direction.RIGHT, 4));
        assertTrue(game.isOver());
        assertEquals(Player.HUMAN, game.getWinner().orElseThrow());
        assertThrows(IllegalStateException.class, () -> game.machineMove(FIRST));
    }

    @Test
    public void machineCanWin() {
        Game game = new Game(TestBoards.open());
        game.humanMove(new Move('A', Direction.RIGHT, 1));
        MoveStrategy winning = options -> options.stream()
                .filter(s -> s.board().hasEscaped(Player.MACHINE)).findFirst().orElseThrow();
        game.machineMove(winning);
        assertEquals(Player.MACHINE, game.getWinner().orElseThrow());
        assertTrue(game.isOver());
    }

    @Test
    public void gameWithoutAnyLegalMoveIsAStalemate() {
        Board stuck = BoardFormat.parseText("""
                2 4
                AAdd
                eeBB
                """);
        Game game = new Game(stuck);
        assertTrue(game.isStalemate());
        assertTrue(game.isOver());
        assertTrue(game.getWinner().isEmpty());
        assertThrows(IllegalStateException.class, () -> game.humanMove(new Move('A', Direction.RIGHT, 1)));
    }

    @Test
    public void historyIsReadOnly() {
        Game game = new Game(TestBoards.small());
        assertThrows(UnsupportedOperationException.class, () -> game.getHistory().add(new Move('c', Direction.RIGHT, 1)));
    }

    @Test
    public void randomStrategyReturnsOneOfTheOptions() {
        List<Successor> options = TestBoards.small().successors();
        Successor chosen = new RandomMoveStrategy(new Random(1)).choose(options);
        assertTrue(options.contains(chosen));
        assertNotNull(new RandomMoveStrategy().choose(options));
    }

    @Test
    public void randomStrategyRefusesAnEmptyChoice() {
        assertThrows(IllegalArgumentException.class, () -> new RandomMoveStrategy().choose(List.of()));
    }

    @Test
    public void randomStrategyIsRepeatableWithTheSameSeed() {
        List<Successor> options = TestBoards.small().successors();
        Successor first = new RandomMoveStrategy(new Random(42)).choose(options);
        Successor second = new RandomMoveStrategy(new Random(42)).choose(options);
        assertEquals(first, second);
    }

    @Test
    public void randomStrategyChoosesEveryStateWithRoughlyEqualFrequency() {
        List<Successor> options = TestBoards.small().successors();
        RandomMoveStrategy strategy = new RandomMoveStrategy(new Random(7));
        Map<Move, Integer> counts = new HashMap<>();
        int rounds = 13000;
        for (int i = 0; i < rounds; i++) {
            counts.merge(strategy.choose(options).move(), 1, Integer::sum);
        }
        assertEquals(options.size(), counts.size());
        double expected = (double) rounds / options.size();
        for (int count : counts.values()) {
            assertTrue(count > expected * 0.8 && count < expected * 1.2, "count " + count);
        }
    }

    @Test
    public void aWholeGameAgainstTheRandomMachineAlwaysEnds() {
        Game game = new Game(TestBoards.open());
        RandomMoveStrategy machine = new RandomMoveStrategy(new Random(3));
        int turns = 0;
        while (!game.isOver() && turns < 1000) {
            if (game.getTurn() == Player.HUMAN) {
                game.humanMove(game.getBoard().legalMoves().get(0));
            } else {
                game.machineMove(machine);
            }
            turns++;
        }
        assertTrue(game.isOver());
    }
}
