package fr.traqueur.morechickens.api.events;

import fr.traqueur.morechickens.api.ChickenData;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Called when a player is about to put a chicken back in the world.
 * When it is cancelled, the player keeps the item.
 */
public class ChickenReleaseEvent extends PlayerEvent implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();

    private final ChickenData data;
    private final Location location;
    private boolean cancelled;

    /**
     * Creates the event.
     *
     * @param player   the player
     * @param data     the data of the chicken
     * @param location the place where it will be
     */
    public ChickenReleaseEvent(@NotNull Player player, @NotNull ChickenData data, @NotNull Location location) {
        super(player);
        this.data = data;
        this.location = location;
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
     * Gets what the item holds.
     *
     * @return the data of the chicken
     */
    public @NotNull ChickenData getData() {
        return this.data;
    }

    /**
     * Gets the place where the chicken will be.
     *
     * @return a copy of the location
     */
    public @NotNull Location getLocation() {
        return this.location.clone();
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
