package io.github.lukvi.verdenworld.player;

import io.github.lukvi.verdenworld.core.GossipPolicy;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** A memória do povo: o que se comenta em cada cidade e o que cada morador viveu com cada jogador. */
public final class GossipState extends PersistentState {
    private static final int MAX_RUMORS = 200, MAX_MEMORIES = 400;
    private static final Type<GossipState> TYPE = new Type<>(GossipState::new, GossipState::fromNbt, null);

    public record Rumor(UUID player, String name, String town, GossipPolicy.Deed deed, long day, int times) { }

    public record Memory(UUID resident, UUID player, GossipPolicy.Deed deed, long day) { }

    public final List<Rumor> rumors = new ArrayList<>();
    public final List<Memory> memories = new ArrayList<>();

    public static GossipState get(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager().getOrCreate(TYPE, "verden_fofoca");
    }

    /** O mesmo feito, na mesma cidade e no mesmo dia, vira um assunto só. */
    public void rumor(UUID player, String name, String town, GossipPolicy.Deed deed, long day) {
        int times = 1;
        for (int i = rumors.size() - 1; i >= 0; i--) {
            Rumor old = rumors.get(i);
            if (day - old.day() >= old.deed().days) rumors.remove(i);
            else if (old.player().equals(player) && old.town().equals(town) && old.deed() == deed && old.day() == day) {
                times += old.times();
                rumors.remove(i);
            }
        }
        rumors.add(new Rumor(player, name, town, deed, day, times));
        while (rumors.size() > MAX_RUMORS) rumors.remove(0);
        markDirty();
    }

    /** Cada morador guarda só a última coisa que viveu com cada jogador; uma agressão não se apaga com presente. */
    public void remember(UUID resident, UUID player, GossipPolicy.Deed deed, long day) {
        for (int i = memories.size() - 1; i >= 0; i--) {
            Memory old = memories.get(i);
            if (day - old.day() >= GossipPolicy.PERSONAL_DAYS) {
                memories.remove(i);
            } else if (old.resident().equals(resident) && old.player().equals(player)) {
                if (old.deed() == GossipPolicy.Deed.ATTACK && deed != GossipPolicy.Deed.ATTACK) return;
                memories.remove(i);
            }
        }
        memories.add(new Memory(resident, player, deed, day));
        while (memories.size() > MAX_MEMORIES) memories.remove(0);
        markDirty();
    }

    private static GossipPolicy.Deed deed(String name) {
        try {
            return GossipPolicy.Deed.valueOf(name);
        } catch (IllegalArgumentException unknown) {
            return GossipPolicy.Deed.ERRAND;
        }
    }

    private static GossipState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        GossipState state = new GossipState();
        for (NbtElement element : nbt.getList("rumors", NbtElement.COMPOUND_TYPE)) {
            NbtCompound e = (NbtCompound) element;
            state.rumors.add(new Rumor(e.getUuid("player"), e.getString("name"), e.getString("town"),
                    deed(e.getString("deed")), e.getLong("day"), e.getInt("times")));
        }
        for (NbtElement element : nbt.getList("memories", NbtElement.COMPOUND_TYPE)) {
            NbtCompound e = (NbtCompound) element;
            state.memories.add(new Memory(e.getUuid("resident"), e.getUuid("player"), deed(e.getString("deed")),
                    e.getLong("day")));
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        NbtList saved = new NbtList();
        for (Rumor rumor : rumors) {
            NbtCompound e = new NbtCompound();
            e.putUuid("player", rumor.player());
            e.putString("name", rumor.name());
            e.putString("town", rumor.town());
            e.putString("deed", rumor.deed().name());
            e.putLong("day", rumor.day());
            e.putInt("times", rumor.times());
            saved.add(e);
        }
        NbtList lived = new NbtList();
        for (Memory memory : memories) {
            NbtCompound e = new NbtCompound();
            e.putUuid("resident", memory.resident());
            e.putUuid("player", memory.player());
            e.putString("deed", memory.deed().name());
            e.putLong("day", memory.day());
            lived.add(e);
        }
        nbt.put("rumors", saved);
        nbt.put("memories", lived);
        return nbt;
    }
}
