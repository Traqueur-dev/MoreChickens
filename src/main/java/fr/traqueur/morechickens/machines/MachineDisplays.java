package fr.traqueur.morechickens.machines;

import fr.traqueur.ingenia.api.Ingenia;
import fr.traqueur.ingenia.api.Machine;
import fr.traqueur.ingenia.api.MachineState;
import fr.traqueur.morechickens.chickens.ChickenManagerImpl;
import fr.traqueur.morechickens.util.Keys;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Directional;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.components.CustomModelDataComponent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Shows what happens inside the machines, when their file gives a model for it: a chicken in each roost that has some, and the
 * closed curtains of each breeder that works.
 * <p>
 * Ingenia does not tell when an item is taken or when a work stops, so the machines are read again and again. Their places are
 * kept in their chunk: a machine that is full or in the middle of its work does not ask for the next one, and nobody would know
 * it after a restart. The entities are never saved.
 */
final class MachineDisplays implements Listener {

    private static final long PERIOD = 5;
    private static final float VIEW_RANGE = 0.5f; // 32 blocks with the default settings of the client
    private static final List<BlockFace> SIDES = List.of(BlockFace.SOUTH, BlockFace.WEST, BlockFace.NORTH, BlockFace.EAST);

    private final Plugin plugin;
    private final Ingenia ingenia;
    private final ChickenManagerImpl chickens;
    private final Map<Block, Shown> machines = new HashMap<>();
    private boolean started;

    enum Kind {
        /** One or more chickens in a roost. */
        CHICKENS(Keys.ROOSTS),
        /** The curtains of a breeder. */
        CURTAINS(Keys.BREEDERS);

        private final NamespacedKey key;

        Kind(NamespacedKey key) {
            this.key = key;
        }
    }

    /** A machine and what it shows now. */
    private static final class Shown {
        private final Kind kind;
        private final String model;
        private @Nullable String variant;
        private @Nullable ItemDisplay display;

        private Shown(Kind kind, String model) {
            this.kind = kind;
            this.model = model;
        }

        private void hide() {
            if (this.display != null) {
                this.display.remove();
                this.display = null;
            }
        }
    }

    MachineDisplays(Plugin plugin, Ingenia ingenia, ChickenManagerImpl chickens) {
        this.plugin = plugin;
        this.ingenia = ingenia;
        this.chickens = chickens;
    }

    /** To call once the machines are known: before, every machine would look like an ordinary block. */
    void start() {
        if (this.started) {
            return;
        }
        this.started = true;
        for (World world : Bukkit.getWorlds()) {
            for (Chunk chunk : world.getLoadedChunks()) {
                this.read(chunk);
            }
        }
        Bukkit.getPluginManager().registerEvents(this, this.plugin);
        Bukkit.getScheduler().runTaskTimer(this.plugin, this::update, 1, PERIOD);
    }

    void close() {
        this.machines.values().forEach(Shown::hide);
        this.machines.clear();
    }

    /**
     * Shows what happens in a machine from now on.
     *
     * @param model the item model to show, or null to show nothing
     */
    void watch(Block block, Kind kind, @Nullable String model) {
        Shown shown = this.machines.get(block);
        if (shown == null ? model == null : shown.kind == kind && shown.model.equals(model)) {
            return;
        }
        if (shown != null) {
            shown.hide();
            this.machines.remove(block);
            this.save(block, shown.kind, null);
        }
        if (model != null) {
            this.machines.put(block, new Shown(kind, model));
            this.save(block, kind, model);
        }
    }

    @EventHandler
    public void onChunkLoad(ChunkLoadEvent event) {
        this.read(event.getChunk());
    }

    private void update() {
        this.machines.entrySet().removeIf(entry -> {
            Block block = entry.getKey();
            Shown shown = entry.getValue();
            if (!block.getWorld().isChunkLoaded(block.getX() >> 4, block.getZ() >> 4)) {
                shown.hide();
                return true;
            }
            Machine machine = this.ingenia.at(block);
            if (machine == null) {
                shown.hide();
                this.save(block, shown.kind, null);
                return true;
            }
            this.show(block, shown, this.variant(shown.kind, machine));
            return false;
        });
    }

