package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.entity.VerdenBossEntity;
import io.github.lukvi.verdenworld.entity.VerdenMentorEntity;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Monster;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Dan, o Asas de Ferro: voa. Projeta a lâmina do antebraço e se lança com uma batida das asas,
 * mergulha, chove lâminas e fecha as asas em volta de quem está para cair. Sem inimigos, às vezes
 * dá uma volta no ar. Nunca se afasta muito do seu posto.
 */
public final class DanService {
    private static final String HOME = "verden_dan_posto:";
    /** Até onde ele vai atrás de um inimigo; fica dentro da área em que o posto o procura. */
    private static final double LEASH = 20.0D;

    private enum Act { IDLE, HOVER, SLASH, THRUST, DIVE, BLADES, SHIELD, PATROL, RETURN }

    private static final class Dan {
        Act act = Act.IDLE;
        int tick;
        LivingEntity target;
        Vec3d aim = Vec3d.ZERO;
        final Set<UUID> struck = new HashSet<>();
        long next, shieldReady, patrolAt;
    }

    private static final Map<UUID, Dan> STATES = new HashMap<>();
    private static final Set<VerdenMentorEntity> NEAR = new HashSet<>();

    private DanService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(DanService::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            STATES.clear();
            NEAR.clear();
        });
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 20L == 0L) {
            NEAR.removeIf(dan -> dan.getWorld() == world);
            for (ServerPlayerEntity player : world.getPlayers())
                NEAR.addAll(world.getEntitiesByClass(VerdenMentorEntity.class, player.getBoundingBox().expand(64.0D),
                        mob -> mob.isAlive() && mob.getType() == LegendService.DAN));
        }
        for (VerdenMentorEntity dan : NEAR)
            if (dan.getWorld() == world && dan.isAlive()) run(world, dan);
    }

    private static Vec3d home(VerdenMentorEntity dan) {
        for (String tag : dan.getCommandTags())
            if (tag.startsWith(HOME)) return Vec3d.ofBottomCenter(BlockPos.fromLong(Long.parseLong(tag.substring(HOME.length()))));
        if (!dan.isOnGround() || dan.hasNoGravity()) return null;
        dan.addCommandTag(HOME + dan.getBlockPos().asLong());
        return Vec3d.ofBottomCenter(dan.getBlockPos());
    }

    private static void run(ServerWorld world, VerdenMentorEntity dan) {
        Vec3d home = home(dan);
        if (home == null) return;
        Dan state = STATES.computeIfAbsent(dan.getUuid(), id -> new Dan());
        // Preso em algum canto ou levado longe: volta ao posto.
        if (dan.getPos().squaredDistanceTo(home) > 40.0D * 40.0D) {
            land(dan, home);
            state.act = Act.IDLE;
        }
        state.tick++;
        switch (state.act) {
            case SLASH -> { if (state.tick > 10) rest(state, Act.HOVER, world, 12); }
            case THRUST -> thrust(world, dan, state);
            case DIVE -> dive(world, dan, state);
            case BLADES -> { if (state.tick > 16) rest(state, Act.HOVER, world, 15); else hold(dan); }
            case SHIELD -> shield(world, dan, state);
            default -> choose(world, dan, state, home);
        }
    }

    private static void rest(Dan state, Act act, ServerWorld world, int pause) {
        state.act = act;
        state.tick = 0;
        state.next = world.getTime() + pause;
    }

    private static void start(Dan state, Act act, LivingEntity target) {
        state.act = act;
        state.tick = 0;
        state.target = target;
        state.struck.clear();
    }

    /** Entre um golpe e outro: escolhe o próximo, paira, passeia ou volta. */
    private static void choose(ServerWorld world, VerdenMentorEntity dan, Dan state, Vec3d home) {
        List<LivingEntity> threats = threats(world, dan, home);
        long now = world.getTime();
        ServerPlayerEntity hurt = now >= state.shieldReady && !threats.isEmpty() ? world.getPlayers().stream()
                .filter(p -> !p.isCreative() && !p.isSpectator() && p.isAlive()
                        && p.getHealth() < p.getMaxHealth() * 0.4F && p.getPos().squaredDistanceTo(home) < LEASH * LEASH)
                .findFirst().orElse(null) : null;
        if (hurt != null) {
            state.shieldReady = now + 600;
            start(state, Act.SHIELD, hurt);
            announce(world, dan, "Fique atrás das asas!");
            return;
        }
        if (threats.isEmpty()) {
            idle(world, dan, state, home);
            return;
        }
        LivingEntity target = threats.stream()
                .min(java.util.Comparator.comparingDouble(dan::squaredDistanceTo)).orElseThrow();
        face(dan, target.getPos());
        if (now < state.next) {
            // Paira acima e um pouco atrás do alvo.
            Vec3d back = dan.getPos().subtract(target.getPos()).multiply(1, 0, 1).normalize().multiply(3.5D);
            fly(dan, target.getPos().add(back).add(0, 2.2D, 0), 0.35D);
            state.act = Act.HOVER;
            return;
        }
        double distance = dan.distanceTo(target);
        if (distance <= 4.5D) {
            start(state, Act.SLASH, target);
            dan.swingHand(Hand.MAIN_HAND);
            announce(world, dan, "Ceifa de Ferro");
            MagicVfx.slash(world, dan, "steel");
            MagicVfx.shockwave(world, dan.getPos(), "steel", 5.0D);
            for (LivingEntity threat : threats) {
                if (dan.distanceTo(threat) > 5.5D) continue;
                if (hit(world, dan, threat, 22.0F))
                    threat.takeKnockback(1.6D, dan.getX() - threat.getX(), dan.getZ() - threat.getZ());
            }
            return;
        }
        int pick = dan.getRandom().nextInt(3);
        if (pick == 0) {
            start(state, Act.THRUST, target);
            announce(world, dan, "Investida da Lâmina");
            MagicVfx.sound(world, dan.getPos(), "wind", 0.7F);
        } else if (pick == 1) {
            start(state, Act.DIVE, target);
            announce(world, dan, "Mergulho do Falcão");
        } else {
            start(state, Act.BLADES, target);
            dan.swingHand(Hand.MAIN_HAND);
            announce(world, dan, "Chuva de Lâminas");
            for (LivingEntity threat : threats.stream().limit(6).toList())
                MagicVfx.travel(world, dan.getEyePos(), threat.getPos().add(0, threat.getHeight() * 0.5D, 0), "steel",
                        () -> hit(world, dan, threat, 14.0F));
        }
    }

    private static List<LivingEntity> threats(ServerWorld world, VerdenMentorEntity dan, Vec3d home) {
        return world.getEntitiesByClass(LivingEntity.class, dan.getBoundingBox().expand(LEASH, 10.0D, LEASH),
                other -> other.isAlive() && other instanceof Monster && !(other instanceof VerdenBossEntity)
                        && other.getPos().squaredDistanceTo(home) < LEASH * LEASH && dan.canSee(other));
    }

    /** Uma única batida forte e ele atravessa o campo com a lâmina à frente. */
    private static void thrust(ServerWorld world, VerdenMentorEntity dan, Dan state) {
        if (state.tick <= 5) {
            hold(dan);
            face(dan, state.target.getPos());
            state.aim = state.target.getPos().add(0, 0.4D, 0);
            return;
        }
        if (state.tick == 6) MagicVfx.burst(world, dan.getPos().add(0, 1, 0), "wind", 30, 0.6D);
        fly(dan, state.aim, 1.3D);
        dan.swingHand(Hand.MAIN_HAND);
        for (LivingEntity threat : world.getEntitiesByClass(LivingEntity.class, dan.getBoundingBox().expand(1.4D),
                other -> other.isAlive() && other instanceof Monster && !(other instanceof VerdenBossEntity)))
            if (state.struck.add(threat.getUuid()) && hit(world, dan, threat, 24.0F))
                threat.takeKnockback(1.2D, dan.getX() - threat.getX(), dan.getZ() - threat.getZ());
        if (state.tick > 22 || dan.getPos().squaredDistanceTo(state.aim) < 1.5D || dan.horizontalCollision)
            rest(state, Act.HOVER, world, 20);
    }

    /** Sobe, escolhe o ponto e cai sobre ele. */
    private static void dive(ServerWorld world, VerdenMentorEntity dan, Dan state) {
        if (state.tick <= 12) {
            fly(dan, new Vec3d(dan.getX(), state.target.getY() + 9.0D, dan.getZ()), 0.8D);
            face(dan, state.target.getPos());
            state.aim = state.target.getPos();
            return;
        }
        fly(dan, state.aim, 1.4D);
        dan.swingHand(Hand.MAIN_HAND);
        if (dan.getPos().squaredDistanceTo(state.aim) > 2.5D && !dan.isOnGround() && state.tick < 32) return;
        MagicVfx.shockwave(world, dan.getPos(), "wind", 5.0D);
        for (LivingEntity threat : world.getEntitiesByClass(LivingEntity.class, dan.getBoundingBox().expand(4.5D),
                other -> other.isAlive() && other instanceof Monster && !(other instanceof VerdenBossEntity)))
            hit(world, dan, threat, 26.0F);
        rest(state, Act.HOVER, world, 25);
    }

    /** Pousa junto do ferido e fecha as asas em volta dele. */
    private static void shield(ServerWorld world, VerdenMentorEntity dan, Dan state) {
        if (!(state.target instanceof ServerPlayerEntity player) || !player.isAlive() || state.tick > 100) {
            rest(state, Act.HOVER, world, 10);
            return;
        }
        fly(dan, player.getPos().add(player.getRotationVector().multiply(1, 0, 1).normalize().multiply(1.4D)), 1.0D);
        face(dan, player.getPos());
        if (state.tick % 10 != 0 || dan.squaredDistanceTo(player) > 16.0D) return;
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 30, 3, false, false));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 30, 1, false, false));
        for (int i = 0; i < 24; i++) {
            double angle = i * MathHelper.TAU / 24;
            world.spawnParticles(ParticleTypes.CRIT, player.getX() + Math.cos(angle) * 1.6D, player.getY() + 1.0D,
                    player.getZ() + Math.sin(angle) * 1.6D, 2, 0.0D, 0.6D, 0.0D, 0.0D);
        }
        for (LivingEntity threat : world.getEntitiesByClass(LivingEntity.class, player.getBoundingBox().expand(3.0D),
                other -> other.isAlive() && other instanceof Monster && !(other instanceof VerdenBossEntity)))
            threat.takeKnockback(1.5D, player.getX() - threat.getX(), player.getZ() - threat.getZ());
    }

    /** Sem inimigos: fica no posto e, de vez em quando, dá uma volta no ar. */
    private static void idle(ServerWorld world, VerdenMentorEntity dan, Dan state, Vec3d home) {
        long now = world.getTime();
        if (state.act == Act.PATROL) {
            if (state.tick > 200) {
                state.act = Act.RETURN;
                return;
            }
            double angle = state.tick * MathHelper.TAU / 110.0D;
            Vec3d point = home.add(Math.cos(angle) * 7.0D, 7.0D, Math.sin(angle) * 7.0D);
            face(dan, point);
            fly(dan, point, 0.45D);
            return;
        }
        if (!dan.hasNoGravity()) {
            state.act = Act.IDLE;
            if (state.patrolAt == 0L) state.patrolAt = now + 600L;
            if (now >= state.patrolAt) {
                state.patrolAt = now + 1200L + dan.getRandom().nextInt(1200);
                start(state, Act.PATROL, null);
            }
            return;
        }
        state.act = Act.RETURN;
        // Primeiro por cima do posto, depois desce.
        double flat = new Vec3d(dan.getX() - home.x, 0, dan.getZ() - home.z).length();
        Vec3d point = flat > 1.0D ? home.add(0, 3.0D, 0) : home;
        face(dan, point);
        fly(dan, point, 0.4D);
        if (dan.getPos().squaredDistanceTo(home) < 0.6D || flat <= 1.0D && dan.isOnGround()) {
            land(dan, home);
            state.act = Act.IDLE;
        }
    }

    private static void fly(VerdenMentorEntity dan, Vec3d to, double speed) {
        Vec3d way = to.subtract(dan.getPos());
        double length = way.length();
        dan.setNoGravity(true);
        dan.setVelocity(length < 0.05D ? Vec3d.ZERO : way.multiply(Math.min(speed, length * 0.5D) / length));
        dan.velocityModified = true;
        if (dan.age % 16 == 0) MagicVfx.sound((ServerWorld) dan.getWorld(), dan.getPos(), "wind", 1.5F);
    }

    private static void hold(VerdenMentorEntity dan) {
        dan.setNoGravity(true);
        dan.setVelocity(0.0D, 0.04D, 0.0D);
        dan.velocityModified = true;
    }

    private static void land(VerdenMentorEntity dan, Vec3d home) {
        dan.setNoGravity(false);
        dan.setVelocity(Vec3d.ZERO);
        dan.refreshPositionAndAngles(home.x, home.y, home.z, dan.getYaw(), 0.0F);
    }

    private static void face(VerdenMentorEntity dan, Vec3d at) {
        float yaw = (float) (MathHelper.atan2(at.z - dan.getZ(), at.x - dan.getX()) * MathHelper.DEGREES_PER_RADIAN) - 90.0F;
        dan.setYaw(yaw);
        dan.setBodyYaw(yaw);
        dan.setHeadYaw(yaw);
    }

    private static boolean hit(ServerWorld world, VerdenMentorEntity dan, LivingEntity target, float damage) {
        if (!target.isAlive()) return false;
        target.timeUntilRegen = 0;
        return target.damage(world.getDamageSources().mobAttack(dan), damage);
    }

    private static void announce(ServerWorld world, VerdenMentorEntity dan, String move) {
        Text text = Text.literal(dan.getName().getString() + ": " + move).formatted(Formatting.AQUA);
        for (ServerPlayerEntity player : world.getPlayers())
            if (player.squaredDistanceTo(dan) <= 24.0D * 24.0D) player.sendMessage(text, true);
    }
}
