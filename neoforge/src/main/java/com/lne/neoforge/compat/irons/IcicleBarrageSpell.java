package com.lne.neoforge.compat.irons;

import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.damage.DamageSources;
import lne.LneMod;
import lne.entity.frozen_depths.projectile.IcicleFormation;
import lne.entity.frozen_depths.projectile.TrackingIcicleEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

import java.util.List;

public class IcicleBarrageSpell extends AbstractSpell {
    private static final int HOVER_TICKS = 12;
    private static final int LAUNCH_INTERVAL = 5;
    private static final double RANGE = 24.0;

    private final Identifier spellId = Identifier.of(LneMod.MOD_ID, "icicle_barrage");
    private final DefaultConfig defaultConfig = new DefaultConfig()
            .setMinRarity(SpellRarity.UNCOMMON)
            .setSchoolResource(SchoolRegistry.ICE_RESOURCE)
            .setMaxLevel(10)
            .setCooldownSeconds(12)
            .build();

    public IcicleBarrageSpell() {
        this.baseManaCost = 30;
        this.manaCostPerLevel = 5;
        this.baseSpellPower = 10;
        this.spellPowerPerLevel = 1;
        this.castTime = 0;
    }

    @Override
    public Identifier getSpellResource() {
        return spellId;
    }

    @Override
    public DefaultConfig getDefaultConfig() {
        return defaultConfig;
    }

    @Override
    public CastType getCastType() {
        return CastType.INSTANT;
    }

    @Override
    public List<MutableText> getUniqueInfo(int spellLevel, LivingEntity caster) {
        return List.of(
                Text.translatable("ui.irons_spellbooks.damage", Utils.stringTruncation(getDamage(spellLevel, caster), 2)),
                Text.translatable("ui.irons_spellbooks.projectile_count", icicleCount(spellLevel)));
    }

    @Override
    public void onCast(World world, int spellLevel, LivingEntity caster, CastSource castSource, MagicData magicData) {
        if (world instanceof ServerWorld serverWorld) {
            float damage = getDamage(spellLevel, caster);
            float[][] slots = IcicleFormation.slots(icicleCount(spellLevel));
            for (int i = 0; i < slots.length; i++) {
                TrackingIcicleEntity icicle = new TrackingIcicleEntity(serverWorld, caster, slots[i][0], slots[i][1]);
                icicle.setHitHandler(target -> DamageSources.applyDamage(target, damage, getDamageSource(icicle, caster).setFreezeTicks(60)));
                icicle.autoLaunch(HOVER_TICKS + i * LAUNCH_INTERVAL, RANGE);
                serverWorld.spawnEntity(icicle);
            }
            serverWorld.playSound(null, caster.getX(), caster.getY(), caster.getZ(), SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE, SoundCategory.PLAYERS, 0.6F, 1.5F);
        }
        super.onCast(world, spellLevel, caster, castSource, magicData);
    }

    private static int icicleCount(int spellLevel) {
        return 3 + (spellLevel - 1) / 3;
    }

    private float getDamage(int spellLevel, LivingEntity caster) {
        return getSpellPower(spellLevel, caster) * 0.5F;
    }
}
