package fr.traqueur.morechickens.machines;

import fr.traqueur.ingenia.api.Ingenia;
import fr.traqueur.ingenia.api.MachineLoader;
import fr.traqueur.ingenia.api.MachineType;
import fr.traqueur.morechickens.chickens.ChickenManagerImpl;
import fr.traqueur.morechickens.settings.BreederOptions;
import fr.traqueur.morechickens.settings.RoostOptions;
import fr.traqueur.structura.api.Loadable;
import fr.traqueur.structura.api.Structura;
import fr.traqueur.structura.exceptions.StructuraException;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.Nullable;
import org.yaml.snakeyaml.Yaml;

import java.util.List;
import java.util.Optional;

/**
 * The machines of the {@code machines} folder. Their {@code processor} makes them a {@code roost} or a {@code breeder}.
 */
public final class ChickenMachines {

    private final Ingenia ingenia;
    private final MachineLoader loader;
    private List<MachineType> types = List.of();

    public ChickenMachines(Plugin plugin, ChickenManagerImpl chickens) {
        this.ingenia = Ingenia.create(plugin);
        this.ingenia.registerProcessor("roost", options ->
                new RoostProcessor(chickens, readOptions(options, RoostOptions.class)));
        this.ingenia.registerProcessor("breeder", options ->
                new BreederProcessor(chickens, readOptions(options, BreederOptions.class)));
        this.loader = this.ingenia.createLoader().addFolder("machines");
    }

    /**
     * Reads the options that Ingenia found in a file, with the same rules as our own files.
     *
     * @throws IllegalArgumentException with what is wrong
     */
    static <T extends Loadable> T readOptions(ConfigurationSection options, Class<T> type) {
        try {
            return Structura.parse(new Yaml().dump(options.getValues(false)), type);
        } catch (StructuraException e) {
            // Without the line, which is not the one of the file
            throw new IllegalArgumentException("options" + e.path().map(path -> "." + path).orElse("") + ": " + e.detail(), e);
        }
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
