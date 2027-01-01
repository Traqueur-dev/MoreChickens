package fr.traqueur.morechickens.chickens;

import fr.traqueur.morechickens.api.ChickenData;
import fr.traqueur.morechickens.api.ChickenType;
import fr.traqueur.morechickens.api.Stats;
import fr.traqueur.morechickens.settings.ChickenSettings;
import fr.traqueur.structura.api.Structura;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeneticsTest {

    @Test
    void aTierIsOneMoreThanTheHighestParent() {
        assertEquals(Map.of("a", 1, "b", 1, "c", 2, "d", 3), Genetics.tiers(Map.of(
                "d", List.of("c", "a"),
                "c", List.of("a", "b"),
                "a", List.of(),
                "b", List.of())));
    }

    @Test
    void aLoopIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> Genetics.tiers(Map.of(
                "a", List.of("b", "c"), "b", List.of("a", "c"), "c", List.of())));
        assertThrows(IllegalArgumentException.class, () -> Genetics.tiers(Map.of("a", List.of("a", "a"))));
    }

    @Test
    void anUnknownParentIsNamed() {
        String message = assertThrows(IllegalArgumentException.class,
                () -> Genetics.tiers(Map.of("iron", List.of("flint", "flint")))).getMessage();
        assertTrue(message.contains("'iron'") && message.contains("'flint'"), message);
    }

    @Test
    void theLowTiersAreBornMoreOften() {
        Species flint = species("flint", 1, "");
        Species white = species("white", 1, "");
        Species iron = species("iron", 2, "parents: [flint, white]");
        List<Species> types = List.of(flint, white, iron);

        // The rule of the mod: (3 - 1), (3 - 1) and (3 - 2) out of 5
        assertEquals(Map.of(flint, 40.0, white, 40.0, iron, 20.0), Genetics.chances(flint, white, types));
        assertEquals(Genetics.chances(flint, white, types), Genetics.chances(white, flint, types));
        assertEquals(Map.of(flint, 100.0), Genetics.chances(flint, flint, types));
        // The tier 1 has twice the chances of the tier 2
        assertEquals(66.666, Genetics.chances(iron, flint, types).get(flint), 0.001);
    }

    @Test
    void aFixedChanceLeavesTheRestToTheOthers() {
        Species flint = species("flint", 1, "");
        Species white = species("white", 1, "");
        Species iron = species("iron", 2, "parents: [flint, white]\nchance: 50");
        assertEquals(Map.of(flint, 25.0, white, 25.0, iron, 50.0), Genetics.chances(flint, white, List.of(flint, white, iron)));

        Species coal = species("coal", 2, "parents: [white, flint]\nchance: 60");
        String message = assertThrows(IllegalArgumentException.class,
                () -> Genetics.chances(flint, white, List.of(flint, white, iron, coal))).getMessage();
        assertTrue(message.contains("'flint'") && message.contains("'white'"), message);
    }

    @Test
    void theDrawFollowsTheChances() {
        Species flint = species("flint", 1, "");
        Species iron = species("iron", 2, "parents: [flint, flint]\nchance: 100");
        Map<ChickenType, Double> chances = new LinkedHashMap<>();
        chances.put(flint, 40.0);
        chances.put(iron, 60.0);

        assertEquals(flint, Genetics.draw(chances, 0));
        assertEquals(flint, Genetics.draw(chances, 39.9));
        assertEquals(iron, Genetics.draw(chances, 40));
        assertEquals(iron, Genetics.draw(chances, 99.9));
        // Never the parents, which have nothing left
        assertEquals(iron, Genetics.draw(Genetics.chances(flint, flint, List.of(flint, iron)), 99.999));
    }

    @Test
    void onlyThreeChickensOfTheSameTypeImproveTheStats() {
        Species flint = species("flint", 1, "");
        Species white = species("white", 1, "");
        Species iron = species("iron", 2, "parents: [flint, white]");
        ChickenData weak = new ChickenData(flint, new Stats(2, 4, 1));
        ChickenData strong = new ChickenData(flint, new Stats(6, 8, 3));
        ChickenData other = new ChickenData(white, new Stats(3, 3, 3));

        // (2 + 6 x 3) / 4, (4 + 8 x 3) / 4 and (1 + 3 x 3) / 4 rounded down
        assertEquals(new Stats(6, 8, 3), Genetics.stats(weak, strong, flint, () -> 1));
        assertEquals(new Stats(10, 10, 10), Genetics.stats(strong, strong, flint, () -> 9));
        assertEquals(weak.stats(), Genetics.stats(weak, other, flint, () -> 1));
        assertEquals(other.stats(), Genetics.stats(weak, other, white, () -> 1));
        assertEquals(Stats.BASE, Genetics.stats(weak, other, iron, () -> 1));
    }

    private static Species species(String type, int tier, String more) {
        return new Species(Structura.parse("type: " + type + "\ndisplay-name: Chicken\nlays: { material: EGG }\n" + more, ChickenSettings.class), tier, null);
    }
}
