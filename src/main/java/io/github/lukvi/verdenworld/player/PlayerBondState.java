package io.github.lukvi.verdenworld.player;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Amizades, namoros, bloqueios e grupos entre jogadores. */
public final class PlayerBondState extends PersistentState {
    public static final class Bond {
        public boolean friends;
        public String status = "NONE";
    }

    private static final Type<PlayerBondState> TYPE =
            new Type<>(PlayerBondState::new, PlayerBondState::fromNbt, null);
    /** Chave: os dois identificadores em ordem, para o laço ser o mesmo dos dois lados. */
    private final Map<String, Bond> bonds = new HashMap<>();
    /** "quem bloqueou>quem foi bloqueado". */
    private final Set<String> blocks = new HashSet<>();
    private final Map<UUID, UUID> party = new HashMap<>();
    private final Map<UUID, String> names = new HashMap<>();

    public static PlayerBondState get(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager()
                .getOrCreate(TYPE, "verden_player_bonds");
    }

    private static String key(UUID a, UUID b) {
        return a.compareTo(b) < 0 ? a + "|" + b : b + "|" + a;
    }

    /** O laço vivo entre os dois; quem alterar deve chamar markDirty. */
    public Bond of(UUID a, UUID b) {
        return bonds.computeIfAbsent(key(a, b), id -> new Bond());
    }

    public UUID partner(UUID player) {
        String id = player.toString();
        for (var entry : bonds.entrySet()) {
            if (entry.getValue().status.equals("NONE") || !entry.getKey().contains(id)) continue;
            String[] pair = entry.getKey().split("\\|");
            return UUID.fromString(pair[0].equals(id) ? pair[1] : pair[0]);
        }
        return null;
    }

    public boolean blocked(UUID by, UUID other) { return blocks.contains(by + ">" + other); }

    public void block(UUID by, UUID other, boolean on) {
        if (on) blocks.add(by + ">" + other);
        else blocks.remove(by + ">" + other);
        markDirty();
    }

    /** Os integrantes do grupo do jogador, incluindo ele; vazio se não tem grupo. */
    public List<UUID> party(UUID player) {
        UUID id = party.get(player);
        List<UUID> members = new ArrayList<>();
        if (id != null) party.forEach((member, of) -> { if (of.equals(id)) members.add(member); });
        return members;
    }

    public boolean sameParty(UUID a, UUID b) {
        UUID id = party.get(a);
        return id != null && id.equals(party.get(b));
    }

    public void join(UUID inviter, UUID guest) {
        leave(guest);
        party.put(guest, party.computeIfAbsent(inviter, id -> UUID.randomUUID()));
        markDirty();
    }

    public void leave(UUID player) {
        List<UUID> members = party(player);
        party.remove(player);
        // Grupo de um só não é grupo.
        if (members.size() <= 2) members.forEach(party::remove);
        markDirty();
    }

    public String name(UUID player) { return names.getOrDefault(player, "Jogador"); }

    public void remember(UUID player, String name) {
        if (!name.equals(names.put(player, name))) markDirty();
    }

    private static PlayerBondState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        PlayerBondState state = new PlayerBondState();
        NbtCompound bonds = nbt.getCompound("bonds");
        for (String key : bonds.getKeys()) {
            Bond bond = new Bond();
            bond.friends = bonds.getCompound(key).getBoolean("friends");
            bond.status = bonds.getCompound(key).getString("status");
            state.bonds.put(key, bond);
        }
        state.blocks.addAll(nbt.getCompound("blocks").getKeys());
        NbtCompound parties = nbt.getCompound("parties");
        NbtCompound names = nbt.getCompound("names");
        try {
            for (String key : parties.getKeys()) state.party.put(UUID.fromString(key), parties.getUuid(key));
            for (String key : names.getKeys()) state.names.put(UUID.fromString(key), names.getString(key));
        } catch (IllegalArgumentException ignored) { }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        NbtCompound allBonds = new NbtCompound();
        bonds.forEach((key, bond) -> {
            if (!bond.friends && bond.status.equals("NONE")) return;
            NbtCompound e = new NbtCompound();
            e.putBoolean("friends", bond.friends);
            e.putString("status", bond.status);
            allBonds.put(key, e);
        });
        nbt.put("bonds", allBonds);
        NbtCompound allBlocks = new NbtCompound();
        blocks.forEach(key -> allBlocks.putBoolean(key, true));
        nbt.put("blocks", allBlocks);
        NbtCompound parties = new NbtCompound();
        party.forEach((member, id) -> parties.putUuid(member.toString(), id));
        nbt.put("parties", parties);
        NbtCompound allNames = new NbtCompound();
        names.forEach((player, name) -> allNames.putString(player.toString(), name));
        nbt.put("names", allNames);
        return nbt;
    }
}