    /** What the model has to look like, or null when there is nothing to show. */
    private @Nullable String variant(Kind kind, Machine machine) {
        return switch (kind) {
            case CHICKENS -> this.chickens.get(machine.input(0)).map(chicken -> chicken.type().type()).orElse(null);
            case CURTAINS -> machine.state() == MachineState.RUNNING ? "closed" : null;
        };
    }

    private void show(Block block, Shown shown, @Nullable String variant) {
        if (variant == null) {
            shown.hide();
            return;
        }
        BlockFace front = front(block);
        // A command can remove it
        if (shown.display == null || !shown.display.isValid()) {
            Location center = block.getLocation().toCenterLocation().setDirection(front.getDirection());
            shown.display = block.getWorld().spawn(center, ItemDisplay.class, display -> {
                display.setPersistent(false);
                display.setViewRange(VIEW_RANGE);
                display.setItemStack(item(shown.model, variant));
            });
            shown.variant = variant;
        } else if (!variant.equals(shown.variant)) {
            shown.display.setItemStack(item(shown.model, variant));
            shown.variant = variant;
        }
        float yaw = Location.normalizeYaw(block.getLocation().setDirection(front.getDirection()).getYaw());
        if (Location.normalizeYaw(shown.display.getYaw()) != yaw) {
            shown.display.setRotation(yaw, 0);
        }
        // It is inside a block, where there is no light
        Block light = block.getRelative(front);
        if (light.getWorld().isChunkLoaded(light.getX() >> 4, light.getZ() >> 4)) {
            Display.Brightness brightness = new Display.Brightness(light.getLightFromBlocks(), light.getLightFromSky());
            if (!brightness.equals(shown.display.getBrightness())) {
                shown.display.setBrightness(brightness);
            }
        }
    }

    /** The front of the block, or a side that is not hidden when the block has no front. */
    private static BlockFace front(Block block) {
        if (block.getBlockData() instanceof Directional directional && SIDES.contains(directional.getFacing())) {
            return directional.getFacing();
        }
        return SIDES.stream().filter(side -> {
            Block next = block.getRelative(side);
            return next.getWorld().isChunkLoaded(next.getX() >> 4, next.getZ() >> 4) && !next.getType().isOccluding();
        }).findFirst().orElse(BlockFace.SOUTH);
    }

    private static ItemStack item(String model, String variant) {
        ItemStack item = ItemStack.of(Material.PAPER);
        item.editMeta(meta -> {
            meta.setItemModel(NamespacedKey.fromString(model));
            CustomModelDataComponent data = meta.getCustomModelDataComponent();
            data.setStrings(List.of(variant));
            meta.setCustomModelDataComponent(data);
        });
        return item;
    }

    // ---- The chunks

    private void read(Chunk chunk) {
        for (Kind kind : Kind.values()) {
            this.read(chunk, kind);
        }
    }

    private void read(Chunk chunk, Kind kind) {
        PersistentDataContainer saved = chunk.getPersistentDataContainer().get(kind.key, PersistentDataType.TAG_CONTAINER);
        if (saved == null) {
            return;
        }
        for (NamespacedKey key : saved.getKeys()) {
            String[] place = key.getKey().split("_");
            Block block = chunk.getBlock(Integer.parseInt(place[0]), Integer.parseInt(place[1]), Integer.parseInt(place[2]));
            this.machines.putIfAbsent(block, new Shown(kind, saved.get(key, PersistentDataType.STRING)));
        }
    }

    private void save(Block block, Kind kind, @Nullable String model) {
        PersistentDataContainer chunk = block.getChunk().getPersistentDataContainer();
        PersistentDataContainer saved = chunk.getOrDefault(kind.key, PersistentDataType.TAG_CONTAINER,
                chunk.getAdapterContext().newPersistentDataContainer());
        NamespacedKey key = new NamespacedKey(kind.key.getNamespace(),
                (block.getX() & 15) + "_" + block.getY() + "_" + (block.getZ() & 15));
        if (model == null) {
            saved.remove(key);
        } else {
            saved.set(key, PersistentDataType.STRING, model);
        }
        if (saved.isEmpty()) {
            chunk.remove(kind.key);
        } else {
            chunk.set(kind.key, PersistentDataType.TAG_CONTAINER, saved);
        }
    }
}
