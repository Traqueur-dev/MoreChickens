package fr.traqueur.morechickens.hooks.items;

import fr.traqueur.morechickens.api.hooks.ItemProviderHook;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Reads the names of the items in the files: a material of Minecraft, or {@code nexo:mythril} for the item of another plugin.
 */
public class Items {

    private final Logger logger;
    private final Map<String, ItemProviderHook> hooks = new LinkedHashMap<>();
    private Consumer<ItemProviderHook> onRegister = hook -> {};
    private Runnable onLoad = () -> {};

    public Items(Logger logger) {
        this.logger = logger;
    }

    /**
     * Looks for the plugins that are installed.
     *
     * @param onRegister what to do with each hook
     * @param onLoad     what to do each time their items may have changed
     */
    public void enable(Plugin plugin, Consumer<ItemProviderHook> onRegister, Runnable onLoad) {
        this.onRegister = onRegister;
        // One tick later: the other plugin has finished, and can call it from another thread
        this.onLoad = () -> Bukkit.getScheduler().runTask(plugin, onLoad);
        this.add(plugin, "ItemsAdder", ItemsAdderHook::new);
        this.add(plugin, "Oraxen", OraxenHook::new);
        this.add(plugin, "Nexo", NexoHook::new);
        this.add(plugin, "CraftEngine", CraftEngineHook::new);
    }

    private <T extends ItemProviderHook & Listener> void add(Plugin plugin, String name, Function<Runnable, T> constructor) {
        if (!Bukkit.getPluginManager().isPluginEnabled(name)) {
            return;
        }
        try {
            T hook = constructor.apply(this.onLoad);
            Bukkit.getPluginManager().registerEvents(hook, plugin);
            this.put(hook);
            this.logger.info("{} hook enabled successfully!", name);
        } catch (Exception | LinkageError e) {
            // A LinkageError means an incompatible version of the plugin: only this hook is lost.
            this.logger.error("Could not enable the {} hook, check the version of this plugin: {}", name, e.toString());
        }
    }

    /** Adds the hook of a plugin that we do not know. */
    public void register(ItemProviderHook hook) {
        this.put(hook);
        this.onLoad.run();
    }

    private void put(ItemProviderHook hook) {
        this.hooks.put(hook.name().toLowerCase(Locale.ROOT), hook);
        this.onRegister.accept(hook);
    }

    /**
     * Tells whether the files can be read: before that, the items of the other plugins would look like mistakes.
     */
    public boolean areLoaded() {
        return this.hooks.values().stream().allMatch(hook -> !(hook instanceof LateItems late) || late.areLoaded());
    }

    /**
     * Creates an item.
     *
     * @param missing what to use when no plugin gives this item
     * @throws IllegalArgumentException if it is not an item of Minecraft, nor written as the one of a plugin
     */
    public ItemStack create(String name, Material missing) {
        if (!isCustom(name)) {
            return ItemStack.of(material(name));
        }
        ItemStack item = this.find(name);
        return item == null ? ItemStack.of(missing) : item;
    }

    private @Nullable ItemStack find(String name) {
        String[] parts = name.split(":", 2);
        ItemProviderHook hook = this.hooks.get(parts[0].toLowerCase(Locale.ROOT));
        return hook == null ? null : this.ask(hook, () -> hook.item(parts[1]));
    }

    private <T> @Nullable T ask(ItemProviderHook hook, Supplier<@Nullable T> question) {
        try {
            return question.get();
        } catch (LinkageError e) {
            // The API of the plugin changed: stop using this hook instead of failing on every item
            this.hooks.values().remove(hook);
            this.logger.error("The {} hook is disabled, check the version of this plugin: {}", hook.name(), e.toString());
            return null;
        }
    }

    /**
     * Gets the name of an item, to compare with the one of {@link #name}.
     */
    public String name(ItemStack item) {
        for (ItemProviderHook hook : List.copyOf(this.hooks.values())) {
            String id = this.ask(hook, () -> hook.id(item));
            if (id != null) {
                return hook.name().toLowerCase(Locale.ROOT) + ":" + id;
            }
        }
        return item.getType().getKey().toString();
    }

    /**
     * Gets the only way to write the name of an item, from the one of a file.
     *
     * @throws IllegalArgumentException if it is not an item of Minecraft, nor written as the one of a plugin
     */
    public static String name(String name) {
        if (!isCustom(name)) {
            return material(name).getKey().toString();
        }
        String[] parts = name.split(":", 2);
        return parts[0].toLowerCase(Locale.ROOT) + ":" + parts[1];
    }

    /**
     * Warns about the items that no plugin gives.
     */
    public void check(Collection<String> names) {
        List<String> missing = names.stream().filter(Items::isCustom).map(Items::name).distinct().sorted()
                .filter(name -> this.find(name) == null)
                .toList();
        if (!missing.isEmpty()) {
            this.logger.warn("No plugin gives these items: {}. Check their names, and that their plugin is installed",
                    String.join(", ", missing));
        }
    }

    private static boolean isCustom(String name) {
        return name.contains(":") && !name.toLowerCase(Locale.ROOT).startsWith("minecraft:");
    }

    private static Material material(String name) {
        Material material = Material.matchMaterial(name);
        if (material == null || !material.isItem() || material.isAir()) {
            throw new IllegalArgumentException("unknown item '" + name + "'");
        }
        return material;
    }
}
