package fr.traqueur.morechickens.machines;

import fr.traqueur.ingenia.api.Hook;
import fr.traqueur.ingenia.api.Ingenia;
import fr.traqueur.ingenia.api.MachineLoader;
import fr.traqueur.ingenia.api.MachineType;
import fr.traqueur.morechickens.api.hooks.ItemProviderHook;
import fr.traqueur.morechickens.chickens.ChickenManagerImpl;
import fr.traqueur.morechickens.hooks.items.Items;
import fr.traqueur.morechickens.settings.BreederOptions;
import fr.traqueur.morechickens.settings.CollectorOptions;
import fr.traqueur.morechickens.settings.RoostOptions;
import fr.traqueur.structura.api.Loadable;
import fr.traqueur.structura.api.Structura;
import fr.traqueur.structura.exceptions.StructuraException;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.Nullable;
import org.yaml.snakeyaml.Yaml;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

/**
 * The machines of the {@code machines} folder. Their {@code processor} makes them a {@code roost}, a {@code breeder}
 * or a {@code collector}.
 */
public final class ChickenMachines {

    private final Plugin plugin;
    private final Items items;
    private final Ingenia ingenia;
    private final MachineLoader loader;
    private final MachineDisplays shown;
    // Where Ingenia writes the key of a machine on its item
    private final NamespacedKey marker;
    // The machines that the collectors empty, and the seeds of the breeders
    private final Set<String> collected = new TreeSet<>();
    private final Set<String> seeds = new TreeSet<>();
    private List<MachineType> types = List.of();

    public ChickenMachines(Plugin plugin, ChickenManagerImpl chickens, Items items) {
        this.plugin = plugin;
        this.items = items;
        this.ingenia = Ingenia.create(plugin);
        this.shown = new MachineDisplays(plugin, this.ingenia, chickens, this::isMachine);
        this.marker = new NamespacedKey(plugin, "machine");
        this.ingenia.registerProcessor("roost", options ->
                new RoostProcessor(chickens, readOptions(options, RoostOptions.class), this.shown));
        this.ingenia.registerProcessor("breeder", options -> {
            BreederOptions breeder = readOptions(options, BreederOptions.class);
            this.seeds.addAll(breeder.seeds());
            return new BreederProcessor(chickens, breeder, items, this.shown);
        });
        this.ingenia.registerProcessor("collector", options -> {
            CollectorOptions collector = readOptions(options, CollectorOptions.class);
            this.collected.addAll(collector.from());
            return new CollectorProcessor(this.ingenia, collector);
        });
        this.loader = this.ingenia.createLoader().addFolder("machines");
    }

    /**
     * Lets the machines use the items and the blocks of another plugin.
     */
    public void registerHook(ItemProviderHook provider) {
        this.ingenia.registerHook(new ProviderHook(provider));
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
        this.collected.clear();
        this.seeds.clear();
        this.types = this.loader.load().loaded();
        this.shown.start();
        this.ids().forEach(this.collected::remove);
        this.collected.forEach(id ->
                this.plugin.getSLF4JLogger().warn("The collectors empty '{}', which is not a machine of the folder machines", id));
        this.items.check(this.seeds);
    }

    public Optional<MachineType> get(String id) {
        return this.types.stream().filter(type -> type.key().getKey().equalsIgnoreCase(id)).findFirst();
    }

    public List<String> ids() {
        return this.types.stream().map(type -> type.key().getKey()).toList();
    }

    /**
     * Finds the machine that an item places, even when it was renamed.
     */
    public Optional<MachineType> from(ItemStack item) {
        String key = item.getPersistentDataContainer().get(this.marker, PersistentDataType.STRING);
        return this.types.stream().filter(type -> type.key().toString().equals(key)).findFirst();
    }

    public boolean isMachine(@Nullable ItemStack item) {
        return item != null && this.from(item).isPresent();
    }

    /** Closes the menus and saves the machines. */
    public void close() {
        this.shown.close();
        this.ingenia.close();
    }

    private record ProviderHook(ItemProviderHook provider) implements Hook {

        @Override
        public String name() {
            return this.provider.name();
        }

        @Override
        public @Nullable ItemStack item(String id) {
            return this.provider.item(id);
        }

        @Override
        public boolean matches(String id, ItemStack item) {
            return id.equals(this.provider.id(item));
        }

        @Override
        public boolean matches(String id, Block block) {
            return id.equals(this.provider.id(block));
        }

        @Override
        public void remove(Block block) {
            this.provider.remove(block);
        }
    }
}
