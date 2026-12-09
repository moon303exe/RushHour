package rushhour.logic;

import rushhour.model.Successor;

import java.util.List;
import java.util.Random;
import java.util.logging.Logger;

/**
 * Machine strategy that picks one reachable state with uniform probability.
 */
public class RandomMoveStrategy implements MoveStrategy {

    private static final Logger LOG = Logger.getLogger(RandomMoveStrategy.class.getName());

    private final Random random;

    /**
     * Creates a strategy with its own random generator.
     */
    public RandomMoveStrategy() {
        this(new Random());
    }

    /**
     * Creates a strategy with a given random generator, useful for repeatable tests.
     *
     * @param random the source of randomness
     */
    public RandomMoveStrategy(Random random) {
        this.random = random;
    }

    /**
     * Picks one option uniformly at random.
     *
     * @param options all reachable states, never empty
     * @return the chosen state
     * @throws IllegalArgumentException if there are no options
     */
    @Override
    public Successor choose(List<Successor> options) {
        if (options.isEmpty()) {
            throw new IllegalArgumentException("No state to choose from");
        }
        Successor chosen = options.get(random.nextInt(options.size()));
        LOG.info("Machine chose " + chosen.move() + " out of " + options.size() + " reachable states");
        return chosen;
    }
}
