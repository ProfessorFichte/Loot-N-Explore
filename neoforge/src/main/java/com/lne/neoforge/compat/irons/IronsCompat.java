package com.lne.neoforge.compat.irons;

import com.mojang.serialization.MapCodec;
import lne.LneMod;
import lne.compat.items.Irons_Effects;
import lne.internal.platform.LNEPlatform;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class IronsCompat {
    private static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, LneMod.MOD_ID);

    static {
        LOOT_MODIFIERS.register("irons_loot", () -> IronsLootModifier.CODEC);
    }

    private IronsCompat() {}

    public static void init(IEventBus modBus) {
        LOOT_MODIFIERS.register(modBus);
        if (LNEPlatform.isModLoaded("irons_spellbooks")) {
            IronsLootModifier.loadConfig();
            Irons_Effects.attributeApplier = IronsEffects::apply;
            IronsItems.register();
            IronsSpells.register(modBus);
            IronsScaling.register();
            IronsMobCasting.register();
        }
    }
}
