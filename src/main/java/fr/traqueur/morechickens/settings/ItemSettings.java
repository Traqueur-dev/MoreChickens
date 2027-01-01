package fr.traqueur.morechickens.settings;

import fr.traqueur.morechickens.hooks.items.Items;
import fr.traqueur.morechickens.util.Text;
import fr.traqueur.structura.annotations.Options;
import fr.traqueur.structura.api.Loadable;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * An item, as written in the files.
 *
 * @param material  the name of an item, see {@link Items}
 * @param name      the name in MiniMessage, or null
 * @param lore      the lines of lore in MiniMessage, or null
 * @param itemModel the id of the model of a resource pack, or null
 */
public record ItemSettings(String material,
                           @Options(optional = true) @Nullable String name,
                           @Options(optional = true) @Nullable List<String> lore,
                           @Options(optional = true) @Nullable String itemModel) implements Loadable {

    public ItemSettings {
        checkModel(itemModel);
    }

    /**
     * Builds the item.
     *
     * @param missing what to use when no plugin gives this item
     * @param values  the values of the name and the lore, see {@link Text#parse}
     * @throws IllegalArgumentException if there is no such item in Minecraft
     */
    public ItemStack build(Items items, Material missing, Object... values) {
        ItemStack item = items.create(this.material, missing);
        item.editMeta(meta -> {
            if (this.name != null) {
                meta.itemName(Text.parse(this.name, values));
            }
            if (this.lore != null) {
                meta.lore(this.lore.stream().map(line -> Text.parseLore(line, values)).toList());
            }
            if (this.itemModel != null) {
                meta.setItemModel(NamespacedKey.fromString(this.itemModel));
            }
        });
        return item;
    }

    static void checkModel(@Nullable String itemModel) {
        if (itemModel != null && NamespacedKey.fromString(itemModel) == null) {
            throw new IllegalArgumentException("'" + itemModel + "' is not the id of an item model, such as mypack:chicken");
        }
    }
}
