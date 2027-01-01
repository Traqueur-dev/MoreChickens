package fr.traqueur.morechickens.chickens;

import fr.traqueur.morechickens.api.ChickenType;
import fr.traqueur.morechickens.hooks.items.Items;
import fr.traqueur.morechickens.settings.ChickenSettings;
import fr.traqueur.morechickens.settings.ItemSettings;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/**
 * A type of chicken with its tier.
 */
public record Species(ChickenSettings settings, int tier, Items items) implements ChickenType {

    /** The settings of a chicken that only lays eggs. */
    static ChickenSettings eggs(String type, String displayName) {
        return new ChickenSettings(type, displayName, new ItemSettings(Material.EGG.name(), null, null, null),
                null, null, List.of(), null, 1, null, null);
    }

    @Override
    public String type() {
        return this.settings.type();
    }

    @Override
    public String displayName() {
        return this.settings.displayName();
    }

    @Override
    public List<String> parents() {
        return this.settings.parents();
    }

    @Override
    public ItemStack resource() {
        return this.settings.lays().build(this.items, Material.EGG);
    }
}
