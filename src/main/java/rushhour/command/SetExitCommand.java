package rushhour.command;

import rushhour.app.AppContext;
import rushhour.app.Mode;
import rushhour.model.Direction;
import rushhour.model.Player;

/**
 * EXITDIR hero direction: sets the side where a hero car leaves the board.
 */
public class SetExitCommand implements Command {

    private final Player player;
    private final Direction direction;

    /**
     * Creates the command.
     *
     * @param player owner of the hero car
     * @param direction exit side
     */
    public SetExitCommand(Player player, Direction direction) {
        this.player = player;
        this.direction = direction;
    }

    /**
     * Sets the exit in the editor.
     *
     * @param context the application state
     */
    @Override
    public void execute(AppContext context) {
        context.requireMode(Mode.EDIT);
        context.getEditor().setExit(player, direction);
        context.showBoard();
    }
}
