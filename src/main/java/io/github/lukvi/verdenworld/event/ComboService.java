package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.core.SpellCombos;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Monster;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Marca o alvo com um elemento e dispara a reação quando o segundo o atinge. */
final class ComboService {
    private record Mark(String element, long until) { }

    private static final Map<UUID, Mark> MARKS = new HashMap<>();

    private ComboService() { }

    static void register() {
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> MARKS.clear());
    }

    static void touch(ServerPlayerEntity player, LivingEntity target, String effect) {
        String element = SpellCombos.element(effect);
        if (element.isEmpty() || !(target.getWorld() instanceof ServerWorld world)) return;
        long now = world.getTime();
        MARKS.values().removeIf(mark -> mark.until() < now);
        Mark old = MARKS.get(target.getUuid());
        SpellCombos.Reaction reaction = old == null ? SpellCombos.Reaction.NONE
                : SpellCombos.react(old.element(), element);
        if (reaction == SpellCombos.Reaction.NONE) {
            MARKS.put(target.getUuid(), new Mark(element, now + SpellCombos.MARK_TICKS));
            return;
        }
        MARKS.remove(target.getUuid());
        player.sendMessage(Text.literal("Combinação: " + reaction.label()).formatted(Formatting.GOLD), true);
        var at = target.getPos();
        switch (reaction) {
            case SHATTER -> {
                harm(player, target, 6.0F);
                MagicVfx.construct(world, at, "spikes", "frost", 1.2F, 30);
                MagicVfx.shockwave(world, at, "earth", 2.5);
            }
            case ELECTROCUTE -> {
                for (LivingEntity near : around(player, target, 5.0)) {
                    harm(player, near, 5.0F);
                    MagicVfx.travel(world, target.getPos().add(0, 1, 0), near.getPos().add(0, 1, 0), "storm", () -> { });
                }
                MagicVfx.shockwave(world, at, "storm", 3.0);
            }
            case WILDFIRE -> {
                for (LivingEntity near : around(player, target, 4.0)) near.setOnFireFor(5);
                MagicVfx.construct(world, at, "pillar", "fire", 1.6F, 30);
                MagicVfx.shockwave(world, at, "fire", 4.0);
            }
            case TOXIC_BLAST -> {
                for (LivingEntity near : around(player, target, 4.0)) {
                    harm(player, near, 6.0F);
                    near.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 80, 0));
                }
                MagicVfx.shockwave(world, at, "nature", 4.0);
            }
            case ECLIPSE -> {
                harm(player, target, 8.0F);
                target.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 100, 0));
                MagicVfx.construct(world, at, "pillar", "shadow", 1.2F, 30);
                MagicVfx.shockwave(world, at, "light", 3.0);
            }
            case FREEZE -> {
                target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 80, 9));
                target.setFrozenTicks(300);
                MagicVfx.construct(world, at, "cage", "frost", 1.0F, 80);
            }
            default -> { }
        }
    }

    private static java.util.List<LivingEntity> around(ServerPlayerEntity player, LivingEntity center, double radius) {
        return player.getServerWorld().getEntitiesByClass(LivingEntity.class, center.getBoundingBox().expand(radius),
                entity -> entity.isAlive() && entity != player && (entity == center || entity instanceof Monster));
    }

    private static void harm(ServerPlayerEntity player, LivingEntity target, float damage) {
        target.timeUntilRegen = 0;
        target.damage(player.getDamageSources().magic(), damage);
    }
}
