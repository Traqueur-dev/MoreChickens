package fr.traqueur.morechickens.api.events;

import fr.traqueur.morechickens.api.ChickenData;
import org.bukkit.Location;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/**
 * Called when two chickens are about to have a child, in the world or in a breeder.
 * When it is cancelled, there is no child. A breeder still uses its seeds.
 */
public class ChickenBreedEvent extends Event implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();

    private final ChickenData first;
    private final ChickenData second;
    private final Location location;
    private ChickenData child;
    private boolean cancelled;

    /**
     * Creates the event.
     *
     * @param first    the first parent
     * @param second   the second parent
     * @param child    the child that was drawn
     * @param location the place of the birth, or of the breeder
     */
    public ChickenBreedEvent(@NotNull ChickenData first, @NotNull ChickenData second, @NotNull ChickenData child, @NotNull Location location) {
        this.first = first;
        this.second = second;
        this.child = child;
        this.location = location.clone();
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
     * Gets the first parent.
     *
     * @return its data
     */
    public @NotNull ChickenData getFirst() {
        return this.first;
    }

    /**
     * Gets the second parent.
     *
     * @return its data
     */
    public @NotNull ChickenData getSecond() {
        return this.second;
    }

    /**
     * Gets the child.
     *
     * @return its data
     */
    public @NotNull ChickenData getChild() {
        return this.child;
    }

    /**
     * Changes the child.
     *
     * @param child its new data
     */
    public void setChild(@NotNull ChickenData child) {
        this.child = child;
    }

    /**
     * Gets the place of the birth, or of the breeder.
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
