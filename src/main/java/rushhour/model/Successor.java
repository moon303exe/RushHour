package rushhour.model;

/**
 * A board state reachable in one turn together with the move that produces it.
 *
 * @param move the slide that was applied
 * @param board the resulting board
 */
public record Successor(Move move, Board board) {
}
