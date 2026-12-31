package fr.traqueur.morechickens.api.events;

import fr.traqueur.morechickens.api.ChickenData;
import org.bukkit.entity.Chicken;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Called when a player is about to catch a chicken.
 * When it is cancelled, the chicken stays in the world and the catcher does not wear out.
 */
public class ChickenCatchEvent extends PlayerEvent implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Chicken chicken;
    private final ChickenData data;
    private boolean cancelled;

    /**
     * Creates the event.
     *
     * @param player  the player
     * @param chicken the chicken
     * @param data    the data of the chicken
     */
    public ChickenCatchEvent(@NotNull Player player, @NotNull Chicken chicken, @NotNull ChickenData data) {
        super(player);
        this.chicken = chicken;
        this.data = data;
    }

    /**
     * Gets the listeners of this event, as Bukkit asks for.
     *
     * @return the listeners
     */
    public static @NotNull HandlerList getHandlerList() {
        return HANDLERS;
    }

    /**
     * Gets the chicken to catch.
     *
     * @return the chicken
     */
    public @NotNull Chicken getChicken() {
        return this.chicken;
    }

    /**
     * Gets what the item will keep.
     *
     * @return the data of the chicken
     */
    public @NotNull ChickenData getData() {
        return this.data;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }
}
