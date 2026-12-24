package com.lne.neoforge.compat.irons;

import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import lne.LneMod;
import lne.config.TweaksConfig;
import lne.internal.platform.LNEEvents;
import lne.item.CommonItems;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.Item;
import net.minecraft.util.Identifier;

final class IronsItems {
    private static final Identifier STAFF_POWER = Identifier.of(LneMod.MOD_ID, "monarchs_frost_staff_power");
    private static final Identifier STAFF_MANA = Identifier.of(LneMod.MOD_ID, "monarchs_frost_staff_mana_regen");

    private IronsItems() {}

    static void register() {
        IronsConfig config = IronsConfig.get();
        LNEEvents.get().modifyItemComponents(context -> {
            if (!TweaksConfig.ironsContent()) return;
            context.modify(CommonItems.MONARCHS_FROST_STAFF.item(), builder -> builder.add(DataComponentTypes.ATTRIBUTE_MODIFIERS,
                    AttributeModifiersComponent.builder()
                            .add(EntityAttributes.GENERIC_ATTACK_DAMAGE,
                                    new EntityAttributeModifier(Item.BASE_ATTACK_DAMAGE_MODIFIER_ID, 4.0F, EntityAttributeModifier.Operation.ADD_VALUE),
                                    AttributeModifierSlot.MAINHAND)
                            .add(EntityAttributes.GENERIC_ATTACK_SPEED,
                                    new EntityAttributeModifier(Item.BASE_ATTACK_SPEED_MODIFIER_ID, -3.0F, EntityAttributeModifier.Operation.ADD_VALUE),
                                    AttributeModifierSlot.MAINHAND)
                            .add(AttributeRegistry.ICE_SPELL_POWER,
                                    new EntityAttributeModifier(STAFF_POWER, config.frost_staff_ice_spell_power, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                                    AttributeModifierSlot.MAINHAND)
                            .add(AttributeRegistry.MANA_REGEN,
                                    new EntityAttributeModifier(STAFF_MANA, config.frost_staff_mana_regen, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                                    AttributeModifierSlot.MAINHAND)
                            .build()));
        });
    }
}
