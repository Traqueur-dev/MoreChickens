package fr.traqueur.morechickens.listeners;

import fr.traqueur.morechickens.Messages;
import fr.traqueur.morechickens.MoreChickens;
import fr.traqueur.morechickens.api.ChickenData;
import fr.traqueur.morechickens.api.Stats;
import fr.traqueur.morechickens.api.events.ChickenCatchEvent;
import fr.traqueur.morechickens.api.events.ChickenReleaseEvent;
import fr.traqueur.morechickens.chickens.ChickenManagerImpl;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Chicken;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityBreedEvent;
import org.bukkit.event.entity.EntityDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Catches, releases, teaches and breeds the chickens, and changes what they lay.
 */
public class ChickenListener implements Listener {

    // As after breeding: a chicken cannot be moved to breed again at once
    private static final int BREEDING_COOLDOWN = 6000;

    private final MoreChickens plugin;
    private final ChickenManagerImpl chickens;
    // The tick of the last click of the main hand that did something
    private final Map<Player, Integer> clicks = new WeakHashMap<>();

    public ChickenListener(MoreChickens plugin) {
        this.plugin = plugin;
        this.chickens = plugin.chickens();
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityInteract(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        if (this.isSecondClick(player, event.getHand())) {
            event.setCancelled(true);
            return;
        }
        if (!(event.getRightClicked() instanceof Chicken chicken) || event.getHand() != EquipmentSlot.HAND
                || player.getGameMode() == GameMode.SPECTATOR) {
            return;
        }

        ItemStack item = player.getInventory().getItemInMainHand();
        if (this.chickens.isCatcher(item)) {
            event.setCancelled(true);
            this.clicks.put(player, Bukkit.getCurrentTick());
            this.catchChicken(player, chicken);
        } else if (this.teach(chicken, item)) {
            event.setCancelled(true);
            this.clicks.put(player, Bukkit.getCurrentTick());
            if (player.getGameMode() != GameMode.CREATIVE) {
                item.subtract();
            }
        }
    }

    private void catchChicken(Player player, Chicken chicken) {
        // Dead or already caught by another click
        if (!chicken.isValid()) {
            return;
        }
        if (!chicken.isAdult()) {
            Messages.CATCHER_BABY.send(player);
            return;
        }
        ChickenData data = this.chickens.get(chicken);
        if (!new ChickenCatchEvent(player, chicken, data).callEvent()) {
            return;
        }
        chicken.getWorld().playSound(chicken.getLocation(), Sound.ENTITY_CHICKEN_EGG, 1, 1);
        chicken.getWorld().spawnParticle(Particle.POOF, chicken.getLocation().add(0, 0.4, 0), 10, 0.2, 0.2, 0.2, 0.02);
        chicken.remove();
        player.damageItemStack(EquipmentSlot.HAND, 1);
        this.plugin.give(player, this.chickens.item(data));
        this.plugin.getSLF4JLogger().debug("{} caught the chicken {} of type {}", player.getName(), chicken.getUniqueId(), data.type().type());
    }

    private boolean teach(Chicken chicken, ItemStack item) {
        // The item of a chicken is made of a material too
        if (item.isEmpty() || this.chickens.get(item).isPresent()) {
            return false;
        }
        ChickenData data = this.chickens.get(chicken);
        return data.type().isNormal() && this.chickens.taughtBy(item).map(type -> {
            this.chickens.set(chicken, new ChickenData(type, Stats.BASE, data.name()));
            chicken.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, chicken.getLocation().add(0, 0.4, 0), 10, 0.3, 0.3, 0.3);
            return true;
        }).orElse(false);
    }

    // After Ingenia, which cancels the click on a machine: the chicken in the hand must stay there
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (event.getAction().isRightClick() && this.isSecondClick(player, event.getHand())) {
            event.setCancelled(true);
            return;
        }
        Block block = event.getClickedBlock();
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getHand() != EquipmentSlot.HAND
                || event.useInteractedBlock() == Event.Result.DENY || event.useItemInHand() == Event.Result.DENY
                || block.getType().isInteractable() && !player.isSneaking()) {
            return;
        }

        this.chickens.get(event.getItem()).ifPresent(data -> {
            event.setCancelled(true);
            this.clicks.put(player, Bukkit.getCurrentTick());
            Block target = block.isPassable() ? block : block.getRelative(event.getBlockFace());
            Location location = target.getLocation().add(0.5, 0, 0.5);
            location.setYaw(player.getYaw() + 180);
            if (!new ChickenReleaseEvent(player, data, location).callEvent()) {
                return;
            }
            Chicken chicken = this.chickens.create(location, data);
            chicken.setAge(BREEDING_COOLDOWN);
            // The item only goes once the chicken is in the world, so a refused spawn does not lose it
            if (chicken.spawnAt(location, CreatureSpawnEvent.SpawnReason.CUSTOM)) {
                event.getItem().subtract();
                this.plugin.getSLF4JLogger().debug("{} released a chicken of type {} at {}", player.getName(), data.type().type(), location);
            }
        });
    }

    // The client goes on with the off hand when the main hand did nothing for it: this click must do nothing else
    private boolean isSecondClick(Player player, EquipmentSlot hand) {
        return hand == EquipmentSlot.OFF_HAND && Bukkit.getCurrentTick() - this.clicks.getOrDefault(player, -10) <= 2;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBreed(EntityBreedEvent event) {
        if (event.getEntity() instanceof Chicken child
                && event.getMother() instanceof Chicken mother && event.getFather() instanceof Chicken father) {
            this.chickens.breed(this.chickens.get(mother), this.chickens.get(father), child.getLocation())
                    .ifPresentOrElse(data -> this.chickens.set(child, data), () -> event.setCancelled(true));
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onLay(EntityDropItemEvent event) {
        ItemStack egg = event.getItemDrop().getItemStack();
        // Minecraft 1.21.5 has brown and blue eggs
        if (!(event.getEntity() instanceof Chicken chicken) || !egg.getType().getKey().getKey().endsWith("egg")
                || !this.chickens.settings().layInWorld()) {
            return;
        }
        ItemStack resource = this.chickens.get(chicken).type().resource();
        if (resource.getType() != Material.EGG || resource.hasItemMeta()) {
            event.getItemDrop().setItemStack(resource);
        }
    }
}
