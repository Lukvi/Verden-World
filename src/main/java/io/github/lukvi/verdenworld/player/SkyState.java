package io.github.lukvi.verdenworld.player;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** As estrelas que cada jogador já acendeu. */
public final class SkyState extends PersistentState {
    private static final String SAVE_ID = "verden_sky";
    private static final Type<SkyState> TYPE = new Type<>(SkyState::new, SkyState::fromNbt, null);

    public static final class Sky {
        public final Set<String> lit = new LinkedHashSet<>();
        /** Quantas estrelas livres já foram avisadas, para o aviso não repetir. */
        public int announced;
    }

    private final Map<UUID, Sky> players = new HashMap<>();

    public static SkyState get(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager().getOrCreate(TYPE, SAVE_ID);
    }

    public Sky of(UUID player) {
        return players.computeIfAbsent(player, ignored -> new Sky());
    }

    private static SkyState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        SkyState state = new SkyState();
        for (String id : nbt.getKeys()) {
            NbtCompound saved = nbt.getCompound(id);
            Sky sky = state.of(UUID.fromString(id));
            if (!saved.getString("lit").isEmpty()) sky.lit.addAll(Arrays.asList(saved.getString("lit").split(",")));
            sky.announced = saved.getInt("announced");
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        players.forEach((id, sky) -> {
            NbtCompound saved = new NbtCompound();
            saved.putString("lit", String.join(",", sky.lit));
            saved.putInt("announced", sky.announced);
            nbt.put(id.toString(), saved);
        });
        return nbt;
    }
}
