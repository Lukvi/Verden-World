package io.github.lukvi.verdenworld.player;

import io.github.lukvi.verdenworld.core.JobPolicy;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Trabalhos aceitos e a fama de freguês em cada balcão. */
public final class ShopJobState extends PersistentState {
    public static final class Worker {
        /** Trabalho em andamento, ou null. */
        public JobPolicy.Job job;
        public long origin;
        /** Tempo do mundo em que o trabalho foi aceito. */
        public long accepted;
        public String originName = "";
        public long day = -1;
        public int today;
        public final Map<Long, Integer> done = new HashMap<>();
        public final Map<Long, Long> lastDay = new HashMap<>();
    }

    private static final Type<ShopJobState> TYPE = new Type<>(ShopJobState::new, ShopJobState::fromNbt, null);
    private final Map<UUID, Worker> workers = new HashMap<>();

    public static ShopJobState get(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager().getOrCreate(TYPE, "verden_shop_jobs");
    }

    /** Quem alterar o resultado deve chamar markDirty. */
    public Worker of(UUID player) {
        return workers.computeIfAbsent(player, id -> new Worker());
    }

    private static ShopJobState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        ShopJobState state = new ShopJobState();
        for (String id : nbt.getKeys()) {
            NbtCompound e = nbt.getCompound(id);
            try {
                Worker worker = state.of(UUID.fromString(id));
                if (e.contains("job")) {
                    NbtCompound j = e.getCompound("job");
                    worker.job = new JobPolicy.Job(j.getBoolean("delivery"), j.getString("item"), j.getInt("count"),
                            j.getInt("reward"), j.getLong("to"), j.getString("toName"));
                }
                worker.origin = e.getLong("origin");
                worker.accepted = e.getLong("accepted");
                worker.originName = e.getString("originName");
                worker.day = e.getLong("day");
                worker.today = e.getInt("today");
                NbtCompound shops = e.getCompound("shops");
                for (String shop : shops.getKeys()) {
                    worker.done.put(Long.parseLong(shop), shops.getCompound(shop).getInt("done"));
                    worker.lastDay.put(Long.parseLong(shop), shops.getCompound(shop).getLong("day"));
                }
            } catch (IllegalArgumentException ignored) {
                // Entrada estragada: o jogador recomeça.
            }
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        workers.forEach((id, worker) -> {
            NbtCompound e = new NbtCompound();
            if (worker.job != null) {
                NbtCompound j = new NbtCompound();
                j.putBoolean("delivery", worker.job.delivery());
                j.putString("item", worker.job.item());
                j.putInt("count", worker.job.count());
                j.putInt("reward", worker.job.reward());
                j.putLong("to", worker.job.destination());
                j.putString("toName", worker.job.destinationName());
                e.put("job", j);
            }
            e.putLong("origin", worker.origin);
            e.putLong("accepted", worker.accepted);
            e.putString("originName", worker.originName);
            e.putLong("day", worker.day);
            e.putInt("today", worker.today);
            NbtCompound shops = new NbtCompound();
            worker.done.forEach((shop, done) -> {
                NbtCompound s = new NbtCompound();
                s.putInt("done", done);
                s.putLong("day", worker.lastDay.getOrDefault(shop, -1L));
                shops.put(Long.toString(shop), s);
            });
            e.put("shops", shops);
            nbt.put(id.toString(), e);
        });
        return nbt;
    }
}
