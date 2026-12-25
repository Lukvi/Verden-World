package io.github.lukvi.verdenworld.item;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.Comparator;
import java.util.List;

/** Armas citadas nos livros. Dano, alcance e recarga são adaptações de gameplay. */
public final class VerdenBladeItem extends SwordItem {
    public enum Power { NONE, FLASH, RETURNING }

    private final Power power;

    public VerdenBladeItem(ToolMaterial material, Settings settings, Power power) {
        super(material, settings);
        this.power = power;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (power == Power.NONE) return TypedActionResult.pass(stack);
        if (world instanceof ServerWorld server) {
            boolean used = power == Power.FLASH ? flash(server, user) : strike(server, user);
            if (!used) return TypedActionResult.fail(stack);
            user.getItemCooldownManager().set(this, power == Power.FLASH ? 400 : 60);
            stack.damage(2, user, LivingEntity.getSlotForHand(hand));
        }
        return TypedActionResult.success(stack, world.isClient());
    }

    /** O clarão de Ohirume ofusca e enfraquece os inimigos próximos. */
    private static boolean flash(ServerWorld world, PlayerEntity user) {
        for (HostileEntity mob : world.getEntitiesByClass(HostileEntity.class, user.getBoundingBox().expand(10), LivingEntity::isAlive)) {
            mob.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 2), user);
            mob.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 100, 1), user);
            mob.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 100), user);
            mob.damage(world.getDamageSources().indirectMagic(user, user), 6.0F);
        }
        world.spawnParticles(ParticleTypes.END_ROD, user.getX(), user.getBodyY(0.6), user.getZ(), 160, 0.4, 0.4, 0.4, 0.5);
        world.playSound(null, user.getBlockPos(), SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 1.0F, 1.6F);
        return true;
    }

    /** Dagnus voa até o inimigo na mira e volta à mão. */
    private static boolean strike(ServerWorld world, PlayerEntity user) {
        Vec3d eye = user.getEyePos(), look = user.getRotationVec(1.0F);
        HostileEntity target = world.getEntitiesByClass(HostileEntity.class, user.getBoundingBox().expand(14), mob ->
                        mob.isAlive() && user.canSee(mob)
                                && mob.getBoundingBox().getCenter().subtract(eye).normalize().dotProduct(look) > 0.95)
                .stream().min(Comparator.comparingDouble(user::squaredDistanceTo)).orElse(null);
        if (target == null) return false;
        Vec3d end = target.getBoundingBox().getCenter();
        for (int i = 1; i <= 16; i++) {
            Vec3d at = eye.lerp(end, i / 16.0);
            world.spawnParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 2, 0.02, 0.02, 0.02, 0);
        }
        target.damage(world.getDamageSources().playerAttack(user), 6.0F);
        world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 1.0F, 1.4F);
        return true;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable(getTranslationKey() + ".lore").formatted(Formatting.GRAY, Formatting.ITALIC));
    }
}
