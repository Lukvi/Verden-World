package io.github.lukvi.verdenworld.clothing;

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

/** Coloca os manequins dentro das alfaiatarias que a própria cidade já tem. */
final class TailorShops {
    /** Põe dois manequins entre o balcão e a porta: um com traje simples, outro sob medida. */
    static void furnish(ServerWorld world, ShopSpots.Shop shop, int region) {
        BlockPos keeper = new BlockPos(shop.attendant().x(), shop.attendant().y(), shop.attendant().z());
        BlockPos first = new BlockPos(shop.queue().get(0).x(), shop.queue().get(0).y(), shop.queue().get(0).z());
        int fx = Integer.signum(first.getX() - keeper.getX()), fz = Integer.signum(first.getZ() - keeper.getZ());
        // Só com as entidades já carregadas, senão os manequins seriam criados em dobro.
        if (!world.shouldTickEntity(keeper) || world.getBlockState(keeper.down()).isAir()) return;
        if (!world.getEntitiesByType(net.minecraft.entity.EntityType.ARMOR_STAND, new Box(keeper).expand(6.0),
                stand -> stand.getCommandTags().contains("verden_manequim")).isEmpty()) return;
        int placed = 0;
        for (int side : new int[] {-2, 2, -1, 1})
            for (int depth = 1; depth <= 3 && placed < 2; depth++) {
                BlockPos at = keeper.add(fx * depth - fz * side, 0, fz * depth + fx * side);
                // Só em piso livre e coberto, fora da coluna da fila.
                if (world.getBlockState(at).isAir() && world.getBlockState(at.up()).isAir()
                        && !world.isSkyVisible(at.up())
                        && world.getBlockState(at.down()).isOpaqueFullCube(world, at.down())) {
                    mannequin(world, at, Clothing.pieces(placed == 1), region);
                    placed++;
                    break;
                }
            }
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
