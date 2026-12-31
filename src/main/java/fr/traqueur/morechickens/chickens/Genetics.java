package fr.traqueur.morechickens.chickens;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
}
