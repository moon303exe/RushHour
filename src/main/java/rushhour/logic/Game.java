package rushhour.logic;

import rushhour.model.Board;
import rushhour.model.Move;
import rushhour.model.Player;
import rushhour.model.Successor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * One running game: the current board, whose turn it is and the move history. The human player moves first.
 */
public class Game {

    private static final Logger LOG = Logger.getLogger(Game.class.getName());

    private Board board;
    private Player turn = Player.HUMAN;
    private final List<Move> history = new ArrayList<>();

    /**
     * Starts a game from a board.
     *
     * @param board the starting position
     */
    public Game(Board board) {
        this.board = board;
        LOG.info("New game started with a " + board.getRows() + "x" + board.getCols() + " board");
    }

    /**
     * Returns the current board.
     *
     * @return the position
     */
    public Board getBoard() {
        return board;
    }

    /**
     * Returns the player who has to move next.
     *
     * @return the player on turn
     */
    public Player getTurn() {
        return turn;
    }

    /**
     * Returns the moves played so far.
     *
     * @return an unmodifiable list, oldest first
     */
    public List<Move> getHistory() {
        return Collections.unmodifiableList(history);
    }

    /**
     * Returns the winner.
     *
     * @return the player whose hero car left the board, or empty if there is none yet
     */
    public Optional<Player> getWinner() {
        return board.winner();
    }

    /**
     * Tells whether nobody can move, which ends the game without a winner.
     *
     * @return true if no legal move exists and nobody has won
     */
    public boolean isStalemate() {
        return board.winner().isEmpty() && board.legalMoves().isEmpty();
    }

    /**
     * Tells whether the game ended by a win or a stalemate.
     *
     * @return true if no more moves are played
     */
    public boolean isOver() {
        return board.winner().isPresent() || isStalemate();
    }

    /**
     * Plays the human player's move.
     *
     * @param move the slide
     * @throws IllegalStateException if it is not the human's turn or the game is over
     * @throws IllegalArgumentException if the move is illegal
     */
    public void humanMove(Move move) {
        requireTurn(Player.HUMAN);
        play(Player.HUMAN, move);
    }

    /**
     * Lets the machine play: it builds the state space of one turn and the strategy picks a state.
     *
     * @param strategy the machine's strategy
     * @return the move that was played
     * @throws IllegalStateException if it is not the machine's turn or the game is over
     */
    public Move machineMove(MoveStrategy strategy) {
        requireTurn(Player.MACHINE);
        List<Successor> options = board.successors();
        Successor chosen = strategy.choose(options);
        play(Player.MACHINE, chosen.move());
        return chosen.move();
    }

    /**
     * Checks that the game is running and the given player is on turn.
     *
     * @param player the expected player
     * @throws IllegalStateException if not
     */
    private void requireTurn(Player player) {
        if (isOver()) {
            throw new IllegalStateException("The game is over");
        }
        if (turn != player) {
            throw new IllegalStateException("It is not the turn of " + player);
        }
    }

    /**
     * Applies a move to the board, records it and passes the turn.
     *
     * @param player the player moving
     * @param move the slide
     */
    private void play(Player player, Move move) {
        board = board.apply(move);
        history.add(move);
        turn = player.opponent();
        LOG.info(player + " played " + move);
        board.winner().ifPresent(w -> LOG.info("Game over, winner: " + w));
    }
}
