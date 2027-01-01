package fr.traqueur.morechickens.settings;

import fr.traqueur.structura.annotations.Strict;
import fr.traqueur.structura.annotations.defaults.DefaultInt;
import fr.traqueur.structura.annotations.validation.Max;
import fr.traqueur.structura.annotations.validation.Min;
import fr.traqueur.structura.api.Loadable;

import java.util.List;

/**
 * The {@code options} of a collector.
 *
 * @param from   the names of the machines it empties
 * @param radius how far it reaches on each side
 * @param height how many levels it reaches, from its own to the top
 * @param ticks  the time between two passes
 * @param amount the most items taken from each machine at each pass
 */
@Strict
public record CollectorOptions(List<String> from,
                               @DefaultInt(4) @Min(0) @Max(8) int radius,
                               @DefaultInt(3) @Min(1) @Max(16) int height,
                               @DefaultInt(27) @Min(1) int ticks,
                               @DefaultInt(1) @Min(1) @Max(64) int amount) implements Loadable {
}
