package fr.traqueur.morechickens.machines;

import fr.traqueur.morechickens.api.ChickenData;
import fr.traqueur.morechickens.api.Stats;
import fr.traqueur.morechickens.chickens.Species;
import fr.traqueur.morechickens.settings.ChickenSettings;
import fr.traqueur.morechickens.settings.GlobalSettings;
import fr.traqueur.structura.api.Structura;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RoostProcessorTest {

    @Test
    void theTierSlowsAndTheGrowthTheCountAndTheSpeedAccelerate() {
        RoostProcessor roost = new RoostProcessor(null, 1);

        assertEquals(6000, roost.ticks(chicken(1, 1, 1), 1, 6000));
        assertEquals(18000, roost.ticks(chicken(3, 1, 1), 1, 6000));
        assertEquals(12000, roost.ticks(chicken(1, 2, 1), 1, 6000));
        assertEquals(600, roost.ticks(chicken(1, 1, 10), 1, 6000));
        assertEquals(375, roost.ticks(chicken(1, 1, 1), 16, 6000));
        assertEquals(3000, new RoostProcessor(null, 2).ticks(chicken(1, 1, 1), 1, 6000));
        assertEquals(1, new RoostProcessor(null, 1e9).ticks(chicken(1, 1, 1), 1, 6000));
    }

    @Test
    void theGainOfTheModGivesOneTwoOrThreeItems() {
        GlobalSettings settings = Structura.loadFromResource("/config.yml", GlobalSettings.class);

        assertEquals(1, settings.items(1));
        assertEquals(1, settings.items(4));
        assertEquals(2, settings.items(5));
        assertEquals(2, settings.items(9));
        assertEquals(3, settings.items(10));
    }

    @Test
    void theMistakesOfTheOptionsAreRefused() throws InvalidConfigurationException {
        assertEquals(1, roost("").speed());
        assertEquals(0.5, roost("speed: 0.5").speed());
        for (String options : new String[]{"speed: 0", "speed: -1", "speed: fast", "speed: .nan", "sped: 2"}) {
            assertThrows(IllegalArgumentException.class, () -> roost(options), options);
        }
    }

    private static RoostProcessor roost(String options) throws InvalidConfigurationException {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.loadFromString(options);
        return RoostProcessor.of(null, yaml);
    }

    private static ChickenData chicken(int tier, double time, int growth) {
        ChickenSettings settings = Structura.parse("{ type: iron, display-name: Iron, lays: { material: IRON_INGOT }, time: " + time + " }", ChickenSettings.class);
        return new ChickenData(new Species(settings, tier), new Stats(growth, 1, 1));
    }
}
