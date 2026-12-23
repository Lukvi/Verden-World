package io.github.lukvi.verdenworld.item;

import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.ChestBoatEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Protótipo funcional da carroça de carga.
 * Usa o inventário persistente de 27 slots e a física/leash vanilla de ChestBoatEntity
 * enquanto o modelo próprio de carroça e a física terrestre dedicada são desenvolvidos.
 */
public final class CargoCartItem extends Item {
    public CargoCartItem(Settings settings) { super(settings); }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        if (world.isClient) return ActionResult.SUCCESS;
        BlockPos place = context.getBlockPos().offset(context.getSide());
        ChestBoatEntity cart = new ChestBoatEntity(world, place.getX() + 0.5, place.getY(), place.getZ() + 0.5);
        cart.setVariant(BoatEntity.Type.OAK);
        cart.addCommandTag("verden_cargo_cart");
        if (!world.spawnEntity(cart)) return ActionResult.FAIL;
        if (context.getPlayer() == null || !context.getPlayer().getAbilities().creativeMode)
            context.getStack().decrement(1);
        return ActionResult.CONSUME;
    }
}
