package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.MedievalContent;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Vestindo as Asas de Ferro, voa-se como nos livros: dois toques no pulo para alçar voo. */
public final class WingFlightService {
    /** Marca quem recebeu o voo daqui, para só tirar o que foi dado. Fica salva com o jogador. */
    private static final String TAG = "verden_asas_voo";
    private static final float SPEED = 0.07F, VANILLA_SPEED = 0.05F;

    private WingFlightService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(WingFlightService::tick);
    }

    private static void tick(ServerWorld world) {
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isCreative() || player.isSpectator()) continue;
            boolean wearing = player.getEquippedStack(EquipmentSlot.CHEST).isOf(MedievalContent.ASAS_DE_FERRO)
                    && !PrisonService.jailed(player);
            var abilities = player.getAbilities();
            if (wearing) {
                if (!abilities.allowFlying) {
                    abilities.allowFlying = true;
                    abilities.setFlySpeed(SPEED);
                    if (player.addCommandTag(TAG))
                        player.sendMessage(Text.literal("Asas de Ferro: pule duas vezes para voar.")
                                .formatted(Formatting.GOLD), true);
                    player.sendAbilitiesUpdate();
                }
                // O bater das asas de metal.
                if (abilities.flying && player.age % 14 == 0)
                    MagicVfx.sound(world, player.getPos(), "wind", 1.6F);
            } else if (player.getCommandTags().contains(TAG)) {
                boolean airborne = abilities.flying || !player.isOnGround();
                abilities.allowFlying = false;
                abilities.flying = false;
                abilities.setFlySpeed(VANILLA_SPEED);
                player.sendAbilitiesUpdate();
                player.removeCommandTag(TAG);
                // Quem perde as asas no ar não despenca de uma vez.
                if (airborne) player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 200, 0));
            }
        }
    }
}
