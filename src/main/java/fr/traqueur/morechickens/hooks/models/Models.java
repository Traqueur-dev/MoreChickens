package fr.traqueur.morechickens.hooks.models;

import fr.traqueur.morechickens.util.Keys;
import org.bukkit.Bukkit;
import org.bukkit.entity.Chicken;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Gives their 3D model to the chickens, with ModelEngine first, then with BetterModel for the models it does not have.
 */
public class Models {

    private static final float BABY_SCALE = 0.5f;
    private static final long GROWTH_PERIOD = 100;

    private final Logger logger;
    private final List<ModelHook> hooks = new ArrayList<>();
    // Models already reported as missing
    private final Set<String> missing = new HashSet<>();
    private final Set<Chicken> babies = new HashSet<>();

    public Models(Logger logger) {
        this.logger = logger;
    }

    /**
     * Looks for the plugins that are installed.
     *
     * @param onLoad what to do each time one of them has read its models
     */
    public void enable(Plugin plugin, Runnable onLoad) {
        this.add("ModelEngine", () -> new ModelEngineHook(plugin, onLoad));
        this.add("BetterModel", () -> new BetterModelHook(plugin, onLoad));
        if (!this.hooks.isEmpty()) {
            Bukkit.getScheduler().runTaskTimer(plugin, this::growBabies, GROWTH_PERIOD, GROWTH_PERIOD);
        }
    }

    private void add(String plugin, Supplier<ModelHook> hook) {
        if (!Bukkit.getPluginManager().isPluginEnabled(plugin)) {
            return;
        }
        try {
            this.hooks.add(hook.get());
            this.logger.info("{} hook enabled successfully!", plugin);
        } catch (Exception | LinkageError e) {
            // A LinkageError means an incompatible version of the plugin: only this hook is lost.
            this.logger.error("Could not enable the {} hook, check the version of this plugin: {}", plugin, e.toString());
        }
    }

    /**
     * Forgets the models already reported, so that a mistake that is still there after a reload is reported again.
     */
    public void clearMissing() {
        this.missing.clear();
    }

    /**
     * Changes the model of a chicken of the world.
     *
     * @param model the id of the model, or null for the chicken of Minecraft
     * @return true if the chicken has a model now
     */
    public boolean update(Chicken chicken, @Nullable String model) {
        ModelHook hook = model == null ? null : this.find(model);
        PersistentDataContainer data = chicken.getPersistentDataContainer();
        // The other plugins save their models with the chicken: ours is remembered, to remove it when it changes
        String previous = data.get(Keys.MODEL, PersistentDataType.STRING);
        if (previous != null) {
            this.hooks.stream()
                    .filter(other -> other != hook || !previous.equals(model))
                    .forEach(other -> other.remove(chicken, previous));
        }
        this.updateVisibility(chicken, hook != null && hook.needsInvisibleChicken());
        if (hook == null) {
            // Without a plugin, the model was not removed: it comes back with the plugin
            if (!this.hooks.isEmpty()) {
                data.remove(Keys.MODEL);
            }
            return false;
        }

        hook.apply(chicken, model, chicken.isAdult() ? 1 : BABY_SCALE);
        data.set(Keys.MODEL, PersistentDataType.STRING, model);
        if (!chicken.isAdult()) {
            this.babies.add(chicken);
        }
        return true;
    }

    private @Nullable ModelHook find(String model) {
        for (ModelHook hook : this.hooks) {
            if (hook.exists(model)) {
                return hook;
            }
        }
        if (this.hooks.stream().allMatch(ModelHook::isLoaded) && this.missing.add(model)) {
            this.logger.warn(this.hooks.isEmpty()
                    ? "The model '{}' needs ModelEngine or BetterModel: its chickens look like the ones of Minecraft"
                    : "The model '{}' does not exist: its chickens look like the ones of Minecraft", model);
        }
        return null;
    }

    // Being invisible is saved with the chicken. It is only undone when we did it: a potion or another plugin can hide it too.
    private void updateVisibility(Chicken chicken, boolean hidden) {
        PersistentDataContainer data = chicken.getPersistentDataContainer();
        if (hidden) {
            if (!chicken.isInvisible() || chicken.hasPotionEffect(PotionEffectType.INVISIBILITY)) {
                data.set(Keys.HIDDEN, PersistentDataType.BOOLEAN, true);
            }
            chicken.setInvisible(true);
        } else if (data.has(Keys.HIDDEN)) {
            data.remove(Keys.HIDDEN);
            chicken.setInvisible(false);
        }
    }

    private void growBabies() {
        // A chicken that is unloaded comes back in update
        this.babies.removeIf(chicken -> !chicken.isValid());
        List<Chicken> grown = this.babies.stream().filter(Chicken::isAdult).toList();
        grown.forEach(chicken -> {
            this.babies.remove(chicken);
            String model = chicken.getPersistentDataContainer().get(Keys.MODEL, PersistentDataType.STRING);
            if (model != null) {
                this.update(chicken, model);
            }
        });
    }
}
