package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.MedievalContent;
import net.fabricmc.fabric.api.entity.event.v1.EntityElytraEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;

/**
 * O lado do servidor das Asas de Ferro: quem está preso não voa, um golpe dado em pleno voo bate
 * mais forte e quem veste as asas pela primeira vez recebe os comandos. O voo é o da élitra.
 */
public final class WingFlightService {
    /** Marca antiga de quem tinha recebido voo livre; fica salva com o jogador. */
    private static final String OLD_FLIGHT = "verden_asas_voo", HINT = "verden_asas_dica";

    private WingFlightService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(WingFlightService::tick);
        EntityElytraEvents.ALLOW.register(entity -> !(entity instanceof ServerPlayerEntity player
                && wearing(player) && PrisonService.jailed(player)));
        AttackEntityCallback.EVENT.register((player, world, hand, target, hit) -> {
            if (!(player instanceof ServerPlayerEntity attacker) || !(target instanceof LivingEntity victim)
                    || !attacker.isFallFlying() || !wearing(attacker)) return ActionResult.PASS;
            // Um tick depois, para somar ao golpe normal.
            MagicVfx.during(2, tick -> {
                if (tick != 1 || !victim.isAlive()) return;
                victim.timeUntilRegen = 0;
                victim.damage(attacker.getDamageSources().playerAttack(attacker), 9.0F);
                victim.takeKnockback(1.2D, attacker.getX() - victim.getX(), attacker.getZ() - victim.getZ());
                MagicVfx.shockwave(attacker.getServerWorld(), victim.getPos(), "steel", 2.0D);
            });
            return ActionResult.PASS;
        });
    }

    private static boolean wearing(ServerPlayerEntity player) {
        return player.getEquippedStack(EquipmentSlot.CHEST).isOf(MedievalContent.ASAS_DE_FERRO);
    }

    private static void tick(ServerWorld world) {
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.getCommandTags().contains(OLD_FLIGHT)) {
                player.removeCommandTag(OLD_FLIGHT);
                if (!player.isCreative() && !player.isSpectator()) {
                    player.getAbilities().allowFlying = false;
                    player.getAbilities().flying = false;
                }
                player.getAbilities().setFlySpeed(0.05F);
                player.sendAbilitiesUpdate();
            }
            if (wearing(player) && player.addCommandTag(HINT))
                player.sendMessage(Text.literal("Asas de Ferro: pule no ar para abrir; segure Espaço para soltar o gás; "
                        + "agachado + Espaço no chão para decolar; agachado no ar para frear; Correr dá um impulso.")
                        .formatted(Formatting.GOLD), false);
        }
    }
}
