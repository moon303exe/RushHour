package rushhour.model;

/**
 * The fixed axis along which a vehicle can slide.
 */
public enum Orientation {
    /** Vehicle occupies cells of one row and slides left or right. */
    HORIZONTAL,
    /** Vehicle occupies cells of one column and slides up or down. */
    VERTICAL;

    /**
     * Parses a one-letter orientation code.
     *
     * @param text "H" or "V" (case-insensitive)
     * @return the matching orientation
     * @throws IllegalArgumentException if the text is neither H nor V
     */
    public static Orientation parse(String text) {
        if ("H".equalsIgnoreCase(text)) {
            return HORIZONTAL;
        }
        if ("V".equalsIgnoreCase(text)) {
            return VERTICAL;
        }
        throw new IllegalArgumentException("Orientation must be H or V: " + text);
    }

    /**
     * Returns the one-letter code of this orientation.
     *
     * @return "H" or "V"
     */
    public String code() {
        return this == HORIZONTAL ? "H" : "V";
    }
}
