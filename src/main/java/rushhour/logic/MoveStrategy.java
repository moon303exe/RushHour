package rushhour.logic;

import rushhour.model.Successor;

import java.util.List;

/**
 * Strategy of the machine player: decides which reachable state to play.
 */
public interface MoveStrategy {

    /**
     * Chooses one of the states reachable in one turn.
     *
     * @param options all reachable states, never empty
     * @return the chosen state
     */
    Successor choose(List<Successor> options);
}
