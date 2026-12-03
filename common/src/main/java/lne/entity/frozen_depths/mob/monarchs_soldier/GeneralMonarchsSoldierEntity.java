package lne.entity.frozen_depths.mob.monarchs_soldier;

import lne.internal.platform.LNEPlatform;

import com.github.thedeathlycow.thermoo.api.ThermooAttributes;
import com.mrpg_lib.entity.config.EntityAttributeConfig;
import lne.entity.frozen_depths.FrozenDepthsTuning;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.SkeletonEntity;
import net.minecraft.world.World;

import java.util.List;

public class GeneralMonarchsSoldierEntity extends MonarchsSoldierEntity {
    public GeneralMonarchsSoldierEntity(EntityType<? extends SkeletonEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    protected List<SoldierLoadouts.Scenario> loadoutScenarios() {
        return SoldierLoadouts.GENERAL;
    }

    @Override
    protected boolean shieldOnStandardLoadout() {
        return true;
    }

    @Override
    protected float voicePitch() {
        return 0.7F;
    }

    @Override
    protected float getSoundVolume() {
        return 1.3F;
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        DefaultAttributeContainer.Builder builder = HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 100.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 25.0)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 8.0)
                .add(EntityAttributes.GENERIC_ARMOR, 6.0)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.4)
                .add(EntityAttributes.GENERIC_SCALE, 1.5);
        if (LNEPlatform.isModLoaded("thermoo")) {
            builder = builder.add(ThermooAttributes.MIN_TEMPERATURE, 0.0)
                    .add(ThermooAttributes.FROST_RESISTANCE, 0.0);
        }
        return builder;
    }

    @Override
    protected EntityAttributeConfig.Entry attributeFallback() {
        EntityAttributeConfig.Entry fallback = new EntityAttributeConfig.Entry()
                .set(EntityAttributes.GENERIC_MAX_HEALTH.getIdAsString(), 100.0, 1.25, 1.5)
                .set(EntityAttributes.GENERIC_ATTACK_DAMAGE.getIdAsString(), 8.0)
                .set(EntityAttributes.GENERIC_ARMOR.getIdAsString(), 6.0);
        if (LNEPlatform.isModLoaded("thermoo")) {
            fallback.set(ThermooAttributes.MIN_TEMPERATURE.getIdAsString(), 5.0)
                    .set(ThermooAttributes.FROST_RESISTANCE.getIdAsString(), 10.0);
        }
        return FrozenDepthsTuning.generalMonarchsSoldier(fallback);
    }
}
