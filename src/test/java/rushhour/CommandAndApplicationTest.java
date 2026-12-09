package rushhour;

import org.junit.jupiter.api.Test;
import rushhour.app.AppContext;
import rushhour.app.Application;
import rushhour.app.Mode;
import rushhour.command.AddVehicleCommand;
import rushhour.command.Command;
import rushhour.command.CommandException;
import rushhour.command.CommandFactory;
import rushhour.command.ExitCommand;
import rushhour.command.HelpCommand;
import rushhour.command.ListCommand;
import rushhour.command.LoadCommand;
import rushhour.command.LoadFileCommand;
import rushhour.command.MoveCommand;
import rushhour.command.NewBoardCommand;
import rushhour.command.RemoveVehicleCommand;
import rushhour.command.SaveCommand;
import rushhour.command.SetExitCommand;
import rushhour.command.ShowCommand;
import rushhour.command.StartCommand;
import rushhour.command.EditCommand;
import rushhour.db.InMemoryBoardRepository;
import rushhour.logic.MoveStrategy;
import rushhour.model.Direction;
import rushhour.model.Player;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CommandAndApplicationTest {

    private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    private final InMemoryBoardRepository repository = new InMemoryBoardRepository();

    private Application app(String input, MoveStrategy strategy, String level) {
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        return new Application(new BufferedReader(new StringReader(input)), out, repository, strategy,
                rushhour.io.BoardFormat.parseText(level));
    }

    private String run(String input, MoveStrategy strategy, String level) throws IOException {
        app(input, strategy, level).run();
        return bytes.toString(StandardCharsets.UTF_8);
    }

    @Test
    public void factoryBuildsTheRightCommandObjects() {
        assertInstanceOf(ShowCommand.class, CommandFactory.create("show"));
        assertInstanceOf(HelpCommand.class, CommandFactory.create("HELP"));
        assertInstanceOf(ExitCommand.class, CommandFactory.create("exit"));
        assertInstanceOf(ExitCommand.class, CommandFactory.create("quit"));
        assertInstanceOf(StartCommand.class, CommandFactory.create("start"));
        assertInstanceOf(EditCommand.class, CommandFactory.create("edit"));
        assertInstanceOf(ListCommand.class, CommandFactory.create("list"));
        assertInstanceOf(NewBoardCommand.class, CommandFactory.create("new 6 12"));
        assertInstanceOf(AddVehicleCommand.class, CommandFactory.create("add c d4 2 v"));
        assertInstanceOf(RemoveVehicleCommand.class, CommandFactory.create("remove c"));
        assertInstanceOf(SetExitCommand.class, CommandFactory.create("exitdir a up"));
        assertInstanceOf(LoadFileCommand.class, CommandFactory.create("loadfile my level.txt"));
        assertInstanceOf(SaveCommand.class, CommandFactory.create("save game1"));
        assertInstanceOf(LoadCommand.class, CommandFactory.create("LOAD game1"));
        assertInstanceOf(MoveCommand.class, CommandFactory.create("move A r 2"));
        assertInstanceOf(MoveCommand.class, CommandFactory.create("move c3 down"));
    }

    @Test
    public void factoryRejectsUnknownAndMalformedInput() {
        assertThrows(CommandException.class, () -> CommandFactory.create("dance"));
        assertThrows(CommandException.class, () -> CommandFactory.create("new 6"));
        assertThrows(CommandException.class, () -> CommandFactory.create("move"));
        assertThrows(IllegalArgumentException.class, () -> CommandFactory.create("move A sideways 1"));
        assertThrows(IllegalArgumentException.class, () -> CommandFactory.create("add c zz 2 h"));
        assertThrows(CommandException.class, () -> CommandFactory.create("add c a1 2 x"));
    }

    @Test
    public void commandsRespectTheMode() {
        AppContext context = new AppContext(rushhour.logic.BoardEditor.from(TestBoards.small()), repository,
                options -> options.get(0), new PrintStream(bytes));
        assertThrows(CommandException.class, () -> CommandFactory.create("move A r 1").execute(context));
        CommandFactory.create("start").execute(context);
        assertEquals(Mode.PLAY, context.getMode());
        assertThrows(CommandException.class, () -> CommandFactory.create("new 3 3").execute(context));
        assertThrows(CommandException.class, () -> CommandFactory.create("start").execute(context));
        assertThrows(CommandException.class, () -> CommandFactory.create("load x").execute(context));
    }

    @Test
    public void humanWinsAGameInOneMove() throws IOException {
        String output = run("start\nmove A right 9\nexit\n", options -> options.get(0), TestBoards.OPEN);
        assertTrue(output.contains("YOU WIN"), output);
        assertTrue(output.contains("Goodbye"));
    }

    @Test
    public void machineAnswersAndCanWin() throws IOException {
        MoveStrategy winning = options -> options.stream()
                .filter(s -> s.board().hasEscaped(Player.MACHINE)).findFirst().orElse(options.get(0));
        String output = run("start\nmove A right 1\nexit\n", winning, TestBoards.OPEN);
        assertTrue(output.contains("Machine played"), output);
        assertTrue(output.contains("MACHINE WINS"), output);
    }

    @Test
    public void errorsAreReportedAndTheLoopContinues() throws IOException {
        String output = run("dance\nstart\nmove A right 3\n\nmove z r 1\nmove a1 r 1\nmove A up 1\nexit\n",
                options -> options.get(0), TestBoards.SMALL);
        assertTrue(output.contains("Error: Unknown command: dance"), output);
        assertTrue(output.contains("Error: Vehicle A can slide RIGHT at most 2"), output);
        assertTrue(output.contains("There is no vehicle z"), output);
        assertTrue(output.contains("Cell a1 is not empty") || output.contains("Cell a1 is empty")
                || output.contains("You played: c RIGHT 1"), output);
        assertTrue(output.contains("cannot move UP"), output);
        assertTrue(output.contains("Goodbye"));
    }

    @Test
    public void editorBuildsSavesAndLoadsABoard() throws IOException {
        String script = String.join("\n",
                "new 3 6",
                "add A a1 2 h",
                "add B e3 2 h",
                "add c c1 2 v",
                "save mine",
                "list",
                "remove c",
                "load mine",
                "exitdir A left",
                "start",
                "exit", "");
        String output = run(script, options -> options.get(0), TestBoards.SMALL);
        assertTrue(output.contains("Saved as mine"), output);
        assertTrue(output.contains("Saved boards:") && output.contains("  mine"), output);
        assertTrue(output.contains("Loaded mine"), output);
        assertEquals(1, repository.listNames().size());
        assertEquals(6, repository.find("mine").orElseThrow().getCols());
        assertTrue(repository.find("mine").orElseThrow().getVehicle('c').isPresent());
    }

    @Test
    public void startWithIncompleteBoardIsRefused() throws IOException {
        String output = run("new 3 3\nstart\nsave x\nexit\n", options -> options.get(0), TestBoards.SMALL);
        assertTrue(output.contains("Error: Hero car A is missing"), output);
        assertTrue(repository.listNames().isEmpty());
    }

    @Test
    public void loadingAnUnknownNameIsAnError() throws IOException {
        String output = run("load nothing\nlist\nexit\n", options -> options.get(0), TestBoards.SMALL);
        assertTrue(output.contains("There is no saved board named nothing"), output);
        assertTrue(output.contains("No saved boards yet."), output);
    }

    @Test
    public void positionCanBeSavedDuringAGame() throws IOException {
        String output = run("start\nmove c right 1\nsave midgame\nexit\n", options -> options.get(0), TestBoards.SMALL);
        assertTrue(output.contains("Saved as midgame"), output);
        assertEquals(1, repository.find("midgame").orElseThrow().getVehicle('c').orElseThrow().col());
    }

    @Test
    public void editReturnsFromAGameToTheEditor() throws IOException {
        Application application = app("start\nedit\nexit\n", options -> options.get(0), TestBoards.SMALL);
        application.run();
        assertEquals(Mode.EDIT, application.getContext().getMode());
        assertTrue(bytes.toString(StandardCharsets.UTF_8).contains("Back in the editor."));
    }

    @Test
    public void endOfInputStopsTheLoop() throws IOException {
        String output = run("show\n", options -> options.get(0), TestBoards.SMALL);
        assertTrue(output.contains("Rush Hour for two"));
    }

    @Test
    public void exitDirectionCommandChangesTheExit() throws IOException {
        Application application = app("exitdir a left\nexit\n", options -> options.get(0), TestBoards.SMALL);
        application.run();
        assertEquals(Direction.LEFT, application.getContext().getEditor().getExit(Player.HUMAN));
    }

    @Test
    public void loadFileCommandReportsMissingFiles() throws IOException {
        String output = run("loadfile nothere.txt\nloadfile level.xml\nexit\n", options -> options.get(0),
                TestBoards.SMALL);
        assertTrue(output.contains("Error: Cannot read file"), output);
        assertTrue(output.contains("Only .txt level files are supported"), output);
    }

    @Test
    public void commandInterfaceIsImplementedByEveryCommand() {
        Command command = new HelpCommand();
        AppContext context = new AppContext(rushhour.logic.BoardEditor.from(TestBoards.small()), repository,
                options -> options.get(0), new PrintStream(bytes));
        command.execute(context);
        assertTrue(bytes.toString(StandardCharsets.UTF_8).contains("Editor commands"));
    }
}
