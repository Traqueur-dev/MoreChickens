package fr.traqueur.morechickens.recipes;

import fr.traqueur.morechickens.api.hooks.ItemProviderHook;
import fr.traqueur.recipes.api.Hook;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Gives the items of another plugin to the recipe files.
 */
public record ItemProviderRecipeHook(ItemProviderHook provider) implements Hook {

    @Override
    public @NotNull String name() {
        return this.provider.name();
    }

    @Override
    public @Nullable ItemStack item(@NotNull String id, @Nullable Player player) {
        return this.provider.item(id);
    }

    @Override
    public boolean matches(@NotNull String id, @NotNull ItemStack item) {
        return id.equals(this.provider.id(item));
    }
}
