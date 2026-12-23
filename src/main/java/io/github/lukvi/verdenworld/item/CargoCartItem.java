package io.github.lukvi.verdenworld.item;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.entity.VerdenCargoCartEntity;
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
        // A carroça é sempre apoiada sobre o bloco clicado, mesmo quando a interação
        // acontece pela lateral; isso evita nascer parcialmente dentro do terreno.
        BlockPos place = context.getBlockPos().up();
        VerdenCargoCartEntity cart = new VerdenCargoCartEntity(VerdenWorldMod.CARGO_CART_ENTITY, world);
        cart.setPosition(place.getX() + 0.5, place.getY(), place.getZ() + 0.5);
        cart.addCommandTag("verden_cargo_cart");
        if (!world.isSpaceEmpty(cart)) return ActionResult.FAIL;
        if (!world.spawnEntity(cart)) return ActionResult.FAIL;
        if (context.getPlayer() == null || !context.getPlayer().getAbilities().creativeMode)
            context.getStack().decrement(1);
        return ActionResult.CONSUME;
    }
}
