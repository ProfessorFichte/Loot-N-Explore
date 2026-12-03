package lne.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.List;

/**
 * Base for openable loot bags. Each bag rolls its own loot table
 * and only opens when the player has at least requiredSlots free slots.
 * requiredSlots should cover the most stacks the table can ever give.
 */
public class LootBagItem extends Item {
    public static final String SLOTS_KEY = "tooltip.loot_n_explore.loot_bag.slots";
    public static final String SNEAK_KEY = "tooltip.loot_n_explore.loot_bag.sneak";
    public static final String NO_SPACE_KEY = "message.loot_n_explore.loot_bag.no_space";

    private final RegistryKey<LootTable> lootTable;
    private final int requiredSlots;

    public LootBagItem(Settings settings, RegistryKey<LootTable> lootTable, int requiredSlots) {
        super(settings);
        this.lootTable = lootTable;
        this.requiredSlots = Math.max(1, requiredSlots);
    }

    public RegistryKey<LootTable> getLootTable() {
        return lootTable;
    }

    public int getRequiredSlots() {
        return requiredSlots;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (hand != Hand.MAIN_HAND) {
            return TypedActionResult.pass(stack);
        }
        int free = freeSlots(player);
        int count = player.isSneaking() ? Math.min(stack.getCount(), free / requiredSlots) : (free >= requiredSlots ? 1 : 0);
        if (count <= 0) {
            if (!world.isClient()) {
                player.sendMessage(Text.translatable(NO_SPACE_KEY, requiredSlots).formatted(Formatting.RED), true);
            }
            return TypedActionResult.fail(stack);
        }
        if (world instanceof ServerWorld serverWorld) {
            LootTable table = serverWorld.getServer().getReloadableRegistries().getLootTable(lootTable);
            for (int i = 0; i < count; i++) {
                LootContextParameterSet parameters = new LootContextParameterSet.Builder(serverWorld)
                        .add(LootContextParameters.ORIGIN, player.getPos())
                        .add(LootContextParameters.THIS_ENTITY, player)
                        .luck(player.getLuck())
                        .build(LootContextTypes.CHEST);
                for (ItemStack loot : table.generateLoot(parameters)) {
                    player.getInventory().offerOrDrop(loot);
                }
            }
            world.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ITEM_BUNDLE_DROP_CONTENTS, SoundCategory.PLAYERS, 1.0F, 0.9F + world.getRandom().nextFloat() * 0.2F);
            player.incrementStat(Stats.USED.getOrCreateStat(this));
            stack.decrementUnlessCreative(count, player);
        }
        return TypedActionResult.success(stack, world.isClient());
    }

    private static int freeSlots(PlayerEntity player) {
        int free = 0;
        for (ItemStack slot : player.getInventory().main) {
            if (slot.isEmpty()) {
                free++;
            }
        }
        return free;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        super.appendTooltip(stack, context, tooltip, type);
        tooltip.add(Text.translatable(SLOTS_KEY, requiredSlots).formatted(Formatting.GRAY));
        tooltip.add(Text.translatable(SNEAK_KEY).formatted(Formatting.DARK_GRAY));
    }
}
