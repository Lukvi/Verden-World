package io.github.lukvi.verdenworld.item;

import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

/**
 * Dardo explosivo de curto alcance.
 * Dano em área pequena e quebra limitada de blocos são adaptações de gameplay;
 * blocos com inventário/entidade e materiais resistentes são protegidos.
 */
public final class ExplosiveDartItem extends Item {
    private static final double RANGE = 16.0D;
    private static final float BLOCK_HARDNESS_LIMIT = 1.5F;

    public ExplosiveDartItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient && world instanceof ServerWorld serverWorld) {
            Vec3d start = user.getEyePos();
            Vec3d look = user.getRotationVec(1.0F).normalize();
            Vec3d end = start.add(look.multiply(RANGE));
            BlockHitResult blockHit = world.raycast(new RaycastContext(start, end,
                    RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, user));
            double blockDistance = blockHit.getType() == HitResult.Type.BLOCK
                    ? start.distanceTo(blockHit.getPos()) : RANGE + 1.0D;

            Box search = user.getBoundingBox().stretch(look.multiply(RANGE)).expand(1.0D);
            Entity target = world.getOtherEntities(user, search,
                            entity -> entity.isAlive() && entity.isPushable())
                    .stream()
                    .filter(entity -> start.distanceTo(entity.getEyePos()) <= blockDistance
                            && start.distanceTo(entity.getEyePos()) <= RANGE
                            && look.dotProduct(entity.getEyePos().subtract(start).normalize()) > 0.92D)
                    .min(java.util.Comparator.comparingDouble(entity -> start.squaredDistanceTo(entity.getEyePos())))
                    .orElse(null);

            Vec3d impact;
            if (target instanceof LivingEntity livingTarget) {
                impact = target.getPos().add(0.0D, target.getHeight() * 0.55D, 0.0D);
                livingTarget.damage(user.getDamageSources().playerAttack(user), 7.0F);
                target.addVelocity(look.x * 0.55D, 0.22D, look.z * 0.55D);
                for (Entity nearby : world.getOtherEntities(user, target.getBoundingBox().expand(2.1D),
                        entity -> entity instanceof LivingEntity living && living.isAlive() && entity != target)) {
                    if (!(nearby instanceof LivingEntity splashTarget)) continue;
                    splashTarget.damage(user.getDamageSources().playerAttack(user), 2.0F);
                    Vec3d push = splashTarget.getPos().subtract(target.getPos()).normalize();
                    splashTarget.addVelocity(push.x * 0.35D, 0.12D, push.z * 0.35D);
                }
            } else if (target != null) {
                impact = target.getPos().add(0.0D, target.getHeight() * 0.5D, 0.0D);
                target.addVelocity(look.x * 0.8D, 0.25D, look.z * 0.8D);
            } else if (blockHit.getType() == HitResult.Type.BLOCK) {
                impact = blockHit.getPos();
                var pos = blockHit.getBlockPos();
                BlockState state = world.getBlockState(pos);
                float hardness = state.getHardness(world, pos);
                if (hardness >= 0.0F && hardness <= BLOCK_HARDNESS_LIMIT
                        && world.getBlockEntity(pos) == null && user.canModifyAt(world, pos)) {
                    world.breakBlock(pos, true, user);
                }
            } else {
                impact = end;
            }

            serverWorld.spawnParticles(ParticleTypes.EXPLOSION, impact.x, impact.y, impact.z,
                    1, 0.0D, 0.0D, 0.0D, 0.0D);
            serverWorld.spawnParticles(ParticleTypes.SMOKE, impact.x, impact.y, impact.z,
                    18, 0.28D, 0.28D, 0.28D, 0.04D);
            world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE.value(),
                    SoundCategory.PLAYERS, 0.7F, 1.7F);
            if (!user.getAbilities().creativeMode) stack.decrement(1);
            user.getItemCooldownManager().set(this, 24);
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
