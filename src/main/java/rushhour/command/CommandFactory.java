package rushhour.command;

import rushhour.model.Coordinates;
import rushhour.model.Direction;
import rushhour.model.Orientation;
import rushhour.model.Player;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Factory design pattern: turns a line typed by the user into a {@link Command} object.
 */
public final class CommandFactory {

    private static final Pattern NEW = Pattern.compile("^NEW\\s+(\\d+)\\s+(\\d+)$", Pattern.CASE_INSENSITIVE);
    private static final Pattern ADD = Pattern.compile("^ADD\\s+(\\S)\\s+(\\S+)\\s+(\\d)\\s+([HhVv])$",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern REMOVE = Pattern.compile("^REMOVE\\s+(\\S)$", Pattern.CASE_INSENSITIVE);
    private static final Pattern EXITDIR = Pattern.compile("^EXITDIR\\s+([ABab])\\s+(\\S+)$",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern LOADFILE = Pattern.compile("^LOADFILE\\s+(.+)$", Pattern.CASE_INSENSITIVE);
    private static final Pattern NAMED = Pattern.compile("^(SAVE|LOAD)\\s+(\\S+)$", Pattern.CASE_INSENSITIVE);
    private static final Pattern MOVE = Pattern.compile("^MOVE\\s+(\\S+)\\s+(\\S+)(?:\\s+(\\d+))?$",
            Pattern.CASE_INSENSITIVE);

    /**
     * Utility class, not instantiable.
     */
    private CommandFactory() {
    }

    /**
     * Creates the command for an input line.
     *
     * @param line the text typed by the user
     * @return the command to execute
     * @throws CommandException if the line is not a known command
     * @throws IllegalArgumentException if an argument such as a cell or direction is invalid
     */
    public static Command create(String line) {
        String input = line.trim();
        String upper = input.toUpperCase(Locale.ROOT);
        switch (upper) {
            case "SHOW":
                return new ShowCommand();
            case "HELP":
                return new HelpCommand();
            case "EXIT":
            case "QUIT":
                return new ExitCommand();
            case "START":
                return new StartCommand();
            case "EDIT":
                return new EditCommand();
            case "LIST":
                return new ListCommand();
            default:
                break;
        }
        Matcher m = NEW.matcher(input);
        if (m.matches()) {
            return new NewBoardCommand(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)));
        }
        m = ADD.matcher(input);
        if (m.matches()) {
            return new rushhour.command.AddVehicleCommand(m.group(1).charAt(0), Coordinates.parse(m.group(2)),
                    Integer.parseInt(m.group(3)), Orientation.parse(m.group(4)));
        }
        m = REMOVE.matcher(input);
        if (m.matches()) {
            return new RemoveVehicleCommand(m.group(1).charAt(0));
        }
        m = EXITDIR.matcher(input);
        if (m.matches()) {
            return new SetExitCommand(Player.ownerOf(Character.toUpperCase(m.group(1).charAt(0))),
                    Direction.parse(m.group(2)));
        }
        m = LOADFILE.matcher(input);
        if (m.matches()) {
            return new LoadFileCommand(m.group(1).trim());
        }
        m = NAMED.matcher(input);
        if (m.matches()) {
            return m.group(1).equalsIgnoreCase("SAVE") ? new SaveCommand(m.group(2)) : new LoadCommand(m.group(2));
        }
        m = MOVE.matcher(input);
        if (m.matches()) {
            int steps = m.group(3) == null ? 1 : Integer.parseInt(m.group(3));
            return new MoveCommand(m.group(1), Direction.parse(m.group(2)), steps);
        }
        throw new CommandException("Unknown command: " + input + " (type HELP)");
    }
}
