package lne.compat.items;

import lne.config.TweaksConfig;
import lne.effects.CustomStatusEffect;
import lne.effects.SpecialStatusEffect;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Irons_Effects {
    private static final List<CompatEffectEntry> entries = new ArrayList<>();
    private static final Map<CompatEffectEntry, CompatEffectEntry> variantOf = new HashMap<>();
    private static final Map<RegistryKey<StatusEffect>, RegistryEntry<StatusEffect>> variants = new HashMap<>();
    private static final Map<CompatEffectEntry, String> lore = new HashMap<>();
    public static Runnable attributeApplier;

    public static List<CompatEffectEntry> getEntries() {
        return entries;
    }

    private static CompatEffectEntry variant(CompatEffectEntry base, String description, StatusEffect effect) {
        CompatEffectEntry entry = CompatEffectEntry.add(entries, "irons_" + base.id.getPath(), base.title, description, effect);
        variantOf.put(entry, base);
        return entry;
    }

    private static StatusEffect effect() {
        return new CustomStatusEffect(StatusEffectCategory.BENEFICIAL, 0x00ffff);
    }

    private static StatusEffect special() {
        return new SpecialStatusEffect(StatusEffectCategory.BENEFICIAL, 0x00ffff);
    }

    public static final CompatEffectEntry ORANGE_JUICE = variant(SpellPower_Effects.ORANGE_JUICE, "Increases Casting Speed.", effect());
    public static final CompatEffectEntry SWEET_CHILLI = variant(SpellPower_Effects.SWEET_CHILLI, "Increases Mana Regeneration.", effect());
    public static final CompatEffectEntry FRUIT_ICEWATER = variant(SpellPower_Effects.FRUIT_ICEWATER, "Increases Ice Spell Power.", effect());
    public static final CompatEffectEntry CHORUS_EXTRACT = variant(SpellPower_Effects.CHORUS_EXTRACT, "Increases Ender Spell Power.", effect());
    public static final CompatEffectEntry HOT_CHILLI = variant(SpellPower_Effects.HOT_CHILLI, "Increases Fire Spell Power.", effect());
    public static final CompatEffectEntry HOLY_WATER = variant(SpellPower_Effects.HOLY_WATER, "Increases Holy Spell Power.", effect());
    public static final CompatEffectEntry ENCHANTED_ALE = variant(SpellPower_Effects.ENCHANTED_ALE, "Increases Cooldown Reduction.", effect());
    public static final CompatEffectEntry WIZARDS_ELIXIR = variant(SpellPower_Effects.WIZARDS_ELIXIR, "Increases Spell Power and Casting Speed.", effect());
    public static final CompatEffectEntry MERLINS_FLASK = variant(SpellPower_Effects.MERLINS_FLASK, "Increases Spell Power, Casting Speed and Max Mana.", special());
    public static final CompatEffectEntry CRUSADERS_REST = variant(SpellPower_Effects.CRUSADERS_REST, "Increases Holy Spell Power, Attack Damage and Max Health.", special());
    public static final CompatEffectEntry WATERMELON_DRINK = variant(MRPGC_Effects.WATERMELON_DRINK, "Increases Nature Spell Power.", effect());
    public static final CompatEffectEntry BLUE_BERRY_PUNCH = variant(MRPGC_Effects.BLUE_BERRY_PUNCH, "Increases Lightning Spell Power.", effect());
    public static final CompatEffectEntry GREEN_CHILLI = variant(MRPGC_Effects.GREEN_CHILLI, "Increases Nature Spell Power.", effect());
    public static final CompatEffectEntry MOSSFLOWER_TEA = variant(MRPGC_Effects.MOSSFLOWER_TEA, "Increases Nature Spell Power.", effect());
    public static final CompatEffectEntry SCARLET_ESSENCE = variant(MRPGC_Effects.SCARLET_ESSENCE, "Increases Blood Spell Power and Spell Power.", special());

    static {
        lore.put(SCARLET_ESSENCE, "A rare, almost sacred substance that awakens the blood magic within.");
    }

    public static Map<CompatEffectEntry, String> getLore() {
        return lore;
    }

    public static void register() {
        if (attributeApplier != null) {
            attributeApplier.run();
        }
        CompatEffectEntry.registerAll(entries);
        for (CompatEffectEntry entry : entries) {
            CompatEffectEntry base = variantOf.get(entry);
            base.registryEntry.getKey().ifPresent(key -> variants.put(key, entry.registryEntry));
        }
    }

    public static RegistryEntry<StatusEffect> loreSource(RegistryEntry<StatusEffect> effect) {
        RegistryEntry<StatusEffect> resolved = resolve(effect);
        for (CompatEffectEntry entry : lore.keySet()) {
            if (entry.registryEntry == resolved) {
                return resolved;
            }
        }
        return effect;
    }

    public static RegistryEntry<StatusEffect> resolve(RegistryEntry<StatusEffect> effect) {
        if (variants.isEmpty() || !TweaksConfig.ironsContent()) {
            return effect;
        }
        return effect.getKey().map(variants::get).orElse(effect);
    }
}
