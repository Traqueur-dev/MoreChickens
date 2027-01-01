package fr.traqueur.morechickens.api;

import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * A type of chicken, as written in {@code chickens.yml}.
 */
public interface ChickenType {

    /** The id of the chicken of Minecraft. This type is always there. */
    String NORMAL = "normal";

    /**
     * Gets the id.
     *
     * @return the id
     */
    @NotNull String type();

    /**
     * Gets the name shown to the players.
     *
     * @return the name in MiniMessage
     */
    @NotNull String displayName();

    /**
     * Gets the tier: 1 without parents, otherwise one more than the highest tier of the parents.
     *
     * @return the tier
     */
    int tier();

    /**
     * Gets the two types to breed to get this one.
     *
     * @return the ids of the parents, or an empty list
     */
    @NotNull List<String> parents();

    /**
     * Builds what this chicken lays.
     *
     * @return one item
     */
    @NotNull ItemStack resource();

    /**
     * Tells whether this is the chicken of Minecraft.
     *
     * @return true if it is
     */
    default boolean isNormal() {
        return this.type().equals(NORMAL);
    }
}
