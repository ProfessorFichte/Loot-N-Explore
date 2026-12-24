package com.lne.neoforge.compat.irons;

import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import lne.config.TweaksConfig;
import lne.util.damage.LneSpellDamage;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.registry.entry.RegistryEntry;

final class IronsScaling {
    private IronsScaling() {}

    static void register() {
        LneSpellDamage.frostMultiplier = owner -> TweaksConfig.ironsContent()
                ? value(owner, AttributeRegistry.ICE_SPELL_POWER) * value(owner, AttributeRegistry.SPELL_POWER)
                : 1.0;
    }

    private static double value(LivingEntity entity, RegistryEntry<EntityAttribute> attribute) {
        var instance = entity.getAttributeInstance(attribute);
        return instance == null ? 1.0 : instance.getValue();
    }
}
