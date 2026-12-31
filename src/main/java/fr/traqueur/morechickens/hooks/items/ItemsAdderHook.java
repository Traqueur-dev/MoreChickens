package fr.traqueur.morechickens.hooks.items;

import dev.lone.itemsadder.api.CustomBlock;
import dev.lone.itemsadder.api.CustomStack;
import dev.lone.itemsadder.api.Events.ItemsAdderLoadDataEvent;
import dev.lone.itemsadder.api.ItemsAdder;
import fr.traqueur.morechickens.api.hooks.ItemProviderHook;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

record ItemsAdderHook(Runnable onLoad) implements ItemProviderHook, LateItems, Listener {

    @Override
    public String name() {
        return "ItemsAdder";
    }

    @Override
    public @Nullable ItemStack item(String id) {
        CustomStack stack = CustomStack.getInstance(id);
        return stack == null ? null : stack.getItemStack();
    }

    @Override
    public @Nullable String id(ItemStack item) {
        CustomStack stack = CustomStack.byItemStack(item);
        return stack == null ? null : stack.getNamespacedID();
    }

    @Override
    public @Nullable String id(Block block) {
        CustomBlock custom = CustomBlock.byAlreadyPlaced(block);
        return custom == null ? null : custom.getNamespacedID();
    }

    @Override
    public void remove(Block block) {
        CustomBlock.remove(block.getLocation());
    }

    @Override
    public boolean areLoaded() {
        return ItemsAdder.areItemsLoaded();
    }

    @EventHandler
    public void onItemsLoaded(ItemsAdderLoadDataEvent event) {
        this.onLoad.run();
    }
}
