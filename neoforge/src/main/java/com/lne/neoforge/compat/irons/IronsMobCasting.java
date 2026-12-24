package com.lne.neoforge.compat.irons;

import com.mrpg_lib.compat.irons.MobIronsSpells;
import lne.LneMod;
import lne.config.TweaksConfig;
import net.minecraft.registry.Registries;

final class IronsMobCasting {
    private IronsMobCasting() {}

    static void register() {
        MobIronsSpells.registerSettings(LneMod.MOD_ID, (mob, spellId) -> {
            IronsConfig.MobSpell c = IronsConfig.get().mobSpell(
                    Registries.ENTITY_TYPE.getId(mob.getType()).toString(), spellId);
            return new MobIronsSpells.Settings(c.enabled && TweaksConfig.mobIronsSpells(), c.min_level, c.max_level, c.cooldown_ticks);
        });
    }
}
