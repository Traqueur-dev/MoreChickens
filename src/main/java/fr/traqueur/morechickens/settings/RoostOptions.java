package fr.traqueur.morechickens.settings;

import fr.traqueur.structura.annotations.Options;
import fr.traqueur.structura.annotations.Strict;
import fr.traqueur.structura.annotations.defaults.DefaultDouble;
import fr.traqueur.structura.api.Loadable;
import org.jetbrains.annotations.Nullable;

/**
 * The {@code options} of a roost.
 *
 * @param speed how many times faster its chickens lay
 * @param chickenModel the item model of the chicken shown inside, or null to show nothing. It gets the type of the chicken as
 *                     the first text of its custom model data
 */
@Strict
public record RoostOptions(@DefaultDouble(1) double speed,
                           @Options(optional = true) @Nullable String chickenModel) implements Loadable {

    public RoostOptions {
        checkSpeed(speed);
        ItemSettings.checkModel(chickenModel);
    }

    static void checkSpeed(double speed) {
        // Written this way to refuse NaN too
        if (!(speed > 0 && speed < Double.POSITIVE_INFINITY)) {
            throw new IllegalArgumentException("'speed' must be above 0");
        }
    }
}
