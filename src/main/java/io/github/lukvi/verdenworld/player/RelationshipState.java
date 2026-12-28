package io.github.lukvi.verdenworld.player;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** O que cada jogador viveu com cada morador. A amizade em si fica no progresso do jogador. */
public final class RelationshipState extends PersistentState {
    public static final class Tie {
        public String status = "NONE";
        public String role = "";
        public long since;
        public long chatDay = -1;
        public long treatDay = -1;
        public int chats;
        /** Um bit por assunto: falados hoje, que a pessoa adora e que ela não curte. */
        public int today, liked, disliked;
        public int flirts;
        public boolean giftsKnown;

        private NbtCompound write() {
            NbtCompound e = new NbtCompound();
            e.putString("status", status);
            e.putString("role", role);
            e.putLong("since", since);
            e.putLong("chatDay", chatDay);
            e.putLong("treatDay", treatDay);
            e.putInt("chats", chats);
            e.putInt("today", today);
            e.putInt("liked", liked);
            e.putInt("disliked", disliked);
            e.putInt("flirts", flirts);
            e.putBoolean("giftsKnown", giftsKnown);
            return e;
        }

        private static Tie read(NbtCompound e) {
            Tie tie = new Tie();
            tie.status = e.getString("status");
            tie.role = e.getString("role");
            tie.since = e.getLong("since");
            tie.chatDay = e.getLong("chatDay");
            tie.treatDay = e.getLong("treatDay");
            tie.chats = e.getInt("chats");
            tie.today = e.getInt("today");
            tie.liked = e.getInt("liked");
            tie.disliked = e.getInt("disliked");
            tie.flirts = e.getInt("flirts");
            tie.giftsKnown = e.getBoolean("giftsKnown");
            return tie;
        }
    }

    private static final Type<RelationshipState> TYPE =
            new Type<>(RelationshipState::new, RelationshipState::fromNbt, null);
    private final Map<UUID, Map<UUID, Tie>> ties = new HashMap<>();

    public static RelationshipState get(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager()
                .getOrCreate(TYPE, "verden_relationships");
    }

    /** O registro vivo; quem alterar deve chamar markDirty. */
    public Tie of(UUID player, UUID resident) {
        return ties.computeIfAbsent(player, id -> new HashMap<>()).computeIfAbsent(resident, id -> new Tie());
    }

    /** Com quem o jogador namora, noivou ou casou; null se ninguém. */
    public UUID partner(UUID player) {
        for (var entry : ties.getOrDefault(player, Map.of()).entrySet())
            if (!entry.getValue().status.equals("NONE")) return entry.getKey();
        return null;
    }

    private static RelationshipState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        RelationshipState state = new RelationshipState();
        for (String key : nbt.getKeys()) {
            try {
                NbtCompound people = nbt.getCompound(key);
                Map<UUID, Tie> map = new HashMap<>();
                for (String other : people.getKeys()) map.put(UUID.fromString(other), Tie.read(people.getCompound(other)));
                state.ties.put(UUID.fromString(key), map);
            } catch (RuntimeException ignored) { }
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        ties.forEach((player, map) -> {
            NbtCompound people = new NbtCompound();
            map.forEach((other, tie) -> people.put(other.toString(), tie.write()));
            nbt.put(player.toString(), people);
        });
        return nbt;
    }
}
