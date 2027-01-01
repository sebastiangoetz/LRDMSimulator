package org.lrdm.util;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

/**Centralized factory for random number generation.
 *
 * <p>Simulation code should obtain a {@link Random} through {@link #newRandom()}
 * instead of constructing one directly. This allows a deterministic run to be
 * requested via the {@code lrdm.random.seed} system property, which is useful
 * for reproducing experiments.</p>
 *
 * @author Sebastian Götz <sebastian.goetz1@tu-dresden.de>
 */
public final class RandomUtils {

    /**System property name used to seed the random generators. */
    public static final String SEED_PROPERTY = "lrdm.random.seed";

    private static final Random SHARED;

    static {
        long seed = resolveSeed();
        SHARED = seed < 0 ? new Random() : new Random(seed);
    }

    private RandomUtils() {
        // utility class
    }

    /**Returns a new {@link Random} instance.
     *
     * <p>When {@link #SEED_PROPERTY} is set, every returned instance is
     * seeded deterministically so that the whole simulation is reproducible.
     * Otherwise a new non-deterministic instance is returned.</p>
     *
     * @return a {@link Random} instance
     */
    public static Random newRandom() {
        long seed = resolveSeed();
        return seed < 0 ? new Random() : new Random(seed);
    }

    /**Returns a shared {@link Random} instance for the whole simulation.
     *
     * @return the shared {@link Random} instance
     */
    public static Random sharedRandom() {
        return SHARED;
    }

    /**Returns a thread-local random instance.
     *
     * @return a thread-local {@link Random}
     */
    public static Random threadLocalRandom() {
        return ThreadLocalRandom.current();
    }

    private static long resolveSeed() {
        String value = System.getProperty(SEED_PROPERTY);
        if (value == null || value.isBlank()) {
            return -1;
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            // fall back to the string hash so any non-numeric seed still
            // produces a stable, reproducible sequence
            return value.hashCode();
        }
    }
}
