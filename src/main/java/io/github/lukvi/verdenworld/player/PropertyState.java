package io.github.lukvi.verdenworld.player;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Casas e lotes comprados, do mundo de superfície. */
public final class PropertyState extends PersistentState {
    public record Property(String id, UUID owner, String ownerName, String settlement, String kind,
                           int minX, int minY, int minZ, int maxX, int maxY, int maxZ,
                           int doorX, int doorY, int doorZ) {
        public boolean contains(BlockPos pos) {
            return pos.getX() >= minX && pos.getX() <= maxX && pos.getY() >= minY && pos.getY() <= maxY
                    && pos.getZ() >= minZ && pos.getZ() <= maxZ;
        }
    }

    private static final Type<PropertyState> TYPE = new Type<>(PropertyState::new, PropertyState::fromNbt, null);
    private final List<Property> properties = new ArrayList<>();

    public static PropertyState get(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager().getOrCreate(TYPE, "verden_property");
    }

    public List<Property> all() { return List.copyOf(properties); }

    public List<Property> ownedBy(UUID player) {
        return properties.stream().filter(p -> p.owner().equals(player)).toList();
    }

    public Property byId(String id) {
        return properties.stream().filter(p -> p.id().equals(id)).findFirst().orElse(null);
    }

    public Property at(BlockPos pos) {
        for (Property property : properties)
            if (property.contains(pos)) return property;
        return null;
    }

    public void add(Property property) {
        properties.add(property);
        markDirty();
    }

    private static PropertyState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        PropertyState state = new PropertyState();
        NbtList list = nbt.getList("properties", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < list.size(); i++) {
            NbtCompound e = list.getCompound(i);
            int[] b = e.getIntArray("bounds"), d = e.getIntArray("door");
            if (b.length != 6 || d.length != 3) continue;
            state.properties.add(new Property(e.getString("id"), e.getUuid("owner"), e.getString("owner_name"),
                    e.getString("settlement"), e.getString("kind"), b[0], b[1], b[2], b[3], b[4], b[5],
                    d[0], d[1], d[2]));
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        NbtList list = new NbtList();
        for (Property p : properties) {
            NbtCompound e = new NbtCompound();
            e.putString("id", p.id());
            e.putUuid("owner", p.owner());
            e.putString("owner_name", p.ownerName());
            e.putString("settlement", p.settlement());
            e.putString("kind", p.kind());
            e.putIntArray("bounds", new int[]{p.minX(), p.minY(), p.minZ(), p.maxX(), p.maxY(), p.maxZ()});
            e.putIntArray("door", new int[]{p.doorX(), p.doorY(), p.doorZ()});
            list.add(e);
        }
        nbt.put("properties", list);
        return nbt;
    }
}
