package io.github.lukvi.verdenworld.clothing;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import io.github.lukvi.verdenworld.world.ShopSpots;
import net.minecraft.util.math.Box;
import java.util.List;

/** Coloca os balcões de roupa e os manequins dentro das alfaiatarias que a própria cidade já tem. */
final class TailorShops {
    /** Passo do atendente até a fila: aponta do balcão para a porta. */
    static void furnish(ServerWorld world, ShopSpots.Shop shop, int region) {
        BlockPos keeper = new BlockPos(shop.attendant().x(), shop.attendant().y(), shop.attendant().z());
        BlockPos first = new BlockPos(shop.queue().get(0).x(), shop.queue().get(0).y(), shop.queue().get(0).z());
        int fx = Integer.signum(first.getX() - keeper.getX()), fz = Integer.signum(first.getZ() - keeper.getZ());
        BlockPos middle = keeper.add(fx, 0, fz);
        // Sem balcão erguido, a loja ainda não existe neste mundo.
        if (!world.isChunkLoaded(middle) || world.getBlockState(middle).isAir()) return;
        counter(world, middle.add(-fz, 0, fx), Clothing.SHOP);
        counter(world, middle.add(fz, 0, -fx), Clothing.ATELIER);

        Box inside = new Box(middle).expand(5.0);
        if (!world.getEntitiesByType(net.minecraft.entity.EntityType.ARMOR_STAND, inside,
                stand -> stand.getCommandTags().contains("verden_manequim")).isEmpty()) return;
        int placed = 0;
        for (int depth = 1; depth <= 3 && placed < 2; depth++)
            for (int side : new int[] {-2, 2}) {
                BlockPos at = middle.add(fx * depth - fz * side, 0, fz * depth + fx * side);
                if (placed < 2 && world.getBlockState(at).isAir() && world.getBlockState(at.up()).isAir()
                        && world.getBlockState(at.down()).isOpaqueFullCube(world, at.down())) {
                    mannequin(world, at, Clothing.pieces(placed == 1), region);
                    placed++;
                }
            }
    }

    /** Flerin: a loja é pequena e não tem balcão próprio; as peças ocupam só o piso livre. */
    static void furnishSmall(ServerWorld world, List<ShopSpots.Point> floor, int region) {
        List<BlockPos> free = new java.util.ArrayList<>();
        for (ShopSpots.Point p : floor) {
            BlockPos at = new BlockPos(p.x(), p.y(), p.z());
            if (!world.isChunkLoaded(at)) return;
            BlockState state = world.getBlockState(at);
            if (state.isOf(Clothing.SHOP) || state.isOf(Clothing.ATELIER)) return; // já montada
            if (state.isAir() && world.getBlockState(at.up()).isAir()
                    && world.getBlockState(at.down()).isOpaqueFullCube(world, at.down())) free.add(at);
        }
        if (free.size() < 4) return;
        world.setBlockState(free.get(0), Clothing.SHOP.getDefaultState());
        world.setBlockState(free.get(1), Clothing.ATELIER.getDefaultState());
        mannequin(world, free.get(free.size() - 1), Clothing.pieces(false), region);
        mannequin(world, free.get(free.size() - 2), Clothing.pieces(true), region);
    }

    private static void counter(ServerWorld world, BlockPos pos, Block block) {
        // Troca só uma peça de balcão existente; nunca cria bloco no vazio.
        if (!world.getBlockState(pos).isAir() && !world.getBlockState(pos).isOf(block))
            world.setBlockState(pos, block.getDefaultState(), Block.NOTIFY_LISTENERS);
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
        stand.addCommandTag("verden_manequim");
        world.spawnEntity(stand);
    }

}
