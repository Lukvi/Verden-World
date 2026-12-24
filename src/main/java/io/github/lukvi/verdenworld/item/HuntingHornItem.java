package io.github.lukvi.verdenworld.item;

import io.github.lukvi.verdenworld.entity.VerdenDeerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/** Berrante de caça: revela por alguns segundos os perigos ao redor, mas espanta os cervos. */
public final class HuntingHornItem extends Item {
    private static final double RADIUS = 32.0;

    public HuntingHornItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        world.playSoundFromEntity(user, user, SoundEvents.GOAT_HORN_SOUNDS.get(0).value(),
                SoundCategory.PLAYERS, 3.0F, 1.0F);
        user.getItemCooldownManager().set(this, 600);
        if (!world.isClient) {
            var area = user.getBoundingBox().expand(RADIUS, 16.0, RADIUS);
            world.getEntitiesByClass(LivingEntity.class, area, entity -> entity instanceof Monster)
                    .forEach(entity -> entity.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 120)));
            world.getEntitiesByClass(VerdenDeerEntity.class, area, deer -> true)
                    .forEach(deer -> deer.alarm(user.getPos()));
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
