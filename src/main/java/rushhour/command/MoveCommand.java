package rushhour.command;

import rushhour.app.AppContext;
import rushhour.app.Mode;
import rushhour.logic.Game;
import rushhour.model.Board;
import rushhour.model.Coordinates;
import rushhour.model.Direction;
import rushhour.model.Move;
import rushhour.model.Position;
import rushhour.model.Vehicle;

/**
 * MOVE target direction [steps]: the human slides a vehicle, then the machine answers.
 */
public class MoveCommand implements Command {

    private final String target;
    private final Direction direction;
    private final int steps;

    /**
     * Creates the command.
     *
     * @param target a vehicle id such as A, or a cell such as c3 covered by the vehicle
     * @param direction direction of the slide
     * @param steps number of cells
     */
    public MoveCommand(String target, Direction direction, int steps) {
        this.target = target;
        this.direction = direction;
        this.steps = steps;
    }

    /**
     * Plays the human move and the machine answer, and announces the result.
     *
     * @param context the application state
     */
    @Override
    public void execute(AppContext context) {
        context.requireMode(Mode.PLAY);
        Game game = context.getGame();
        Move move = new Move(resolve(game.getBoard()).id(), direction, steps);
        game.humanMove(move);
        context.println("You played: " + move);
        context.showBoard();
        if (!announceEnd(context, game)) {
            Move answer = game.machineMove(context.getStrategy());
            context.println("Machine played: " + answer);
            context.showBoard();
            announceEnd(context, game);
        }
    }

    /**
     * Finds the vehicle the target text refers to.
     *
     * @param board the current board
     * @return the vehicle
     * @throws IllegalArgumentException if the target names no vehicle
     */
    private Vehicle resolve(Board board) {
        if (Coordinates.isCell(target)) {
            Position p = Coordinates.parse(target);
            return board.vehicleAt(p.row(), p.col())
                    .orElseThrow(() -> new IllegalArgumentException("Cell " + target + " is empty"));
        }
        if (target.length() == 1) {
            char id = target.charAt(0);
            return board.getVehicle(id).or(() -> board.getVehicle(Character.toUpperCase(id)))
                    .orElseThrow(() -> new IllegalArgumentException("There is no vehicle " + target));
        }
        throw new IllegalArgumentException("Use a vehicle id like A or a cell like c3: " + target);
    }

    /**
     * Prints the result when the game is over and returns to the editor.
     *
     * @param context the application state
     * @param game the game
     * @return true if the game ended
     */
    private boolean announceEnd(AppContext context, Game game) {
        if (!game.isOver()) {
            return false;
        }
        game.getWinner().ifPresentOrElse(
                w -> context.println(w == rushhour.model.Player.HUMAN
                        ? "Hero A left the board: YOU WIN!" : "Hero B left the board: THE MACHINE WINS!"),
                () -> context.println("Nobody can move: the game ends without a winner."));
        context.setGame(null);
        context.setMode(Mode.EDIT);
        context.println("Back in the editor with the starting board.");
        return true;
    }
}
