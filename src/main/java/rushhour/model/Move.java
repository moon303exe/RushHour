package rushhour.model;

/**
 * A slide of one vehicle by a number of cells in one direction.
 *
 * @param vehicleId identifier of the vehicle to move
 * @param direction direction of the slide
 * @param steps number of cells, at least 1
 */
public record Move(char vehicleId, Direction direction, int steps) {

    /**
     * Validates the move.
     *
     * @throws IllegalArgumentException if steps is smaller than 1 or the direction is missing
     */
    public Move {
        if (steps < 1) {
            throw new IllegalArgumentException("A slide needs at least 1 step");
        }
        if (direction == null) {
            throw new IllegalArgumentException("Direction is required");
        }
    }

    /**
     * Describes the move for the user.
     *
     * @return text such as "A RIGHT 2"
     */
    @Override
    public String toString() {
        return vehicleId + " " + direction + " " + steps;
    }
}
