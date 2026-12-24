package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.CharacterAttributePolicy;
import io.github.lukvi.verdenworld.core.CharacterHealthPolicy;
import io.github.lukvi.verdenworld.core.CharacterProgress;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

/** Applies the Tome HP formula plus the bounded Vitality gameplay bonus. */
public final class CharacterHealthService {
    private static final double DEFAULT_BASE_HEALTH = 20.0D;
    private static final Identifier VITALITY = Identifier.of("verden_world", "character_vitality");
    private CharacterHealthService() { }

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> apply(handler.player));
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> apply(newPlayer));
    }

    public static void apply(ServerPlayerEntity player) {
        if (player == null || player.isRemoved()) return;
        PlayerProgressState state = PlayerProgressState.get(player.getServerWorld());
        var attribute = player.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
        if (attribute == null) return;
        // Without an RPG sheet, preserve the base value established by Minecraft or other mods.
        double targetMaximum = attribute.getBaseValue();
        if (state.hasCharacterSheet(player.getUuid())) {
            targetMaximum = DEFAULT_BASE_HEALTH;
            var sheet = state.characterSheet(player.getUuid());
            int level = state.characterProgress(player.getUuid()).level()
                    .min(java.math.BigInteger.valueOf(Integer.MAX_VALUE)).intValue();
            var calculated = VerdenWorldMod.rpgCanon().calculateHealth(
                    sheet.getString("race"), sheet.getString("class"), Math.max(1, level), 0);
            if (calculated.isPresent()) targetMaximum = CharacterHealthPolicy.clampMaximumHealth(calculated.getAsInt());
        }
        double previousMaximum = attribute.getValue();
        float previousHealth = player.getHealth();
        attribute.removeModifier(VITALITY);
        double vitalityBonus = CharacterAttributePolicy.vitalityHealthBonus(
                state.characterProgress(player.getUuid()).attribute(CharacterProgress.Attribute.VITALITY));
        vitalityBonus = Math.min(vitalityBonus, Math.max(0.0D, CharacterHealthPolicy.MAXIMUM_HEALTH - targetMaximum));
        if (vitalityBonus > 0.0D) {
            attribute.addPersistentModifier(new EntityAttributeModifier(
                    VITALITY, vitalityBonus, EntityAttributeModifier.Operation.ADD_VALUE));
        }
        attribute.setBaseValue(targetMaximum);
        player.setHealth(CharacterHealthPolicy.preserveHealthRatio(
                previousHealth, previousMaximum, attribute.getValue()));
    }
}
