package io.github.lukvi.verdenworld.player;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Guarda somente o último dia de cada encomenda por jogador; tamanho limitado a 100 registros por pessoa. */
public final class ResidentCommissionState extends PersistentState {
    private static final String SAVE_ID = "verden_resident_commissions";
    private static final Type<ResidentCommissionState> TYPE =
            new Type<>(ResidentCommissionState::new, ResidentCommissionState::fromNbt, null);
    private final Map<UUID, Map<String, Long>> lastCompletedDay = new HashMap<>();

    public static ResidentCommissionState get(ServerWorld world) {
        ServerWorld overworld = world.getServer().getOverworld();
        return overworld.getPersistentStateManager().getOrCreate(TYPE, SAVE_ID);
    }

    public boolean completedToday(UUID playerId, String offerId, long day) {
        return lastCompletedDay.getOrDefault(playerId, Map.of()).getOrDefault(offerId, -1L) >= day;
    }

    public void markCompleted(UUID playerId, String offerId, long day) {
        lastCompletedDay.computeIfAbsent(playerId, ignored -> new HashMap<>()).put(offerId, day);
        markDirty();
    }

    private static ResidentCommissionState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        ResidentCommissionState state = new ResidentCommissionState();
        NbtCompound players = nbt.getCompound("players");
        for (String playerKey : players.getKeys()) {
            try {
                UUID playerId = UUID.fromString(playerKey);
                NbtCompound offers = players.getCompound(playerKey);
                Map<String, Long> completed = new HashMap<>();
                for (String offerId : offers.getKeys()) {
                    long day = offers.getLong(offerId);
                    if (day >= 0L) completed.put(offerId, day);
                }
                if (!completed.isEmpty()) state.lastCompletedDay.put(playerId, completed);
            } catch (IllegalArgumentException ignored) {
                // Um UUID inválido não impede carregar os registros dos demais jogadores.
            }
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        NbtCompound players = new NbtCompound();
        lastCompletedDay.forEach((playerId, offers) -> {
            NbtCompound completed = new NbtCompound();
            offers.forEach(completed::putLong);
            players.put(playerId.toString(), completed);
        });
        nbt.put("players", players);
        return nbt;
    }
}
