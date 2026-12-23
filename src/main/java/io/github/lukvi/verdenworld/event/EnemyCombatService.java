package io.github.lukvi.verdenworld.event;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Comportamentos táticos compartilhados pelos inimigos vanilla:
 * aliados próximos podem responder a uma ameaça e atacantes bloqueados
 * tentam mudar o ângulo de aproximação em vez de insistir no escudo.
 */
public final class EnemyCombatService {
    private static final long PACK_ALERT_COOLDOWN = 60L;
    private static final long FLANK_COOLDOWN = 45L;
    private static final Map<UUID, Long> LAST_PACK_ALERT = new HashMap<>();
    private static final Map<UUID, Long> LAST_FLANK = new HashMap<>();

    private EnemyCombatService() { }

    public static void register() {
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
            if (!(entity.getWorld() instanceof ServerWorld world)) return;
            if (!(source.getAttacker() instanceof LivingEntity attacker) || !attacker.isAlive()) return;

            if (entity instanceof HostileEntity wounded && attacker instanceof PlayerEntity player
                    && !blocked && damageTaken > 0.0F) {
                alertNearbyEnemies(world, wounded, player);
            }

            if (entity instanceof PlayerEntity defender && blocked && attacker instanceof HostileEntity hostile) {
                attemptFlank(world, hostile, defender);
            }
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            LAST_PACK_ALERT.keySet().removeIf(id -> server.getPlayerManager().getPlayer(id) == null
                    && !server.getWorlds().stream().anyMatch(world -> world.getEntitiesByClass(
                    HostileEntity.class, new Box(-3.0E7, world.getBottomY(), -3.0E7,
                            3.0E7, world.getTopY(), 3.0E7), mob -> mob.getUuid().equals(id)).isEmpty()));
            LAST_FLANK.keySet().removeIf(id -> server.getPlayerManager().getPlayer(id) == null
                    && !server.getWorlds().stream().anyMatch(world -> world.getEntitiesByClass(
                    HostileEntity.class, new Box(-3.0E7, world.getBottomY(), -3.0E7,
                            3.0E7, world.getTopY(), 3.0E7), mob -> mob.getUuid().equals(id)).isEmpty()));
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
}
