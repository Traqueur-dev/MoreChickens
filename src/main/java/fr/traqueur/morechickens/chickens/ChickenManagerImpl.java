package fr.traqueur.morechickens.chickens;

import fr.traqueur.morechickens.api.ChickenData;
import fr.traqueur.morechickens.api.ChickenManager;
import fr.traqueur.morechickens.api.ChickenType;
import fr.traqueur.morechickens.api.Stats;
import fr.traqueur.morechickens.api.events.ChickenBreedEvent;
import fr.traqueur.morechickens.api.hooks.ItemProviderHook;
import fr.traqueur.morechickens.hooks.items.Items;
import fr.traqueur.morechickens.hooks.models.Models;
import fr.traqueur.morechickens.settings.ChickenSettings;
import fr.traqueur.morechickens.settings.ChickensSettings;
import fr.traqueur.morechickens.settings.GlobalSettings;
import fr.traqueur.morechickens.util.Keys;
import fr.traqueur.morechickens.util.Text;
import io.papermc.paper.persistence.PersistentDataContainerView;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.entity.Chicken;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

public class ChickenManagerImpl implements ChickenManager {

    private static final int STACK_SIZE = 16;

    private final Logger logger;
    private final Models models;
    private final Items items;
    // Types already reported as missing from chickens.yml
    private final Set<String> missingTypes = new HashSet<>();

    private GlobalSettings settings;
    private Map<String, Species> types;
    private Map<String, ChickenType> teachers; // by the name of their item
    private NaturalSpawns spawns;

    public ChickenManagerImpl(Logger logger, Models models, Items items) {
        this.logger = logger;
        this.models = models;
        this.items = items;
    }

    /**
     * Applies the settings all together, or not at all when one is wrong.
     *
     * @throws IllegalArgumentException if they have a mistake, with the file in the message
     */
    public void load(GlobalSettings settings, ChickensSettings chickens) {
        check("config.yml, catcher", () -> settings.catcher().item().build(this.items, Material.STICK));
        check("config.yml, chicken-item", () -> settings.chickenItem().build(this.items, Material.PAPER));

        Map<String, ChickenSettings> entries = new LinkedHashMap<>();
        for (ChickenSettings chicken : chickens.chickens()) {
            if (entries.put(chicken.type(), chicken) != null) {
                throw new IllegalArgumentException("chickens.yml: two chickens are named '" + chicken.type() + "'");
            }
        }
        entries.putIfAbsent(ChickenType.NORMAL, Species.eggs(ChickenType.NORMAL, "Chicken"));

        Map<String, List<String>> parents = new LinkedHashMap<>();
        entries.forEach((type, chicken) -> parents.put(type, chicken.parents()));
        Map<String, Integer> tiers = check("chickens.yml", () -> Genetics.tiers(parents));

        Map<String, Species> types = new LinkedHashMap<>();
        Map<String, ChickenType> teachers = new HashMap<>();
        entries.forEach((id, chicken) -> {
            Species type = new Species(chicken, tiers.get(id), this.items);
            String place = "chickens.yml, chicken '" + id + "'";
            check(place + ", lays", type::resource);
            if (chicken.taughtBy() != null) {
                ChickenType other = teachers.put(check(place + ", taught-by", () -> Items.name(chicken.taughtBy())), type);
                if (other != null) {
                    throw new IllegalArgumentException(place + ": '" + other.type() + "' has the same 'taught-by'");
                }
            }
            types.put(id, type);
        });

        for (Species type : types.values()) {
            if (type.settings().chance() != null) {
                ChickenType first = types.get(type.parents().getFirst());
                ChickenType second = types.get(type.parents().getLast());
                check("chickens.yml", () -> Genetics.chances(first, second, types.values()));
            }
        }

        this.spawns = NaturalSpawns.of(types.values(), this.logger);
        this.settings = settings;
        this.types = types;
        this.teachers = teachers;
        this.models.clearMissing();
    }

