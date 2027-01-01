package fr.traqueur.morechickens.chickens;

import fr.traqueur.morechickens.api.ChickenData;
import fr.traqueur.morechickens.api.ChickenType;
import fr.traqueur.morechickens.api.Stats;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntSupplier;

/**
 * The rules between the types of chicken. Nothing here needs a server.
 */
public final class Genetics {

    private Genetics() {
    }

    /**
     * Gets the tier of each type: 1 without parents, otherwise one more than its highest parent.
     *
     * @param parents the parents of each type, or an empty list
     * @throws IllegalArgumentException if a parent is unknown, or if a type descends from itself
     */
    public static Map<String, Integer> tiers(Map<String, List<String>> parents) {
        Map<String, Integer> tiers = new HashMap<>();
        parents.keySet().forEach(type -> tier(type, parents, tiers));
        return tiers;
    }

    private static int tier(String type, Map<String, List<String>> parents, Map<String, Integer> tiers) {
        Integer known = tiers.get(type);
        if (known != null) {
            if (known == 0) {
                throw new IllegalArgumentException("chicken '" + type + "' descends from itself");
            }
            return known;
        }
        // 0 while its parents are read
        tiers.put(type, 0);
        int tier = 1;
        for (String parent : parents.get(type)) {
            if (!parents.containsKey(parent)) {
                throw new IllegalArgumentException("chicken '" + type + "' has an unknown parent '" + parent + "'");
            }
            tier = Math.max(tier, tier(parent, parents, tiers) + 1);
        }
        tiers.put(type, tier);
        return tier;
    }

    /**
     * Gets what two chickens can give: their own types, and the ones born of them. A type with a {@code chance} has it, and
     * the others share the rest: the lower their tier, the more often they are born.
     *
     * @param types every type
     * @return the percentage of each possible type
     * @throws IllegalArgumentException if the fixed chances are above 100 together
     */
    public static Map<ChickenType, Double> chances(ChickenType first, ChickenType second, Collection<? extends ChickenType> types) {
        Map<ChickenType, Double> chances = new LinkedHashMap<>();
        List<ChickenType> others = new ArrayList<>(List.of(first, second));
        double rest = 100;
        for (ChickenType type : types) {
            if (!isBornOf(type, first, second)) {
                continue;
            }
            if (type instanceof Species species && species.settings().chance() != null) {
                chances.put(type, species.settings().chance());
                rest -= species.settings().chance();
            } else {
                others.add(type);
            }
        }
        if (rest < 0) {
            throw new IllegalArgumentException("the children of '" + first.type() + "' and '" + second.type()
                    + "' have more than 100 % of 'chance' together");
        }

        int highest = others.stream().mapToInt(ChickenType::tier).max().orElseThrow();
        int total = others.stream().mapToInt(type -> highest + 1 - type.tier()).sum();
        for (ChickenType type : others) {
            // Two parents of the same type count twice
            chances.merge(type, rest * (highest + 1 - type.tier()) / total, Double::sum);
        }
        return chances;
    }

    private static boolean isBornOf(ChickenType type, ChickenType first, ChickenType second) {
        return type.parents().equals(List.of(first.type(), second.type()))
                || type.parents().equals(List.of(second.type(), first.type()));
    }

    /**
     * @param roll a number from 0 to 100, without 100
     */
    static ChickenType draw(Map<ChickenType, Double> chances, double roll) {
        ChickenType last = null;
        for (Map.Entry<ChickenType, Double> chance : chances.entrySet()) {
            if (chance.getValue() <= 0) {
                continue;
            }
            last = chance.getKey();
            roll -= chance.getValue();
            if (roll < 0) {
                break;
            }
        }
        // The last one also takes what the rounding left
        return last;
    }

    /**
     * Gets the stats of a child. With the type of both its parents, it is better than them. With the type of one, it has the
     * stats of this one. With a new type, it starts again from the lowest ones.
     *
     * @param bonus what each stat gets on top of its parents, asked once for each
     */
    static Stats stats(ChickenData first, ChickenData second, ChickenType child, IntSupplier bonus) {
        boolean likeFirst = child.type().equals(first.type().type());
        boolean likeSecond = child.type().equals(second.type().type());
        if (!likeFirst || !likeSecond) {
            return likeFirst ? first.stats() : likeSecond ? second.stats() : Stats.BASE;
        }
        Stats a = first.stats();
        Stats b = second.stats();
        return new Stats(
                mix(a.growth(), a.strength(), b.growth(), b.strength(), bonus),
                mix(a.gain(), a.strength(), b.gain(), b.strength(), bonus),
                mix(a.strength(), a.strength(), b.strength(), b.strength(), bonus));
    }

    // The strongest parent counts more
    private static int mix(int first, int firstStrength, int second, int secondStrength, IntSupplier bonus) {
        int average = (first * firstStrength + second * secondStrength) / (firstStrength + secondStrength);
        return Math.clamp((long) average + bonus.getAsInt(), Stats.MIN, Stats.MAX);
    }
}
