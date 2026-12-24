package lne.compat.items;

import lne.effects.CustomStatusEffect;
import lne.effects.SpecialStatusEffect;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;

import java.util.ArrayList;
import java.util.List;

public class SpellPower_Effects {
    private static final List<CompatEffectEntry> entries = new ArrayList<>();

    public static List<CompatEffectEntry> getEntries() {
        return entries;
    }

    private static CompatEffectEntry entry(String name, String title, String description, StatusEffect effect) {
        return CompatEffectEntry.add(entries, name, title, description, effect);
    }

    public static final CompatEffectEntry ORANGE_JUICE = entry("orange_juice",
            "Orange Juice", "Increases Spell Haste.",
            new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0x00ffff));
    public static final CompatEffectEntry SWEET_CHILLI = entry("sweet_chilli",
            "Sweet Chilli", "Increases Spell Critical Damage.",
            new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0x00ffff));
    public static final CompatEffectEntry FRUIT_ICEWATER = entry("fruit_icewater",
            "Fruit Icewater", "Increases Frost Spell Power.",
            new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0x00ffff));
    public static final CompatEffectEntry CHORUS_EXTRACT = entry("chorus_extract",
            "Chorus Extract", "Increases Arcane Spell Power.",
            new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0x00ffff));
    public static final CompatEffectEntry HOT_CHILLI = entry("hot_chilli",
            "Hot Chilli", "Increases Fire Spell Power.",
            new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0x00ffff));
    public static final CompatEffectEntry HOLY_WATER = entry("holy_water",
            "Holy Water", "Increases Healing Spell Power.",
            new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0x00ffff));
    public static final CompatEffectEntry ENCHANTED_ALE = entry("enchanted_ale",
            "Enchanted Ale", "Increases Spell Critical Chance.",
            new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0x00ffff));
    public static final CompatEffectEntry WIZARDS_ELIXIR = entry("wizards_elixir",
            "Wizards Elixir", "Increases Spell Power and Spell Haste.",
            new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0x00ffff));
    public static final CompatEffectEntry MERLINS_FLASK = entry("merlins_flask",
            "Merlin's Flask", "Increases Spell Power, Spell Haste and Spell Critical Damage.",
            new SpecialStatusEffect(StatusEffectCategory.BENEFICIAL, 0x00ffff));
    public static final CompatEffectEntry CRUSADERS_REST = entry("crusaders_rest",
            "Crusader's Rest", "Increases Spell Healing Power, Attack Damage and Max Health.",
            new SpecialStatusEffect(StatusEffectCategory.BENEFICIAL, 0x00ffff));

    public static void register() {
        CompatEffectEntry.registerAll(entries);
    }
}
