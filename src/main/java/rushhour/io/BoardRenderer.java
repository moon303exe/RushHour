package rushhour.io;

/**
 * Draws a character grid as text with column letters and row numbers.
 */
public final class BoardRenderer {

    /**
     * Utility class, not instantiable.
     */
    private BoardRenderer() {
    }

    /**
     * Renders a grid.
     *
     * @param grid rows of characters
     * @return multi-line text with a header of column letters and a row number in front of each row
     */
    public static String render(char[][] grid) {
        StringBuilder sb = new StringBuilder("    ");
        for (int c = 0; c < grid[0].length; c++) {
            sb.append((char) ('a' + c)).append(' ');
        }
        sb.append('\n');
        for (int r = 0; r < grid.length; r++) {
            sb.append(String.format("%2d  ", r + 1));
            for (char ch : grid[r]) {
                sb.append(ch).append(' ');
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
