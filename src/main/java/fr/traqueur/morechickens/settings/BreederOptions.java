package fr.traqueur.morechickens.settings;

import fr.traqueur.structura.annotations.Options;
import fr.traqueur.structura.annotations.Strict;
import fr.traqueur.structura.annotations.defaults.DefaultDouble;
import fr.traqueur.structura.annotations.defaults.DefaultInt;
import fr.traqueur.structura.annotations.validation.Max;
import fr.traqueur.structura.annotations.validation.Min;
import fr.traqueur.structura.api.Loadable;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * The {@code options} of a breeder.
 *
 * @param speed         how many times faster its chickens breed
 * @param seeds         the items they eat
 * @param seedsPerBirth how many of them each birth takes
 * @param curtainModel  the item model of the closed curtains shown while it works, or null to show nothing
 */
@Strict
public record BreederOptions(@DefaultDouble(1) double speed,
                             List<String> seeds,
                             @DefaultInt(2) @Min(1) @Max(64) int seedsPerBirth,
                             @Options(optional = true) @Nullable String curtainModel) implements Loadable {

    public BreederOptions {
        RoostOptions.checkSpeed(speed);
        ItemSettings.checkModel(curtainModel);
    }
}
