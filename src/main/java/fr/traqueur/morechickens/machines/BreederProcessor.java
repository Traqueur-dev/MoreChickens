package fr.traqueur.morechickens.machines;

import fr.traqueur.ingenia.api.Job;
import fr.traqueur.ingenia.api.Machine;
import fr.traqueur.ingenia.api.Processor;
import fr.traqueur.morechickens.api.ChickenData;
import fr.traqueur.morechickens.chickens.ChickenManagerImpl;
import fr.traqueur.morechickens.hooks.items.Items;
import fr.traqueur.morechickens.settings.BreederOptions;
import fr.traqueur.morechickens.settings.GlobalSettings;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * The work of a breeder: its two parents stay there, and each birth takes seeds.
 */
record BreederProcessor(ChickenManagerImpl chickens, BreederOptions options, Items items, Set<String> seeds,
                        MachineDisplays shown) implements Processor {

    private static final String FIRST = "parent-1";
    private static final String SECOND = "parent-2";

    /** The chickens of a slot, as they were when the work started. */
    private record Parent(ChickenData chicken, int count) {

        int power() {
            return WorkTime.power(this.chicken, this.count);
        }
    }

    BreederProcessor(ChickenManagerImpl chickens, BreederOptions options, Items items, MachineDisplays shown) {
        this(chickens, options, items, options.seeds().stream().map(Items::name).collect(Collectors.toUnmodifiableSet()), shown);
    }

    @Override
    public boolean accepts(ItemStack item) {
        return !this.chickens.isChicken(item) && this.seeds.contains(this.items.name(item));
    }

    @Override
    public boolean accepts(String slot, ItemStack item) {
        return (slot.equals(FIRST) || slot.equals(SECOND)) && this.chickens.isChicken(item);
    }

    @Override
    public Optional<Job> next(ItemStack input, Machine machine) {
        return this.parent(machine, FIRST).flatMap(first -> this.parent(machine, SECOND).map(second -> {
            this.shown.watch(machine.location().getBlock(), MachineDisplays.Kind.CURTAINS, this.options.curtainModel());
            GlobalSettings.Range time = this.chickens.settings().layTime();
            // The slowest parent decides
            double work = Math.max(WorkTime.work(first.chicken(), time.draw()), WorkTime.work(second.chicken(), time.draw()));
            int power = Math.min(first.power(), second.power());
            return new Job(this.options.seedsPerBirth(), WorkTime.ticks(work, power, this.options.speed()),
                    done -> this.birth(first, second, power, done));
        }));
    }

    private Optional<Parent> parent(Machine machine, String slot) {
        ItemStack item = machine.item(slot);
        return this.chickens.get(item).map(chicken -> new Parent(chicken, item.getAmount()));
    }

    private List<ItemStack> birth(Parent first, Parent second, int power, Machine machine) {
        // Taking or swapping a parent stops the work, but not taking a part of the stack: this time was for all of them
        int left = Math.min(this.parent(machine, FIRST).map(Parent::power).orElse(0),
                this.parent(machine, SECOND).map(Parent::power).orElse(0));
        if (left < power) {
            return List.of();
        }
        Location center = machine.location().toCenterLocation();
        return this.chickens.breed(first.chicken(), second.chicken(), machine.location()).map(child -> {
            center.getWorld().playSound(center, Sound.ENTITY_CHICKEN_EGG, 0.5f, 0.8f);
            center.getWorld().spawnParticle(Particle.HEART, center.add(0, 0.7, 0), 5, 0.3, 0.1, 0.3);
            return List.of(this.chickens.item(child));
        }).orElse(List.of());
    }
}
