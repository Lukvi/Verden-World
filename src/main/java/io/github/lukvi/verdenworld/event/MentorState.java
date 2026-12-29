package io.github.lukvi.verdenworld.event;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** O que cada jogador aprendeu e qual marca leva. */
final class MentorState extends PersistentState {
    private static final PersistentState.Type<MentorState> TYPE =
            new PersistentState.Type<>(MentorState::new, MentorState::read, null);
    /** Valor salvo por jogador: {@code yongchi_<id>} e {@code mark_<id>}. */
    private NbtCompound data = new NbtCompound();

    static MentorState get(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(TYPE, "verden_world_mentors");
    }

    private static MentorState read(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        MentorState state = new MentorState();
        state.data = nbt.getCompound("players");
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        nbt.put("players", data.copy());
        return nbt;
    }

    boolean knowsStrike(UUID player) {
        return data.getBoolean("yongchi_" + player);
    }

    void learnStrike(UUID player) {
        data.putBoolean("yongchi_" + player, true);
        markDirty();
    }

    boolean hasWings(UUID player) {
        return data.getBoolean("asas_" + player);
    }

    void giveWings(UUID player) {
        data.putBoolean("asas_" + player, true);
        markDirty();
    }

    long lessonDay(UUID player) {
        return data.getLong("aula_" + player);
    }

    void setLessonDay(UUID player, long day) {
        data.putLong("aula_" + player, day);
        markDirty();
    }

    String mark(UUID player) {
        return data.getString("mark_" + player);
    }

    void setMark(UUID player, String mark) {
        data.putString("mark_" + player, mark);
        markDirty();
    }
}
