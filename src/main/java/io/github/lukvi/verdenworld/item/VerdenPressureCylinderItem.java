package io.github.lukvi.verdenworld.item;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Cilindro de pressão portátil.
 * O impulso em área é uma adaptação de gameplay inspirada no equipamento de Dan;
 * não reproduz uma especificação mecânica dos livros.
 */
public final class VerdenPressureCylinderItem extends Item {
    public VerdenPressureCylinderItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient && world instanceof ServerWorld serverWorld) {
            var area = user.getBoundingBox().expand(4.5D, 2.5D, 4.5D);
            for (Entity target : world.getOtherEntities(user, area,
                    entity -> entity.isAlive() && entity.isPushable())) {
                Vec3d direction = target.getPos().subtract(user.getPos());
                if (direction.lengthSquared() < 0.01D) direction = user.getRotationVec(1.0F).multiply(-1.0D);
                direction = direction.normalize();
                target.addVelocity(direction.x * 1.25D, 0.38D, direction.z * 1.25D);
            }
            serverWorld.spawnParticles(ParticleTypes.CLOUD, user.getX(), user.getBodyY(0.5D),
                    user.getZ(), 42, 0.9D, 0.55D, 0.9D, 0.12D);
            serverWorld.spawnParticles(ParticleTypes.POOF, user.getX(), user.getBodyY(0.5D),
                    user.getZ(), 18, 0.65D, 0.35D, 0.65D, 0.08D);
            world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE.value(),
                    SoundCategory.PLAYERS, 0.8F, 1.45F);
            if (!user.getAbilities().creativeMode) stack.decrement(1);
            user.getItemCooldownManager().set(this, 100);
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
