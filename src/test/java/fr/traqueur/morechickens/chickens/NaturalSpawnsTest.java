package fr.traqueur.morechickens.chickens;

import fr.traqueur.morechickens.api.ChickenType;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NaturalSpawnsTest {

    private static final ChickenType LOG = new Species(Species.eggs("log", "Log"), 1, null);
    private static final ChickenType FLINT = new Species(Species.eggs("flint", "Flint"), 1, null);

    @Test
    void eachTypeGetsItsShareAndTheRestIsNormal() {
        List<NaturalSpawns.Rate> rates = List.of(new NaturalSpawns.Rate(LOG, 15), new NaturalSpawns.Rate(FLINT, 5));

        assertEquals(Optional.of(LOG), NaturalSpawns.pick(rates, 0));
        assertEquals(Optional.of(LOG), NaturalSpawns.pick(rates, 14.99));
        assertEquals(Optional.of(FLINT), NaturalSpawns.pick(rates, 15));
        assertEquals(Optional.of(FLINT), NaturalSpawns.pick(rates, 19.99));
        assertEquals(Optional.empty(), NaturalSpawns.pick(rates, 20));
        assertEquals(Optional.empty(), NaturalSpawns.pick(List.of(), 0));
    }
}
