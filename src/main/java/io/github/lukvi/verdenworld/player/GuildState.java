package io.github.lukvi.verdenworld.player;

import io.github.lukvi.verdenworld.core.CareerPolicy;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Em que guilda cada jogador está, até onde chegou e o que as outras acham dele. */
public final class GuildState extends PersistentState {
    private static final Type<GuildState> TYPE = new Type<>(GuildState::new, GuildState::read, null);

    public static final class Member {
        /** Guilda com história em andamento; vazio quando nenhuma. */
        public String guild = "", town = "";
        /** Capítulos concluídos por guilda. */
        public final Map<String, Integer> chapters = new HashMap<>();
        public final Map<String, Integer> reputation = new HashMap<>();
        public final List<CareerPolicy.Task> tasks = new ArrayList<>();
        public final List<Integer> progress = new ArrayList<>();
        public int path;
        public long board;
        public UUID boss;

        public void clearTasks() {
            tasks.clear();
            progress.clear();
            path = 0;
            boss = null;
        }
    }

    private final Map<UUID, Member> members = new HashMap<>();

    public static GuildState get(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager().getOrCreate(TYPE, "verden_world_guilds");
    }

    public Member of(UUID player) {
        return members.computeIfAbsent(player, id -> new Member());
    }

    private static GuildState read(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        GuildState state = new GuildState();
        for (String key : nbt.getKeys()) try {
            NbtCompound saved = nbt.getCompound(key);
            Member member = state.of(UUID.fromString(key));
            member.guild = saved.getString("guild");
            member.town = saved.getString("town");
            member.path = saved.getInt("path");
            member.board = saved.getLong("board");
            if (saved.containsUuid("boss")) member.boss = saved.getUuid("boss");
            NbtCompound chapters = saved.getCompound("chapters");
            for (String guild : chapters.getKeys()) member.chapters.put(guild, chapters.getInt(guild));
            NbtCompound reputation = saved.getCompound("reputation");
            for (String guild : reputation.getKeys()) member.reputation.put(guild, reputation.getInt(guild));
            NbtList tasks = saved.getList("tasks", NbtElement.COMPOUND_TYPE);
            for (int i = 0; i < tasks.size(); i++) {
                NbtCompound task = tasks.getCompound(i);
                member.tasks.add(new CareerPolicy.Task(CareerPolicy.Kind.valueOf(task.getString("kind")),
                        task.getString("target"), task.getInt("amount"), task.getInt("x"), task.getInt("y"),
                        task.getInt("z"), false));
                member.progress.add(task.getInt("progress"));
            }
        } catch (IllegalArgumentException ignored) { }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        members.forEach((id, member) -> {
            NbtCompound saved = new NbtCompound();
            saved.putString("guild", member.guild);
            saved.putString("town", member.town);
            saved.putInt("path", member.path);
            saved.putLong("board", member.board);
            if (member.boss != null) saved.putUuid("boss", member.boss);
            NbtCompound chapters = new NbtCompound();
            member.chapters.forEach(chapters::putInt);
            saved.put("chapters", chapters);
            NbtCompound reputation = new NbtCompound();
            member.reputation.forEach(reputation::putInt);
            saved.put("reputation", reputation);
            NbtList tasks = new NbtList();
            for (int i = 0; i < member.tasks.size(); i++) {
                CareerPolicy.Task task = member.tasks.get(i);
                NbtCompound entry = new NbtCompound();
                entry.putString("kind", task.kind().name());
                entry.putString("target", task.target());
                entry.putInt("amount", task.amount());
                entry.putInt("x", task.x());
                entry.putInt("y", task.y());
                entry.putInt("z", task.z());
                entry.putInt("progress", member.progress.get(i));
                tasks.add(entry);
            }
            saved.put("tasks", tasks);
            nbt.put(id.toString(), saved);
        });
        return nbt;
    }
}
