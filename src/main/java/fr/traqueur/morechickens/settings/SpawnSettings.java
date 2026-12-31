package fr.traqueur.morechickens.settings;

import fr.traqueur.structura.annotations.Options;
import fr.traqueur.structura.annotations.defaults.DefaultEmpty;
import fr.traqueur.structura.annotations.validation.Min;
import fr.traqueur.structura.api.Loadable;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * How a type of chicken appears in nature: with {@code chance} or with {@code flock}, not both.
 *
 * @param biomes the ids of biomes, or of tags with a {@code #}. Empty for every biome
 * @param chance the percentage of the chickens of Minecraft that become this type
 * @param flock  groups of this type in the new chunks, for the biomes without chickens
 */
public record SpawnSettings(@DefaultEmpty List<String> biomes,
                            @Options(optional = true) @Nullable Double chance,
                            @Options(optional = true) @Nullable Flock flock) implements Loadable {

    public SpawnSettings {
        if ((chance == null) == (flock == null)) {
            throw new IllegalArgumentException("'spawn' needs either 'chance' or 'flock'");
        }
        if (chance != null) {
            checkPercentage(chance);
        }
    }

    /**
     * Groups that appear with the terrain.
     *
     * @param chance the percentage of the new chunks that get one
     * @param min    the least chickens in a group
     * @param max    the most chickens in a group
     */
    public record Flock(double chance, @Min(1) int min, int max) implements Loadable {

        public Flock {
            checkPercentage(chance);
            if (max < min) {
                throw new IllegalArgumentException("'max' is lower than 'min'");
            }
        }
    }

    private static void checkPercentage(double chance) {
        // Written this way to refuse NaN too
        if (!(chance > 0 && chance <= 100)) {
            throw new IllegalArgumentException("'chance' is a percentage, above 0 and up to 100");
        }
    }
}
