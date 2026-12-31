package fr.traqueur.morechickens.chickens;

import org.junit.jupiter.api.Test;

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
}
