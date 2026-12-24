package lne.compat.items;

import com.mrpg_lib.compat.spell_power.MoreSpellSchools;
import com.mrpg_lib.entity.attribute.MRPGCEntityAttributes;
import lne.config.TweaksConfig;
import lne.item.CommonItems;
import lne.internal.platform.LNEEvents;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.Item;
import net.minecraft.util.Identifier;
import net.spell_power.api.SpellPowerMechanics;
import net.spell_power.api.SpellSchools;

import static lne.LneMod.MOD_ID;
import static lne.LneMod.effectsConfig;
import static lne.config.EffectAttributeConfigs.modifier;

public final class SpellPower_EffectAttributes {
    private SpellPower_EffectAttributes() {}

    public static void apply() {
        SpellPower_Effects.ORANGE_JUICE.applyAttributes(
                modifier(SpellPowerMechanics.HASTE.attributeEntry, effectsConfig.value.drinks_haste_t0_boost, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        SpellPower_Effects.SWEET_CHILLI.applyAttributes(
                modifier(SpellPowerMechanics.CRITICAL_DAMAGE.attributeEntry, effectsConfig.value.drinks_crit_damage_t1_boost, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        SpellPower_Effects.FRUIT_ICEWATER.applyAttributes(
                modifier(SpellSchools.FROST.attributeEntry, effectsConfig.value.drinks_damage_t1_boost, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        SpellPower_Effects.CHORUS_EXTRACT.applyAttributes(
                modifier(SpellSchools.ARCANE.attributeEntry, effectsConfig.value.drinks_damage_t1_boost, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        SpellPower_Effects.HOT_CHILLI.applyAttributes(
                modifier(SpellSchools.FIRE.attributeEntry, effectsConfig.value.drinks_damage_t1_boost, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        SpellPower_Effects.HOLY_WATER.applyAttributes(
                modifier(SpellSchools.HEALING.attributeEntry, effectsConfig.value.drinks_damage_t1_boost, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        SpellPower_Effects.ENCHANTED_ALE.applyAttributes(
                modifier(SpellPowerMechanics.CRITICAL_CHANCE.attributeEntry, effectsConfig.value.drinks_crit_rate_t1_boost, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        SpellPower_Effects.WIZARDS_ELIXIR.applyAttributes(
                modifier(SpellSchools.GENERIC.attributeEntry, effectsConfig.value.drinks_damage_t2_boost, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                modifier(SpellPowerMechanics.HASTE.attributeEntry, effectsConfig.value.drinks_haste_t2_boost, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        SpellPower_Effects.MERLINS_FLASK.applyAttributes(
                modifier(SpellSchools.GENERIC.attributeEntry, effectsConfig.value.drinks_damage_t3_boost, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                modifier(SpellPowerMechanics.HASTE.attributeEntry, effectsConfig.value.drinks_haste_t3_boost, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                modifier(SpellPowerMechanics.CRITICAL_DAMAGE.attributeEntry, effectsConfig.value.drinks_crit_damage_t3_boost, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        SpellPower_Effects.CRUSADERS_REST.applyAttributes(
                modifier(SpellSchools.HEALING.attributeEntry, effectsConfig.value.drinks_damage_t3_boost, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                modifier(EntityAttributes.GENERIC_ATTACK_DAMAGE, effectsConfig.value.drinks_damage_t3_boost, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                modifier(EntityAttributes.GENERIC_MAX_HEALTH, effectsConfig.value.drinks_health_t3_boost, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        MRPGC_Effects.WATERMELON_DRINK.applyAttributes(
                modifier(MoreSpellSchools.WATER.attributeEntry, effectsConfig.value.drinks_damage_t1_boost, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        MRPGC_Effects.BLUE_BERRY_PUNCH.applyAttributes(
                modifier(MoreSpellSchools.AIR.attributeEntry, effectsConfig.value.drinks_damage_t1_boost, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        MRPGC_Effects.GREEN_CHILLI.applyAttributes(
                modifier(MoreSpellSchools.EARTH.attributeEntry, effectsConfig.value.drinks_damage_t1_boost, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        MRPGC_Effects.MOSSFLOWER_TEA.applyAttributes(
                modifier(MoreSpellSchools.NATURE.attributeEntry, effectsConfig.value.drinks_damage_t1_boost, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        MRPGC_Effects.SCARLET_ESSENCE.applyAttributes(
                modifier(MRPGCEntityAttributes.SPELL_VAMPIRE, effectsConfig.value.drinks_lifesteal_t3_boost, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                modifier(SpellSchools.GENERIC.attributeEntry, effectsConfig.value.drinks_damage_t3_boost, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE));
    }

    public static void applyMonarchsFrostStaffPower() {
        LNEEvents.get().modifyItemComponents(context -> {
            if (TweaksConfig.ironsContent()) return;
            context.modify(CommonItems.MONARCHS_FROST_STAFF.item(), builder -> builder.add(DataComponentTypes.ATTRIBUTE_MODIFIERS,
                        AttributeModifiersComponent.builder()
                                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE,
                                        new EntityAttributeModifier(Item.BASE_ATTACK_DAMAGE_MODIFIER_ID, 4.0F, EntityAttributeModifier.Operation.ADD_VALUE),
                                        AttributeModifierSlot.MAINHAND)
                                .add(EntityAttributes.GENERIC_ATTACK_SPEED,
                                        new EntityAttributeModifier(Item.BASE_ATTACK_SPEED_MODIFIER_ID, -3.0F, EntityAttributeModifier.Operation.ADD_VALUE),
                                        AttributeModifierSlot.MAINHAND)
                                .add(SpellSchools.FROST.attributeEntry,
                                        new EntityAttributeModifier(Identifier.of(MOD_ID, "monarchs_frost_staff_power"), 8.0F, EntityAttributeModifier.Operation.ADD_VALUE),
                                        AttributeModifierSlot.MAINHAND)
                                .build()));
        });
    }
}
