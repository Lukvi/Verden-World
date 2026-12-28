package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.ArcaneArts;
import io.github.lukvi.verdenworld.core.NpcCombatPolicy;
import io.github.lukvi.verdenworld.core.SpellCombos;
import io.github.lukvi.verdenworld.core.SpellMesh;
import io.github.lukvi.verdenworld.entity.ResidentIdentity;
import io.github.lukvi.verdenworld.entity.VerdenMercenaryEntity;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Executa o combate dos moradores e mercenários com os efeitos de magia do jogador.
 * Só atinge monstros: nunca jogadores, moradores ou animais.
 */
public final class NpcCombatService {
    private static final class State {
        private final Map<String, Long> ready = new HashMap<>();
        private List<NpcCombatPolicy.Move> moves;
        private long nextAbility;
        private long nextBasic;
        private long lastSwing;
        private long poisonedUntil;
        private long seen;
        private long engaged;
        private String lastMove = "";
        private long lastMoveAt;
        private int combo;
    }

    private static final Map<UUID, State> STATES = new HashMap<>();

    private NpcCombatService() { }

    /** Verdadeiro quando o morador prefere manter distância. */
    public static boolean ranged(MobEntity npc, ResidentIdentity identity, int level) {
        String weapon = Registries.ITEM.getId(npc.getMainHandStack().getItem()).getPath();
        return NpcCombatPolicy.ranged(weapon, state(npc, identity, level).moves);
    }

    /**
     * Um passo de luta. Tenta uma habilidade; com {@code basic}, ataca com a arma quando não há.
     */
    public static void act(MobEntity npc, ResidentIdentity identity, int level, LivingEntity threat,
                           boolean retreating, boolean basic) {
        if (!(npc.getWorld() instanceof ServerWorld world) || !threat.isAlive()) return;
        State state = state(npc, identity, level);
        long now = world.getTime();
        state.seen = now;
        state.engaged = now;
        double distance = npc.distanceTo(threat);
        LivingEntity hurt = hurtAlly(world, npc);
        if (now >= state.nextAbility) {
            var situation = new NpcCombatPolicy.Situation(distance, npc.getHealth() / npc.getMaxHealth(),
                    hurt != null, monsters(world, npc.getPos(), 7.0).size(), ComboService.mark(threat), retreating);
            var chosen = NpcCombatPolicy.choose(state.moves,
                    move -> state.ready.getOrDefault(move.name(), 0L) <= now, situation);
            if (chosen.isPresent()) {
                NpcCombatPolicy.Move move = chosen.get();
                state.ready.put(move.name(), now + move.cooldownTicks());
                state.nextAbility = now + NpcCombatPolicy.GAP_TICKS;
                state.nextBasic = now + 15;
                state.lastMove = move.name();
                state.lastMoveAt = now;
                perform(world, npc, state, move, threat, hurt);
                announce(world, npc, move);
                return;
            }
        }
        if (basic && !retreating && now >= state.nextBasic) basic(world, npc, identity, level, state, threat, distance);
    }

    private static void basic(ServerWorld world, MobEntity npc, ResidentIdentity identity, int level,
                              State state, LivingEntity threat, double distance) {
        long now = world.getTime();
        if (ranged(npc, identity, level)) {
            if (distance > 16.0 || !npc.canSee(threat)) return;
            state.nextBasic = now + 30;
            String weapon = Registries.ITEM.getId(npc.getMainHandStack().getItem()).getPath();
            String school = weapon.endsWith("bow") ? "steel" : SpellMesh.projectile(state.moves.stream()
                    .filter(move -> move.form().offensive()).map(NpcCombatPolicy.Move::school)
                    .findFirst().orElse("arcane"));
            npc.swingHand(Hand.MAIN_HAND);
            float damage = NpcCombatPolicy.basicDamage(level) * 0.8F;
            shoot(world, npc, school, threat, struck -> hit(world, npc, struck, "steel", damage, false));
            return;
        }
        if (distance > 3.0) return;
        state.nextBasic = now + 14;
        // A sequência se perde quando o morador demora a acertar de novo.
        if (now - state.lastSwing > 40) state.combo = 0;
        state.lastSwing = now;
        int step = state.combo++;
        float multiplier = NpcCombatPolicy.comboMultiplier(step);
        npc.swingHand(Hand.MAIN_HAND);
        if (!hit(world, npc, threat, "steel", NpcCombatPolicy.basicDamage(level) * multiplier, false)) return;
        if (state.poisonedUntil > now) status(threat, StatusEffects.POISON, 80, 0);
        if (multiplier > 1.0F) {
            MagicVfx.slash(world, npc, "steel");
            push(threat, npc.getPos(), 0.8);
        }
    }

