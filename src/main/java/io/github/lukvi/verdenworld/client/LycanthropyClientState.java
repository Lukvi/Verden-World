package io.github.lukvi.verdenworld.client;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/** Cache visual, somente cliente, da condição persistente de licantropia dos jogadores. */
public final class LycanthropyClientState {
    private static final ConcurrentMap<UUID, Boolean> TRANSFORMED = new ConcurrentHashMap<>();

    private LycanthropyClientState() { }

    public static void update(UUID playerId, boolean transformed) {
        if (playerId == null) return;
        if (transformed) TRANSFORMED.put(playerId, true);
        else TRANSFORMED.remove(playerId);
    }

    public static boolean isTransformed(UUID playerId) {
        return playerId != null && TRANSFORMED.getOrDefault(playerId, false);
    }

    public static void clear() {
        TRANSFORMED.clear();
    }
}