    private static <T> T check(String place, Supplier<T> supplier) {
        try {
            return supplier.get();
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(place + ": " + e.getMessage(), e);
        }
    }

    /**
     * Warns about the items of the files that no plugin gives. They must be loaded.
     */
    public void checkItems() {
        List<String> names = new ArrayList<>(List.of(this.settings.catcher().item().material(), this.settings.chickenItem().material()));
        for (Species type : this.types.values()) {
            names.add(type.settings().lays().material());
            if (type.settings().taughtBy() != null) {
                names.add(type.settings().taughtBy());
            }
        }
        this.items.check(names);
    }

    @Override
    public void registerHook(ItemProviderHook hook) {
        this.items.register(hook);
    }

    public GlobalSettings settings() {
        return this.settings;
    }

    public NaturalSpawns spawns() {
        return this.spawns;
    }

    @Override
    public Collection<ChickenType> types() {
        return Collections.unmodifiableCollection(this.types.values());
    }

    @Override
    public Optional<ChickenType> type(String type) {
        return Optional.ofNullable(this.types.get(type));
    }

    /**
     * Gets the type that a normal chicken becomes when it is given an item.
     */
    public Optional<ChickenType> taughtBy(ItemStack item) {
        return Optional.ofNullable(this.teachers.get(this.items.name(item)));
    }

    @Override
    public ChickenData get(Chicken chicken) {
        PersistentDataContainer data = chicken.getPersistentDataContainer();
        Component name = chicken.customName();
        boolean given = name != null && !Text.serialize(name).equals(data.get(Keys.NAME, PersistentDataType.STRING));
        return this.read(data, given ? name : null).orElseGet(() ->
                new ChickenData(this.types.get(ChickenType.NORMAL), Stats.BASE, name));
    }

    @Override
    public void set(Chicken chicken, ChickenData chickenData) {
        PersistentDataContainer data = chicken.getPersistentDataContainer();
        this.write(data, chickenData);

        // A chicken that is not in the world yet gets its model when it is added
        boolean modeled = chicken.isInWorld() && this.models.update(chicken, this.model(chickenData.type()));
        boolean named = chickenData.name() == null && !chickenData.type().isNormal() && !modeled;
        chicken.customName(named ? Text.parse(chickenData.type().displayName()) : chickenData.name());
        chicken.setCustomNameVisible(named);
        if (named) {
            // Read back from the chicken: this is what it will hold after being saved
            data.set(Keys.NAME, PersistentDataType.STRING, Text.serialize(chicken.customName()));
        } else {
            data.remove(Keys.NAME);
        }
    }

    private @Nullable String model(ChickenType type) {
        return type instanceof Species species ? species.settings().model() : null;
    }

    /**
     * Applies the current settings to a chicken that the plugin already knows.
     *
     * @return false if the plugin never touched it
     */
    public boolean refresh(Chicken chicken) {
        if (!chicken.getPersistentDataContainer().has(Keys.TYPE)) {
            return false;
        }
        ChickenData data = this.get(chicken);
        // A type that is missing keeps the name it had
        if (this.types.containsKey(data.type().type())) {
            this.set(chicken, data);
        }
        return true;
    }

    /**
     * Applies the current settings to the chickens that are already loaded.
     */
    public void refreshAll() {
        for (World world : Bukkit.getWorlds()) {
            world.getEntitiesByClass(Chicken.class).forEach(this::refresh);
        }
    }

    @Override
    public Optional<ChickenData> get(@Nullable ItemStack item) {
        if (item == null || item.isEmpty()) {
            return Optional.empty();
        }
        PersistentDataContainerView data = item.getPersistentDataContainer();
        // The name is the one of the item, so an anvil can give it too
        return data.has(Keys.TYPE) ? this.read(data, item.getItemMeta().customName()) : Optional.empty();
    }

