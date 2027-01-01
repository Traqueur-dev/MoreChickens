package fr.traqueur.morechickens.recipes;

import fr.traqueur.ingenia.api.MachineType;
import fr.traqueur.morechickens.api.ChickenData;
import fr.traqueur.morechickens.api.ChickenType;
import fr.traqueur.morechickens.api.Stats;
import fr.traqueur.morechickens.chickens.ChickenManagerImpl;
import fr.traqueur.morechickens.machines.ChickenMachines;
import fr.traqueur.recipes.api.Hook;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Gives the catcher, the machines and the chickens to the recipe files, as {@code morechickens:<id>}.
 * {@code morechickens:chicken} is a chicken of any type.
 */
public record MoreChickensHook(ChickenManagerImpl chickens, ChickenMachines machines) implements Hook {

    private static final String CATCHER = "catcher";
    private static final String ANY_CHICKEN = "chicken";

    @Override
    public @NotNull String name() {
        return "MoreChickens";
    }

    @Override
    public @Nullable ItemStack item(@NotNull String id, @Nullable Player player) {
        if (id.equalsIgnoreCase(CATCHER)) {
            return this.chickens.catcher();
        }
        return this.machines.get(id).map(MachineType::item)
                .or(() -> this.chickens.type(id.equalsIgnoreCase(ANY_CHICKEN) ? ChickenType.NORMAL : id).map(type -> this.chickens.item(new ChickenData(type, Stats.BASE))))
                .orElse(null);
    }

    @Override
    public boolean matches(@NotNull String id, @NotNull ItemStack item) {
        if (id.equalsIgnoreCase(CATCHER)) {
            return this.chickens.isCatcher(item);
        }
        if (id.equalsIgnoreCase(ANY_CHICKEN)) {
            return this.chickens.isChicken(item);
        }
        return this.machines.from(item).filter(machine -> machine.key().getKey().equalsIgnoreCase(id)).isPresent()
                || this.chickens.get(item).filter(data -> data.type().type().equals(id)).isPresent();
    }
}
