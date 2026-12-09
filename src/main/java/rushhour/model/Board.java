package rushhour.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.logging.Logger;

/**
 * An immutable game position: the rectangular grid, the vehicles on it, the exit of each hero car and the hero
 * cars that already left the board. All rules about legal slides live here.
 */
public final class Board {

    /** Marker of an empty cell in the character grid. */
    public static final char EMPTY = '.';
    /** Largest allowed number of rows. */
    public static final int MAX_ROWS = 99;
    /** Largest allowed number of columns, limited by the letters a-z. */
    public static final int MAX_COLS = 26;

    private static final Logger LOG = Logger.getLogger(Board.class.getName());

    private final int rows;
    private final int cols;
    private final Map<Character, Vehicle> vehicles;
    private final Map<Player, Direction> exits;
    private final Set<Player> escaped;
    private final char[][] grid;

    /**
     * Creates and validates a board.
     *
     * @param rows number of rows, 1 to 99
     * @param cols number of columns, 1 to 26
     * @param vehicleList the vehicles on the board, including the hero cars that have not escaped
     * @param exitMap the exit direction of each player's hero car
     * @param escapedHeroes players whose hero car already left the board
     * @throws IllegalArgumentException if the data breaks a rule (size, overlap, bounds, missing hero, exit axis)
     */
    public Board(int rows, int cols, Collection<Vehicle> vehicleList, Map<Player, Direction> exitMap,
                 Set<Player> escapedHeroes) {
        if (rows < 1 || rows > MAX_ROWS || cols < 1 || cols > MAX_COLS) {
            throw new IllegalArgumentException("Board size must be 1-" + MAX_ROWS + " rows and 1-" + MAX_COLS
                    + " columns");
        }
        this.rows = rows;
        this.cols = cols;
        this.grid = emptyGrid(rows, cols);
        TreeMap<Character, Vehicle> map = new TreeMap<>();
        for (Vehicle v : vehicleList) {
            if (map.containsKey(v.id())) {
                throw new IllegalArgumentException("Duplicate vehicle id " + v.id());
            }
            for (Position p : v.cells()) {
                if (!inside(p.row(), p.col())) {
                    throw new IllegalArgumentException("Vehicle " + v.id() + " leaves the board");
                }
                if (grid[p.row()][p.col()] != EMPTY) {
                    throw new IllegalArgumentException("Vehicle " + v.id() + " overlaps vehicle "
                            + grid[p.row()][p.col()]);
                }
                grid[p.row()][p.col()] = v.id();
            }
            map.put(v.id(), v);
        }
        EnumMap<Player, Direction> exitCopy = new EnumMap<>(Player.class);
        EnumSet<Player> escapedCopy = EnumSet.noneOf(Player.class);
        escapedCopy.addAll(escapedHeroes);
        for (Player p : Player.values()) {
            Direction exit = exitMap.get(p);
            if (exit == null) {
                throw new IllegalArgumentException("Missing exit for hero " + p.heroId());
            }
            exitCopy.put(p, exit);
            Vehicle hero = map.get(p.heroId());
            if (escapedCopy.contains(p)) {
                if (hero != null) {
                    throw new IllegalArgumentException("Escaped hero " + p.heroId() + " is still on the board");
                }
            } else {
                if (hero == null) {
                    throw new IllegalArgumentException("Hero car " + p.heroId() + " is missing");
                }
                if (exit.getOrientation() != hero.orientation()) {
                    throw new IllegalArgumentException("Exit " + exit + " does not fit the axis of hero "
                            + p.heroId());
                }
            }
        }
        this.vehicles = Collections.unmodifiableMap(map);
        this.exits = Collections.unmodifiableMap(exitCopy);
        this.escaped = Collections.unmodifiableSet(escapedCopy);
    }