    private static void perform(ServerWorld world, MobEntity npc, State state, NpcCombatPolicy.Move move,
                                LivingEntity threat, LivingEntity hurt) {
        String school = move.school();
        Vec3d here = npc.getPos();
        float damage = move.damage();
        npc.getLookControl().lookAt(threat, 60.0F, 60.0F);
        MagicVfx.cast(npc, school, move.form().melee() ? "sweep" : "thrust");
        switch (move.form()) {
            case STRIKE -> {
                MagicVfx.slash(world, npc, school);
                for (LivingEntity target : monsters(world, here, 4.0)) {
                    if (hit(world, npc, target, school, damage, false)) push(target, here, 0.6);
                }
            }
            case FLURRY -> MagicVfx.during(20, age -> {
                if (age % 4 != 0 || !npc.isAlive() || !threat.isAlive() || npc.distanceTo(threat) > 4.0) return;
                npc.swingHand(Hand.MAIN_HAND);
                MagicVfx.slash(world, npc, school);
                hit(world, npc, threat, school, damage, false);
            });
            case SHOT -> shoot(world, npc, school, threat, struck -> {
                if (!hit(world, npc, struck, school, damage, true)) return;
                if (move.arg().equals("stun")) stun(world, struck, school, 40);
                if (move.arg().equals("root")) root(world, struck, school, 80);
                if (move.arg().equals("push")) push(struck, npc.getPos(), 1.4);
            });
            case VOLLEY -> MagicVfx.during(16, age -> {
                if (age % 4 != 0 || !npc.isAlive() || !threat.isAlive()) return;
                shoot(world, npc, school, threat, struck -> hit(world, npc, struck, school, damage, true));
            });
            case BURST -> {
                MagicVfx.shockwave(world, here, school, 5.0);
                for (LivingEntity target : monsters(world, here, 5.0)) {
                    if (hit(world, npc, target, school, damage, true)) push(target, here, 0.9);
                }
            }
            case STORM -> {
                Vec3d spot = threat.getPos();
                MagicVfx.rain(world, spot, school, 4.0, 80);
                MagicVfx.during(80, age -> {
                    if (age % 20 != 0 || !npc.isAlive()) return;
                    for (LivingEntity target : monsters(world, spot, 4.0))
                        hit(world, npc, target, school, damage, true);
                });
            }
            case CONTROL -> {
                MagicVfx.shockwave(world, here, school, 7.0);
                for (LivingEntity target : monsters(world, here, 7.0)) {
                    switch (move.kind()) {
                        case "stunburst", "dance" -> stun(world, target, school, 60);
                        case "root" -> root(world, target, school, 100);
                        case "blind" -> status(target, StatusEffects.BLINDNESS, 120, 0);
                        case "curse" -> {
                            status(target, StatusEffects.POISON, 120, 1);
                            status(target, StatusEffects.WEAKNESS, 120, 0);
                        }
                        default -> push(target, here, 2.0);
                    }
                }
            }
            case DRAIN -> shoot(world, npc, school, threat, struck -> {
                float before = struck.getHealth();
                if (!hit(world, npc, struck, school, damage, true)) return;
                npc.heal(Math.max(0.0F, before - struck.getHealth()));
                MagicVfx.siphon(world, struck, npc, school);
            });
            case BREATH -> {
                Vec3d way = threat.getPos().subtract(here).normalize();
                for (int reach = 1; reach <= 6; reach++)
                    MagicVfx.burst(world, npc.getEyePos().add(way.multiply(reach)), school, 8, 0.12 * reach);
                for (LivingEntity target : monsters(world, here, 6.0)) {
                    if (way.dotProduct(target.getPos().subtract(here).normalize()) < 0.6) continue;
                    if (hit(world, npc, target, school, damage, true) && school.equals("fire")) target.setOnFireFor(4);
                }
            }
            case HEAL -> {
                List<LivingEntity> healed = new ArrayList<>(List.of(npc));
                if (move.arg().equals("group")) healed.addAll(allies(world, npc));
                else if (hurt != null) healed = new ArrayList<>(List.of(hurt));
                for (LivingEntity ally : healed) {
                    ally.heal(move.arg().equals("full") ? 1000.0F : 7.0F);
                    MagicVfx.dome(ally, school, 20);
                }
            }
            case WARD -> {
                status(npc, StatusEffects.RESISTANCE, 200, 1);
                status(npc, StatusEffects.ABSORPTION, 200, 1);
                MagicVfx.dome(npc, school, 200);
            }
            case EMPOWER -> {
                if (move.kind().equals("speed")) status(npc, StatusEffects.SPEED, 200, 1);
                else status(npc, StatusEffects.STRENGTH, 300, 0);
                if (move.kind().equals("brace") || move.kind().equals("form"))
                    status(npc, StatusEffects.RESISTANCE, 300, 0);
                if (move.arg().equals("poison")) state.poisonedUntil = world.getTime() + 300;
                MagicVfx.dome(npc, school, 40);
                MagicVfx.aura(world, npc, school);
            }
            case DASH -> {
                Vec3d way = threat.getPos().subtract(here).multiply(1.0, 0.0, 1.0).normalize();
                npc.setVelocity(way.multiply(1.1).add(0.0, 0.4, 0.0));
                npc.velocityModified = true;
                MagicVfx.burst(world, here.add(0, 1, 0), school, 24, 0.5);
            }
        }
    }

