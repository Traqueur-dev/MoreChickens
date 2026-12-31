package fr.traqueur.morechickens.machines;

import fr.traqueur.ingenia.api.Job;
import fr.traqueur.ingenia.api.Machine;
import fr.traqueur.ingenia.api.Processor;
import fr.traqueur.morechickens.api.ChickenData;
import fr.traqueur.morechickens.chickens.ChickenManagerImpl;
import fr.traqueur.morechickens.chickens.Species;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Optional;

/**
 * The work of a roost: its chickens stay there and lay their resource without end.
 *
 * @param speed how many times faster they lay
 */
record RoostProcessor(ChickenManagerImpl chickens, double speed) implements Processor {

    /** @throws IllegalArgumentException with what is wrong in the options of the file */
    static RoostProcessor of(ChickenManagerImpl chickens, ConfigurationSection options) {
        for (String option : options.getKeys(false)) {
            if (!option.equals("speed")) {
                throw new IllegalArgumentException("options." + option + ": does not exist, the only option is speed");
            }
        }
        if (!(options.get("speed", 1) instanceof Number speed
                && speed.doubleValue() > 0 && speed.doubleValue() < Double.POSITIVE_INFINITY)) {
            throw new IllegalArgumentException("options.speed: must be above 0");
        }
        return new RoostProcessor(chickens, speed.doubleValue());
    }

    @Override
    public boolean accepts(ItemStack item) {
        return this.chickens.isChicken(item);
    }

    @Override
    public Optional<Job> next(ItemStack input, Machine machine) {
        int count = input.getAmount();
        return this.chickens.get(input).map(chicken ->
                new Job(0, this.ticks(chicken, count, this.chickens.settings().layTime().draw()), done -> {
                    // This time was for all of them: the ones that are left did not work enough
                    if (done.input(0).getAmount() < count) {
                        return List.of();
                    }
                    int items = this.chickens.settings().items(chicken.stats().gain());
                    return List.of(chicken.type().resource().asQuantity(items));
                }));
    }

    int ticks(ChickenData chicken, int count, int layTime) {
        double time = chicken.type() instanceof Species species ? species.settings().time() : 1;
        double ticks = layTime * time * chicken.type().tier() / (chicken.stats().growth() * count * this.speed);
        return (int) Math.clamp(Math.round(ticks), 1, Integer.MAX_VALUE);
    }
}
