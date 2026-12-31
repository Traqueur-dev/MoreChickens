package fr.traqueur.morechickens.api.hooks;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Gives the items and the blocks of another plugin to all the files, written {@code name:id}.
 */
public interface ItemProviderHook {

    /**
     * Gets the text before the first colon, usually the name of the plugin. The case is ignored.
     *
     * @return the name of the hook
     */
    @NotNull String name();

    /**
     * Creates an item.
     *
     * @param id the text after the first colon
     * @return one item, or null when this id does not exist
     */
    @Nullable ItemStack item(@NotNull String id);

    /**
     * Gets the id of an item. Called at each click in a machine: it should be fast.
     *
     * @param item the item, never empty
     * @return its id without the name of the hook, or null when it is not from this plugin
     */
    @Nullable String id(@NotNull ItemStack item);

    /**
     * Gets the id of a block. Called at each visit of a machine: it should be fast.
     *
     * @param block the block
     * @return its id without the name of the hook, or null when it is not from this plugin
     */
    default @Nullable String id(@NotNull Block block) {
        return null;
    }

    /**
     * Removes a block of this plugin, without any drop.
     *
     * @param block a block that has an id
     */
    default void remove(@NotNull Block block) {
        block.setType(Material.AIR);
    }
}
