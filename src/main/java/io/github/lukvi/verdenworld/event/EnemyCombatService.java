package io.github.lukvi.verdenworld.event;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Camada tática sobre a IA vanilla. Cada família de inimigo recebe um estilo
 * simples sem substituir seus goals originais ou criar novas entidades.
 */
public final class EnemyCombatService {
    private static final long PACK_ALERT_COOLDOWN = 60L;
    private static final long FLANK_COOLDOWN = 45L;
    private static final long HEAVY_GUARD_COOLDOWN = 90L;
    private static final Map<UUID, Long> LAST_PACK_ALERT = new HashMap<>();
    private static final Map<UUID, Long> LAST_FLANK = new HashMap<>();
    private static final Map<UUID, Long> NEXT_TACTIC = new HashMap<>();
    private static final Map<UUID, Long> LAST_HEAVY_GUARD = new HashMap<>();

    private EnemyCombatService() { }

    public static void register() {
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
            if (!(entity.getWorld() instanceof ServerWorld world)) return;
            if (!(source.getAttacker() instanceof LivingEntity attacker) || !attacker.isAlive()) return;

            if (entity instanceof HostileEntity wounded && attacker instanceof PlayerEntity player
                    && !blocked && damageTaken > 0.0F) {
                alertNearbyEnemies(world, wounded, player);
                reinforceHeavy(wounded, world);
            }

            if (entity instanceof PlayerEntity defender && blocked && attacker instanceof HostileEntity hostile) {
                attemptFlank(world, hostile, defender);
            }
        });

        ServerTickEvents.END_WORLD_TICK.register(EnemyCombatService::tickTactics);
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            long now = server.getOverworld().getTime();
            LAST_PACK_ALERT.entrySet().removeIf(entry -> now - entry.getValue() > 24000L);
            LAST_FLANK.entrySet().removeIf(entry -> now - entry.getValue() > 24000L);
            NEXT_TACTIC.entrySet().removeIf(entry -> now - entry.getValue() > 24000L);
            LAST_HEAVY_GUARD.entrySet().removeIf(entry -> now - entry.getValue() > 24000L);
        });
    }

    private static void alertNearbyEnemies(ServerWorld world, HostileEntity wounded, PlayerEntity threat) {
        long now = world.getTime();
        long previous = LAST_PACK_ALERT.getOrDefault(wounded.getUuid(), Long.MIN_VALUE / 2);
        if (now - previous < PACK_ALERT_COOLDOWN) return;
        LAST_PACK_ALERT.put(wounded.getUuid(), now);

        Box area = wounded.getBoundingBox().expand(10.0, 5.0, 10.0);
        for (HostileEntity ally : world.getEntitiesByClass(HostileEntity.class, area,
                candidate -> candidate != wounded && candidate.isAlive()
                        && candidate.getTarget() == null
                        && candidate.squaredDistanceTo(wounded) <= 100.0)) {
            ally.setTarget(threat);
        }
    }

    private static void attemptFlank(ServerWorld world, HostileEntity attacker, PlayerEntity defender) {
        long now = world.getTime();
        long previous = LAST_FLANK.getOrDefault(attacker.getUuid(), Long.MIN_VALUE / 2);
        if (now - previous < FLANK_COOLDOWN || attacker.squaredDistanceTo(defender) > 64.0) return;
        LAST_FLANK.put(attacker.getUuid(), now);

        Vec3d towardAttacker = attacker.getPos().subtract(defender.getPos());
        if (towardAttacker.horizontalLengthSquared() < 1.0E-5) return;
        Vec3d side = new Vec3d(-towardAttacker.z, 0.0, towardAttacker.x).normalize();
        if ((attacker.getUuid().getLeastSignificantBits() & 1L) != 0L) side = side.negate();

        double destinationX = defender.getX() + side.x * 2.6;
        double destinationZ = defender.getZ() + side.z * 2.6;
        attacker.setTarget(defender);
        attacker.getNavigation().startMovingTo(destinationX, defender.getY(), destinationZ, 1.08);
    }

    private static void reinforceHeavy(HostileEntity mob, ServerWorld world) {
        String kind = kindOf(mob);
        if (!kind.equals("ravager") && !kind.equals("vindicator")
                && !kind.equals("piglin_brute") && !kind.equals(" zoglin")) return;

        long now = world.getTime();
        long previous = LAST_HEAVY_GUARD.getOrDefault(mob.getUuid(), Long.MIN_VALUE / 2);
        if (now - previous < HEAVY_GUARD_COOLDOWN) return;
        LAST_HEAVY_GUARD.put(mob.getUuid(), now);
        mob.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 16, 0, false, true));
    }

    private static void tickTactics(ServerWorld world) {
        if (world.getTime() % 10L != 0L) return;
        for (PlayerEntity player : world.getPlayers()) {
            Box area = player.getBoundingBox().expand(24.0, 12.0, 24.0);
            for (HostileEntity mob : world.getEntitiesByClass(HostileEntity.class, area,
                    candidate -> candidate.isAlive() && candidate.getTarget() == player)) {
                long now = world.getTime();
                long next = NEXT_TACTIC.getOrDefault(mob.getUuid(), 0L);
                if (now < next) continue;
                NEXT_TACTIC.put(mob.getUuid(), now + 20L);
                applyArchetype(mob, player);
            }
        }
    }

    private static void applyArchetype(HostileEntity mob, PlayerEntity target) {
        String kind = kindOf(mob);
        double distance = mob.squaredDistanceTo(target);

        // Arqueiros e conjuradores tentam recuperar espaço quando encurralados.
        if (kind.equals("skeleton") || kind.equals("stray") || kind.equals("pillager")
                || kind.equals("witch")) {
            if (distance < 49.0) {
                Vec3d away = mob.getPos().subtract(target.getPos());
                if (away.horizontalLengthSquared() < 1.0E-5) away = mob.getRotationVec(1.0F);
                away = away.normalize();
                double x = mob.getX() + away.x * 8.0;
                double z = mob.getZ() + away.z * 8.0;
                mob.getNavigation().startMovingTo(x, mob.getY(), z, 1.12);
            }
            mob.setSprinting(false);
            return;
        }

        // Inimigos leves pressionam o jogador; o movimento de aproximação
        // permanece sob controle dos goals vanilla.
        if (kind.equals("zombie") || kind.equals("husk") || kind.equals("drowned")
                || kind.equals("spider") || kind.equals("cave_spider") || kind.equals("creeper")) {
            mob.setSprinting(distance > 9.0 && distance < 196.0);
            return;
        }

        // Inimigos pesados avançam sem sprint: sua resistência vem de janelas
        // curtas após sofrer dano, não de invulnerabilidade permanente.
        if (kind.equals("ravager") || kind.equals("vindicator")
                || kind.equals("piglin_brute") || kind.equals(" zoglin")) {
            mob.setSprinting(false);
        }
    }

    private static String kindOf(HostileEntity mob) {
        return Registries.ENTITY_TYPE.getId(mob.getType()).getPath();
    }
}
