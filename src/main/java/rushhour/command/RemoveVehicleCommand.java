package rushhour.command;

import rushhour.app.AppContext;
import rushhour.app.Mode;

/**
 * REMOVE id: takes a vehicle off the editor board.
 */
public class RemoveVehicleCommand implements Command {

    private final char id;

    /**
     * Creates the command.
     *
     * @param id vehicle id
     */
    public RemoveVehicleCommand(char id) {
        this.id = id;
    }

    /**
     * Removes the vehicle from the editor.
     *
     * @param context the application state
     */
    @Override
    public void execute(AppContext context) {
        context.requireMode(Mode.EDIT);
        context.getEditor().removeVehicle(id);
        context.showBoard();
    }
}
