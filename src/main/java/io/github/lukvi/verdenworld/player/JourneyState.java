package io.github.lukvi.verdenworld.player;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Em que objetivo cada jogador está. */
public final class JourneyState extends PersistentState {
    private static final Type<JourneyState> TYPE = new Type<>(JourneyState::new, JourneyState::read, null);

    public record Journey(int step, boolean hidden, boolean talked) { }

    private final Map<UUID, Journey> journeys = new HashMap<>();

    public static JourneyState get(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager()
                .getOrCreate(TYPE, "verden_world_journey");
    }

    /** Null para quem nunca começou os objetivos. */
    public Journey of(UUID player) {
        return journeys.get(player);
    }

    public void put(UUID player, Journey journey) {
        if (!journey.equals(journeys.put(player, journey))) markDirty();
    }

    private static JourneyState read(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        JourneyState state = new JourneyState();
        for (String key : nbt.getKeys()) try {
            NbtCompound saved = nbt.getCompound(key);
            state.journeys.put(UUID.fromString(key), new Journey(Math.max(0, saved.getInt("step")),
                    saved.getBoolean("hidden"), saved.getBoolean("talked")));
        } catch (IllegalArgumentException ignored) { }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        journeys.forEach((id, journey) -> {
            NbtCompound saved = new NbtCompound();
            saved.putInt("step", journey.step());
            saved.putBoolean("hidden", journey.hidden());
            saved.putBoolean("talked", journey.talked());
            nbt.put(id.toString(), saved);
        });
        return nbt;
    }
}
