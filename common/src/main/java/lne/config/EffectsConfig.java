package lne.config;

import com.mrpg_lib.config.EffectConfig;

import java.util.LinkedHashMap;

public class EffectsConfig {
    public float drinks_haste_t0_boost = 0.025F;
    public float drinks_haste_t1_boost = 0.05F;
    public float drinks_haste_t2_boost = 0.075F;
    public float drinks_haste_t3_boost = 0.1F;

    public float drinks_crit_rate_t1_boost = 0.02F;
    public float drinks_crit_rate_t2_boost = 0.04F;
    public float drinks_crit_rate_t3_boost = 0.08F;

    public float drinks_crit_damage_t1_boost = 0.06F;
    public float drinks_crit_damage_t2_boost = 0.12F;
    public float drinks_crit_damage_t3_boost = 0.2F;

    public float drinks_speed_t2_boost = 0.1F;

    public float drinks_arrow_velocity_t3_boost = 1.0F;

    public float drinks_armor_toughness_t0_boost = 1.0F;
    public float drinks_armor_toughness_t2_boost = 2.0F;
    public float drinks_armor_toughness_t3_boost = 0.5F;

    public float drinks_damage_t0_boost = 0.05F;
    public float drinks_damage_t1_boost = 0.075F;
    public float drinks_damage_t2_boost = 0.1F;
    public float drinks_damage_t3_boost = 0.15F;

    public float drinks_health_t1_boost = 2.0F;
    public float drinks_health_t2_boost = 4.0F;
    public float drinks_health_t3_boost = 0.2F;

    public float drinks_reflect_t1_boost = 0.1F;

    public float drinks_lifesteal_t3_boost = 0.05F;

    public float drinks_special_attribute_t1_boost = 0.1F;
    public float drinks_special_attribute_t2_boost = 0.15F;
    public float drinks_special_attribute_t3_boost = 0.2F;

    public float drinks_knockback_resistance_t3_boost = 0.3F;

    public float drinks_max_mana_t3_boost = 100.0F;

    public LinkedHashMap<String, EffectConfig> compat_effects = new LinkedHashMap<>();
    public LinkedHashMap<String, EffectConfig> curse_effects = new LinkedHashMap<>();
}
