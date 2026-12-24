package com.lne.neoforge.compat.irons;

import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import lne.LneMod;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

final class IronsSpells {
    private static final DeferredRegister<AbstractSpell> SPELLS = DeferredRegister.create(SpellRegistry.SPELL_REGISTRY_KEY, LneMod.MOD_ID);

    static final DeferredHolder<AbstractSpell, AbstractSpell> ICICLE_BARRAGE = SPELLS.register("icicle_barrage", IcicleBarrageSpell::new);
    static final DeferredHolder<AbstractSpell, AbstractSpell> FROST_SPIKES = SPELLS.register("frost_spikes", FrostSpikesSpell::new);

    private IronsSpells() {}

    static void register(IEventBus modBus) {
        SPELLS.register(modBus);
    }
}
