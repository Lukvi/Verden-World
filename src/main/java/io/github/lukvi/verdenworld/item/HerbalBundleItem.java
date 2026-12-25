package io.github.lukvi.verdenworld.item;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/**
 * Feixe de ervas medicinais: remove veneno e concede regeneração breve.
 * O efeito é aplicado no servidor e o item só é consumido quando há algo a tratar.
 */
public final class HerbalBundleItem extends Item {
    public HerbalBundleItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        boolean poisoned = user.hasStatusEffect(StatusEffects.POISON);
        boolean injured = user.getHealth() < user.getMaxHealth();
        if (!poisoned && !injured) {
            return TypedActionResult.fail(stack);
        }

        if (!world.isClient) {
            user.removeStatusEffect(StatusEffects.POISON);
            user.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 100, 0, false, true, true));
            if (!user.getAbilities().creativeMode) {
                stack.decrement(1);
            }
            world.playSound(null, user.getBlockPos(), SoundEvents.ITEM_HONEY_BOTTLE_DRINK,
                    SoundCategory.PLAYERS, 0.65F, 1.15F);
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
