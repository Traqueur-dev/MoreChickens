package fr.traqueur.morechickens.settings;

import fr.traqueur.structura.annotations.validation.Min;
import fr.traqueur.structura.api.Loadable;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * The file {@code config.yml}.
 *
 * @param debug        whether the details are written in the log file
 * @param catcher      the chicken catcher
 * @param chickenItem  the item of a caught chicken
 * @param layInWorld   whether the chickens of the world lay their resource instead of eggs
 * @param naturalSpawn whether the types with {@code spawn} appear in nature
 * @param layTime      how long a chicken takes to lay in a roost
 * @param gain         how many items a chicken lays in a roost
 */
public record GlobalSettings(boolean debug,
                             Catcher catcher,
                             ItemSettings chickenItem,
                             boolean layInWorld,
                             boolean naturalSpawn,
                             LayTime layTime,
                             List<Gain> gain) implements Loadable {

    /**
     * The chicken catcher.
     *
     * @param item       its item
     * @param durability how many chickens it catches before it breaks
     */
    public record Catcher(ItemSettings item, @Min(1) int durability) implements Loadable {}

    /**
     * The ticks between two layings, for one chicken of tier 1 and of growth 1. A new time is drawn after each laying.
     *
     * @param min the shortest time
     * @param max the longest time
     */
    public record LayTime(@Min(1) int min, int max) implements Loadable {

        public LayTime {
            if (max < min) {
                throw new IllegalArgumentException("'max' is lower than 'min'");
            }
        }

        public int draw() {
            return ThreadLocalRandom.current().nextInt(this.min, this.max + 1);
        }
    }

    /**
     * @param from  the gain needed
     * @param items how many items it gives
     */
    public record Gain(int from, @Min(1) int items) implements Loadable {}

    /**
     * Gets what a gain gives: the line with the highest {@code from} it reaches, or one item.
     */
    public int items(int gain) {
        return this.gain.stream()
                .filter(line -> line.from() <= gain)
                .max(Comparator.comparingInt(Gain::from))
                .map(Gain::items)
                .orElse(1);
    }
}
