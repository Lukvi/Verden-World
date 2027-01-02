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

/** Ofício de cada jogador: o contrato, o expediente aberto e o tempo de casa. */
public final class CareerState extends PersistentState {
    private static final Type<CareerState> TYPE = new Type<>(CareerState::new, CareerState::read, null);

    public static final class Worker {
        /** Nome do ofício assinado; vazio quando não há. */
        public String career = "", town = "";
        /** Expedientes pagos por ofício: fica guardado mesmo depois de pedir demissão. */
        public final Map<String, Integer> shifts = new HashMap<>();
        public final List<CareerPolicy.Task> tasks = new ArrayList<>();
        public final List<Integer> progress = new ArrayList<>();
        /** Dia do expediente aberto (ou do último); {@code lastPaid}, do último pago. */
        public long day = -1, lastPaid = -2, deadline;
        public int streak;
        public boolean quick, missed;
        public long board;

        public boolean working() { return !tasks.isEmpty(); }

        public void endShift() {
            tasks.clear();
            progress.clear();
            quick = missed = false;
            deadline = 0;
        }
    }

    private final Map<UUID, Worker> workers = new HashMap<>();

    public static CareerState get(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager().getOrCreate(TYPE, "verden_world_careers");
    }

    public Worker of(UUID player) {
        return workers.computeIfAbsent(player, id -> new Worker());
    }

    private static CareerState read(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        CareerState state = new CareerState();
        for (String key : nbt.getKeys()) try {
            NbtCompound saved = nbt.getCompound(key);
            Worker worker = state.of(UUID.fromString(key));
            worker.career = saved.getString("career");
            worker.town = saved.getString("town");
            worker.day = saved.getLong("day");
            worker.lastPaid = saved.getLong("paid");
            worker.deadline = saved.getLong("deadline");
            worker.streak = saved.getInt("streak");
            worker.quick = saved.getBoolean("quick");
            worker.missed = saved.getBoolean("missed");
            worker.board = saved.getLong("board");
            NbtCompound shifts = saved.getCompound("shifts");
            for (String career : shifts.getKeys()) worker.shifts.put(career, shifts.getInt(career));
            NbtList tasks = saved.getList("tasks", NbtElement.COMPOUND_TYPE);
            for (int i = 0; i < tasks.size(); i++) {
                NbtCompound task = tasks.getCompound(i);
                worker.tasks.add(new CareerPolicy.Task(CareerPolicy.Kind.valueOf(task.getString("kind")),
                        task.getString("target"), task.getInt("amount"), task.getInt("x"), task.getInt("y"),
                        task.getInt("z"), task.getBoolean("urgent")));
                worker.progress.add(task.getInt("progress"));
            }
        } catch (IllegalArgumentException ignored) { }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        workers.forEach((id, worker) -> {
            NbtCompound saved = new NbtCompound();
            saved.putString("career", worker.career);
            saved.putString("town", worker.town);
            saved.putLong("day", worker.day);
            saved.putLong("paid", worker.lastPaid);
            saved.putLong("deadline", worker.deadline);
            saved.putInt("streak", worker.streak);
            saved.putBoolean("quick", worker.quick);
            saved.putBoolean("missed", worker.missed);
            saved.putLong("board", worker.board);
            NbtCompound shifts = new NbtCompound();
            worker.shifts.forEach(shifts::putInt);
            saved.put("shifts", shifts);
            NbtList tasks = new NbtList();
            for (int i = 0; i < worker.tasks.size(); i++) {
                CareerPolicy.Task task = worker.tasks.get(i);
                NbtCompound entry = new NbtCompound();
                entry.putString("kind", task.kind().name());
                entry.putString("target", task.target());
                entry.putInt("amount", task.amount());
                entry.putInt("x", task.x());
                entry.putInt("y", task.y());
                entry.putInt("z", task.z());
                entry.putBoolean("urgent", task.urgent());
                entry.putInt("progress", worker.progress.get(i));
                tasks.add(entry);
            }
            saved.put("tasks", tasks);
            nbt.put(id.toString(), saved);
        });
        return nbt;
    }
}
