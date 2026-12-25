package io.github.lukvi.verdenworld.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/**
 * Pano grosso de emergência. O jogador pode usá-lo para abafar as chamas
 * quando estiver pegando fogo; não funciona como cura ou proteção permanente.
 */
public final class RoughClothItem extends Item {
    public RoughClothItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!user.isOnFire()) {
            return TypedActionResult.fail(stack);
        }

        if (!world.isClient) {
            user.extinguish();
            if (!user.getAbilities().creativeMode) {
                stack.decrement(1);
            }
            world.playSound(null, user.getBlockPos(), SoundEvents.BLOCK_WOOL_HIT,
                    SoundCategory.PLAYERS, 0.8F, 0.85F);
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
