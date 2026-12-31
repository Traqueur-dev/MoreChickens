package fr.traqueur.morechickens.settings;

import fr.traqueur.structura.api.Loadable;

import java.util.List;

/**
 * The file {@code chickens.yml}.
 *
 * @param chickens the types of chicken
 */
public record ChickensSettings(List<ChickenSettings> chickens) implements Loadable {
}
