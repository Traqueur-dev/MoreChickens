package fr.traqueur.morechickens.machines;

import fr.traqueur.ingenia.api.Ingenia;
import fr.traqueur.ingenia.api.Job;
import fr.traqueur.ingenia.api.Machine;
import fr.traqueur.ingenia.api.Processor;
import fr.traqueur.morechickens.settings.CollectorOptions;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The work of a collector: at each pass, it takes a few items from the machines around it.
 */
record CollectorProcessor(Ingenia ingenia, CollectorOptions options) implements Processor {

    @Override
    public boolean accepts(ItemStack item) {
        return false;
    }

    @Override
    public Optional<Job> next(ItemStack nothing, Machine machine) {
        // Even without anything around: a machine without work sleeps, and would not see a new roost
        return Optional.of(new Job(0, this.options.ticks(), this::collect));
    }

    private List<ItemStack> collect(Machine collector) {
        Block center = collector.location().getBlock();
        int radius = this.options.radius();
        List<ItemStack> items = new ArrayList<>();
        for (int y = 0; y < this.options.height(); y++) {
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    Block block = center.getRelative(x, y, z);
                    Machine machine = block.equals(center) ? null : this.ingenia.at(block);
                    if (machine != null && this.options.from().contains(machine.type().key().getKey())) {
                        items.add(machine.takeOutput(this.options.amount()));
                    }
                }
            }
        }
        return items;
    }
}
