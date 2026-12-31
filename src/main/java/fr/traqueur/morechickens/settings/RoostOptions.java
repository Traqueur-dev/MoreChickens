package fr.traqueur.morechickens.settings;

import fr.traqueur.structura.annotations.Strict;
import fr.traqueur.structura.annotations.defaults.DefaultDouble;
import fr.traqueur.structura.api.Loadable;

/**
 * The {@code options} of a roost.
 *
 * @param speed how many times faster its chickens lay
 */
@Strict
public record RoostOptions(@DefaultDouble(1) double speed) implements Loadable {

    public RoostOptions {
        checkSpeed(speed);
    }

    static void checkSpeed(double speed) {
        // Written this way to refuse NaN too
        if (!(speed > 0 && speed < Double.POSITIVE_INFINITY)) {
            throw new IllegalArgumentException("'speed' must be above 0");
        }
    }
}
