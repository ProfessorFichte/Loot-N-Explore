package lne.compat;

import java.util.Map;

public final class IronsAttributes {
    private static final Map<String, String> SPELL_POWER_TO_IRONS = Map.of(
            "spell_power:frost", "irons_spellbooks:ice_spell_power",
            "spell_power:arcane", "irons_spellbooks:evocation_spell_power",
            "spell_power:soul", "irons_spellbooks:blood_spell_power",
            "spell_power:water", "irons_spellbooks:nature_spell_power",
            "spell_power:generic", "irons_spellbooks:spell_power",
            "spell_power:haste", "irons_spellbooks:cast_time_reduction",
            "spell_power:critical_chance", "irons_spellbooks:cooldown_reduction");

    private IronsAttributes() {}

    public static String translate(String attribute) {
        return SPELL_POWER_TO_IRONS.getOrDefault(attribute, attribute);
    }
}
