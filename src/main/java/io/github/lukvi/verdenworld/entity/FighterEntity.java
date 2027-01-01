package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

import java.util.UUID;

/**
 * Lutador do ringue de Sodom. Troca golpes com o adversário sem ferir ninguém e aceita apostas:
 * 5 Mønters no lutador escolhido pagam 9 se ele vencer a rodada.
 */
public final class FighterEntity extends PathAwareEntity {
    private static final int STAKE = 5;
    private static final int PRIZE = 9;
    private UUID bettor;
    private int round;

    public FighterEntity(EntityType<? extends FighterEntity> type, World world) {
        super(type, world);
    }

    @Override
    public void tickMovement() {
        tickHandSwing();
        super.tickMovement();
    }

    private FighterEntity rival() {
        return getWorld().getEntitiesByClass(FighterEntity.class, getBoundingBox().expand(12),
                other -> other != this).stream().findFirst().orElse(null);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(getWorld() instanceof ServerWorld world)) return;
        FighterEntity rival = rival();
        if (rival == null) return;
        getLookControl().lookAt(rival, 30, 30);
        if (squaredDistanceTo(rival) > 3.2) {
            if (age % 10 == 0) getNavigation().startMovingTo(rival, 0.8);
        } else {
            getNavigation().stop();
            if ((age + getId() * 7) % 23 == 0) {
                swingHand(Hand.MAIN_HAND);
                rival.takeKnockback(0.25, getX() - rival.getX(), getZ() - rival.getZ());
                rival.velocityModified = true;
                world.playSound(null, getBlockPos(), SoundEvents.ENTITY_PLAYER_ATTACK_STRONG,
                        SoundCategory.NEUTRAL, 0.8F, 0.8F + random.nextFloat() * 0.3F);
                world.spawnParticles(ParticleTypes.CRIT, rival.getX(), rival.getY() + 1.4, rival.getZ(), 4, 0.2, 0.2, 0.2, 0.1);
            }
        }
        if (bettor != null && --round <= 0) {
            PlayerEntity player = world.getPlayerByUuid(bettor);
            bettor = null;
            rival.bettor = null;
            if (player == null) return;
            if (random.nextBoolean()) {
                player.giveItemStack(new ItemStack(VerdenWorldMod.MONTER, PRIZE));
                player.sendMessage(Text.literal("Seu lutador venceu! Você recebe " + PRIZE + " Mønters."), false);
                world.playSound(null, getBlockPos(), SoundEvents.ENTITY_VILLAGER_CELEBRATE, SoundCategory.NEUTRAL, 1.2F, 0.8F);
            } else {
                player.sendMessage(Text.literal("Seu lutador caiu. A banca de Sodom agradece."), false);
            }
        }
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        ItemStack held = player.getStackInHand(hand);
        if (hand != Hand.MAIN_HAND || held.getItem() instanceof SpawnEggItem) return super.interactMob(player, hand);
        if (getWorld().isClient) return ActionResult.SUCCESS;
        FighterEntity rival = rival();
        if (rival == null) {
            player.sendMessage(Text.literal("Sem adversário, sem aposta."), true);
        } else if (bettor != null || rival.bettor != null) {
            player.sendMessage(Text.literal("A rodada já está valendo. Espere o fim."), true);
        } else if (!held.isOf(VerdenWorldMod.MONTER) || held.getCount() < STAKE) {
            player.sendMessage(Text.literal("Aposta: segure " + STAKE + " Mønters e clique no seu lutador."), true);
        } else {
            held.decrementUnlessCreative(STAKE, player);
            bettor = player.getUuid();
            round = 200;
            player.sendMessage(Text.literal("Aposta feita. Dez segundos de pancada!"), true);
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return !source.isSourceCreativePlayer() && !source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY);
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }
}
