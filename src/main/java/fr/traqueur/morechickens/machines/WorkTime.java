package fr.traqueur.morechickens.machines;

import fr.traqueur.morechickens.api.ChickenData;
import fr.traqueur.morechickens.chickens.Species;

/**
 * How long the chickens of a machine work. Nothing here needs a server.
 */
final class WorkTime {

    private WorkTime() {
    }

    /** What a stack of chickens does in one tick. */
    static int power(ChickenData chicken, int count) {
        return chicken.stats().growth() * count;
    }

    /** What a chicken has to do before it lays, from the time that was drawn. */
    static double work(ChickenData chicken, int drawn) {
        double time = chicken.type() instanceof Species species ? species.settings().time() : 1;
        return drawn * time * chicken.type().tier();
    }

    static int ticks(double work, int power, double speed) {
        return (int) Math.clamp(Math.round(work / (power * speed)), 1, Integer.MAX_VALUE);
    }
}
