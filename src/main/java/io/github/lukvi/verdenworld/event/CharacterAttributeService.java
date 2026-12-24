package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.core.CharacterAttributePolicy;
import io.github.lukvi.verdenworld.core.CharacterProgress;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

/** Applies server-authoritative combat and movement modifiers from allocated attributes. */
public final class CharacterAttributeService {
    private static final Identifier STRENGTH = Identifier.of("verden_world", "character_strength");
    private static final Identifier DEXTERITY = Identifier.of("verden_world", "character_dexterity");
    private static final Identifier AGILITY = Identifier.of("verden_world", "character_agility");

    private CharacterAttributeService() { }

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> apply(handler.player));
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> apply(newPlayer));
    }

    public static void apply(ServerPlayerEntity player) {
        if (player == null || player.isRemoved()) return;
        CharacterProgress progress = PlayerProgressState.get(player.getServerWorld())
                .characterProgress(player.getUuid());
        apply(player, EntityAttributes.GENERIC_ATTACK_DAMAGE, STRENGTH,
                CharacterAttributePolicy.strengthDamageBonus(progress.attribute(CharacterProgress.Attribute.STRENGTH)),
                EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        apply(player, EntityAttributes.GENERIC_ATTACK_SPEED, DEXTERITY,
                CharacterAttributePolicy.dexterityAttackSpeedBonus(progress.attribute(CharacterProgress.Attribute.DEXTERITY)),
                EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        apply(player, EntityAttributes.GENERIC_MOVEMENT_SPEED, AGILITY,
                CharacterAttributePolicy.agilityMovementSpeedBonus(progress.attribute(CharacterProgress.Attribute.AGILITY)),
                EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    private static void apply(ServerPlayerEntity player, RegistryEntry<EntityAttribute> attribute,
                              Identifier id, double amount, EntityAttributeModifier.Operation operation) {
        EntityAttributeInstance instance = player.getAttributeInstance(attribute);
        if (instance == null) return;
        instance.removeModifier(id);
        if (amount > 0.0D) {
            instance.addPersistentModifier(new EntityAttributeModifier(
                    id, amount, operation));
        }
    }
}