    /**
     * Same as {@code get(item).isPresent()}, but fast: a machine asks at each click and at each move of a hopper.
     */
    public boolean isChicken(@Nullable ItemStack item) {
        return item != null && !item.isEmpty() && item.getPersistentDataContainer().has(Keys.TYPE);
    }

    @Override
    public ItemStack item(ChickenData data) {
        Component type = Text.parse(data.type().displayName());
        ItemStack item = this.settings.chickenItem().build(this.items, Material.PAPER,
                "chicken", type,
                "tier", data.type().tier(),
                "growth", data.stats().growth(),
                "gain", data.stats().gain(),
                "strength", data.stats().strength());
        item.editMeta(meta -> {
            this.write(meta.getPersistentDataContainer(), data);
            meta.setMaxStackSize(STACK_SIZE);
            if (data.type() instanceof Species species && species.settings().itemModel() != null) {
                meta.setItemModel(NamespacedKey.fromString(species.settings().itemModel()));
            }
            if (data.name() != null) {
                meta.customName(data.name());
                // The name of the player hides the one of the type
                List<Component> lore = new ArrayList<>();
                lore.add(Text.parseLore("%chicken%", "chicken", type));
                lore.addAll(Optional.ofNullable(meta.lore()).orElse(List.of()));
                meta.lore(lore);
            }
        });
        return item;
    }

    /**
     * Draws the child of two chickens.
     *
     * @return the child, or empty if another plugin refused it
     */
    public Optional<ChickenData> breed(ChickenData first, ChickenData second, Location location) {
        ChickenType type = Genetics.draw(Genetics.chances(first.type(), second.type(), this.types.values()),
                ThreadLocalRandom.current().nextDouble(100));
        Stats stats = Genetics.stats(first, second, type, this.settings.statsPerBirth()::draw);
        ChickenBreedEvent event = new ChickenBreedEvent(first, second, new ChickenData(type, stats), location);
        return event.callEvent() ? Optional.of(event.getChild()) : Optional.empty();
    }

    @Override
    public Chicken create(Location location, ChickenData data) {
        Chicken chicken = location.getWorld().createEntity(location, Chicken.class);
        this.set(chicken, data);
        return chicken;
    }

    public ItemStack catcher() {
        ItemStack item = this.settings.catcher().item().build(this.items, Material.STICK);
        item.editMeta(Damageable.class, meta -> {
            meta.getPersistentDataContainer().set(Keys.CATCHER, PersistentDataType.BOOLEAN, true);
            meta.setMaxStackSize(1);
            meta.setMaxDamage(this.settings.catcher().durability());
            // Without a damage, even of 0, the item never wears out
            meta.setDamage(0);
        });
        return item;
    }

    public boolean isCatcher(@Nullable ItemStack item) {
        return item != null && !item.isEmpty() && item.getPersistentDataContainer().has(Keys.CATCHER);
    }

    private Optional<ChickenData> read(PersistentDataContainerView data, @Nullable Component name) {
        String id = data.get(Keys.TYPE, PersistentDataType.STRING);
        int[] stats = data.get(Keys.STATS, PersistentDataType.INTEGER_ARRAY);
        if (id == null || stats == null) {
            return Optional.empty();
        }
        return Optional.of(new ChickenData(this.type(id).orElseGet(() -> this.missing(id)), new Stats(stats[0], stats[1], stats[2]), name));
    }

    private void write(PersistentDataContainer data, ChickenData chicken) {
        Stats stats = chicken.stats();
        data.set(Keys.TYPE, PersistentDataType.STRING, chicken.type().type());
        data.set(Keys.STATS, PersistentDataType.INTEGER_ARRAY, new int[]{stats.growth(), stats.gain(), stats.strength()});
    }

    // Only keeps the id, so that nothing is lost when the type comes back
    private ChickenType missing(String id) {
        if (this.missingTypes.add(id)) {
            this.logger.warn("The chicken '{}' is no longer in chickens.yml: its chickens lay eggs until you put it back", id);
        }
        return new Species(Species.eggs(id, id), 1, this.items);
    }
}
