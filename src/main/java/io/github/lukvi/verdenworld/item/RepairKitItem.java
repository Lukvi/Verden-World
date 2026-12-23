package io.github.lukvi.verdenworld.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/** Kit portátil que restaura durabilidade de um item segurado na outra mão. */
public final class RepairKitItem extends Item {
    public RepairKitItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack kit = user.getStackInHand(hand);
        Hand targetHand = hand == Hand.MAIN_HAND ? Hand.OFF_HAND : Hand.MAIN_HAND;
        ItemStack target = user.getStackInHand(targetHand);
        if (target.isEmpty() || !target.isDamageable() || target.getDamage() <= 0) {
            return TypedActionResult.fail(kit);
        }
        if (!world.isClient) {
            target.setDamage(Math.max(0, target.getDamage() - 80));
            if (!user.getAbilities().creativeMode) kit.decrement(1);
        }
        return TypedActionResult.success(kit, world.isClient);
    }
}
