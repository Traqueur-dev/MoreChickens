package fr.traqueur.morechickens.machines;

import fr.traqueur.ingenia.api.Job;
import fr.traqueur.ingenia.api.Machine;
import fr.traqueur.ingenia.api.Processor;
import fr.traqueur.morechickens.chickens.ChickenManagerImpl;
import fr.traqueur.morechickens.settings.RoostOptions;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Optional;

/**
 * The work of a roost: its chickens stay there and lay their resource without end.
 */
record RoostProcessor(ChickenManagerImpl chickens, RoostOptions options, MachineDisplays shown) implements Processor {

    @Override
    public boolean accepts(ItemStack item) {
        return this.chickens.isChicken(item);
    }

    @Override
    public Optional<Job> next(ItemStack input, Machine machine) {
        int count = input.getAmount();
        return this.chickens.get(input).map(chicken -> {
            this.shown.watch(machine.location().getBlock(), MachineDisplays.Kind.CHICKENS, this.options.chickenModel());
            double work = WorkTime.work(chicken, this.chickens.settings().layTime().draw());
            return new Job(0, WorkTime.ticks(work, WorkTime.power(chicken, count), this.options.speed()), done -> {
                // This time was for all of them: the ones that are left did not work enough
                if (done.input(0).getAmount() < count) {
                    return List.of();
                }
                int items = this.chickens.settings().items(chicken.stats().gain());
                return List.of(chicken.type().resource().asQuantity(items));
            });
        });
    }
}
