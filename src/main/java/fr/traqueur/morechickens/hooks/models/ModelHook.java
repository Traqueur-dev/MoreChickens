package fr.traqueur.morechickens.hooks.models;

import org.bukkit.entity.Chicken;

/**
 * A plugin that gives a 3D model to the chickens. {@link Models} chooses the one to use.
 */
interface ModelHook {

    boolean exists(String model);

    /**
     * Tells whether the models have been read. Before that, one that is not there yet is not a mistake.
     */
    boolean isLoaded();

    /**
     * Tells whether the chicken has to be invisible under its model, or if the other plugin hides it.
     */
    boolean needsInvisibleChicken();

    /**
     * Shows a model that exists, or changes its scale when the chicken already has it.
     */
    void apply(Chicken chicken, String model, float scale);

    /**
     * Removes a model given by {@link #apply}. It does nothing when the chicken does not have it.
     */
    void remove(Chicken chicken, String model);
}
