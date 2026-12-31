package fr.traqueur.morechickens.chickens;

import fr.traqueur.morechickens.api.ChickenType;
import fr.traqueur.morechickens.settings.SpawnSettings;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.tag.TagKey;
import net.kyori.adventure.key.Key;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.block.Biome;
import org.bukkit.entity.Chicken;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * Where the types of chicken appear in nature.
 *
 * @param rates  the types that replace a part of the chickens of Minecraft, by biome
 * @param flocks the types that appear in groups with the terrain
 */
public record NaturalSpawns(Map<Key, List<Rate>> rates, List<FlockSpawn> flocks) {

    /**
     * @param chance the percentage of the chickens of a biome
     */
    public record Rate(ChickenType type, double chance) {}

    public record FlockSpawn(ChickenType type, Set<Key> biomes, SpawnSettings.Flock settings) {}

    /**
     * Finds the biomes of each type. A mistake in the names or in the chances is only a warning: the biome can come from
     * a datapack that is not there yet.
     */
    static NaturalSpawns of(Collection<Species> types, Logger logger) {
        Map<Key, List<Rate>> rates = new HashMap<>();
        List<FlockSpawn> flocks = new ArrayList<>();
        for (Species type : types) {
            SpawnSettings spawn = type.settings().spawn();
            if (spawn == null) {
                continue;
            }
            Set<Key> biomes = biomes(type, spawn.biomes(), logger);
            if (spawn.flock() != null) {
                flocks.add(new FlockSpawn(type, biomes, spawn.flock()));
            } else {
                biomes.forEach(biome -> rates.computeIfAbsent(biome, key -> new ArrayList<>()).add(new Rate(type, spawn.chance())));
            }
        }

        List<Key> crowded = rates.keySet().stream()
                .filter(biome -> rates.get(biome).stream().mapToDouble(Rate::chance).sum() > 100)
                .sorted()
                .toList();
        if (!crowded.isEmpty()) {
            logger.warn("chickens.yml: the chances of 'spawn' go over 100 in {} biome(s), such as {}. The last chickens of the file appear less than written",
                    crowded.size(), crowded.getFirst().asString());
        }
        return new NaturalSpawns(rates, flocks);
    }

    private static Set<Key> biomes(ChickenType type, List<String> names, Logger logger) {
        Registry<Biome> registry = RegistryAccess.registryAccess().getRegistry(RegistryKey.BIOME);
        if (names.isEmpty()) {
            return registry.stream().map(registry::getKeyOrThrow).collect(Collectors.toSet());
        }
        return names.stream()
                .flatMap(name -> {
                    Collection<Key> found = find(registry, name);
                    if (found.isEmpty()) {
                        logger.warn("chickens.yml, chicken '{}': no biome is named '{}'", type.type(), name);
                    }
                    return found.stream();
                })
                .collect(Collectors.toSet());
    }

    private static Collection<Key> find(Registry<Biome> registry, String name) {
        boolean tag = name.startsWith("#");
        NamespacedKey key = NamespacedKey.fromString(tag ? name.substring(1) : name);
        if (key == null) {
            return List.of();
        }
        if (!tag) {
            return registry.get(key) == null ? List.of() : List.of(key);
        }
        TagKey<Biome> tagKey = TagKey.create(RegistryKey.BIOME, key);
        return registry.hasTag(tagKey)
                ? registry.getTag(tagKey).values().stream().map(TypedKey::key).toList()
                : List.of();
    }

    /**
     * Chooses the type of a chicken that Minecraft adds to the world.
     *
     * @return empty for a normal chicken
     */
    public Optional<ChickenType> draw(Chicken chicken) {
        Key biome = chicken.getLocation().getBlock().getBiome().getKey();
        return pick(this.rates.getOrDefault(biome, List.of()), ThreadLocalRandom.current().nextDouble(100));
    }

    /**
     * @param roll a number from 0 to 100, excluded
     */
    static Optional<ChickenType> pick(List<Rate> rates, double roll) {
        for (Rate rate : rates) {
            roll -= rate.chance();
            if (roll < 0) {
                return Optional.of(rate.type());
            }
        }
        return Optional.empty();
    }
}
