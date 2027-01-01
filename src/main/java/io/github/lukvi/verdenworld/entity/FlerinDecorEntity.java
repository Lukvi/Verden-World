package io.github.lukvi.verdenworld.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.text.Text;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.entity.player.PlayerEntity;
import io.github.lukvi.verdenworld.event.MaarizPirates;
import io.github.lukvi.verdenworld.event.MaarizLife;
import net.minecraft.sound.SoundEvents;
import net.minecraft.sound.SoundCategory;
import io.github.lukvi.verdenworld.event.JordLife;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.particle.ParticleTypes;
import io.github.lukvi.verdenworld.event.FlerinDecor;
import io.github.lukvi.verdenworld.event.VerooghLife;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.world.World;

/** Enfeite animado de rua (poste de lanternas ou varal). Fica parado onde foi colocado. */
public final class FlerinDecorEntity extends PathAwareEntity {
    public FlerinDecorEntity(EntityType<? extends FlerinDecorEntity> type, World world) {
        super(type, world);
    }

    /** Oon, a face pública do governo de Maariz, responde a quem lhe dirige a palavra. */
    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (getType() != MaarizLife.GOVERNOR || hand != Hand.MAIN_HAND
                || player.getStackInHand(hand).getItem() instanceof SpawnEggItem) {
            return super.interactMob(player, hand);
        }
        if (!getWorld().isClient) {
            String[] lines = {"Oon: \"Maariz ouve. Maariz obedece.\"",
                    "Oon: \"Sou feita de todos vocês.\"",
                    "Oon move os lábios um instante depois da voz. Alguém fala por ela.",
                    "Há cartas sobre a mesa do salão. A estátua não lê. Quem lê?"};
            player.sendMessage(Text.literal(lines[random.nextInt(lines.length)]), false);
        }
        return ActionResult.success(getWorld().isClient);
    }

    /** Vapor da panela, fumaça da fogueira e respiração no frio. */
    @Override
    public void tick() {
        super.tick();
        if (!(getWorld() instanceof ServerWorld world)) return;
        if (getType() == VerooghLife.BONFIRE) {
            if (age % 12 == 0) world.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, getX(), getY() + 0.7, getZ(), 0, 0.0, 1.0, 0.0, 0.04);
            return;
        }
        if (getType() == VerooghLife.SOLDIER || getType() == VerooghLife.SOLDIER_WOMAN) {
            // Vapor da respiração no ar frio.
            if ((age + getId() * 13) % 50 == 0) world.spawnParticles(ParticleTypes.CLOUD, getX(), getEyeY() - 0.1, getZ(), 1, 0.05, 0.02, 0.05, 0.005);
            return;
        }
        if (getType() == JordLife.BELL) {
            // Toca ao anoitecer e de novo quando o dia chega, a cada 30 ticks.
            long time = world.getTimeOfDay() % 24000;
            boolean ringing = time >= 12500 && time < 12680 || time >= 23500 && time < 23680;
            if (ringing && world.getTime() % 30 == 0) world.playSound(null, getBlockPos(), SoundEvents.BLOCK_BELL_USE,
                    SoundCategory.BLOCKS, 2.0F, 0.8F);
            return;
        }
        if (getType() == JordLife.MUSICIAN) {
            if (age % 9 != 0 || !JordLife.isNight(world) || world.getClosestPlayer(this, 16.0) == null) return;
            // Melodia original do mod, em tom menor; -99 é pausa.
            int[] tune = {0, 3, 7, 10, 7, 3, -99, 2, 5, 8, 12, 8, 5, -99, 0, 7, -99, -99};
            int note = tune[(age / 9) % tune.length];
            if (note == -99) return;
            world.playSound(null, getBlockPos(), SoundEvents.BLOCK_NOTE_BLOCK_GUITAR.value(), SoundCategory.RECORDS,
                    0.7F, (float) Math.pow(2.0, (note - 5) / 12.0));
            if (age % 27 == 0) world.spawnParticles(ParticleTypes.NOTE, getX(), getY() + 1.9, getZ(), 1, 0.2, 0.1, 0.2, 0.0);
            return;
        }
        if (getType() == MaarizLife.SMOKEHOUSE) {
            if (age % 10 == 0) world.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, getX(), getY() + 2.1, getZ(), 0, 0.0, 1.0, 0.0, 0.03);
            return;
        }
        if (getType() == MaarizPirates.CANNON) {
            // Um tiro de festim a cada meio minuto, só se houver alguém por perto para ouvir.
            if (age % 600 != 0 || world.getClosestPlayer(this, 40.0) == null) return;
            double yaw = Math.toRadians(getBodyYaw());
            world.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, getX() - Math.sin(yaw) * 1.3, getY() + 0.7,
                    getZ() + Math.cos(yaw) * 1.3, 14, 0.2, 0.15, 0.2, 0.02);
            world.playSound(null, getBlockPos(), SoundEvents.ENTITY_FIREWORK_ROCKET_LARGE_BLAST,
                    SoundCategory.BLOCKS, 1.6F, 0.6F);
            return;
        }
        if (getType() != FlerinDecor.FOOD_STALL || age % 8 != 0) return;
        // A panela fica à frente e à direita da cozinheira.
        double yaw = Math.toRadians(getBodyYaw());
        double x = getX() - Math.sin(yaw) * 0.2 - Math.cos(yaw) * 0.38;
        double z = getZ() + Math.cos(yaw) * 0.2 - Math.sin(yaw) * 0.38;
        world.spawnParticles(ParticleTypes.CLOUD, x, getY() + 1.15, z, 0, 0.0, 1.0, 0.0, 0.03);
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return !source.isSourceCreativePlayer() && !source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }
}
