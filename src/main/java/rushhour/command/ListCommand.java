package rushhour.command;

import rushhour.app.AppContext;

import java.util.List;

/**
 * LIST: prints the names of the saved boards.
 */
public class ListCommand implements Command {

    /**
     * Prints the saved names.
     *
     * @param context the application state
     */
    @Override
    public void execute(AppContext context) {
        List<String> names = context.getRepository().listNames();
        if (names.isEmpty()) {
            context.println("No saved boards yet.");
            return;
        }
        context.println("Saved boards:");
        for (String name : names) {
            context.println("  " + name);
        }
    }
}
