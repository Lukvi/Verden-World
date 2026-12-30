package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.core.InnPolicy;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;

/** Quartos alugados e o que cada um guarda no baú. O baú continua guardado mesmo com a diária vencida. */
final class InnState extends PersistentState {
    private static final PersistentState.Type<InnState> TYPE =
            new PersistentState.Type<>(InnState::new, InnState::read, null);

    /** @param bounds minX, minY, minZ, maxX, maxY, maxZ dos quartos; {@code door}: x, y, z da rua */
    static final class Room {
        long paidUntil;
        int[] bounds = new int[6];
        int[] door = new int[3];
        boolean warned;
        final SimpleInventory chest = new SimpleInventory(InnPolicy.SLOTS);
    }

    /** Chave: jogador e balcão da estalagem. */
    final Map<String, Room> rooms = new HashMap<>();

    static InnState get(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(TYPE, "verden_world_inns");
    }

    Room room(String key) {
        return rooms.computeIfAbsent(key, k -> watch(new Room()));
    }

    private Room watch(Room room) {
        room.chest.addListener(inventory -> markDirty());
        return room;
    }

    private static InnState read(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        InnState state = new InnState();
        NbtCompound all = nbt.getCompound("rooms");
        for (String key : all.getKeys()) {
            NbtCompound saved = all.getCompound(key);
            Room room = new Room();
            room.paidUntil = saved.getLong("paid");
            if (saved.getIntArray("bounds").length == 6) room.bounds = saved.getIntArray("bounds");
            if (saved.getIntArray("door").length == 3) room.door = saved.getIntArray("door");
            Inventories.readNbt(saved, room.chest.getHeldStacks(), lookup);
            state.rooms.put(key, state.watch(room));
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        NbtCompound all = new NbtCompound();
        rooms.forEach((key, room) -> {
            NbtCompound saved = new NbtCompound();
            saved.putLong("paid", room.paidUntil);
            saved.putIntArray("bounds", room.bounds);
            saved.putIntArray("door", room.door);
            Inventories.writeNbt(saved, room.chest.getHeldStacks(), lookup);
            all.put(key, saved);
        });
        nbt.put("rooms", all);
        return nbt;
    }
}
