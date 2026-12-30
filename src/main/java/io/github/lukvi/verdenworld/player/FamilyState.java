package io.github.lukvi.verdenworld.player;

import io.github.lukvi.verdenworld.core.FamilyPolicy;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** As famílias formadas no mundo. Guardadas à parte para lembrar dos parentes mesmo fora de vista. */
public final class FamilyState extends PersistentState {
    private static final Type<FamilyState> TYPE = new Type<>(FamilyState::new, FamilyState::fromNbt, null);

    public record Kin(UUID id, String name, FamilyPolicy.Role role) { }

    public static final class Family {
        public final BlockPos house;
        public final String surname;
        public final List<Kin> members = new ArrayList<>();

        Family(BlockPos house, String surname) {
            this.house = house;
            this.surname = surname;
        }

        public long adults() {
            return members.stream().filter(kin -> kin.role() != FamilyPolicy.Role.CHILD).count();
        }
    }

    private final List<Family> families = new ArrayList<>();
    private final Map<UUID, Family> byMember = new HashMap<>();

    public static FamilyState get(ServerWorld world) {
        return world.getServer().getOverworld().getPersistentStateManager().getOrCreate(TYPE, "verden_familias");
    }

    public Family of(UUID resident) {
        return byMember.get(resident);
    }

    public List<Family> families() {
        return families;
    }

    public Family found(BlockPos house, String surname) {
        Family family = new Family(house.toImmutable(), surname);
        families.add(family);
        markDirty();
        return family;
    }

    public void join(Family family, Kin kin) {
        family.members.add(kin);
        byMember.put(kin.id(), family);
        markDirty();
    }

    private static FamilyState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        FamilyState state = new FamilyState();
        for (NbtElement element : nbt.getList("families", NbtElement.COMPOUND_TYPE)) {
            NbtCompound saved = (NbtCompound) element;
            Family family = state.found(BlockPos.fromLong(saved.getLong("house")), saved.getString("surname"));
            for (NbtElement one : saved.getList("members", NbtElement.COMPOUND_TYPE)) {
                NbtCompound kin = (NbtCompound) one;
                state.join(family, new Kin(kin.getUuid("id"), kin.getString("name"), FamilyPolicy.Role.values()[
                        Math.floorMod(kin.getInt("role"), FamilyPolicy.Role.values().length)]));
            }
        }
        state.setDirty(false);
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        NbtList list = new NbtList();
        for (Family family : families) {
            NbtCompound saved = new NbtCompound();
            saved.putLong("house", family.house.asLong());
            saved.putString("surname", family.surname);
            NbtList members = new NbtList();
            for (Kin kin : family.members) {
                NbtCompound one = new NbtCompound();
                one.putUuid("id", kin.id());
                one.putString("name", kin.name());
                one.putInt("role", kin.role().ordinal());
                members.add(one);
            }
            saved.put("members", members);
            list.add(saved);
        }
        nbt.put("families", list);
        return nbt;
    }
}
