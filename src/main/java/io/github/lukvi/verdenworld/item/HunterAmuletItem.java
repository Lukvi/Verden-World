package io.github.lukvi.verdenworld.item;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** Amuleto de presas: na mão secundária, deixa os passos mais rápidos. */
public final class HunterAmuletItem extends Item {
    public HunterAmuletItem(Settings settings) {
        super(settings);
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        if (!world.isClient && world.getTime() % 20 == 0 && entity instanceof LivingEntity living
                && living.getOffHandStack() == stack) {
            living.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 40, 0, true, false, true));
        }
    }
}
