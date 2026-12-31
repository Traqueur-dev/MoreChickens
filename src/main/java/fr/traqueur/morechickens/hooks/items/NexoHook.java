package fr.traqueur.morechickens.hooks.items;

import com.nexomc.nexo.api.NexoBlocks;
import com.nexomc.nexo.api.NexoItems;
import com.nexomc.nexo.api.events.NexoItemsLoadedEvent;
import com.nexomc.nexo.items.ItemBuilder;
import com.nexomc.nexo.mechanics.custom_block.CustomBlockMechanic;
import com.nexomc.nexo.mechanics.custom_block.CustomBlockRegistry;
import com.nexomc.nexo.utils.drops.Drop;
import fr.traqueur.morechickens.api.hooks.ItemProviderHook;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

record NexoHook(Runnable onLoad) implements ItemProviderHook, LateItems, Listener {

    @Override
    public String name() {
        return "Nexo";
    }

    @Override
    public @Nullable ItemStack item(String id) {
        ItemBuilder builder = NexoItems.itemFromId(id);
        return builder == null ? null : builder.build();
    }

    @Override
    public @Nullable String id(ItemStack item) {
        return NexoItems.idFromItem(item);
    }

    @Override
    public @Nullable String id(Block block) {
        CustomBlockMechanic mechanic = CustomBlockRegistry.INSTANCE.getMechanic(block);
        return mechanic == null ? null : mechanic.getItemID();
    }

    @Override
    public void remove(Block block) {
        NexoBlocks.remove(block.getLocation(), null, Drop.emptyDrop());
    }

    @Override
    public boolean areLoaded() {
        return !NexoItems.itemNames().isEmpty();
    }

    @EventHandler
    public void onItemsLoaded(NexoItemsLoadedEvent event) {
        this.onLoad.run();
    }
}
