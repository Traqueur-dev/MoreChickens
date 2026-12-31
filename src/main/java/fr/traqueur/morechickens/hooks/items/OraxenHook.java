package fr.traqueur.morechickens.hooks.items;

import fr.traqueur.morechickens.api.hooks.ItemProviderHook;
import io.th0rgal.oraxen.api.OraxenBlocks;
import io.th0rgal.oraxen.api.OraxenItems;
import io.th0rgal.oraxen.api.events.OraxenItemsLoadedEvent;
import io.th0rgal.oraxen.items.ItemBuilder;
import io.th0rgal.oraxen.mechanics.Mechanic;
import io.th0rgal.oraxen.utils.drops.Drop;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

record OraxenHook(Runnable onLoad) implements ItemProviderHook, Listener {

    @Override
    public String name() {
        return "Oraxen";
    }

    @Override
    public @Nullable ItemStack item(String id) {
        ItemBuilder builder = OraxenItems.getItemById(id);
        return builder == null ? null : builder.build();
    }

    @Override
    public @Nullable String id(ItemStack item) {
        return OraxenItems.getIdByItem(item);
    }

    @Override
    public @Nullable String id(Block block) {
        Mechanic mechanic = OraxenBlocks.getOraxenBlock(block.getLocation());
        return mechanic == null ? null : mechanic.getItemID();
    }

    @Override
    public void remove(Block block) {
        OraxenBlocks.remove(block.getLocation(), null, Drop.emptyDrop());
    }

    @EventHandler
    public void onItemsLoaded(OraxenItemsLoadedEvent event) {
        this.onLoad.run();
    }
}
