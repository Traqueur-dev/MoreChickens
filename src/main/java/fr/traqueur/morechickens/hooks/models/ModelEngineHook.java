package fr.traqueur.morechickens.hooks.models;

import com.ticxo.modelengine.api.ModelEngineAPI;
import com.ticxo.modelengine.api.events.ModelRegistrationEvent;
import com.ticxo.modelengine.api.generator.ModelGenerator;
import com.ticxo.modelengine.api.model.ActiveModel;
import com.ticxo.modelengine.api.model.ModeledEntity;
import org.bukkit.Bukkit;
import org.bukkit.entity.Chicken;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;

class ModelEngineHook implements ModelHook {

    /**
     * @param onLoad what to do each time the models have been read
     */
    ModelEngineHook(Plugin plugin, Runnable onLoad) {
        Bukkit.getPluginManager().registerEvents(new ModelsListener(plugin, onLoad), plugin);
    }

    @Override
    public boolean exists(String model) {
        return ModelEngineAPI.getBlueprint(model) != null;
    }

    @Override
    public boolean isLoaded() {
        return ModelEngineAPI.getAPI().getModelGenerator().isInitialized();
    }

    @Override
    public boolean needsInvisibleChicken() {
        return true;
    }

    @Override
    public void apply(Chicken chicken, String model, float scale) {
        ModeledEntity modeledEntity = ModelEngineAPI.getOrCreateModeledEntity(chicken);
        ActiveModel activeModel = modeledEntity.getModel(model).orElse(null);
        if (activeModel == null) {
            activeModel = ModelEngineAPI.createActiveModel(ModelEngineAPI.getBlueprint(model));
            modeledEntity.addModel(activeModel, true);
        }
        activeModel.setScale(scale);
    }

    @Override
    public void remove(Chicken chicken, String model) {
        ModeledEntity modeledEntity = ModelEngineAPI.getModeledEntity(chicken);
        if (modeledEntity == null) {
            return;
        }
        modeledEntity.removeModel(model).ifPresent(ActiveModel::destroy);
        if (modeledEntity.getModels().isEmpty()) {
            ModelEngineAPI.removeModeledEntity(chicken);
        }
    }

    private record ModelsListener(Plugin plugin, Runnable onLoad) implements Listener {

        @EventHandler
        public void onModelsLoaded(ModelRegistrationEvent event) {
            if (event.getPhase() == ModelGenerator.Phase.FINISHED) {
                Bukkit.getScheduler().runTask(this.plugin, this.onLoad);
            }
        }
    }
}
