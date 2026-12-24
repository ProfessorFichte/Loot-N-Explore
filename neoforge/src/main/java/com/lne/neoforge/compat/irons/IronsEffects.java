package com.lne.neoforge.compat.irons;

import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import lne.compat.items.Irons_Effects;
import net.minecraft.entity.attribute.EntityAttributes;

import static lne.LneMod.effectsConfig;
import static lne.config.EffectAttributeConfigs.modifier;
import static net.minecraft.entity.attribute.EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE;
import static net.minecraft.entity.attribute.EntityAttributeModifier.Operation.ADD_VALUE;

final class IronsEffects {
    private IronsEffects() {}

    static void apply() {
        var c = effectsConfig.value;
        Irons_Effects.ORANGE_JUICE.applyAttributes(modifier(AttributeRegistry.CAST_TIME_REDUCTION, c.drinks_haste_t0_boost, ADD_MULTIPLIED_BASE));
        Irons_Effects.SWEET_CHILLI.applyAttributes(modifier(AttributeRegistry.MANA_REGEN, c.drinks_special_attribute_t1_boost, ADD_MULTIPLIED_BASE));
        Irons_Effects.FRUIT_ICEWATER.applyAttributes(modifier(AttributeRegistry.ICE_SPELL_POWER, c.drinks_damage_t1_boost, ADD_MULTIPLIED_BASE));
        Irons_Effects.CHORUS_EXTRACT.applyAttributes(modifier(AttributeRegistry.ENDER_SPELL_POWER, c.drinks_damage_t1_boost, ADD_MULTIPLIED_BASE));
        Irons_Effects.HOT_CHILLI.applyAttributes(modifier(AttributeRegistry.FIRE_SPELL_POWER, c.drinks_damage_t1_boost, ADD_MULTIPLIED_BASE));
        Irons_Effects.HOLY_WATER.applyAttributes(modifier(AttributeRegistry.HOLY_SPELL_POWER, c.drinks_damage_t1_boost, ADD_MULTIPLIED_BASE));
        Irons_Effects.ENCHANTED_ALE.applyAttributes(modifier(AttributeRegistry.COOLDOWN_REDUCTION, c.drinks_haste_t1_boost, ADD_MULTIPLIED_BASE));
        Irons_Effects.WIZARDS_ELIXIR.applyAttributes(
                modifier(AttributeRegistry.SPELL_POWER, c.drinks_damage_t2_boost, ADD_MULTIPLIED_BASE),
                modifier(AttributeRegistry.CAST_TIME_REDUCTION, c.drinks_haste_t2_boost, ADD_MULTIPLIED_BASE));
        Irons_Effects.MERLINS_FLASK.applyAttributes(
                modifier(AttributeRegistry.SPELL_POWER, c.drinks_damage_t3_boost, ADD_MULTIPLIED_BASE),
                modifier(AttributeRegistry.CAST_TIME_REDUCTION, c.drinks_haste_t3_boost, ADD_MULTIPLIED_BASE),
                modifier(AttributeRegistry.MAX_MANA, c.drinks_max_mana_t3_boost, ADD_VALUE));
        Irons_Effects.CRUSADERS_REST.applyAttributes(
                modifier(AttributeRegistry.HOLY_SPELL_POWER, c.drinks_damage_t3_boost, ADD_MULTIPLIED_BASE),
                modifier(EntityAttributes.GENERIC_ATTACK_DAMAGE, c.drinks_damage_t3_boost, ADD_MULTIPLIED_BASE),
                modifier(EntityAttributes.GENERIC_MAX_HEALTH, c.drinks_health_t3_boost, ADD_MULTIPLIED_BASE));
        Irons_Effects.WATERMELON_DRINK.applyAttributes(modifier(AttributeRegistry.NATURE_SPELL_POWER, c.drinks_damage_t1_boost, ADD_MULTIPLIED_BASE));
        Irons_Effects.BLUE_BERRY_PUNCH.applyAttributes(modifier(AttributeRegistry.LIGHTNING_SPELL_POWER, c.drinks_damage_t1_boost, ADD_MULTIPLIED_BASE));
        Irons_Effects.GREEN_CHILLI.applyAttributes(modifier(AttributeRegistry.NATURE_SPELL_POWER, c.drinks_damage_t1_boost, ADD_MULTIPLIED_BASE));
        Irons_Effects.MOSSFLOWER_TEA.applyAttributes(modifier(AttributeRegistry.NATURE_SPELL_POWER, c.drinks_damage_t1_boost, ADD_MULTIPLIED_BASE));
        Irons_Effects.SCARLET_ESSENCE.applyAttributes(
                modifier(AttributeRegistry.BLOOD_SPELL_POWER, c.drinks_damage_t3_boost, ADD_MULTIPLIED_BASE),
                modifier(AttributeRegistry.SPELL_POWER, c.drinks_damage_t3_boost, ADD_MULTIPLIED_BASE));
    }
}
