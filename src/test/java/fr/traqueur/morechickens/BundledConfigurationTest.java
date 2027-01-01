package fr.traqueur.morechickens;

import fr.traqueur.morechickens.api.ChickenType;
import fr.traqueur.morechickens.chickens.Genetics;
import fr.traqueur.morechickens.settings.ChickenSettings;
import fr.traqueur.morechickens.settings.ChickensSettings;
import fr.traqueur.morechickens.settings.GlobalSettings;
import fr.traqueur.morechickens.settings.SpawnSettings;
import fr.traqueur.structura.api.Structura;
import fr.traqueur.structura.exceptions.StructuraException;
import org.bukkit.Material;
import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks the files shipped in the jar, the ones a server gets on its first start.
 */
class BundledConfigurationTest {

    @Test
    void configLoadsWithExistingMaterials() {
        GlobalSettings settings = Structura.loadFromResource("/config.yml", GlobalSettings.class);

        assertMaterial(settings.catcher().item().material());
        assertMaterial(settings.chickenItem().material());
        assertEquals(List.of(1, 1, 2, 2, 3), Stream.of(1, 4, 5, 9, 10).map(settings::items).toList());
    }

    @Test
    void everyChickenCanBeFoundOrBred() {
        Map<String, ChickenSettings> chickens = chickens();
        Map<String, Integer> tiers = Genetics.tiers(chickens.values().stream()
                .collect(Collectors.toMap(ChickenSettings::type, ChickenSettings::parents)));

        assertEquals(49, chickens.size());
        assertEquals(5, tiers.get("emerald"));
        assertEquals(6, tiers.get("xp"));
        for (ChickenSettings chicken : chickens.values()) {
            assertMaterial(chicken.lays().material());
            assertTrue(chicken.type().equals(ChickenType.NORMAL) || chicken.spawn() != null
                    || chicken.taughtBy() != null || !chicken.parents().isEmpty(), chicken.type());
            if (chicken.taughtBy() != null) {
                assertMaterial(chicken.taughtBy());
            }
        }
    }

    @Test
    void theMistakesOfAChickenAreRefused() {
        assertDoesNotThrow(() -> chicken(""));
        assertDoesNotThrow(() -> chicken("spawn: { chance: 100 }"));
        assertThrows(StructuraException.class, () -> chicken("spawn: { biomes: [plains] }"));
        assertThrows(StructuraException.class, () -> chicken("spawn: { chance: 5, flock: { chance: 2, min: 3, max: 5 } }"));
        assertThrows(StructuraException.class, () -> chicken("spawn: { chance: 0 }"));
        assertThrows(StructuraException.class, () -> chicken("spawn: { chance: .nan }"));
        assertThrows(StructuraException.class, () -> chicken("spawn: { flock: { chance: 2, min: 5, max: 3 } }"));
        assertThrows(StructuraException.class, () -> chicken("parents: [flint]"));
        assertThrows(StructuraException.class, () -> chicken("time: 0"));
        assertDoesNotThrow(() -> chicken("parents: [flint, white]\nchance: 20"));
        assertThrows(StructuraException.class, () -> chicken("parents: [flint, white]\nchance: 101"));
        assertThrows(StructuraException.class, () -> chicken("chance: 20"));
        assertThrows(StructuraException.class, () -> chicken("item-model: 'my pack:iron'"));
        assertThrows(StructuraException.class, () -> Structura.parse("{ type: normal, display-name: Chicken, lays: { material: EGG }, model: chicken }", ChickenSettings.class));
        assertThrows(StructuraException.class, () -> Structura.parse("{ type: my iron, display-name: Iron, lays: { material: EGG } }", ChickenSettings.class));
    }

    @Test
    void theFlockOfTheNetherIsRead() {
        assertEquals(new SpawnSettings(List.of("nether_wastes"), null, new SpawnSettings.Flock(2, 3, 5)), chickens().get("quartz").spawn());
    }

    @Test
    void messagesFileHasExactlyOneEntryPerMessage() throws IOException {
        // Fails when a constant has no entry in the file
        assertDoesNotThrow(() -> Structura.loadEnumFromResource("/messages.yml", Messages.class));

        // Structura ignores unknown keys, so a typo or a removed message has to be checked apart
        try (InputStream stream = BundledConfigurationTest.class.getResourceAsStream("/messages.yml")) {
            Map<String, Object> file = new Yaml().load(stream);
            assertEquals(Arrays.stream(Messages.values()).map(Structura::keyOf).sorted().toList(),
                    file.keySet().stream().sorted().toList());
        }
    }

    private static ChickenSettings chicken(String line) {
        return Structura.parse("""
                type: iron
                display-name: Iron Chicken
                lays: { material: IRON_INGOT }
                """ + line, ChickenSettings.class);
    }

    private static Map<String, ChickenSettings> chickens() {
        return Structura.loadFromResource("/chickens.yml", ChickensSettings.class).chickens().stream()
                .collect(Collectors.toMap(ChickenSettings::type, chicken -> chicken));
    }

    private static void assertMaterial(String name) {
        assertNotNull(Material.matchMaterial(name), "unknown material: " + name);
    }
}
