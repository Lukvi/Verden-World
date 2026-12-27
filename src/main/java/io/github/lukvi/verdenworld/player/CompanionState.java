package io.github.lukvi.verdenworld.player;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Quem acompanha cada jogador. */
public final class CompanionState extends PersistentState {
    /** @param entity o corpo que vale agora; qualquer outro é sobra e some. */
    public record Bond(int who, UUID entity, boolean waiting) { }

    private static final Type<CompanionState> TYPE = new Type<>(CompanionState::new, CompanionState::fromNbt, null);
    private final Map<UUID, Bond> bonds = new HashMap<>();

    public static CompanionState get(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager().getOrCreate(TYPE, "verden_companions");
    }

    public Bond of(UUID player) { return bonds.get(player); }

    public void set(UUID player, Bond bond) {
        if (bond == null) bonds.remove(player);
        else bonds.put(player, bond);
        markDirty();
    }

    private static CompanionState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        CompanionState state = new CompanionState();
        for (String key : nbt.getKeys()) {
            try {
                NbtCompound e = nbt.getCompound(key);
                state.bonds.put(UUID.fromString(key),
                        new Bond(e.getInt("who"), e.getUuid("entity"), e.getBoolean("waiting")));
            } catch (RuntimeException ignored) { }
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        bonds.forEach((player, bond) -> {
            NbtCompound e = new NbtCompound();
            e.putInt("who", bond.who());
            e.putUuid("entity", bond.entity());
            e.putBoolean("waiting", bond.waiting());
            nbt.put(player.toString(), e);
        });
        return nbt;
    }
}
