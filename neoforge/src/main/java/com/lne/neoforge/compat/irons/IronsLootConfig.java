package com.lne.neoforge.compat.irons;

import java.util.LinkedHashMap;
import java.util.List;

/**
 * Format of {@code irons_loot_v1.json}: loot table id → entry.
 * {@code rolls}: expected number of picks (binomial, like relic loot); with {@code replace} it is the chance (max 1) to
 * swap the single brushing result for a pick. {@code picks}: loot table ids with weights, rolled for each pick.
 */
public class IronsLootConfig {
    public record Pick(String table, int weight) {}

    public record Entry(float rolls, boolean replace, List<Pick> picks) {}

    public LinkedHashMap<String, Entry> entries = new LinkedHashMap<>();

    public static IronsLootConfig defaults() {
        IronsLootConfig c = new IronsLootConfig();

        for (String t : List.of("bookshelf", "inn", "village/desert", "village/plains_savanna_taiga", "village/snowy",
                "frozen_depths/outpost")) {
            replace(c, "archaeology/" + t, 0.3F, pick("scrolls_t1", 6), pick("ink_low", 3), pick("resources", 3));
        }
        replace(c, "archaeology/frozen_depths/frost_tower", 0.35F, pick("scrolls_t2", 6), pick("ink_low", 3), pick("resources", 3));
        replace(c, "archaeology/stronghold_library", 0.35F, pick("scrolls_t2", 6), pick("ink_low", 3));
        for (String t : List.of("frozen_depths/monarchs_castle", "frozen_depths/monarchs_temple", "frozen_depths/glacial_tomb",
                "woodland_mansion")) {
            replace(c, "archaeology/" + t, 0.4F, pick("scrolls_t3", 6), pick("ink_high", 2), pick("ink_low", 2), pick("resources", 2));
        }

        add(c, "vaults/frozen_depths/outpost/reward", 0.5F, pick("scrolls_t1", 5), pick("ink_low", 3), pick("resources", 3), pick("potions", 2));
        add(c, "vaults/frozen_depths/frost_tower/reward", 0.6F, pick("scrolls_t2", 5), pick("ink_low", 3), pick("resources", 3), pick("potions", 2));
        for (String s : List.of("monarchs_castle", "glacial_tomb")) {
            add(c, "vaults/frozen_depths/" + s + "/reward", 0.75F, pick("scrolls_t3", 5), pick("ink_high", 2), pick("ink_low", 2), pick("resources", 3), pick("frost_spikes", 1));
        }
        for (String s : List.of("frost_tower", "monarchs_castle", "glacial_tomb")) {
            add(c, "vaults/frozen_depths/" + s + "/reward_ominous", 1.0F, pick("scrolls_ominous", 5), pick("ink_high", 3), pick("resources", 2), pick("frost_spikes", 1));
        }

        for (String t : List.of("t1", "t2", "t3")) {
            add(c, "spawners/frozen_depths/" + t + "/consumables", 0.3F, pick("potions", 1));
        }
        add(c, "entities/frozen_depths/frost_monarch", 1.5F, pick("frost_spikes", 4), pick("scrolls_t3", 3), pick("ink_high", 2), pick("resources", 1));
        for (String mob : List.of("general_frozen_magician", "general_frozen_ranger", "general_monarchs_guard", "general_monarchs_soldier")) {
            add(c, "entities/frozen_depths/" + mob, 0.35F, pick("scrolls_t2", 4), pick("ink_low", 3), pick("resources", 3), pick("potions", 2));
        }
        add(c, "gameplay/loot_bags/frostsiege_t3", 0.5F, pick("scrolls_t2", 5), pick("ink_low", 3), pick("resources", 2));
        add(c, "gameplay/loot_bags/frostsiege_t4", 1.0F, pick("scrolls_t3", 5), pick("ink_high", 2), pick("resources", 2), pick("potions_ominous", 1));
        add(c, "spawners/frozen_depths/ominous/consumables", 0.5F, pick("potions_ominous", 1));
        return c;
    }

    private static Pick pick(String table, int weight) {
        return new Pick("loot_n_explore:irons/" + table, weight);
    }

    private static void replace(IronsLootConfig c, String table, float chance, Pick... picks) {
        c.entries.put("loot_n_explore:" + table, new Entry(chance, true, List.of(picks)));
    }

    private static void add(IronsLootConfig c, String table, float rolls, Pick... picks) {
        c.entries.put("loot_n_explore:" + table, new Entry(rolls, false, List.of(picks)));
    }
}
