package rushhour.command;

import rushhour.app.AppContext;
import rushhour.app.Mode;
import rushhour.logic.Game;

/**
 * START: begins a game on the editor board. The human plays hero car A and moves first.
 */
public class StartCommand implements Command {

    /**
     * Builds the board, validates it and switches to play mode.
     *
     * @param context the application state
     */
    @Override
    public void execute(AppContext context) {
        context.requireMode(Mode.EDIT);
        context.setGame(new Game(context.getEditor().toBoard()));
        context.setMode(Mode.PLAY);
        context.println("Game started. You are hero A, exit "
                + context.getGame().getBoard().getExit(rushhour.model.Player.HUMAN)
                + ". The machine is hero B, exit "
                + context.getGame().getBoard().getExit(rushhour.model.Player.MACHINE) + ". You move first.");
        context.showBoard();
    }
}
