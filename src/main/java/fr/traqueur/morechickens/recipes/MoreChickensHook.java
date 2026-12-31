package fr.traqueur.morechickens.recipes;

import fr.traqueur.morechickens.api.ChickenData;
import fr.traqueur.morechickens.api.Stats;
import fr.traqueur.morechickens.chickens.ChickenManagerImpl;
import fr.traqueur.recipes.api.Hook;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Gives the catcher and the chickens to the recipe files, as {@code morechickens:catcher} and {@code morechickens:<type>}.
 */
public record MoreChickensHook(ChickenManagerImpl chickens) implements Hook {

    private static final String CATCHER = "catcher";

    @Override
    public @NotNull String name() {
        return "MoreChickens";
    }

    @Override
    public @Nullable ItemStack item(@NotNull String id, @Nullable Player player) {
        if (id.equalsIgnoreCase(CATCHER)) {
            return this.chickens.catcher();
        }
        return this.chickens.type(id)
                .map(type -> this.chickens.item(new ChickenData(type, Stats.BASE)))
                .orElse(null);
    }

    @Override
    public boolean matches(@NotNull String id, @NotNull ItemStack item) {
        if (id.equalsIgnoreCase(CATCHER)) {
            return this.chickens.isCatcher(item);
        }
        return this.chickens.get(item).filter(data -> data.type().type().equals(id)).isPresent();
    }
}
