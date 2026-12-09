package rushhour.model;

/**
 * The two players of the game, each owning one hero car.
 */
public enum Player {
    /** The human player, owner of hero car A, moves first. */
    HUMAN('A'),
    /** The machine player, owner of hero car B. */
    MACHINE('B');

    private final char heroId;

    /**
     * Creates a player.
     *
     * @param heroId identifier character of the player's hero car
     */
    Player(char heroId) {
        this.heroId = heroId;
    }

    /**
     * Returns the identifier of this player's hero car.
     *
     * @return 'A' or 'B'
     */
    public char heroId() {
        return heroId;
    }

    /**
     * Returns the other player.
     *
     * @return the opponent
     */
    public Player opponent() {
        return this == HUMAN ? MACHINE : HUMAN;
    }

    /**
     * Finds the owner of a hero car.
     *
     * @param id vehicle identifier
     * @return the player owning that hero car, or null if the id belongs to a neutral vehicle
     */
    public static Player ownerOf(char id) {
        for (Player p : values()) {
            if (p.heroId == id) {
                return p;
            }
        }
        return null;
    }
}
