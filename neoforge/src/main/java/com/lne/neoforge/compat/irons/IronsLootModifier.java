package com.lne.neoforge.compat.irons;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import lne.LneMod;
import lne.config.TweaksConfig;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.condition.LootCondition;
import net.minecraft.loot.context.LootContext;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.tiny_config.ConfigManager;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class IronsLootModifier extends LootModifier {
    public static final MapCodec<IronsLootModifier> CODEC = RecordCodecBuilder.mapCodec(inst -> codecStart(inst).apply(inst, IronsLootModifier::new));
    private static final Identifier SE_SCROLL = Identifier.of("spell_engine", "spell_scroll");
    private static ConfigManager<IronsLootConfig> config;

    public IronsLootModifier(LootCondition[] conditions) {
        super(conditions);
    }

    static void loadConfig() {
        config = new ConfigManager<IronsLootConfig>("irons_loot_v1", IronsLootConfig.defaults())
                .builder()
                .setDirectory(LneMod.MOD_ID)
                .sanitize(true)
                .build();
        config.refresh();
        IronsLootConfig.defaults().entries.forEach(config.value.entries::putIfAbsent);
        config.save();
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (config == null || !TweaksConfig.ironsContent()) return loot;
        Identifier tableId = context.getQueriedLootTableId();
        if (!LneMod.MOD_ID.equals(tableId.getNamespace())) return loot;

        IronsLootConfig.Entry entry = config.value.entries.get(tableId.toString());
        boolean hadSeScroll = loot.removeIf(stack -> Registries.ITEM.getId(stack.getItem()).equals(SE_SCROLL));
        if (entry == null || entry.picks().isEmpty()) return loot;

        Random random = context.getRandom();
        if (entry.replace()) {
            if (hadSeScroll || random.nextFloat() < Math.min(1.0F, entry.rolls())) {
                ItemStack picked = roll(entry.picks(), context);
                if (!picked.isEmpty()) {
                    loot.clear();
                    loot.add(picked);
                }
            }
            return loot;
        }

        float rolls = Math.max(0.0F, entry.rolls());
        int attempts = (int) Math.ceil(rolls);
        float chance = attempts > 0 ? rolls / attempts : 0.0F;
        for (int i = 0; i < attempts; i++) {
            if (random.nextFloat() < chance) {
                ItemStack picked = roll(entry.picks(), context);
                if (!picked.isEmpty()) loot.add(picked);
            }
        }
        return loot;
    }

    private static ItemStack roll(List<IronsLootConfig.Pick> picks, LootContext context) {
        int total = picks.stream().mapToInt(p -> Math.max(0, p.weight())).sum();
        if (total <= 0) return ItemStack.EMPTY;
        int r = context.getRandom().nextInt(total);
        for (IronsLootConfig.Pick pick : picks) {
            r -= Math.max(0, pick.weight());
            if (r < 0) {
                Identifier id = Identifier.tryParse(pick.table());
                if (id == null) return ItemStack.EMPTY;
                LootTable table = context.getWorld().getServer().getReloadableRegistries()
                        .getLootTable(RegistryKey.of(RegistryKeys.LOOT_TABLE, id));
                ObjectArrayList<ItemStack> out = new ObjectArrayList<>();
                table.generateUnprocessedLoot(context, out::add);
                return out.isEmpty() ? ItemStack.EMPTY : out.getFirst();
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
