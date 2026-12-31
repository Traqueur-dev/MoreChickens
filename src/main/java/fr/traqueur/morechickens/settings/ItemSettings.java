package fr.traqueur.morechickens.settings;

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
 * @param material  the name of a material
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
     * @param values the values of the name and the lore, see {@link Text#parse}
     * @throws IllegalArgumentException if there is no such material
     */
    public ItemStack build(Object... values) {
        ItemStack item = ItemStack.of(material(this.material));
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

    /**
     * @throws IllegalArgumentException if there is no such item
     */
    public static Material material(String name) {
        Material material = Material.matchMaterial(name);
        if (material == null || !material.isItem() || material.isAir()) {
            throw new IllegalArgumentException("unknown item '" + name + "'");
        }
        return material;
    }

    static void checkModel(@Nullable String itemModel) {
        if (itemModel != null && NamespacedKey.fromString(itemModel) == null) {
            throw new IllegalArgumentException("'" + itemModel + "' is not the id of an item model, such as mypack:chicken");
        }
    }
}
