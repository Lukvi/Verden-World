package io.github.lukvi.verdenworld.player;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** A taverna de cada jogador: onde fica o balcão, em que casa e o que já rendeu. */
public final class OwnTavernState extends PersistentState {
    public static final class Tavern {
        public String property = "";
        public BlockPos counter = BlockPos.ORIGIN;
        public boolean open;
        public int served, earned, today;
        /** A missão do taverneiro, onde ela foi aceita e o último passo já avisado. */
        public int quest, told;
        public String town = "";
        public boolean cat;
        /** Capítulos já contados por cada freguês fixo, e o último dia em que um deles veio. */
        public final Map<String, Integer> chapters = new HashMap<>();
        public long regularDay = -1;
        public long bardDay = -1;
        public final java.util.List<String> book = new java.util.ArrayList<>();
        public long day = -1;
    }

    private static final Type<OwnTavernState> TYPE = new Type<>(OwnTavernState::new, OwnTavernState::fromNbt, null);
    private final Map<UUID, Tavern> taverns = new HashMap<>();

    public static OwnTavernState get(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager().getOrCreate(TYPE, "verden_own_tavern");
    }

    /** A taverna do jogador (fechada se ele nunca abriu uma); quem alterar deve chamar markDirty. */
    public Tavern of(UUID player) {
        return taverns.computeIfAbsent(player, id -> new Tavern());
    }

    private static OwnTavernState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        OwnTavernState state = new OwnTavernState();
        for (String id : nbt.getKeys()) {
            try {
                NbtCompound e = nbt.getCompound(id);
                Tavern tavern = state.of(UUID.fromString(id));
                tavern.property = e.getString("property");
                tavern.counter = BlockPos.fromLong(e.getLong("counter"));
                tavern.open = e.getBoolean("open");
                tavern.served = e.getInt("served");
                tavern.earned = e.getInt("earned");
                tavern.today = e.getInt("today");
                tavern.day = e.getLong("day");
                tavern.quest = e.getInt("quest");
                tavern.told = e.getInt("told");
                tavern.town = e.getString("town");
                tavern.cat = e.getBoolean("cat");
                NbtCompound chapters = e.getCompound("chapters");
                for (String who : chapters.getKeys()) tavern.chapters.put(who, chapters.getInt(who));
                tavern.regularDay = e.contains("regular_day") ? e.getLong("regular_day") : -1;
                tavern.bardDay = e.contains("bard_day") ? e.getLong("bard_day") : -1;
                var book = e.getList("book", net.minecraft.nbt.NbtElement.STRING_TYPE);
                for (int i = 0; i < book.size(); i++) tavern.book.add(book.getString(i));
            } catch (IllegalArgumentException ignored) {
                // Entrada estragada: a taverna precisa ser aberta de novo.
            }
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        taverns.forEach((id, tavern) -> {
            NbtCompound e = new NbtCompound();
            e.putString("property", tavern.property);
            e.putLong("counter", tavern.counter.asLong());
            e.putBoolean("open", tavern.open);
            e.putInt("served", tavern.served);
            e.putInt("earned", tavern.earned);
            e.putInt("today", tavern.today);
            e.putLong("day", tavern.day);
            e.putInt("quest", tavern.quest);
            e.putInt("told", tavern.told);
            e.putString("town", tavern.town);
            e.putBoolean("cat", tavern.cat);
            NbtCompound chapters = new NbtCompound();
            tavern.chapters.forEach(chapters::putInt);
            e.put("chapters", chapters);
            e.putLong("regular_day", tavern.regularDay);
            e.putLong("bard_day", tavern.bardDay);
            var book = new net.minecraft.nbt.NbtList();
            tavern.book.forEach(line -> book.add(net.minecraft.nbt.NbtString.of(line)));
            e.put("book", book);
            nbt.put(id.toString(), e);
        });
        return nbt;
    }
}
