package com.lne.neoforge.compat.irons;

import lne.LneMod;
import net.tiny_config.ConfigManager;

import java.util.LinkedHashMap;

public class IronsConfig {
    public static class MobSpell {
        public boolean enabled = true;
        public int min_level = 1;
        public int max_level = 1;
        public int cooldown_ticks = 200;

        MobSpell() {}

        MobSpell(int minLevel, int maxLevel, int cooldownTicks) {
            this.min_level = minLevel;
            this.max_level = maxLevel;
            this.cooldown_ticks = cooldownTicks;
        }
    }

    public float frost_staff_ice_spell_power = 0.2F;
    public float frost_staff_mana_regen = 0.35F;
    public LinkedHashMap<String, LinkedHashMap<String, MobSpell>> mob_spells = defaultMobSpells();

    private static ConfigManager<IronsConfig> manager;

    static IronsConfig get() {
        if (manager == null) {
            manager = new ConfigManager<IronsConfig>("irons_v1", new IronsConfig())
                    .builder()
                    .setDirectory(LneMod.MOD_ID)
                    .sanitize(true)
                    .build();
            manager.refresh();
            manager.value.addMissingMobSpells();
            manager.save();
        }
        return manager.value;
    }

    MobSpell mobSpell(String entityId, String spellId) {
        var spells = mob_spells.get(entityId);
        MobSpell spell = spells == null ? null : spells.get(spellId);
        if (spell == null) {
            var defaults = defaultMobSpells().get(entityId);
            spell = defaults == null ? null : defaults.get(spellId);
        }
        return spell != null ? spell : new MobSpell();
    }

    private void addMissingMobSpells() {
        if (mob_spells == null) mob_spells = new LinkedHashMap<>();
        defaultMobSpells().forEach((entity, spells) -> {
            var existing = mob_spells.computeIfAbsent(entity, key -> new LinkedHashMap<>());
            spells.forEach(existing::putIfAbsent);
        });
    }

    private static LinkedHashMap<String, LinkedHashMap<String, MobSpell>> defaultMobSpells() {
        var map = new LinkedHashMap<String, LinkedHashMap<String, MobSpell>>();
        put(map, "loot_n_explore:frozen_magician", "irons_spellbooks:cone_of_cold", new MobSpell(2, 3, 200));
        put(map, "loot_n_explore:frozen_magician", "irons_spellbooks:ice_block", new MobSpell(1, 1, 260));
        put(map, "loot_n_explore:general_frozen_magician", "irons_spellbooks:cone_of_cold", new MobSpell(3, 4, 180));
        put(map, "loot_n_explore:general_frozen_magician", "irons_spellbooks:ice_block", new MobSpell(2, 3, 220));
        put(map, "loot_n_explore:general_frozen_magician", "irons_spellbooks:ice_spikes", new MobSpell(3, 4, 160));
        put(map, "loot_n_explore:general_frozen_magician", "irons_spellbooks:ice_tomb", new MobSpell(3, 4, 600));
        put(map, "loot_n_explore:frost_monarch", "irons_spellbooks:cone_of_cold", new MobSpell(5, 5, 240));
        put(map, "loot_n_explore:frost_monarch", "loot_n_explore:icicle_barrage", new MobSpell(6, 8, 220));
        return map;
    }

    private static void put(LinkedHashMap<String, LinkedHashMap<String, MobSpell>> map, String entity, String spell, MobSpell value) {
        map.computeIfAbsent(entity, key -> new LinkedHashMap<>()).put(spell, value);
    }
}
