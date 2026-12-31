package fr.traqueur.morechickens.settings;

import fr.traqueur.structura.annotations.validation.Min;
import fr.traqueur.structura.api.Loadable;

/**
 * The file {@code config.yml}.
 *
 * @param debug        whether the details are written in the log file
 * @param catcher      the chicken catcher
 * @param chickenItem  the item of a caught chicken
 * @param layInWorld   whether the chickens of the world lay their resource instead of eggs
 * @param naturalSpawn whether the types with {@code spawn} appear in nature
 */
public record GlobalSettings(boolean debug,
                             Catcher catcher,
                             ItemSettings chickenItem,
                             boolean layInWorld,
                             boolean naturalSpawn) implements Loadable {

    /**
     * The chicken catcher.
     *
     * @param item       its item
     * @param durability how many chickens it catches before it breaks
     */
    public record Catcher(ItemSettings item, @Min(1) int durability) implements Loadable {}
}
