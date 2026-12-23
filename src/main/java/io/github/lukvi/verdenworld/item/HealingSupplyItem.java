package io.github.lukvi.verdenworld.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/** Atadura de uso rápido: recupera uma pequena quantidade de vida. */
public final class HealingSupplyItem extends Item {
    private final float healingAmount;

    public HealingSupplyItem(Settings settings) {
        this(settings, 4.0F);
    }

    public HealingSupplyItem(Settings settings, float healingAmount) {
        super(settings);
        this.healingAmount = Math.max(0.0F, healingAmount);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (user.getHealth() >= user.getMaxHealth()) {
            return TypedActionResult.fail(stack);
        }
        if (!world.isClient) {
            user.heal(healingAmount);
            if (!user.getAbilities().creativeMode) stack.decrement(1);
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
