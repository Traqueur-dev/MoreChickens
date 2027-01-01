package fr.traqueur.morechickens.machines;

import fr.traqueur.morechickens.api.ChickenData;
import fr.traqueur.morechickens.api.Stats;
import fr.traqueur.morechickens.chickens.Species;
import fr.traqueur.morechickens.settings.ChickenSettings;
import fr.traqueur.structura.api.Structura;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WorkTimeTest {

    @Test
    void theTierSlowsAndTheGrowthTheCountAndTheSpeedAccelerate() {
        assertEquals(6000, ticks(chicken(1, 1, 1), 1, 1));
        assertEquals(18000, ticks(chicken(3, 1, 1), 1, 1));
        assertEquals(12000, ticks(chicken(1, 2, 1), 1, 1));
        assertEquals(600, ticks(chicken(1, 1, 10), 1, 1));
        assertEquals(375, ticks(chicken(1, 1, 1), 16, 1));
        assertEquals(3000, ticks(chicken(1, 1, 1), 1, 2));
        assertEquals(1, ticks(chicken(1, 1, 1), 1, 1e9));
    }

    private static int ticks(ChickenData chicken, int count, double speed) {
        return WorkTime.ticks(WorkTime.work(chicken, 6000), WorkTime.power(chicken, count), speed);
    }

    private static ChickenData chicken(int tier, double time, int growth) {
        ChickenSettings settings = Structura.parse("{ type: iron, display-name: Iron, lays: { material: IRON_INGOT }, time: " + time + " }", ChickenSettings.class);
        return new ChickenData(new Species(settings, tier, null), new Stats(growth, 1, 1));
    }
}
