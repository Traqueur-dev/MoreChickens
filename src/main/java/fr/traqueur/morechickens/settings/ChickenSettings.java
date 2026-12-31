package fr.traqueur.morechickens.settings;

import fr.traqueur.morechickens.api.ChickenType;
import fr.traqueur.structura.annotations.Options;
import fr.traqueur.structura.annotations.defaults.DefaultDouble;
import fr.traqueur.structura.annotations.defaults.DefaultEmpty;
import fr.traqueur.structura.annotations.validation.Pattern;
import fr.traqueur.structura.api.Loadable;
import org.bukkit.Material;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * A type of chicken in {@code chickens.yml}.
 *
 * @param type        the id
 * @param displayName the name in MiniMessage
 * @param lays        the item it lays
 * @param spawn       how it appears in nature, or null
 * @param taughtBy    the item that turns a normal chicken into this type, or null
 * @param parents     the two types to breed to get this one, or an empty list
 * @param chance      the percentage of the births of its parents that give this type, or null for the usual rule
 * @param time        how many times longer it takes to lay in a roost
 * @param model       the id of its 3D model in ModelEngine or BetterModel, or null
 * @param itemModel   the model of its item, or null for the one of {@code config.yml}
 */
public record ChickenSettings(@Pattern(value = "[A-Za-z0-9_.+-]+", message = "a type only has letters, digits and _ - . +") String type,
                              String displayName,
                              ItemSettings lays,
                              @Options(optional = true) @Nullable SpawnSettings spawn,
                              @Options(optional = true) @Nullable String taughtBy,
                              @DefaultEmpty List<String> parents,
                              @Options(optional = true) @Nullable Double chance,
                              @DefaultDouble(1) double time,
                              @Options(optional = true) @Nullable String model,
                              @Options(optional = true) @Nullable String itemModel) implements Loadable {

    public ChickenSettings {
        if (!parents.isEmpty() && parents.size() != 2) {
            throw new IllegalArgumentException("'parents' needs two types");
        }
        if (chance != null) {
            if (parents.isEmpty()) {
                throw new IllegalArgumentException("'chance' is for a type with 'parents'");
            }
            SpawnSettings.checkPercentage(chance);
        }
        if (model != null && type.equals(ChickenType.NORMAL)) {
            throw new IllegalArgumentException("the normal chicken cannot have a 'model'");
        }
        // Written this way to refuse NaN too
        if (!(time > 0 && time < Double.POSITIVE_INFINITY)) {
            throw new IllegalArgumentException("'time' must be above 0");
        }
        ItemSettings.checkModel(itemModel);
    }

    /**
     * @throws IllegalArgumentException if there is no such item
     */
    public Material teacher() {
        return ItemSettings.material(this.taughtBy);
    }
}
