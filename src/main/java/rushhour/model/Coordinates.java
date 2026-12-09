package rushhour.model;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Converts between {@link Position} and the user-facing notation: column letter followed by row number, for
 * example "c3" is column index 2 and row index 2.
 */
public final class Coordinates {

    private static final Pattern CELL = Pattern.compile("^([a-zA-Z])(\\d{1,2})$");

    /**
     * Utility class, not instantiable.
     */
    private Coordinates() {
    }

    /**
     * Formats a position as column letter and row number.
     *
     * @param position the position
     * @return text such as "c3"
     */
    public static String format(Position position) {
        return columnLabel(position.col()) + (position.row() + 1);
    }

    /**
     * Returns the letter label of a column.
     *
     * @param col zero-based column index
     * @return the lowercase letter
     */
    public static String columnLabel(int col) {
        return String.valueOf((char) ('a' + col));
    }

    /**
     * Parses text such as "c3" into a position.
     *
     * @param text column letter followed by a row number starting at 1
     * @return the zero-based position
     * @throws IllegalArgumentException if the text is not a valid cell notation
     */
    public static Position parse(String text) {
        Matcher m = CELL.matcher(text == null ? "" : text.trim());
        if (!m.matches()) {
            throw new IllegalArgumentException("Not a cell like c3: " + text);
        }
        int row = Integer.parseInt(m.group(2));
        if (row < 1) {
            throw new IllegalArgumentException("Row numbers start at 1: " + text);
        }
        return new Position(row - 1, Character.toLowerCase(m.group(1).charAt(0)) - 'a');
    }

    /**
     * Tells whether the text looks like a cell notation.
     *
     * @param text the text to test
     * @return true for text such as "c3"
     */
    public static boolean isCell(String text) {
        return text != null && CELL.matcher(text.trim()).matches();
    }
}
