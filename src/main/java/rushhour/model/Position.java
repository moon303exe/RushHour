package rushhour.model;

/**
 * A cell of the board given by zero-based row and column.
 *
 * @param row zero-based row index, 0 is the top row
 * @param col zero-based column index, 0 is the left column
 */
public record Position(int row, int col) {

    /**
     * Returns the position reached by stepping in a direction.
     *
     * @param direction the direction
     * @param steps number of steps
     * @return the new position
     */
    public Position step(Direction direction, int steps) {
        return new Position(row + direction.getRowDelta() * steps, col + direction.getColDelta() * steps);
    }
}
