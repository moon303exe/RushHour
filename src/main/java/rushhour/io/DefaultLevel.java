package rushhour.io;

import rushhour.model.Board;

/**
 * The hardcoded level used when no level file is given.
 */
public final class DefaultLevel {

    private static final String TEXT = """
            6 12
            EXIT A RIGHT
            EXIT B LEFT
            ..ff..jj....
            kk..l.m..n.o
            AA.pl.m..n.o
            ...p.sm...BB
            .rr..s..tt..
            ......uu....
            """;

    /**
     * Utility class, not instantiable.
     */
    private DefaultLevel() {
    }

    /**
     * Creates the default board.
     *
     * @return a 6 x 12 board where hero A exits to the right and hero B to the left
     */
    public static Board create() {
        return BoardFormat.parseText(TEXT);
    }
}
