package fr.traqueur.morechickens.hooks.models;

import kr.toxicity.model.api.BetterModel;
import kr.toxicity.model.api.BetterModelPlatform;
import kr.toxicity.model.api.bukkit.event.BukkitEventApplication;
import kr.toxicity.model.api.bukkit.platform.BukkitAdapter;
import kr.toxicity.model.api.event.PluginEndReloadEvent;
import kr.toxicity.model.api.tracker.ModelScaler;
import kr.toxicity.model.api.util.PackUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Chicken;
import org.bukkit.plugin.Plugin;

class BetterModelHook implements ModelHook {

    private volatile boolean loaded = !BetterModel.models().isEmpty();

    /**
     * @param onLoad what to do each time the models have been read
     */
    BetterModelHook(Plugin plugin, Runnable onLoad) {
        // Its models are read after our startup. The event can come from another thread
        BetterModel.eventBus().subscribe(BukkitEventApplication.of(plugin), PluginEndReloadEvent.class, event -> {
            if (event.result() instanceof BetterModelPlatform.ReloadResult.Success) {
                this.loaded = true;
                Bukkit.getScheduler().runTask(plugin, onLoad);
            }
        });
    }

    // BetterModel changes the name of the file: iron-chicken is iron_chicken or iron2dchicken, depending on its version
    private static String id(String model) {
        return PackUtil.toPackName(model);
    }

    @Override
    public boolean exists(String model) {
        return BetterModel.modelOrNull(id(model)) != null;
    }

    @Override
    public boolean isLoaded() {
        return this.loaded;
    }

    // It hides the chicken itself, and by default the model of an invisible entity is invisible too
    @Override
    public boolean needsInvisibleChicken() {
        return false;
    }

    @Override
    public void apply(Chicken chicken, String model, float scale) {
        BetterModel.modelOrNull(id(model))
                .getOrCreate(BukkitAdapter.adapt(chicken))
                .scaler(ModelScaler.defaultScaler().multiply(scale));
    }

    @Override
    public void remove(Chicken chicken, String model) {
        BetterModel.registry(BukkitAdapter.adapt(chicken)).ifPresent(registry -> {
            registry.remove(id(model));
            // Otherwise the data of the last model stays with the chicken
            if (registry.trackers().isEmpty()) {
                registry.close();
            }
        });
    }
}
