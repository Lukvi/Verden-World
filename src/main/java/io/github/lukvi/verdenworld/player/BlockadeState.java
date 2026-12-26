package io.github.lukvi.verdenworld.player;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.ArrayList;
import java.util.List;

/** Situação do bloqueio da ponte: o dia montado, se foi vencido e os blocos a retirar depois. */
public final class BlockadeState extends PersistentState {
    private static final Type<BlockadeState> TYPE = new Type<>(BlockadeState::new, BlockadeState::fromNbt, null);

    /** Dia em que o bloqueio foi montado; -1 quando não há nada no mundo. */
    public long day = -1;
    public long forcedDay = -1;
    public boolean defeated;
    public final List<Long> placed = new ArrayList<>();

    public static BlockadeState get(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager().getOrCreate(TYPE, "verden_blockade");
    }

    private static BlockadeState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        BlockadeState state = new BlockadeState();
        state.day = nbt.getLong("day");
        state.forcedDay = nbt.getLong("forced_day");
        state.defeated = nbt.getBoolean("defeated");
        for (long position : nbt.getLongArray("placed")) state.placed.add(position);
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        nbt.putLong("day", day);
        nbt.putLong("forced_day", forcedDay);
        nbt.putBoolean("defeated", defeated);
        nbt.putLongArray("placed", placed.stream().mapToLong(Long::longValue).toArray());
        return nbt;
    }
}
