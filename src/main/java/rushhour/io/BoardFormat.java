package rushhour.io;

import rushhour.model.Board;
import rushhour.model.Direction;
import rushhour.model.Orientation;
import rushhour.model.Player;
import rushhour.model.Position;
import rushhour.model.Vehicle;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The text format of a level, used by level files and by the database.
 * <pre>
 * 6 12
 * EXIT A RIGHT
 * EXIT B LEFT
 * ..ff..jj....
 * (one line of M characters for each of the N rows, '.' is an empty cell)
 * </pre>
 * Every other character is a vehicle id; the cells with the same id must form one straight strip of 2 or 3 cells.
 * The EXIT lines are optional, the defaults are A RIGHT and B LEFT.
 */
public final class BoardFormat {

    /**
     * Utility class, not instantiable.
     */
    private BoardFormat() {
    }

    /**
     * Converts a board to level text.
     *
     * @param board the board, no hero car may have escaped
     * @return the level text with a trailing newline
     * @throws IllegalStateException if a hero car already left the board
     */
    public static String toText(Board board) {
        if (!board.getEscaped().isEmpty()) {
            throw new IllegalStateException("A finished board cannot be written as a level");
        }
        StringBuilder sb = new StringBuilder();
        sb.append(board.getRows()).append(' ').append(board.getCols()).append('\n');
        for (Player p : Player.values()) {
            sb.append("EXIT ").append(p.heroId()).append(' ').append(board.getExit(p)).append('\n');
        }
        for (char[] line : board.toGrid()) {
            sb.append(new String(line)).append('\n');
        }
        return sb.toString();
    }

    /**
     * Parses level text.
     *
     * @param text the whole level text
     * @return the board
     * @throws LevelFormatException if the text is not a valid level
     */
    public static Board parseText(String text) {
        return parse(List.of(text.split("\\R")));
    }

    /**
     * Parses the lines of a level.
     *
     * @param lines the lines; blank lines and lines starting with # are ignored
     * @return the board
     * @throws LevelFormatException if the lines are not a valid level
     */
    public static Board parse(List<String> lines) {
        List<String> content = new ArrayList<>();
        for (String line : lines) {
            String t = line.stripTrailing();
            if (!t.isBlank() && !t.startsWith("#")) {
                content.add(t);
            }
        }
        if (content.isEmpty()) {
            throw new LevelFormatException("The level is empty");
        }
        String[] dims = content.get(0).trim().split("\\s+");
        if (dims.length != 2) {
            throw new LevelFormatException("The first line must be: rows columns");
        }
        int rows;
        int cols;
        try {
            rows = Integer.parseInt(dims[0]);
            cols = Integer.parseInt(dims[1]);
        } catch (NumberFormatException e) {
            throw new LevelFormatException("Rows and columns must be numbers", e);
        }
        Map<Player, Direction> exits = new EnumMap<>(Player.class);
        exits.put(Player.HUMAN, Direction.RIGHT);
        exits.put(Player.MACHINE, Direction.LEFT);
        int index = 1;
        while (index < content.size() && content.get(index).trim().toUpperCase().startsWith("EXIT")) {
            parseExit(content.get(index), exits);
            index++;
        }
        List<String> gridLines = content.subList(index, content.size());
        if (gridLines.size() != rows) {
            throw new LevelFormatException("Expected " + rows + " board lines but found " + gridLines.size());
        }
        Map<Character, List<Position>> cells = new LinkedHashMap<>();
        for (int r = 0; r < rows; r++) {
            String line = gridLines.get(r).trim();
            if (line.length() != cols) {
                throw new LevelFormatException("Board line " + (r + 1) + " must have " + cols + " characters");
            }
            for (int c = 0; c < cols; c++) {
                char ch = line.charAt(c);
                if (ch != Board.EMPTY) {
                    cells.computeIfAbsent(ch, k -> new ArrayList<>()).add(new Position(r, c));
                }
            }
        }
        List<Vehicle> vehicles = new ArrayList<>();
        for (Map.Entry<Character, List<Position>> e : cells.entrySet()) {
            vehicles.add(toVehicle(e.getKey(), e.getValue()));
        }
        try {
            return new Board(rows, cols, vehicles, exits, EnumSet.noneOf(Player.class));
        } catch (IllegalArgumentException e) {
            throw new LevelFormatException(e.getMessage(), e);
        }
    }

    /**
     * Reads one EXIT line into the exit map.
     *
     * @param line a line such as "EXIT A RIGHT"
     * @param exits the map to fill
     * @throws LevelFormatException if the line is malformed
     */
    private static void parseExit(String line, Map<Player, Direction> exits) {
        String[] parts = line.trim().split("\\s+");
        if (parts.length != 3 || parts[1].length() != 1) {
            throw new LevelFormatException("Bad exit line: " + line);
        }
        Player player = Player.ownerOf(Character.toUpperCase(parts[1].charAt(0)));
        if (player == null) {
            throw new LevelFormatException("Exit must belong to hero A or B: " + line);
        }
        try {
            exits.put(player, Direction.parse(parts[2]));
        } catch (IllegalArgumentException e) {
            throw new LevelFormatException("Bad exit direction: " + line, e);
        }
    }

    /**
     * Builds a vehicle from the cells carrying one id.
     *
     * @param id the vehicle id
     * @param cells the cells in row-major order
     * @return the vehicle
     * @throws LevelFormatException if the cells are not one straight strip of 2 or 3 cells
     */
    private static Vehicle toVehicle(char id, List<Position> cells) {
        Position first = cells.get(0);
        int length = cells.size();
        boolean sameRow = cells.stream().allMatch(p -> p.row() == first.row());
        boolean sameCol = cells.stream().allMatch(p -> p.col() == first.col());
        Orientation orientation;
        if (sameRow) {
            orientation = Orientation.HORIZONTAL;
        } else if (sameCol) {
            orientation = Orientation.VERTICAL;
        } else {
            throw new LevelFormatException("Vehicle " + id + " is not a straight strip");
        }
        for (int i = 0; i < length; i++) {
            Position expected = orientation == Orientation.HORIZONTAL
                    ? new Position(first.row(), first.col() + i) : new Position(first.row() + i, first.col());
            if (!cells.get(i).equals(expected)) {
                throw new LevelFormatException("Vehicle " + id + " has gaps");
            }
        }
        try {
            return new Vehicle(id, first.row(), first.col(), length, orientation);
        } catch (IllegalArgumentException e) {
            throw new LevelFormatException(e.getMessage(), e);
        }
    }
}
