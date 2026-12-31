package fr.traqueur.morechickens.listeners;

import com.destroystokyo.paper.event.entity.EntityAddToWorldEvent;
import fr.traqueur.morechickens.MoreChickens;
import fr.traqueur.morechickens.api.ChickenData;
import fr.traqueur.morechickens.api.ChickenType;
import fr.traqueur.morechickens.api.Stats;
import fr.traqueur.morechickens.chickens.ChickenManagerImpl;
import fr.traqueur.morechickens.chickens.NaturalSpawns;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.GameRule;
import org.bukkit.HeightMap;
import org.bukkit.Location;
import org.bukkit.Tag;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Chicken;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
import org.bukkit.event.world.ChunkLoadEvent;

import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Gives a type to the chickens of nature, and adds the groups of the biomes that have none.
 */
public class SpawnListener implements Listener {

    private static final int FLOCK_RADIUS = 4;
    private static final int FLOCK_HEIGHT = 3;

    private final MoreChickens plugin;
    private final ChickenManagerImpl chickens;

    public SpawnListener(MoreChickens plugin) {
        this.plugin = plugin;
        this.chickens = plugin.chickens();
    }

    // The chickens that come with the terrain fire no CreatureSpawnEvent
    @EventHandler
    public void onAdd(EntityAddToWorldEvent event) {
        if (!(event.getEntity() instanceof Chicken chicken) || this.chickens.refresh(chicken)) {
            return;
        }
        // One that already lived was there before the plugin
        if (!this.chickens.settings().naturalSpawn() || chicken.getEntitySpawnReason() != SpawnReason.NATURAL
                || chicken.getTicksLived() > 0) {
            return;
        }
        // A normal one is written too, so that it is never drawn again
        ChickenType type = this.chickens.spawns().draw(chicken)
                .or(() -> this.chickens.type(ChickenType.NORMAL))
                .orElseThrow();
        this.chickens.set(chicken, new ChickenData(type, Stats.BASE));
    }

    @EventHandler
    public void onChunkLoad(ChunkLoadEvent event) {
        if (!event.isNewChunk() || !this.chickens.settings().naturalSpawn()
                || !Boolean.TRUE.equals(event.getWorld().getGameRuleValue(GameRule.DO_MOB_SPAWNING))) {
            return;
        }
        for (NaturalSpawns.FlockSpawn flock : this.chickens.spawns().flocks()) {
            if (ThreadLocalRandom.current().nextDouble(100) < flock.settings().chance()) {
                // The chunk takes no entity while it is loading
                Bukkit.getScheduler().runTask(this.plugin, () -> this.spawnFlock(event.getChunk(), flock));
            }
        }
    }

    private void spawnFlock(Chunk chunk, NaturalSpawns.FlockSpawn flock) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        World world = chunk.getWorld();
        int x = random.nextInt(16);
        int z = random.nextInt(16);
        // Under a ceiling, the highest block is the roof: a random height is needed
        int top = world.hasCeiling()
                ? world.getMinHeight() + random.nextInt(1, world.getLogicalHeight() - 1)
                : chunk.getWorld().getHighestBlockYAt(chunk.getX() * 16 + x, chunk.getZ() * 16 + z, HeightMap.MOTION_BLOCKING_NO_LEAVES) + 1;
        Block center = this.findGround(chunk, x, z, top, world.hasCeiling() ? world.getMinHeight() + 1 : top).orElse(null);
        if (center == null || !flock.biomes().contains(center.getBiome().getKey())) {
            return;
        }

        int size = random.nextInt(flock.settings().min(), flock.settings().max() + 1);
        for (int tries = size * 4; size > 0 && tries > 0; tries--) {
            int nearX = Math.clamp(x + random.nextInt(-FLOCK_RADIUS, FLOCK_RADIUS + 1), 0, 15);
            int nearZ = Math.clamp(z + random.nextInt(-FLOCK_RADIUS, FLOCK_RADIUS + 1), 0, 15);
            Optional<Block> ground = this.findGround(chunk, nearX, nearZ, center.getY() + FLOCK_HEIGHT, center.getY() - FLOCK_HEIGHT);
            if (ground.isPresent()) {
                Location location = ground.get().getLocation().add(0.5, 0, 0.5);
                location.setYaw(random.nextFloat(360));
                this.chickens.create(location, new ChickenData(flock.type(), Stats.BASE)).spawnAt(location, SpawnReason.NATURAL);
                size--;
            }
        }
    }

    private Optional<Block> findGround(Chunk chunk, int x, int z, int top, int bottom) {
        World world = chunk.getWorld();
        for (int y = Math.min(top, world.getMaxHeight() - 2); y >= Math.max(bottom, world.getMinHeight() + 1); y--) {
            Block feet = chunk.getBlock(x, y, z);
            if (feet.getRelative(0, -1, 0).isSolid() && this.isFree(feet) && this.isFree(feet.getRelative(0, 1, 0))) {
                return Optional.of(feet);
            }
        }
        return Optional.empty();
    }

    private boolean isFree(Block block) {
        return block.isPassable() && !block.isLiquid() && !Tag.FIRE.isTagged(block.getType());
    }
}
