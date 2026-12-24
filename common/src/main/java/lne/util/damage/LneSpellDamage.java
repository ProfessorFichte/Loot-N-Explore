package lne.util.damage;

import com.mrpg_lib.util.damage.SpellDamage;
import com.mrpg_lib.util.damage.SpellDamageProfile;
import net.minecraft.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

import java.util.function.ToDoubleFunction;

public final class LneSpellDamage {
    public static ToDoubleFunction<LivingEntity> frostMultiplier = owner -> 1.0;

    private LneSpellDamage() {}

    public static float calculate(@Nullable LivingEntity owner, SpellDamageProfile profile) {
        float damage = SpellDamage.calculate(owner, profile);
        return owner == null ? damage : (float) (damage * frostMultiplier.applyAsDouble(owner));
    }
}