    private static void shoot(ServerWorld world, MobEntity npc, String school, LivingEntity target,
                              java.util.function.Consumer<LivingEntity> impact) {
        Vec3d way = target.getPos().add(0, target.getHeight() * 0.5, 0).subtract(npc.getEyePos());
        MagicVfx.launch(world, npc, way, SpellMesh.projectile(school), school, target,
                other -> other instanceof Monster, (struck, at) -> {
                    if (struck != null && npc.isAlive()) impact.accept(struck);
                });
    }

    private static boolean hit(ServerWorld world, MobEntity npc, LivingEntity target, String school,
                               float damage, boolean magic) {
        if (!(target instanceof Monster) || !target.isAlive()) return false;
        target.timeUntilRegen = 0;
        float total = npc.hasStatusEffect(StatusEffects.STRENGTH) ? damage * 1.3F : damage;
        boolean done = target.damage(magic ? world.getDamageSources().indirectMagic(npc, npc)
                : world.getDamageSources().mobAttack(npc), total);
        // Mesmas marcas do jogador: os dois podem montar combinações juntos.
        if (done) ComboService.touch(npc, target, school);
        return done;
    }

    private static List<LivingEntity> monsters(ServerWorld world, Vec3d at, double radius) {
        return world.getEntitiesByClass(LivingEntity.class,
                net.minecraft.util.math.Box.of(at, radius * 2, 6.0, radius * 2),
                entity -> entity.isAlive() && entity instanceof Monster
                        && entity.squaredDistanceTo(at) <= radius * radius);
    }

