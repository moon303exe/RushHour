package rushhour.model;

import java.util.ArrayList;
import java.util.List;

/**
 * An immutable vehicle: a straight strip of cells with a fixed orientation. Identifiers 'A' and 'B' are the hero
 * cars, every other identifier is a neutral obstacle.
 *
 * @param id identifier character, a letter or digit
 * @param row row of the top-left cell
 * @param col column of the top-left cell
 * @param length number of cells, 2 or 3
 * @param orientation fixed sliding axis
 */
public record Vehicle(char id, int row, int col, int length, Orientation orientation) {

    /** Shortest allowed vehicle. */
    public static final int MIN_LENGTH = 2;
    /** Longest allowed vehicle. */
    public static final int MAX_LENGTH = 3;

    /**
     * Validates the vehicle data.
     *
     * @throws IllegalArgumentException if the id, length or coordinates are invalid
     */
    public Vehicle {
        if (!Character.isLetterOrDigit(id)) {
            throw new IllegalArgumentException("Vehicle id must be a letter or digit: " + id);
        }
        if (length < MIN_LENGTH || length > MAX_LENGTH) {
            throw new IllegalArgumentException("Vehicle length must be 2 or 3: " + length);
        }
        if (row < 0 || col < 0) {
            throw new IllegalArgumentException("Negative coordinates");
        }
        if (orientation == null) {
            throw new IllegalArgumentException("Orientation is required");
        }
    }

    /**
     * Lists the cells covered by this vehicle.
     *
     * @return the cells from top-left to bottom-right
     */
    public List<Position> cells() {
        List<Position> result = new ArrayList<>();
        for (int i = 0; i < length; i++) {
            result.add(orientation == Orientation.HORIZONTAL ? new Position(row, col + i) : new Position(row + i, col));
        }
        return result;
    }

    /**
     * Returns the cell at the front of the vehicle when it moves in a direction.
     *
     * @param direction the direction of travel, must be along this vehicle's axis
     * @return the foremost cell
     */
    public Position leadingCell(Direction direction) {
        List<Position> cells = cells();
        boolean forward = direction == Direction.RIGHT || direction == Direction.DOWN;
        return forward ? cells.get(length - 1) : cells.get(0);
    }

    /**
     * Returns a copy of this vehicle slid along its axis.
     *
     * @param direction direction of the slide
     * @param steps number of cells
     * @return the moved vehicle
     * @throws IllegalArgumentException if the direction is across the vehicle's axis
     */
    public Vehicle moved(Direction direction, int steps) {
        if (direction.getOrientation() != orientation) {
            throw new IllegalArgumentException("Vehicle " + id + " cannot move " + direction);
        }
        return new Vehicle(id, row + direction.getRowDelta() * steps, col + direction.getColDelta() * steps,
                length, orientation);
    }

    /**
     * Tells whether this vehicle is a hero car.
     *
     * @return true for ids 'A' and 'B'
     */
    public boolean isHero() {
        return Player.ownerOf(id) != null;
    }
}
