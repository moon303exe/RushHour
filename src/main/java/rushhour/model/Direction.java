package rushhour.model;

import java.util.List;
import java.util.Locale;

/**
 * One of the four sliding directions on the board. Row 0 is the top row, column 0 is the left column.
 */
public enum Direction {
    /** Towards smaller row numbers. */
    UP(-1, 0, Orientation.VERTICAL),
    /** Towards larger row numbers. */
    DOWN(1, 0, Orientation.VERTICAL),
    /** Towards smaller column numbers. */
    LEFT(0, -1, Orientation.HORIZONTAL),
    /** Towards larger column numbers. */
    RIGHT(0, 1, Orientation.HORIZONTAL);

    private final int rowDelta;
    private final int colDelta;
    private final Orientation orientation;

    /**
     * Creates a direction.
     *
     * @param rowDelta row change of one step
     * @param colDelta column change of one step
     * @param orientation axis of this direction
     */
    Direction(int rowDelta, int colDelta, Orientation orientation) {
        this.rowDelta = rowDelta;
        this.colDelta = colDelta;
        this.orientation = orientation;
    }

    /**
     * Returns the row change of one step.
     *
     * @return -1, 0 or 1
     */
    public int getRowDelta() {
        return rowDelta;
    }

    /**
     * Returns the column change of one step.
     *
     * @return -1, 0 or 1
     */
    public int getColDelta() {
        return colDelta;
    }

    /**
     * Returns the axis of this direction.
     *
     * @return the orientation of vehicles that can move this way
     */
    public Orientation getOrientation() {
        return orientation;
    }

    /**
     * Returns the opposite direction.
     *
     * @return the direction pointing the other way
     */
    public Direction opposite() {
        return switch (this) {
            case UP -> DOWN;
            case DOWN -> UP;
            case LEFT -> RIGHT;
            case RIGHT -> LEFT;
        };
    }

    /**
     * Returns the two directions along the given axis.
     *
     * @param orientation the axis
     * @return a list with the two directions
     */
    public static List<Direction> along(Orientation orientation) {
        return orientation == Orientation.HORIZONTAL ? List.of(LEFT, RIGHT) : List.of(UP, DOWN);
    }

    /**
     * Parses a direction from a short or long name.
     *
     * @param text U, D, L, R, UP, DOWN, LEFT or RIGHT (case-insensitive)
     * @return the matching direction
     * @throws IllegalArgumentException if the text is not a direction
     */
    public static Direction parse(String text) {
        String t = text == null ? "" : text.trim().toUpperCase(Locale.ROOT);
        return switch (t) {
            case "U", "UP" -> UP;
            case "D", "DOWN" -> DOWN;
            case "L", "LEFT" -> LEFT;
            case "R", "RIGHT" -> RIGHT;
            default -> throw new IllegalArgumentException("Unknown direction: " + text);
        };
    }
}
