package rushhour;

import rushhour.io.BoardFormat;
import rushhour.model.Board;

public final class TestBoards {

    public static final String SMALL = """
            4 6
            EXIT A RIGHT
            EXIT B LEFT
            cc....
            AA..d.
            ....d.
            .BB...
            """;

    public static final String OPEN = """
            2 5
            EXIT A RIGHT
            EXIT B LEFT
            AA...
            .BB..
            """;

    private TestBoards() {
    }

    public static Board small() {
        return BoardFormat.parseText(SMALL);
    }

    public static Board open() {
        return BoardFormat.parseText(OPEN);
    }
}
