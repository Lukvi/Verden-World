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

/** Cartas a caminho de cada jogador. */
public final class MailState extends PersistentState {
    public record Letter(long due, String from, String body, String gift, int count) { }

    public static final class Box {
        public final List<Letter> waiting = new ArrayList<>();
        public long lastDay = -1;
    }

    private static final Type<MailState> TYPE = new Type<>(MailState::new, MailState::fromNbt, null);
    private final Map<UUID, Box> boxes = new HashMap<>();

    public static MailState get(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager().getOrCreate(TYPE, "verden_mail");
    }

    /** Caixa do jogador; quem alterar deve chamar markDirty. */
    public Box of(UUID player) {
        return boxes.computeIfAbsent(player, id -> new Box());
    }

    private static MailState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        MailState state = new MailState();
        for (String id : nbt.getKeys()) {
            try {
                NbtCompound saved = nbt.getCompound(id);
                Box box = state.of(UUID.fromString(id));
                box.lastDay = saved.getLong("last");
                NbtList list = saved.getList("letters", NbtElement.COMPOUND_TYPE);
                for (int i = 0; i < list.size(); i++) {
                    NbtCompound e = list.getCompound(i);
                    box.waiting.add(new Letter(e.getLong("due"), e.getString("from"), e.getString("body"),
                            e.getString("gift"), e.getInt("count")));
                }
            } catch (IllegalArgumentException ignored) {
                // Entrada estragada: as cartas dela se perdem.
            }
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        boxes.forEach((id, box) -> {
            NbtCompound saved = new NbtCompound();
            saved.putLong("last", box.lastDay);
            NbtList list = new NbtList();
            for (Letter letter : box.waiting) {
                NbtCompound e = new NbtCompound();
                e.putLong("due", letter.due());
                e.putString("from", letter.from());
                e.putString("body", letter.body());
                e.putString("gift", letter.gift());
                e.putInt("count", letter.count());
                list.add(e);
            }
            saved.put("letters", list);
            nbt.put(id.toString(), saved);
        });
        return nbt;
    }
}
