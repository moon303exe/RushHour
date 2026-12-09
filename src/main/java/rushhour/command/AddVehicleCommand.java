package rushhour.command;

import rushhour.app.AppContext;
import rushhour.app.Mode;
import rushhour.model.Orientation;
import rushhour.model.Position;
import rushhour.model.Vehicle;

/**
 * ADD id cell length orientation: puts a vehicle on the editor board.
 */
public class AddVehicleCommand implements Command {

    private final char id;
    private final Position topLeft;
    private final int length;
    private final Orientation orientation;

    /**
     * Creates the command.
     *
     * @param id vehicle id
     * @param topLeft top-left cell of the vehicle
     * @param length 2 or 3
     * @param orientation horizontal or vertical
     */
    public AddVehicleCommand(char id, Position topLeft, int length, Orientation orientation) {
        this.id = id;
        this.topLeft = topLeft;
        this.length = length;
        this.orientation = orientation;
    }

    /**
     * Adds the vehicle to the editor.
     *
     * @param context the application state
     */
    @Override
    public void execute(AppContext context) {
        context.requireMode(Mode.EDIT);
        context.getEditor().addVehicle(new Vehicle(id, topLeft.row(), topLeft.col(), length, orientation));
        context.showBoard();
    }
}
