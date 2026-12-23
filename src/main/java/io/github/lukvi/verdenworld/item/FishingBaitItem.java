package io.github.lukvi.verdenworld.item;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/**
 * Isca de pesca preparada para uma saída de campo.
 * Concede Sorte temporária, que melhora a qualidade das capturas com vara.
 * A caixa contém uma mistura mais concentrada e prolonga o efeito.
 */
public final class FishingBaitItem extends Item {
    private final int durationTicks;
    private final int amplifier;

    public FishingBaitItem(Settings settings, int durationTicks, int amplifier) {
        super(settings);
        this.durationTicks = Math.max(1, durationTicks);
        this.amplifier = Math.max(0, amplifier);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (user.hasStatusEffect(StatusEffects.LUCK)
                && user.getStatusEffect(StatusEffects.LUCK).getDuration() >= durationTicks / 2) {
            return TypedActionResult.fail(stack);
        }

        if (!world.isClient) {
            user.addStatusEffect(new StatusEffectInstance(
                    StatusEffects.LUCK, durationTicks, amplifier, false, true, true));
            if (!user.getAbilities().creativeMode) stack.decrement(1);
            if (world instanceof ServerWorld serverWorld) {
                serverWorld.spawnParticles(ParticleTypes.HAPPY_VILLAGER,
                        user.getX(), user.getBodyY(0.65), user.getZ(),
                        8, 0.25, 0.35, 0.25, 0.02);
                serverWorld.playSound(null, user.getX(), user.getY(), user.getZ(),
                        SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP,
                        SoundCategory.PLAYERS, 0.55F, 1.35F);
            }
            user.sendMessage(Text.literal(amplifier > 0
                    ? "Isca concentrada preparada: a sorte acompanha sua pescaria."
                    : "Isca preparada: sua pescaria está favorecida."), true);
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
