package io.github.lukvi.verdenworld.item;

import io.github.lukvi.verdenworld.entity.ThrowingKnifeEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/** Faca de arremesso: um golpe à distância com recarga curta. */
public final class ThrowingKnifeItem extends Item {
    public ThrowingKnifeItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_ARROW_SHOOT, SoundCategory.PLAYERS, 0.6F, 1.6F);
        user.getItemCooldownManager().set(this, 12);
        if (!world.isClient) {
            ThrowingKnifeEntity knife = new ThrowingKnifeEntity(world, user);
            knife.setItem(stack);
            knife.setVelocity(user, user.getPitch(), user.getYaw(), 0.0F, 1.9F, 0.8F);
            world.spawnEntity(knife);
        }
        stack.decrementUnlessCreative(1, user);
        return TypedActionResult.success(stack, world.isClient);
    }
}
