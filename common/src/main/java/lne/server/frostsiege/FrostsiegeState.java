package lne.server.frostsiege;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtElement;
import net.minecraft.item.ItemStack;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;
import net.minecraft.datafixer.DataFixTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static lne.LneMod.MOD_ID;

public class FrostsiegeState extends PersistentState {
    private static final String KEY = MOD_ID + "_frostsiege";
    private static final Type<FrostsiegeState> TYPE = new Type<>(FrostsiegeState::new, FrostsiegeState::fromNbt, (DataFixTypes) null);

    private final Map<UUID, Long> cooldownUntil = new HashMap<>();
    private final Map<UUID, Float> chanceBonus = new HashMap<>();
    // Rewards for players who were dead at victory, handed out once they respawn
    private final Map<UUID, List<ItemStack>> pendingRewards = new HashMap<>();

    public static FrostsiegeState get(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(TYPE, KEY);
    }

    public boolean onCooldown(UUID player, long time) {
        return cooldownUntil.getOrDefault(player, 0L) > time;
    }

    public void startCooldown(UUID player, long until) {
        cooldownUntil.put(player, until);
        chanceBonus.remove(player);
        markDirty();
    }

    public float chanceBonus(UUID player) {
        return chanceBonus.getOrDefault(player, 0.0F);
    }

    public void addChanceBonus(UUID player, float bonus, float max) {
        chanceBonus.put(player, Math.min(max, chanceBonus(player) + bonus));
        markDirty();
    }

    void queueReward(UUID player, ItemStack stack) {
        pendingRewards.computeIfAbsent(player, id -> new ArrayList<>()).add(stack);
        markDirty();
    }

    void deliverRewards(MinecraftServer server) {
        boolean delivered = pendingRewards.entrySet().removeIf(entry -> {
            ServerPlayerEntity player = server.getPlayerManager().getPlayer(entry.getKey());
            if (player == null || !player.isAlive()) {
                return false;
            }
            entry.getValue().forEach(stack -> player.getInventory().offerOrDrop(stack));
            return true;
        });
        if (delivered) {
            markDirty();
        }
    }

    private static FrostsiegeState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        var state = new FrostsiegeState();
        var cooldowns = nbt.getCompound("cooldowns");
        for (var key : cooldowns.getKeys()) {
            UUID player = parse(key);
            if (player != null) state.cooldownUntil.put(player, cooldowns.getLong(key));
        }
        var bonuses = nbt.getCompound("chance_bonus");
        for (var key : bonuses.getKeys()) {
            UUID player = parse(key);
            if (player != null) state.chanceBonus.put(player, bonuses.getFloat(key));
        }
        var rewards = nbt.getCompound("pending_rewards");
        for (var key : rewards.getKeys()) {
            UUID player = parse(key);
            if (player == null) continue;
            var stacks = new ArrayList<ItemStack>();
            for (var element : rewards.getList(key, NbtElement.COMPOUND_TYPE)) {
                ItemStack.fromNbt(lookup, element).ifPresent(stacks::add);
            }
            if (!stacks.isEmpty()) state.pendingRewards.put(player, stacks);
        }
        return state;
    }

    @Nullable
    private static UUID parse(String key) {
        try {
            return UUID.fromString(key);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        var cooldowns = new NbtCompound();
        cooldownUntil.forEach((id, until) -> cooldowns.putLong(id.toString(), until));
        nbt.put("cooldowns", cooldowns);
        var bonuses = new NbtCompound();
        chanceBonus.forEach((id, bonus) -> bonuses.putFloat(id.toString(), bonus));
        nbt.put("chance_bonus", bonuses);
        var rewards = new NbtCompound();
        pendingRewards.forEach((id, stacks) -> {
            var list = new NbtList();
            stacks.forEach(stack -> list.add(stack.encode(lookup)));
            rewards.put(id.toString(), list);
        });
        nbt.put("pending_rewards", rewards);
        return nbt;
    }
}
