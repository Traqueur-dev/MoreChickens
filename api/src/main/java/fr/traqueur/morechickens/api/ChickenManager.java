package fr.traqueur.morechickens.api;

import fr.traqueur.morechickens.api.hooks.ItemProviderHook;
import org.bukkit.Location;
import org.bukkit.entity.Chicken;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Optional;

/**
 * Reads and writes the chickens, in the world and as items. Get it from the services manager of Bukkit.
 */
public interface ChickenManager {

    /**
     * Gets the types of {@code chickens.yml}, with {@link ChickenType#NORMAL}.
     *
     * @return the types, in the order of the file
     */
    @NotNull Collection<ChickenType> types();

    /**
     * Gets a type by its id.
     *
     * @param type the id
     * @return the type, or empty if it is not in {@code chickens.yml}
     */
    @NotNull Optional<ChickenType> type(@NotNull String type);

    /**
     * Reads a chicken of the world. One that the plugin never touched is a normal chicken with {@link Stats#BASE}.
     *
     * @param chicken the chicken
     * @return its data. A type that is no longer in {@code chickens.yml} keeps its id and lays eggs
     */
    @NotNull ChickenData get(@NotNull Chicken chicken);

    /**
     * Changes a chicken of the world.
     *
     * @param chicken the chicken
     * @param data    its new data
     */
    void set(@NotNull Chicken chicken, @NotNull ChickenData data);

    /**
     * Reads the item of a chicken.
     *
     * @param item the item, or null
     * @return its data, or empty if this is not a chicken
     */
    @NotNull Optional<ChickenData> get(@Nullable ItemStack item);

    /**
     * Builds the item of a chicken.
     *
     * @param data the data
     * @return one item
     */
    @NotNull ItemStack item(@NotNull ChickenData data);

    /**
     * Creates an adult that is not in the world yet: call {@link Chicken#spawnAt(Location)} to add it.
     *
     * @param location the place
     * @param data     the data
     * @return the chicken
     */
    @NotNull Chicken create(@NotNull Location location, @NotNull ChickenData data);

    /**
     * Lets all the files use the items and the blocks of your plugin. The machines and the recipes are read again one tick
     * later, so call it once your items exist, and again each time they change.
     *
     * @param hook the hook. It replaces the one of the same name
     */
    void registerHook(@NotNull ItemProviderHook hook);
}
