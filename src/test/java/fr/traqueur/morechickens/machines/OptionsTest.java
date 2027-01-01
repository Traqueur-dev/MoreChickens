package fr.traqueur.morechickens.machines;

import fr.traqueur.morechickens.settings.BreederOptions;
import fr.traqueur.morechickens.settings.CollectorOptions;
import fr.traqueur.morechickens.settings.RoostOptions;
import fr.traqueur.structura.api.Loadable;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OptionsTest {

    @Test
    void theOptionsAreReadWithTheirDefaults() throws InvalidConfigurationException {
        assertEquals(1, read("", RoostOptions.class).speed());
        assertEquals(2, read("speed: 2", RoostOptions.class).speed());
        assertNull(read("", RoostOptions.class).chickenModel());
        assertEquals("pack:chicken", read("chicken-model: \"pack:chicken\"", RoostOptions.class).chickenModel());
        assertEquals("pack:curtains", read("seeds: [wheat_seeds]\ncurtain-model: \"pack:curtains\"", BreederOptions.class).curtainModel());
        assertEquals(new BreederOptions(1, List.of("wheat_seeds"), 2, null), read("seeds: [wheat_seeds]", BreederOptions.class));
        assertEquals(new CollectorOptions(List.of("roost"), 4, 3, 27, 1), read("from: [roost]", CollectorOptions.class));
    }

    @Test
    void theMistakesAreRefusedWithTheNameOfTheOption() {
        for (String options : List.of("speed: 0", "speed: -1", "speed: fast", "speed: .nan", "sped: 2")) {
            assertRefused("spe", options, RoostOptions.class);
        }
        assertRefused("not a model", "chicken-model: \"not a model\"", RoostOptions.class);
        assertRefused("not a model", "seeds: [wheat_seeds]\ncurtain-model: \"not a model\"", BreederOptions.class);
        assertRefused("seeds", "speed: 1", BreederOptions.class);
        assertRefused("from", "radius: 4", CollectorOptions.class);
        assertRefused("radius", "from: [roost]\nradius: 100", CollectorOptions.class);
        assertRefused("seeds-per-birth", "seeds: [wheat_seeds]\nseeds-per-birth: 0", BreederOptions.class);
    }

    private static void assertRefused(String expected, String options, Class<? extends Loadable> type) {
        String message = assertThrows(IllegalArgumentException.class, () -> read(options, type), options).getMessage();
        assertTrue(message.contains(expected), message);
    }

    private static <T extends Loadable> T read(String options, Class<T> type) throws InvalidConfigurationException {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.loadFromString(options);
        return ChickenMachines.readOptions(yaml, type);
    }
}
