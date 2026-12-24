package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.CharacterHealthPolicy;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * Aplica a fórmula de HP do Tomo ao atributo real do jogador.
 * O nível geral usa a fórmula canônica do Tomo (nível × 5); o bônus de equipamento
 * continua zero até existir um estado de equipamento próprio.
 */
public final class CharacterHealthService {
    private static final double DEFAULT_BASE_HEALTH = 20.0;

    private CharacterHealthService() { }

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> apply(handler.player));
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> apply(newPlayer));
    }

    public static void apply(ServerPlayerEntity player) {
        if (player == null || player.isRemoved()) return;
        PlayerProgressState state = PlayerProgressState.get(player.getServerWorld());
        if (!state.hasCharacterSheet(player.getUuid())) return;

        var sheet = state.characterSheet(player.getUuid());
        int characterLevel = state.characterProgress(player.getUuid()).level()
                .min(java.math.BigInteger.valueOf(Integer.MAX_VALUE)).intValue();
        var calculated = VerdenWorldMod.rpgCanon().calculateHealth(
                sheet.getString("race"), sheet.getString("class"), Math.max(1, characterLevel), 0);
        // Raças sem CVR canônico (como Nørder) não recebem fórmula inventada:
        // ao editar uma ficha anterior, retornam ao valor-base padrão do Minecraft.
        double targetMaximum = calculated.isPresent()
                ? CharacterHealthPolicy.clampMaximumHealth(calculated.getAsInt())
                : DEFAULT_BASE_HEALTH;

        var attribute = player.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
        if (attribute == null) return;
        double previousMaximum = attribute.getValue();
        float previousHealth = player.getHealth();
        if (Math.abs(attribute.getBaseValue() - targetMaximum) < 0.0001) return;

        attribute.setBaseValue(targetMaximum);
        player.setHealth(CharacterHealthPolicy.preserveHealthRatio(
                previousHealth, previousMaximum, attribute.getValue()));
    }
}
