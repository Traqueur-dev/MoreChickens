package fr.traqueur.morechickens.hooks.items;

import fr.traqueur.morechickens.api.hooks.ItemProviderHook;
import net.momirealms.craftengine.bukkit.api.CraftEngineBlocks;
import net.momirealms.craftengine.bukkit.api.CraftEngineItems;
import net.momirealms.craftengine.bukkit.api.event.CraftEngineReloadEvent;
import net.momirealms.craftengine.bukkit.item.BukkitItemDefinition;
import net.momirealms.craftengine.core.block.ImmutableBlockState;
import net.momirealms.craftengine.core.util.Key;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

record CraftEngineHook(Runnable onLoad) implements ItemProviderHook, LateItems, Listener {

    @Override
    public String name() {
        return "CraftEngine";
    }

    @Override
    public @Nullable ItemStack item(String id) {
        BukkitItemDefinition item = CraftEngineItems.byId(Key.of(id));
        return item == null ? null : item.buildBukkitItem();
    }

    @Override
    public @Nullable String id(ItemStack item) {
        Key id = CraftEngineItems.getCustomItemId(item);
        return id == null ? null : id.asString();
    }

    @Override
    public @Nullable String id(Block block) {
        ImmutableBlockState state = CraftEngineBlocks.getCustomBlockState(block);
        return state == null || state.isEmpty() ? null : state.owner().value().id().asString();
    }

    @Override
    public void remove(Block block) {
        CraftEngineBlocks.remove(block);
    }

    @Override
    public boolean areLoaded() {
        return !CraftEngineItems.loadedItems().isEmpty();
    }

    @EventHandler
    public void onItemsLoaded(CraftEngineReloadEvent event) {
        this.onLoad.run();
    }
}