    /**
     * Creates a filled character grid.
     *
     * @param rows number of rows
     * @param cols number of columns
     * @return a grid of empty cell markers
     */
    private static char[][] emptyGrid(int rows, int cols) {
        char[][] g = new char[rows][cols];
        for (char[] line : g) {
            java.util.Arrays.fill(line, EMPTY);
        }
        return g;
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
     * Returns all vehicles still on the board, ordered by id.
     *
     * @return an unmodifiable collection
     */
    public Collection<Vehicle> getVehicles() {
        return vehicles.values();
    }

    /**
     * Finds a vehicle by id.
     *
     * @param id the vehicle id
     * @return the vehicle, or empty if there is none with that id on the board
     */
    public Optional<Vehicle> getVehicle(char id) {
        return Optional.ofNullable(vehicles.get(id));
    }

    /**
     * Finds the vehicle covering a cell.
     *
     * @param row zero-based row
     * @param col zero-based column
     * @return the vehicle, or empty if the cell is empty or outside the board
     */
    public Optional<Vehicle> vehicleAt(int row, int col) {
        if (!inside(row, col) || grid[row][col] == EMPTY) {
            return Optional.empty();
        }
        return Optional.of(vehicles.get(grid[row][col]));
    }

    /**
     * Returns the exit direction of a player's hero car.
     *
     * @param player the player
     * @return the direction in which the hero car leaves the board
     */
    public Direction getExit(Player player) {
        return exits.get(player);
    }

    /**
     * Returns the exit directions of both players.
     *
     * @return an unmodifiable map
     */
    public Map<Player, Direction> getExits() {
        return exits;
    }

    /**
     * Tells whether a player's hero car already left the board.
     *
     * @param player the player
     * @return true if the hero car escaped
     */
    public boolean hasEscaped(Player player) {
        return escaped.contains(player);
    }

    /**
     * Returns the players whose hero car escaped.
     *
     * @return an unmodifiable set
     */
    public Set<Player> getEscaped() {
        return escaped;
    }

    /**
     * Determines the winner of this position.
     *
     * @return the player whose hero car escaped, or empty if the game goes on
     */
    public Optional<Player> winner() {
        for (Player p : Player.values()) {
            if (escaped.contains(p)) {
                return Optional.of(p);
            }
        }
        return Optional.empty();
    }

    /**
     * Returns a copy of the character grid, one character per cell.
     *
     * @return rows of vehicle ids and {@link #EMPTY} markers
     */
    public char[][] toGrid() {
        char[][] copy = new char[rows][];
        for (int r = 0; r < rows; r++) {
            copy[r] = grid[r].clone();
        }
        return copy;
    }

    /**
     * Tells whether a cell is inside the board.
     *
     * @param row zero-based row
     * @param col zero-based column
     * @return true if inside
     */
    private boolean inside(int row, int col) {
        return row >= 0 && row < rows && col >= 0 && col < cols;
    }

    /**
     * Counts the empty cells in front of a vehicle until a blocker or the border.
     *
     * @param vehicle the vehicle
     * @param direction the direction of travel
     * @return number of cells the vehicle can slide without leaving the board
     */
    public int freeCells(Vehicle vehicle, Direction direction) {
        Position lead = vehicle.leadingCell(direction);
        int count = 0;
        int r = lead.row() + direction.getRowDelta();
        int c = lead.col() + direction.getColDelta();
        while (inside(r, c) && grid[r][c] == EMPTY) {
            count++;
            r += direction.getRowDelta();
            c += direction.getColDelta();
        }
        return count;
    }

    /**
     * Tells whether a vehicle sliding in a direction would leave through its exit, given the free cells ahead.
     *
     * @param vehicle the vehicle
     * @param direction the direction of travel
     * @return true if the vehicle is a hero car, the direction is its exit and nothing blocks the way to the border
     */
    public boolean canExit(Vehicle vehicle, Direction direction) {
        Player owner = Player.ownerOf(vehicle.id());
        if (owner == null || exits.get(owner) != direction || escaped.contains(owner)) {
            return false;
        }
        int free = freeCells(vehicle, direction);
        Position lead = vehicle.leadingCell(direction);
        return !inside(lead.row() + direction.getRowDelta() * (free + 1),
                lead.col() + direction.getColDelta() * (free + 1));
    }

    /**
     * Lists every legal slide of every vehicle. A slide inside the board has 1 to {@code freeCells} steps; a hero
     * car in front of its open exit has one extra slide of {@code freeCells + 1} steps that takes it out.
     *
     * @return all legal moves
     */
    public List<Move> legalMoves() {
        List<Move> result = new ArrayList<>();
        for (Vehicle v : vehicles.values()) {
            for (Direction d : Direction.along(v.orientation())) {
                int free = freeCells(v, d);
                for (int steps = 1; steps <= free; steps++) {
                    result.add(new Move(v.id(), d, steps));
                }
                if (canExit(v, d)) {
                    result.add(new Move(v.id(), d, free + 1));
                }
            }
        }
        return result;
    }

    /**
     * Applies a move and returns the new board; this board is not changed. A slide longer than the free cells is
     * accepted only if it takes a hero car out through its own exit.
     *
     * @param move the slide to perform
     * @return the resulting board
     * @throws IllegalArgumentException if the vehicle does not exist, moves across its axis, or the path is blocked
     */
    public Board apply(Move move) {
        Vehicle v = vehicles.get(move.vehicleId());
        if (v == null) {
            throw new IllegalArgumentException("There is no vehicle " + move.vehicleId() + " on the board");
        }
        if (move.direction().getOrientation() != v.orientation()) {
            throw new IllegalArgumentException("Vehicle " + v.id() + " is " + v.orientation()
                    + " and cannot move " + move.direction());
        }
        int free = freeCells(v, move.direction());
        List<Vehicle> next = new ArrayList<>(vehicles.values());
        Set<Player> nextEscaped = EnumSet.noneOf(Player.class);
        nextEscaped.addAll(escaped);
        if (move.steps() <= free) {
            next.replaceAll(x -> x.id() == v.id() ? v.moved(move.direction(), move.steps()) : x);
        } else if (canExit(v, move.direction())) {
            next.remove(v);
            nextEscaped.add(Player.ownerOf(v.id()));
            LOG.info("Hero car " + v.id() + " leaves the board");
        } else {
            throw new IllegalArgumentException("Vehicle " + v.id() + " can slide " + move.direction()
                    + " at most " + free + " cells");
        }
        return new Board(rows, cols, next, exits, nextEscaped);
    }

    /**
     * Generates the state space of one turn: every distinct board reachable by one legal move.
     *
     * @return the successors, each with the move that leads to it, without duplicate boards
     */
    public List<Successor> successors() {
        Map<Board, Move> distinct = new LinkedHashMap<>();
        for (Move m : legalMoves()) {
            distinct.putIfAbsent(apply(m), m);
        }
        List<Successor> result = new ArrayList<>();
        distinct.forEach((board, move) -> result.add(new Successor(move, board)));
        return result;
    }

    /**
     * Compares boards by size, vehicles, exits and escaped heroes.
     *
     * @param o the other object
     * @return true if both boards describe the same position
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Board other)) {
            return false;
        }
        return rows == other.rows && cols == other.cols && vehicles.equals(other.vehicles)
                && exits.equals(other.exits) && escaped.equals(other.escaped);
    }

    /**
     * Returns a hash consistent with {@link #equals(Object)}.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return java.util.Objects.hash(rows, cols, vehicles, exits, escaped);
    }
}
