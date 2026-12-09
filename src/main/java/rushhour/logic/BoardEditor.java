package rushhour.logic;

import rushhour.model.Board;
import rushhour.model.Direction;
import rushhour.model.Player;
import rushhour.model.Position;
import rushhour.model.Vehicle;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Logger;

/**
 * The mutable board used while editing. It accepts only vehicles that fit and do not overlap, and builds an
 * immutable {@link Board} once the level is complete.
 */
public class BoardEditor {

    private static final Logger LOG = Logger.getLogger(BoardEditor.class.getName());

    private final int rows;
    private final int cols;
    private final Map<Character, Vehicle> vehicles = new LinkedHashMap<>();
    private final Map<Player, Direction> exits = new EnumMap<>(Player.class);

    /**
     * Creates an empty editor board with the default exits: hero A to the right, hero B to the left.
     *
     * @param rows number of rows
     * @param cols number of columns
     * @throws IllegalArgumentException if the size is outside the allowed range
     */
    public BoardEditor(int rows, int cols) {
        if (rows < 1 || rows > Board.MAX_ROWS || cols < 1 || cols > Board.MAX_COLS) {
            throw new IllegalArgumentException("Board size must be 1-" + Board.MAX_ROWS + " rows and 1-"
                    + Board.MAX_COLS + " columns");
        }
        this.rows = rows;
        this.cols = cols;
        exits.put(Player.HUMAN, Direction.RIGHT);
        exits.put(Player.MACHINE, Direction.LEFT);
        LOG.info("Editor created with " + rows + "x" + cols + " empty board");
    }

    /**
     * Creates an editor holding the content of an existing board.
     *
     * @param board the board to edit
     * @return the editor
     */
    public static BoardEditor from(Board board) {
        BoardEditor editor = new BoardEditor(board.getRows(), board.getCols());
        for (Vehicle v : board.getVehicles()) {
            editor.vehicles.put(v.id(), v);
        }
        for (Player p : Player.values()) {
            editor.exits.put(p, board.getExit(p));
        }
        return editor;
    }

    /**
     * Returns the number of rows.
     *
     * @return the row count
     */
    public int getRows() {
        return rows;
    }

    /**
     * Returns the number of columns.
     *
     * @return the column count
     */
    public int getCols() {
        return cols;
    }

    /**
     * Returns the exit direction of a hero car.
     *
     * @param player the owner of the hero car
     * @return the exit direction
     */
    public Direction getExit(Player player) {
        return exits.get(player);
    }

    /**
     * Adds a vehicle.
     *
     * @param vehicle the vehicle to add
     * @throws IllegalArgumentException if the id is used, the vehicle leaves the board or overlaps another one
     */
    public void addVehicle(Vehicle vehicle) {
        if (vehicles.containsKey(vehicle.id())) {
            throw new IllegalArgumentException("Vehicle " + vehicle.id() + " already exists");
        }
        for (Position p : vehicle.cells()) {
            if (p.row() >= rows || p.col() >= cols) {
                throw new IllegalArgumentException("Vehicle " + vehicle.id() + " leaves the board");
            }
            for (Vehicle other : vehicles.values()) {
                if (other.cells().contains(p)) {
                    throw new IllegalArgumentException("Vehicle " + vehicle.id() + " overlaps vehicle "
                            + other.id());
                }
            }
        }
        vehicles.put(vehicle.id(), vehicle);
        LOG.info("Vehicle " + vehicle.id() + " added");
    }

    /**
     * Removes a vehicle.
     *
     * @param id the vehicle id
     * @throws IllegalArgumentException if there is no such vehicle
     */
    public void removeVehicle(char id) {
        if (vehicles.remove(id) == null) {
            throw new IllegalArgumentException("There is no vehicle " + id);
        }
        LOG.info("Vehicle " + id + " removed");
    }

    /**
     * Sets the exit of a hero car.
     *
     * @param player the owner of the hero car
     * @param direction the direction in which the hero car leaves the board
     */
    public void setExit(Player player, Direction direction) {
        exits.put(player, direction);
        LOG.info("Exit of hero " + player.heroId() + " set to " + direction);
    }

    /**
     * Builds the immutable board.
     *
     * @return the board
     * @throws IllegalArgumentException if the level is incomplete or inconsistent, for example a hero car is
     *         missing or its exit does not fit its axis
     */
    public Board toBoard() {
        return new Board(rows, cols, new ArrayList<>(vehicles.values()), exits, EnumSet.noneOf(Player.class));
    }

    /**
     * Returns the editor content as a character grid, also for incomplete boards.
     *
     * @return rows of vehicle ids and empty cell markers
     */
    public char[][] toGrid() {
        char[][] grid = new char[rows][cols];
        for (char[] line : grid) {
            java.util.Arrays.fill(line, Board.EMPTY);
        }
        for (Vehicle v : vehicles.values()) {
            for (Position p : v.cells()) {
                grid[p.row()][p.col()] = v.id();
            }
        }
        return grid;
    }
}
