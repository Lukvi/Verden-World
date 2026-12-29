package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.entity.VerdenBossEntity;
import io.github.lukvi.verdenworld.entity.VerdenMentorEntity;
import io.github.lukvi.verdenworld.entity.VerdenScholarEntity;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Mestres, alunos e o Asas de Ferro reagem sozinhos quando um monstro chega perto. */
public final class DefenderService {
    private static final Map<UUID, Long> READY = new HashMap<>();

    private DefenderService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(DefenderService::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> READY.clear());
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 5L != 0L) return;
        Set<MobEntity> defenders = new HashSet<>();
        for (ServerPlayerEntity player : world.getPlayers()) {
            defenders.addAll(world.getEntitiesByClass(MobEntity.class, player.getBoundingBox().expand(48.0D),
                    mob -> mob.isAlive() && (mob instanceof VerdenMentorEntity || mob instanceof VerdenScholarEntity)));
        }
        for (MobEntity defender : defenders) {
            if (READY.getOrDefault(defender.getUuid(), 0L) > world.getTime()) continue;
            boolean dan = defender.getType() == LegendService.DAN;
            List<LivingEntity> threats = world.getEntitiesByClass(LivingEntity.class,
                    defender.getBoundingBox().expand(dan ? 20.0D : 12.0D, 6.0D, dan ? 20.0D : 12.0D),
                    other -> other.isAlive() && other instanceof Monster
                            && !(other instanceof VerdenBossEntity) && defender.canSee(other));
            if (threats.isEmpty()) continue;
            LivingEntity target = threats.stream()
                    .min(java.util.Comparator.comparingDouble(defender::squaredDistanceTo)).orElseThrow();
            defender.getLookControl().lookAt(target, 90.0F, 90.0F);
            int wait = dan ? wings(world, defender, target, threats) : defender instanceof VerdenScholarEntity scholar
                    ? spell(world, scholar, target) : staff(world, defender, target, threats);
            READY.put(defender.getUuid(), world.getTime() + wait);
        }
    }

    /** Asas de Ferro: corte em giro, mergulho e uma saraivada de lâminas. */
    private static int wings(ServerWorld world, MobEntity dan, LivingEntity target, List<LivingEntity> threats) {
        dan.swingHand(Hand.MAIN_HAND);
        double distance = dan.distanceTo(target);
        if (distance <= 5.0D) {
            announce(world, dan, "Ceifa de Ferro");
            MagicVfx.slash(world, dan, "steel");
            MagicVfx.shockwave(world, dan.getPos(), "steel", 5.0D);
            for (LivingEntity threat : threats) {
                if (dan.distanceTo(threat) > 5.5D) continue;
                if (hit(world, dan, threat, 22.0F))
                    threat.takeKnockback(1.6D, dan.getX() - threat.getX(), dan.getZ() - threat.getZ());
            }
            return 25;
        }
        if (world.random.nextBoolean() && distance <= 14.0D) {
            announce(world, dan, "Mergulho do Falcão");
            Vec3d way = target.getPos().subtract(dan.getPos()).multiply(0.12D, 0.0D, 0.12D);
            dan.setVelocity(way.x, 0.75D, way.z);
            dan.velocityModified = true;
            MagicVfx.during(18, tick -> {
                if (tick != 17 || !dan.isAlive()) return;
                MagicVfx.shockwave(world, dan.getPos(), "wind", 5.0D);
                for (LivingEntity threat : threats)
                    if (threat.isAlive() && dan.distanceTo(threat) <= 5.0D) hit(world, dan, threat, 26.0F);
            });
            return 45;
        }
        announce(world, dan, "Saraivada de Lâminas");
        for (LivingEntity threat : threats.stream().limit(5).toList()) {
            MagicVfx.travel(world, dan.getEyePos(), threat.getPos().add(0, threat.getHeight() * 0.5D, 0), "steel",
                    () -> hit(world, dan, threat, 14.0F));
        }
        return 35;
    }

    /** Mestres lutam com o bastão: varrem quem encosta e alcançam quem está longe. */
    private static int staff(ServerWorld world, MobEntity master, LivingEntity target, List<LivingEntity> threats) {
        master.swingHand(Hand.MAIN_HAND);
        if (master.distanceTo(target) <= 4.0D) {
            announce(world, master, "Varredura do Bastão");
            MagicVfx.shockwave(world, master.getPos(), "wind", 4.0D);
            for (LivingEntity threat : threats) {
                if (master.distanceTo(threat) <= 4.5D && hit(world, master, threat, 14.0F)) {
                    threat.takeKnockback(1.4D, master.getX() - threat.getX(), master.getZ() - threat.getZ());
                    threat.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 3));
                }
            }
        } else {
            announce(world, master, "Palma Distante");
            MagicVfx.travel(world, master.getEyePos(), target.getPos().add(0, target.getHeight() * 0.5D, 0), "wind",
                    () -> hit(world, master, target, 10.0F));
        }
        return 30;
    }

    /** Cada pessoa da Academia tem a sua escola; professores batem mais forte. */
    private static int spell(ServerWorld world, VerdenScholarEntity scholar, LivingEntity target) {
        String[] schools = {"light", "earth", "wind", "fire", "frost", "storm", "arcane"};
        String school = schools[scholar.variant() % schools.length];
        boolean teacher = AcademyService.PEOPLE.get(scholar.variant()).lesson() != null;
        scholar.swingHand(Hand.MAIN_HAND);
        MagicVfx.cast(scholar, school);
        MagicVfx.travel(world, scholar.getEyePos(), target.getPos().add(0, target.getHeight() * 0.5D, 0), school, () -> {
            if (!hit(world, scholar, target, teacher ? 12.0F : 5.0F)) return;
            if (school.equals("fire")) target.setOnFireFor(3);
            if (school.equals("frost")) target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 2));
        });
        return teacher ? 35 : 55;
    }

    private static boolean hit(ServerWorld world, MobEntity from, LivingEntity target, float damage) {
        if (!target.isAlive()) return false;
        target.timeUntilRegen = 0;
        return target.damage(world.getDamageSources().mobAttack(from), damage);
    }

    private static void announce(ServerWorld world, MobEntity who, String move) {
        Text text = Text.literal(who.getName().getString() + ": " + move).formatted(Formatting.AQUA);
        for (ServerPlayerEntity player : world.getPlayers())
            if (player.squaredDistanceTo(who) <= 16.0D * 16.0D) player.sendMessage(text, true);
    }
}
