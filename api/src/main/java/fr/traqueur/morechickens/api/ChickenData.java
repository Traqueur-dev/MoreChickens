package fr.traqueur.morechickens.api;

import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * What a chicken keeps when it goes from the world to an item.
 *
 * @param type  the type
 * @param stats the stats
 * @param name  the name given by a player, or null
 */
public record ChickenData(@NotNull ChickenType type, @NotNull Stats stats, @Nullable Component name) {

    /**
     * Creates the data of a chicken without a name.
     *
     * @param type  the type
     * @param stats the stats
     */
    public ChickenData(@NotNull ChickenType type, @NotNull Stats stats) {
        this(type, stats, null);
    }
}
