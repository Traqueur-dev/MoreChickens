package fr.traqueur.morechickens.util;

import org.bukkit.NamespacedKey;

/**
 * The keys of the persistent data.
 */
public final class Keys {

    /** The type of a chicken, in the world or as an item. */
    public static final NamespacedKey TYPE = key("type");
    /** The growth, the gain and the strength of a chicken, in the world or as an item. */
    public static final NamespacedKey STATS = key("stats");
    /** The name the plugin gave to a chicken of the world, to tell it from a name given by a player. */
    public static final NamespacedKey NAME = key("name");
    /** The 3D model given to a chicken of the world. */
    public static final NamespacedKey MODEL = key("model");
    /** Set on a chicken that is invisible because of its 3D model. */
    public static final NamespacedKey HIDDEN = key("hidden");
    /** Set on the chicken catcher. */
    public static final NamespacedKey CATCHER = key("catcher");

    /** In a chunk, the roosts that show their chickens: their place, then the model. */
    public static final NamespacedKey ROOSTS = key("roosts");

    /** In a chunk, the breeders that close their curtains: their place, then the model. */
    public static final NamespacedKey BREEDERS = key("breeders");

    /** In a chunk, the side that each machine turned to its player when it was placed: their place, then the side. */
    public static final NamespacedKey FRONTS = key("fronts");

    private Keys() {
    }

    private static NamespacedKey key(String name) {
        return new NamespacedKey("morechickens", name);
    }
}
