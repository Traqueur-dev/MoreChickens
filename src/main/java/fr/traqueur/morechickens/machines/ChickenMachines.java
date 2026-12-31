package fr.traqueur.morechickens.machines;

import fr.traqueur.ingenia.api.Ingenia;
import fr.traqueur.ingenia.api.MachineLoader;
import fr.traqueur.ingenia.api.MachineType;
import fr.traqueur.morechickens.chickens.ChickenManagerImpl;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * The machines of the {@code machines} folder. {@code processor: roost} makes one a roost.
 */
public final class ChickenMachines {

    private final Ingenia ingenia;
    private final MachineLoader loader;
    private List<MachineType> types = List.of();

    public ChickenMachines(Plugin plugin, ChickenManagerImpl chickens) {
        this.ingenia = Ingenia.create(plugin);
        this.ingenia.registerProcessor("roost", options -> RoostProcessor.of(chickens, options));
        this.loader = this.ingenia.createLoader().addFolder("machines");
    }

    /**
     * Reads the files, the first time or again. The machines already placed follow and keep their items.
     */
    public void load() {
        this.types = this.loader.load().loaded();
    }

    public Optional<MachineType> get(String id) {
        return this.types.stream().filter(type -> type.key().getKey().equalsIgnoreCase(id)).findFirst();
    }

    public List<String> ids() {
        return this.types.stream().map(type -> type.key().getKey()).toList();
    }

    public boolean isMachine(@Nullable ItemStack item) {
        return item != null && this.types.stream().anyMatch(type -> type.item().isSimilar(item));
    }

    /** Closes the menus and saves the machines. */
    public void close() {
        this.ingenia.close();
    }
}
