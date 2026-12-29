package io.github.lukvi.verdenworld.clothing;

import io.github.lukvi.verdenworld.core.Location;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.PersistentState;
import java.util.List;

/** Ergue uma alfaiataria e um ateliê, com manequins, em terreno livre junto a cada mercado. */
final class TailorShops {
    private static final class Built extends PersistentState {
        final NbtCompound done = new NbtCompound();

        @Override
        public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
            nbt.put("done", done);
            return nbt;
        }
    }

    private static final PersistentState.Type<Built> TYPE = new PersistentState.Type<>(Built::new,
            (nbt, lookup) -> {
                Built built = new Built();
                built.done.copyFrom(nbt.getCompound("done"));
                return built;
            }, null);

    static void build(ServerWorld world, Location at, int dx, int dz, int region) {
        Built built = world.getPersistentStateManager().getOrCreate(TYPE, "verden_alfaiatarias");
        removeOldCounter(world, at.x + dx, at.z + dz);
        removeOldCounter(world, at.x + dx + 3, at.z + dz);
        for (boolean fine : new boolean[] {false, true}) {
            String key = at.id + (fine ? "_atelie" : "_loja");
            if (built.done.contains(key)) continue;
            BlockPos base = findFree(world, at.x + dx + (fine ? 10 : -10), at.z + dz);
            if (base == null) continue; // sem espaço livre: nada é demolido
            house(world, base, region, fine);
            built.done.putBoolean(key, true);
            built.markDirty();
        }
    }

    private static void removeOldCounter(ServerWorld world, int x, int z) {
        BlockPos pos = new BlockPos(x, world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z) - 1, z);
        BlockState state = world.getBlockState(pos);
        // Só o balcão solto da versão anterior, que ficava sem teto.
        if ((state.isOf(Clothing.SHOP) || state.isOf(Clothing.ATELIER)) && world.isSkyVisible(pos.up()))
            world.removeBlock(pos, false);
    }

    /** Procura em anéis um lote 7x7 plano e vazio. */
    private static BlockPos findFree(ServerWorld world, int x, int z) {
        for (int ring = 0; ring <= 24; ring += 3)
            for (int ox = -ring; ox <= ring; ox += 3)
                for (int oz = -ring; oz <= ring; oz += 3) {
                    if (Math.max(Math.abs(ox), Math.abs(oz)) != ring) continue;
                    int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x + ox, z + oz);
                    BlockPos base = new BlockPos(x + ox, y, z + oz);
                    if (free(world, base)) return base;
                }
        return null;
    }

    private static boolean free(ServerWorld world, BlockPos base) {
        for (int dx = -3; dx <= 3; dx++)
            for (int dz = -3; dz <= 3; dz++) {
                BlockPos ground = base.add(dx, -1, dz);
                if (!world.getBlockState(ground).isOpaqueFullCube(world, ground)) return false;
                for (int dy = 0; dy <= 5; dy++)
                    if (!world.getBlockState(base.add(dx, dy, dz)).isAir()) return false;
            }
        return true;
    }

    private static void house(ServerWorld world, BlockPos base, int region, boolean fine) {
        Block[] wall = {Blocks.SMOOTH_SANDSTONE, Blocks.DEEPSLATE_BRICKS, Blocks.QUARTZ_BRICKS, Blocks.STONE_BRICKS};
        Block[] post = {Blocks.STRIPPED_ACACIA_LOG, Blocks.STRIPPED_DARK_OAK_LOG, Blocks.QUARTZ_PILLAR, Blocks.STRIPPED_SPRUCE_LOG};
        Block[] cloth = {Blocks.CYAN_WOOL, Blocks.RED_WOOL, Blocks.PURPLE_WOOL, Blocks.BROWN_WOOL};
        Block[] rug = {Blocks.CYAN_CARPET, Blocks.RED_CARPET, Blocks.PURPLE_CARPET, Blocks.BROWN_CARPET};
        Block floor = fine ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS;
        for (int dx = -3; dx <= 3; dx++)
            for (int dz = -3; dz <= 3; dz++) {
                set(world, base.add(dx, -1, dz), floor);
                boolean corner = Math.abs(dx) == 3 && Math.abs(dz) == 3;
                boolean side = dz == -3 || Math.abs(dx) == 3;
                for (int dy = 0; dy < 4; dy++) {
                    if (corner) set(world, base.add(dx, dy, dz), post[region]);
                    else if (side) {
                        boolean window = dy == 1 && (Math.abs(dx) == 3 ? Math.abs(dz) <= 1 : Math.abs(dx) == 2);
                        set(world, base.add(dx, dy, dz), window ? Blocks.GLASS : wall[region]);
                    }
                }
                // Telhado em dois degraus, com beiral de tecido listrado na frente.
                set(world, base.add(dx, 4, dz), dz == 3 ? (dx % 2 == 0 ? cloth[region] : Blocks.WHITE_WOOL) : floor);
                if (Math.abs(dx) <= 2 && Math.abs(dz) <= 2) set(world, base.add(dx, 5, dz), fine ? wall[region] : floor);
                if (fine && Math.abs(dx) <= 1 && dz > -2) set(world, base.add(dx, 0, dz), rug[region]);
            }
        set(world, base.add(0, 0, -2), fine ? Clothing.ATELIER : Clothing.SHOP);
        for (int side : new int[] {-1, 1}) {
            set(world, base.add(side * 2, 0, -2), Blocks.BARREL);
            set(world, base.add(side * 2, 3, 0), Blocks.LANTERN.getDefaultState().with(net.minecraft.state.property.Properties.HANGING, true));
            if (fine) set(world, base.add(side * 2, 1, -2), Blocks.CANDLE);
        }
        List<ClothingItem> pieces = Clothing.pieces(fine);
        mannequin(world, base.add(-2, 0, 1), pieces, region);
        mannequin(world, base.add(2, 0, 1), pieces, fine ? region : (region + 1) % 4);
    }

    private static void mannequin(ServerWorld world, BlockPos pos, List<ClothingItem> pieces, int region) {
        ArmorStandEntity stand = new ArmorStandEntity(world, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        NbtCompound nbt = new NbtCompound();
        stand.writeNbt(nbt);
        nbt.putInt("DisabledSlots", 4144959); // ninguém tira a roupa do manequim
        stand.readNbt(nbt);
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (int i = 0; i < 4; i++) stand.equipStack(slots[i], new ItemStack(pieces.get(region * 4 + i)));
        stand.setInvulnerable(true);
        stand.setCustomName(Text.literal("Manequim"));
        world.spawnEntity(stand);
    }

    private static void set(ServerWorld world, BlockPos pos, Block block) { set(world, pos, block.getDefaultState()); }

    private static void set(ServerWorld world, BlockPos pos, BlockState state) {
        world.setBlockState(pos, state, Block.NOTIFY_LISTENERS);
    }
}
