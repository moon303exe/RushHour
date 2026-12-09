package rushhour.command;

import rushhour.app.AppContext;

/**
 * HELP: lists the commands.
 */
public class HelpCommand implements Command {

    private static final String TEXT = """
            Editor commands:
              NEW <rows> <cols>                  empty board
              ADD <id> <cell> <length> <H|V>     add a vehicle, cell is its top-left cell, e.g. ADD c d4 2 V
                                                 ids A and B are the hero cars of the human and the machine
              REMOVE <id>                        remove a vehicle
              EXITDIR <A|B> <U|D|L|R>            set the exit side of a hero car
              LOADFILE <path.txt>                load a level file
              LOAD <name> / SAVE <name> / LIST   database of saved boards
              START                              start the game on this board
            Game commands:
              MOVE <id|cell> <U|D|L|R> [steps]   slide a vehicle, e.g. MOVE A R 2 or MOVE c3 down 1
              SAVE <name>                        save the current position
            Always:
              SHOW, HELP, EDIT (back to the editor), EXIT""";

    /**
     * Prints the help text.
     *
     * @param context the application state
     */
    @Override
    public void execute(AppContext context) {
        context.println(TEXT);
    }
}
