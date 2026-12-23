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
 * Nível 1 e bônus de equipamento zero são a base atual; evolução de nível e
 * bônus de equipamento serão conectados quando esses sistemas tiverem estado próprio.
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
        var calculated = VerdenWorldMod.rpgCanon().calculateHealth(
                sheet.getString("race"), sheet.getString("class"), 1, 0);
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
