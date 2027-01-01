package fr.traqueur.morechickens.api;

/**
 * The stats of a chicken, from {@value #MIN} to {@value #MAX}.
 *
 * @param growth   how fast it lays in a machine
 * @param gain     how much it lays in a machine
 * @param strength how much it counts in the stats of its children
 */
public record Stats(int growth, int gain, int strength) {

    /** The lowest value of a stat. */
    public static final int MIN = 1;
    /** The highest value of a stat. */
    public static final int MAX = 10;

    /** The stats of a chicken that comes from nature. */
    public static final Stats BASE = new Stats(MIN, MIN, MIN);

    /** Refuses a stat out of the bounds. */
    public Stats {
        check(growth);
        check(gain);
        check(strength);
    }

    private static void check(int stat) {
        if (stat < MIN || stat > MAX) {
            throw new IllegalArgumentException("a stat goes from " + MIN + " to " + MAX + ", not " + stat);
        }
    }
}
