package io.github.lukvi.verdenworld.player;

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

/** O grupo de cada jogador. Guarda o bastante para mostrar quem está longe. */
public final class PartyState extends PersistentState {
    public static final class Member {
        public UUID entity;
        public String name = "";
        public int level = 1;
        public String stance = "DEFEND";
        public boolean waiting;
        public long downUntil;
        public float health = 20.0F;
        public float maxHealth = 20.0F;
        public long pos;

        private NbtCompound write() {
            NbtCompound e = new NbtCompound();
            e.putUuid("entity", entity);
            e.putString("name", name);
            e.putInt("level", level);
            e.putString("stance", stance);
            e.putBoolean("waiting", waiting);
            e.putLong("downUntil", downUntil);
            e.putFloat("health", health);
            e.putFloat("maxHealth", maxHealth);
            e.putLong("pos", pos);
            return e;
        }

        private static Member read(NbtCompound e) {
            Member member = new Member();
            member.entity = e.getUuid("entity");
            member.name = e.getString("name");
            member.level = e.getInt("level");
            member.stance = e.getString("stance");
            member.waiting = e.getBoolean("waiting");
            member.downUntil = e.getLong("downUntil");
            member.health = e.getFloat("health");
            member.maxHealth = e.getFloat("maxHealth");
            member.pos = e.getLong("pos");
            return member;
        }
    }

    private static final Type<PartyState> TYPE = new Type<>(PartyState::new, PartyState::fromNbt, null);
    private final Map<UUID, List<Member>> parties = new HashMap<>();

    public static PartyState get(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager().getOrCreate(TYPE, "verden_parties");
    }

    /** A lista viva do jogador; quem alterar deve chamar markDirty. */
    public List<Member> of(UUID player) {
        return parties.computeIfAbsent(player, id -> new ArrayList<>());
    }

    public Member find(UUID player, UUID entity) {
        for (Member member : parties.getOrDefault(player, List.of()))
            if (member.entity.equals(entity)) return member;
        return null;
    }

    private static PartyState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        PartyState state = new PartyState();
        for (String key : nbt.getKeys()) {
            try {
                List<Member> members = new ArrayList<>();
                for (NbtElement e : nbt.getList(key, NbtElement.COMPOUND_TYPE))
                    members.add(Member.read((NbtCompound) e));
                state.parties.put(UUID.fromString(key), members);
            } catch (RuntimeException ignored) { }
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        parties.forEach((player, members) -> {
            if (members.isEmpty()) return;
            NbtList list = new NbtList();
            members.forEach(member -> list.add(member.write()));
            nbt.put(player.toString(), list);
        });
        return nbt;
    }
}