    private static List<LivingEntity> allies(ServerWorld world, MobEntity npc) {
        return world.getEntitiesByClass(LivingEntity.class, npc.getBoundingBox().expand(8.0),
                entity -> entity != npc && entity.isAlive()
                        && (entity instanceof PlayerEntity player && !player.isSpectator()
                        || entity instanceof VerdenResidentEntity || entity instanceof VerdenMercenaryEntity));
    }

    private static LivingEntity hurtAlly(ServerWorld world, MobEntity npc) {
        return allies(world, npc).stream().filter(ally -> ally.getHealth() < ally.getMaxHealth() * 0.6F)
                .findFirst().orElse(null);
    }

    private static void stun(ServerWorld world, LivingEntity target, String school, int ticks) {
        if (target instanceof MobEntity mob) mob.getNavigation().stop();
        status(target, StatusEffects.SLOWNESS, ticks, 9);
        status(target, StatusEffects.WEAKNESS, ticks, 4);
        MagicVfx.construct(world, target.getPos(), "spikes", school, 0.8F, 30);
    }

    private static void root(ServerWorld world, LivingEntity target, String school, int ticks) {
        status(target, StatusEffects.SLOWNESS, ticks, 9);
        MagicVfx.construct(world, target.getPos(), "cage", school,
                Math.max(0.8F, target.getWidth() * 1.4F), ticks);
    }

    private static void status(LivingEntity target, RegistryEntry<StatusEffect> effect, int ticks, int amplifier) {
        target.addStatusEffect(new StatusEffectInstance(effect, ticks, amplifier));
    }

    private static void push(LivingEntity target, Vec3d from, double strength) {
        target.takeKnockback(strength, from.x - target.getX(), from.z - target.getZ());
        target.velocityModified = true;
    }

    /** Quem está perto lê o nome da habilidade usada. */
    private static void announce(ServerWorld world, MobEntity npc, NpcCombatPolicy.Move move) {
        String who = npc instanceof VerdenResidentEntity resident ? resident.getGivenName()
                : npc.getName().getString();
        Text text = Text.literal(who + ": " + move.name()).formatted(Formatting.AQUA);
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.squaredDistanceTo(npc) <= 16.0 * 16.0) player.sendMessage(text, true);
        }
    }

    private static State state(MobEntity npc, ResidentIdentity identity, int level) {
        State state = STATES.get(npc.getUuid());
        if (state != null) return state;
        long now = npc.getWorld().getTime();
        STATES.values().removeIf(old -> old.seen < now - 6000);
        state = new State();
        state.seen = now;
        state.moves = kit(identity, level);
        STATES.put(npc.getUuid(), state);
        return state;
    }

    /** Habilidade usada nos últimos dois segundos e meio; vazio se nenhuma. */
    static String recent(UUID npc, long now) {
        State state = STATES.get(npc);
        return state == null || now - state.lastMoveAt > 50 ? "" : state.lastMove;
    }

    static boolean fighting(UUID npc, long now) {
        State state = STATES.get(npc);
        return state != null && now - state.engaged <= 40;
    }

    /** As habilidades da subclasse que o morador tem, na ordem do Tomo. */
    static List<NpcCombatPolicy.Move> kit(ResidentIdentity identity, int level) {
        var characterClass = VerdenWorldMod.rpgCanon().characterClass(identity.characterClass());
        if (characterClass == null) return List.of();
        var subclass = characterClass.subclasses().get(identity.subclass());
        if (subclass == null) return List.of();
        List<NpcCombatPolicy.Move> moves = new ArrayList<>();
        for (var ability : subclass.abilities()) {
            ArcaneArts.find(subclass.name(), ability.name())
                    .flatMap(art -> NpcCombatPolicy.move(ability.name(), art, ability.description(), level))
                    .ifPresent(moves::add);
        }
        return NpcCombatPolicy.unlocked(moves, level);
    }

    static void register() {
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPED
                .register(server -> STATES.clear());
    }
}
