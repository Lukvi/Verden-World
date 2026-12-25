package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.VerdenCalendar;
import io.github.lukvi.verdenworld.core.LycanthropyCyclePolicy;
import io.github.lukvi.verdenworld.entity.VerdenLycanthropeEntity;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import io.github.lukvi.verdenworld.network.VerdenLycanthropyPayload;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.LivingEntity;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.util.ActionResult;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

/**
 * Infecção por ferimento e transformação na lua cheia.
 * O contágio imediato e o ciclo lunar vêm dos livros; fixar o dia 14 do mês
 * de 28 dias como lua cheia é uma adaptação de calendário para o jogo.
 */
public final class LycanthropyService {
    private static final int AWAKENING_DURATION = 24_000;

    private LycanthropyService() { }

    public static void register() {
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
            if (damageTaken <= 0.0F || !(source.getAttacker() instanceof VerdenLycanthropeEntity)) return;
            if (!(entity.getWorld() instanceof ServerWorld world) || !entity.isAlive()) return;
            boolean protectedResident = entity instanceof VerdenResidentEntity resident
                    && !ResidentProfile.LOCAL.id().equals(resident.getProfileId());
            if (!LycanthropyCyclePolicy.canBeInfected(entity instanceof ServerPlayerEntity,
                    entity instanceof VillagerEntity, protectedResident)) return;

            PlayerProgressState state = PlayerProgressState.get(world);
            long day = VerdenCalendar.atWorldTicks(world.getTime()).dayOfWorld();
            if (state.infectWithLycanthropy(entity.getUuid(), day)
                    && entity instanceof ServerPlayerEntity player) {
                player.sendMessage(Text.literal(
                        "A ferida arde e pulsa. Algo estranho entrou em seu sangue; procure ajuda antes da próxima lua cheia.")
                        .formatted(net.minecraft.util.Formatting.DARK_RED), false);
            }
        });
        // Moradores e aldeões consomem o clique (conversa/comércio) antes do item;
        // sem este desvio o antídoto nunca chegaria a eles.
        UseEntityCallback.EVENT.register((player, world, hand, target, hit) -> {
            var stack = player.getStackInHand(hand);
            if (player.isSpectator() || !stack.isOf(VerdenWorldMod.LYCANTHROPY_ANTIDOTE)
                    || !(target instanceof VillagerEntity || target instanceof VerdenResidentEntity)) {
                return ActionResult.PASS;
            }
            return stack.getItem().useOnEntity(stack, player, (LivingEntity) target, hand);
        });
        ServerTickEvents.END_WORLD_TICK.register(LycanthropyService::tick);
    }

    private static void maintainTransformationEffects(ServerPlayerEntity player) {
        refreshEffect(player, StatusEffects.STRENGTH);
        refreshEffect(player, StatusEffects.SPEED);
        refreshEffect(player, StatusEffects.RESISTANCE);
    }

    private static void refreshEffect(ServerPlayerEntity player,
                                      net.minecraft.registry.entry.RegistryEntry<net.minecraft.entity.effect.StatusEffect> effect) {
        StatusEffectInstance current = player.getStatusEffect(effect);
        int remaining = current == null ? 0 : current.getDuration();
        if (LycanthropyCyclePolicy.shouldRefreshTransformationEffect(true, remaining)) {
            player.addStatusEffect(new StatusEffectInstance(effect, AWAKENING_DURATION, 0));
        }
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 20L != 0L) return;
        long day = VerdenCalendar.atWorldTicks(world.getTime()).dayOfWorld();
        PlayerProgressState state = PlayerProgressState.get(world);
        for (ServerPlayerEntity player : world.getPlayers()) {
            PlayerProgressState.LycanthropyInfection infection =
                    state.lycanthropyInfection(player.getUuid());
            boolean transformed = infection != null && infection.transformed();
            if (transformed) maintainTransformationEffects(player);
            VerdenLycanthropyPayload visualState = new VerdenLycanthropyPayload(
                    player.getUuid(), transformed);
            ServerPlayNetworking.send(player, visualState);
            for (ServerPlayerEntity viewer : PlayerLookup.tracking(player)) {
                ServerPlayNetworking.send(viewer, visualState);
            }
        }

        // Sintomas nos três dias que antecedem a lua cheia: dor de cabeça e tontura,
        // conforme o relato de Trinity. É uma representação leve de gameplay.
        if (world.getTime() % VerdenCalendar.TICKS_PER_DAY == 0L) {
            for (PlayerProgressState.LycanthropyInfection infection : state.lycanthropyInfections()) {
                if (infection.transformed()) continue;
                long daysUntilMoon = LycanthropyCyclePolicy.daysUntilFullMoon(infection.infectedDay(), day);
                if (daysUntilMoon < 1L || daysUntilMoon > 3L) continue;
                var symptomatic = world.getEntity(infection.entityId());
                if (symptomatic instanceof ServerPlayerEntity player) {
                    player.sendMessage(Text.literal("Uma dor de cabeça persistente e tontura acompanham a aproximação da lua cheia.")
                            .formatted(net.minecraft.util.Formatting.DARK_RED), false);
                }
            }
        }

        for (PlayerProgressState.LycanthropyInfection infection : state.lycanthropyInfections()) {
            if (infection.transformed() || !LycanthropyCyclePolicy.isDue(infection.infectedDay(), day)) continue;
            var entity = world.getEntity(infection.entityId());
            if (!(entity instanceof LivingEntity living) || !living.isAlive()) continue;

            if (living instanceof ServerPlayerEntity player) {
                if (state.markLycanthropyTransformed(player.getUuid())) {
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, AWAKENING_DURATION, 0));
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, AWAKENING_DURATION, 0));
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, AWAKENING_DURATION, 0));
                    player.sendMessage(Text.literal(
                            "A lua cheia desperta a licantropia. Seu corpo muda, e a fera luta para assumir o controle.")
                            .formatted(net.minecraft.util.Formatting.DARK_RED), false);
                }
                continue;
            }

            if (!(living instanceof VillagerEntity villager)) continue;
            VerdenLycanthropeEntity transformed = VerdenWorldMod.LYCANTHROPE.create(world);
            if (transformed == null) continue;
            transformed.refreshPositionAndAngles(villager.getX(), villager.getY(), villager.getZ(),
                    villager.getYaw(), villager.getPitch());
            // Era um morador: não pode desaparecer quando o jogador se afasta.
            transformed.setPersistent();
            if (world.spawnEntity(transformed)) {
                villager.remove(net.minecraft.entity.Entity.RemovalReason.DISCARDED);
                state.clearLycanthropy(villager.getUuid());
            }
        }
    }
}
