package lne.entity.frozen_depths.mob.monarchs_soldier;

import com.mrpg_lib.entity.config.CustomValues;
import com.mrpg_lib.entity.config.EntityAttributeConfig.Entry;
import lne.internal.platform.LNEPlatform;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.ShieldItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class SoldierLoadouts {
    public static final String STANDARD = "standard";
    public static final String DUAL_SWORDS = "dual_swords";
    public static final String SHIELD_ITEM = "loadout_shield_item";
    public static final String MOD_WEAPON_DROP_CHANCE = "loadout_mod_weapon_drop_chance";
    public static final String SHIELD_DROP_CHANCE = "loadout_shield_drop_chance";

    private static final TagKey<Item> SHIELDS = TagKey.of(RegistryKeys.ITEM, Identifier.of("c", "tools/shield"));

    public enum Offhand { SHIELD, EMPTY, SAME_AS_MAINHAND }

    public record Scenario(String id, int weight, @Nullable String mainhand, Offhand offhand) {
        public String weightKey() {
            return "loadout_" + id + "_weight";
        }

        public String mainhandKey() {
            return "loadout_" + id + "_mainhand";
        }
    }

    public static final List<Scenario> SOLDIER = List.of(
            new Scenario(STANDARD, 40, null, Offhand.SHIELD),
            new Scenario("paladins_claymore", 10, "paladins:iron_claymore", Offhand.EMPTY),
            new Scenario("paladins_mace", 10, "paladins:iron_mace", Offhand.SHIELD),
            new Scenario("paladins_great_hammer", 10, "paladins:iron_great_hammer", Offhand.EMPTY),
            new Scenario("warriors_glaive", 10, "rogues:iron_glaive", Offhand.EMPTY),
            new Scenario("warriors_double_axe", 10, "rogues:iron_double_axe", Offhand.EMPTY),
            new Scenario(DUAL_SWORDS, 10, "minecraft:iron_sword", Offhand.SAME_AS_MAINHAND));

    public static final List<Scenario> GENERAL = List.of(
            new Scenario(STANDARD, 30, null, Offhand.SHIELD),
            new Scenario("paladins_mace", 10, "paladins:iron_mace", Offhand.SHIELD));

    private SoldierLoadouts() {
    }

    public static Entry defaults(Entry entry, List<Scenario> scenarios, String shieldItem, double modWeaponDropChance, double shieldDropChance) {
        for (Scenario scenario : scenarios) {
            entry.setCustom(scenario.weightKey(), scenario.weight());
            if (scenario.mainhand() != null) entry.setCustomString(scenario.mainhandKey(), scenario.mainhand());
        }
        return entry
                .setCustomString(SHIELD_ITEM, shieldItem)
                .setCustom(MOD_WEAPON_DROP_CHANCE, modWeaponDropChance)
                .setCustom(SHIELD_DROP_CHANCE, shieldDropChance);
    }

    /**
     * Rolls one scenario and equips it on top of what the config equipment already put in the hands.
     * The standard scenario keeps the config equipment, except that {@code shieldOnStandard} swaps in the configured shield.
     */
    public static String roll(MobEntity mob, CustomValues tuning, List<Scenario> scenarios, boolean betterCombat, boolean shieldOnStandard) {
        Scenario picked = pick(mob, tuning, scenarios);
        Item mainhand = picked.mainhand() != null ? resolve(tuning.getString(picked.mainhandKey(), picked.mainhand())) : null;
        if (picked.id().equals(STANDARD) || !betterCombat || mainhand == null) {
            if (shieldOnStandard) equipShield(mob, tuning);
            return STANDARD;
        }
        equip(mob, EquipmentSlot.MAINHAND, new ItemStack(mainhand), tuning.getDouble(MOD_WEAPON_DROP_CHANCE, 0.0));
        switch (picked.offhand()) {
            case SHIELD -> equipShield(mob, tuning);
            case EMPTY -> mob.equipStack(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
            case SAME_AS_MAINHAND -> equip(mob, EquipmentSlot.OFFHAND, new ItemStack(mainhand), tuning.getDouble(MOD_WEAPON_DROP_CHANCE, 0.0));
        }
        return picked.id();
    }

    public static boolean isShield(ItemStack stack) {
        return !stack.isEmpty() && (stack.getItem() instanceof ShieldItem || stack.isIn(SHIELDS));
    }

    private static Scenario pick(MobEntity mob, CustomValues tuning, List<Scenario> scenarios) {
        int total = 0;
        for (Scenario scenario : scenarios) total += weight(tuning, scenario);
        if (total <= 0) return scenarios.getFirst();
        int roll = mob.getRandom().nextInt(total);
        for (Scenario scenario : scenarios) {
            roll -= weight(tuning, scenario);
            if (roll < 0) return scenario;
        }
        return scenarios.getFirst();
    }

    private static int weight(CustomValues tuning, Scenario scenario) {
        return Math.max(0, tuning.getInt(scenario.weightKey(), scenario.weight()));
    }

    private static void equipShield(MobEntity mob, CustomValues tuning) {
        Item shield = resolve(tuning.getString(SHIELD_ITEM, "minecraft:shield"));
        if (shield == null || !isShield(new ItemStack(shield))) shield = Items.SHIELD;
        equip(mob, EquipmentSlot.OFFHAND, new ItemStack(shield), tuning.getDouble(SHIELD_DROP_CHANCE, 0.0));
    }

    // Vanilla items never drop, only the mod gear uses the configured chance.
    private static void equip(MobEntity mob, EquipmentSlot slot, ItemStack stack, double modDropChance) {
        mob.equipStack(slot, stack);
        boolean vanilla = Registries.ITEM.getId(stack.getItem()).getNamespace().equals(Identifier.DEFAULT_NAMESPACE);
        mob.setEquipmentDropChance(slot, vanilla ? 0.0F : (float) modDropChance);
    }

    @Nullable
    private static Item resolve(String id) {
        Identifier itemId = id != null ? Identifier.tryParse(id) : null;
        if (itemId == null || !Registries.ITEM.containsId(itemId)) return null;
        if (!itemId.getNamespace().equals(Identifier.DEFAULT_NAMESPACE) && !LNEPlatform.isModLoaded(itemId.getNamespace())) return null;
        Item item = Registries.ITEM.get(itemId);
        return item == Items.AIR ? null : item;
    }
}
