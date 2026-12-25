package io.github.lukvi.verdenworld.player;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;
import java.util.HashMap;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Progresso, identidade e posição anterior à introdução, persistidos no Overworld. */
public final class IntroductionProgressState extends PersistentState {
    private static final String SAVE_ID = "verden_introduction_progress";
    private static final Type<IntroductionProgressState> TYPE =
            new Type<>(IntroductionProgressState::new, IntroductionProgressState::fromNbt, null);
    public record Progress(int stage, int choice) { }
    public record ReturnPoint(double x, double y, double z, float yaw, float pitch) { }

    private final Map<UUID, Progress> progress = new HashMap<>();
    private final Map<UUID, String> characterNames = new HashMap<>();
    private final Map<UUID, ReturnPoint> returnPoints = new HashMap<>();
    private final Set<UUID> citySceneOwners = new HashSet<>();
    private final Set<UUID> hallSceneOwners = new HashSet<>();

    public static IntroductionProgressState get(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager().getOrCreate(TYPE, SAVE_ID);
    }
    public Progress get(UUID playerId) { return progress.getOrDefault(playerId, new Progress(0, -1)); }
    public String characterName(UUID id) { return characterNames.getOrDefault(id, ""); }
    public void setCharacterName(UUID id, String name) { characterNames.put(id, name); markDirty(); }
    public ReturnPoint returnPoint(UUID id) { return returnPoints.get(id); }
    public boolean ownsCityScene(UUID id) { return citySceneOwners.contains(id); }
    public boolean ownsHallScene(UUID id) { return hallSceneOwners.contains(id); }
    public void setCitySceneOwned(UUID id, boolean owned) {
        if (owned) citySceneOwners.add(id); else citySceneOwners.remove(id);
        markDirty();
    }
    public void setHallSceneOwned(UUID id, boolean owned) {
        if (owned) hallSceneOwners.add(id); else hallSceneOwners.remove(id);
        markDirty();
    }
    public void setReturnPoint(UUID id, ReturnPoint point) {
        if (point == null) returnPoints.remove(id); else returnPoints.put(id, point);
        markDirty();
    }
    public void set(UUID id, int stage, int choice) {
        progress.put(id, new Progress(Math.max(0, Math.min(99, stage)), Math.max(-1, Math.min(3, choice))));
        markDirty();
    }
    private static IntroductionProgressState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        IntroductionProgressState state = new IntroductionProgressState();
        NbtCompound players = nbt.getCompound("players");
        for (String key : players.getKeys()) try {
            UUID id = UUID.fromString(key);
            NbtCompound saved = players.getCompound(key);
            state.progress.put(id, new Progress(Math.max(0, Math.min(99, saved.getInt("stage"))),
                    Math.max(-1, Math.min(3, saved.getInt("choice")))));
            String name = saved.getString("character_name");
            if (!name.isBlank()) state.characterNames.put(id, name);
            if (saved.getBoolean("city_scene_owned")) state.citySceneOwners.add(id);
            if (saved.getBoolean("hall_scene_owned")) state.hallSceneOwners.add(id);
            if (saved.contains("return_x") && saved.contains("return_y") && saved.contains("return_z")) {
                state.returnPoints.put(id, new ReturnPoint(saved.getDouble("return_x"), saved.getDouble("return_y"),
                        saved.getDouble("return_z"), saved.getFloat("return_yaw"), saved.getFloat("return_pitch")));
            }
        } catch (IllegalArgumentException ignored) { }
        return state;
    }
    @Override public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        NbtCompound players = new NbtCompound();
        java.util.Set<UUID> ids = new java.util.HashSet<>(progress.keySet());
        ids.addAll(characterNames.keySet());
        ids.addAll(returnPoints.keySet());
        ids.addAll(citySceneOwners);
        ids.addAll(hallSceneOwners);
        for (UUID id : ids) {
            NbtCompound saved = new NbtCompound();
            Progress value = progress.getOrDefault(id, new Progress(0, -1));
            saved.putInt("stage", value.stage());
            saved.putInt("choice", value.choice());
            if (citySceneOwners.contains(id)) saved.putBoolean("city_scene_owned", true);
            if (hallSceneOwners.contains(id)) saved.putBoolean("hall_scene_owned", true);
            String name = characterNames.get(id);
            if (name != null) saved.putString("character_name", name);
            ReturnPoint point = returnPoints.get(id);
            if (point != null) {
                saved.putDouble("return_x", point.x());
                saved.putDouble("return_y", point.y());
                saved.putDouble("return_z", point.z());
                saved.putFloat("return_yaw", point.yaw());
                saved.putFloat("return_pitch", point.pitch());
            }
            players.put(id.toString(), saved);
        }
        nbt.put("players", players);
        return nbt;
    }
}
