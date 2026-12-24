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
import lne.entity.frozen_depths.projectile.StraightIcicleEntity;
import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.World;

import java.util.List;

public class FrostSpikesSpell extends AbstractSpell {
    private static final int TELEGRAPH_TICKS = 10;

    private final Identifier spellId = Identifier.of(LneMod.MOD_ID, "frost_spikes");
    private final DefaultConfig defaultConfig = new DefaultConfig()
            .setMinRarity(SpellRarity.RARE)
            .setSchoolResource(SchoolRegistry.ICE_RESOURCE)
            .setMaxLevel(10)
            .setCooldownSeconds(18)
            .build();

    public FrostSpikesSpell() {
        this.baseManaCost = 40;
        this.manaCostPerLevel = 5;
        this.baseSpellPower = 8;
        this.spellPowerPerLevel = 2;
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
    public boolean allowLooting() {
        return false;
    }

    @Override
    public List<MutableText> getUniqueInfo(int spellLevel, LivingEntity caster) {
        return List.of(
                Text.translatable("ui.irons_spellbooks.damage", Utils.stringTruncation(getDamage(spellLevel, caster), 2)),
                Text.translatable("ui.irons_spellbooks.distance", Utils.stringTruncation(length(spellLevel) * 1.5, 1)));
    }

    @Override
    public void onCast(World world, int spellLevel, LivingEntity caster, CastSource castSource, MagicData magicData) {
        if (!world.isClient()) {
            float damage = getDamage(spellLevel, caster);
            double minY = caster.getY() - 4.0;
            double maxY = caster.getY() + 2.0;
            boolean sound = true;
            for (int arm = 0; arm < 4; arm++) {
                float angle = (caster.getYaw() + 45.0F + arm * 90.0F) * MathHelper.RADIANS_PER_DEGREE;
                for (int i = 0; i < length(spellLevel); i++) {
                    double distance = 1.5 * (i + 1);
                    double x = caster.getX() + MathHelper.cos(angle) * distance;
                    double z = caster.getZ() + MathHelper.sin(angle) * distance;
                    if (spawn(world, caster, x, z, minY, maxY, angle, i * 2, sound, damage)) {
                        sound = false;
                    }
                }
            }
        }
        super.onCast(world, spellLevel, caster, castSource, magicData);
    }

    private boolean spawn(World world, LivingEntity caster, double x, double z, double minY, double maxY, float yaw, int warmup, boolean sound, float damage) {
        BlockPos pos = BlockPos.ofFloored(x, maxY, z);
        do {
            BlockPos below = pos.down();
            if (world.getBlockState(below).isSideSolidFullSquare(world, below, Direction.UP)) {
                double yOffset = 0.0;
                BlockState state = world.getBlockState(pos);
                if (!state.isAir()) {
                    VoxelShape shape = state.getCollisionShape(world, pos);
                    if (!shape.isEmpty()) {
                        yOffset = shape.getMax(Direction.Axis.Y);
                    }
                }
                StraightIcicleEntity icicle = new StraightIcicleEntity(world, x, pos.getY() + yOffset, z, yaw, warmup, caster).withTelegraph(TELEGRAPH_TICKS);
                if (sound) {
                    icicle.withEruptSound();
                }
                icicle.setHitHandler(target -> DamageSources.applyDamage(target, damage, getDamageSource(icicle, caster).setFreezeTicks(80)));
                world.spawnEntity(icicle);
                return true;
            }
            pos = pos.down();
        } while (pos.getY() >= MathHelper.floor(minY) - 1);
        return false;
    }

    private static int length(int spellLevel) {
        return 3 + spellLevel / 2;
    }

    private float getDamage(int spellLevel, LivingEntity caster) {
        return getSpellPower(spellLevel, caster);
    }
}
