package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.MedievalContent;
import io.github.lukvi.verdenworld.core.SpellMesh;
import io.github.lukvi.verdenworld.entity.SpellEffectEntity;
import io.github.lukvi.verdenworld.particle.VerdenParticles;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import java.util.function.IntConsumer;

/** Efeitos visuais das magias: círculo de conjuração, rastro, explosão, cúpula e coluna. */
public final class MagicVfx {
    private static final class Running {
        final IntConsumer step;
        final int length;
        int age;

        Running(IntConsumer step, int length) {
            this.step = step;
            this.length = length;
        }
    }

    private static final List<Running> RUNNING = new ArrayList<>();
    private static final List<Running> ADDED = new ArrayList<>();

    private MagicVfx() { }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            RUNNING.addAll(ADDED);
            ADDED.clear();
            RUNNING.removeIf(effect -> {
                effect.step.accept(effect.age);
                return ++effect.age >= effect.length;
            });
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            RUNNING.clear();
            ADDED.clear();
        });
    }

    /** Roda um passo por tick do servidor. */
    public static void during(int ticks, IntConsumer step) {
        ADDED.add(new Running(step, ticks));
    }

    private static ParticleEffect main(String school) {
        return switch (school) {
            case "fire" -> VerdenParticles.FIRE_SPARK;
            case "frost" -> VerdenParticles.FROST_SHARD;
            case "storm" -> VerdenParticles.STORM_SPARK;
            case "shadow" -> VerdenParticles.SHADOW_WISP;
            case "nature" -> VerdenParticles.LEAF_MOTE;
            case "blood" -> VerdenParticles.BLOOD_DROP;
            case "sound" -> VerdenParticles.SOUND_NOTE;
            case "light" -> VerdenParticles.LIGHT_SHARD;
            case "wind" -> VerdenParticles.WIND_PUFF;
            case "earth" -> VerdenParticles.EARTH_CHIP;
            case "steel" -> VerdenParticles.STEEL_GLINT;
            default -> VerdenParticles.RUNE;
        };
    }

    private static ParticleEffect accent(String school) {
        return switch (school) {
            case "fire" -> ParticleTypes.FLAME;
            case "frost" -> ParticleTypes.SNOWFLAKE;
            case "storm" -> ParticleTypes.ELECTRIC_SPARK;
            case "shadow" -> ParticleTypes.SMOKE;
            case "nature" -> ParticleTypes.HAPPY_VILLAGER;
            case "blood" -> ParticleTypes.DAMAGE_INDICATOR;
            case "sound" -> ParticleTypes.NOTE;
            case "light" -> ParticleTypes.END_ROD;
            case "wind" -> ParticleTypes.CLOUD;
            case "earth" -> ParticleTypes.CAMPFIRE_COSY_SMOKE;
            case "steel" -> ParticleTypes.CRIT;
            default -> ParticleTypes.ENCHANT;
        };
    }

    private static SoundEvent voice(String school) {
        return switch (school) {
            case "fire" -> SoundEvents.ITEM_FIRECHARGE_USE;
            case "frost" -> SoundEvents.BLOCK_GLASS_BREAK;
            case "storm" -> SoundEvents.ITEM_TRIDENT_RETURN;
            case "shadow" -> SoundEvents.ENTITY_ILLUSIONER_CAST_SPELL;
            case "nature" -> SoundEvents.BLOCK_AZALEA_LEAVES_BREAK;
            case "blood" -> SoundEvents.ENTITY_EVOKER_CAST_SPELL;
            case "sound" -> SoundEvents.BLOCK_NOTE_BLOCK_HARP.value();
            case "wind" -> SoundEvents.ENTITY_BREEZE_SHOOT;
            case "earth" -> SoundEvents.BLOCK_DEEPSLATE_BREAK;
            case "steel" -> SoundEvents.ITEM_TRIDENT_THROW.value();
            default -> SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME;
        };
    }

    public static void sound(ServerWorld world, Vec3d at, String school, float pitch) {
        world.playSound(null, at.x, at.y, at.z, voice(school), SoundCategory.PLAYERS, 0.9F, pitch);
    }

    /** Coloca no mundo o modelo 3D de um feitiço. */
    public static SpellEffectEntity construct(ServerWorld world, Vec3d at, String form, String school, float scale,
                                              int life) {
        SpellEffectEntity effect = new SpellEffectEntity(MedievalContent.SPELL_EFFECT, world);
        effect.setup(form, school, scale, life);
        effect.refreshPositionAndAngles(at.x, at.y, at.z, 0.0F, 0.0F);
        world.spawnEntity(effect);
        return effect;
    }

    private static void attach(ServerWorld world, Entity owner, String form, String school, float scale, int life) {
        construct(world, owner.getPos(), form, school, scale, life).follow(owner);
    }

    /** Projétil que sai mesmo sem alvo e acerta o que encontrar no caminho. */
    public static void launch(ServerWorld world, LivingEntity caster, Vec3d direction, String form, String school,
                              LivingEntity homing, Predicate<LivingEntity> canHit,
                              BiConsumer<LivingEntity, Vec3d> impact) {
        Vec3d way = direction.normalize();
        Vec3d from = caster.getEyePos().add(way.multiply(0.8)).add(0, -0.25, 0);
        SpellEffectEntity effect = new SpellEffectEntity(MedievalContent.SPELL_EFFECT, world);
        effect.setup(form, school, 0.9F * CastContext.size, 34);
        effect.refreshPositionAndAngles(from.x, from.y, from.z, 0.0F, 0.0F);
        effect.launch(caster, way.multiply(0.9), homing, canHit, (struck, at) -> {
            burst(world, at, school, 30, 0.45);
            construct(world, at.add(0, -0.3, 0), "wave", school, 1.3F, 9);
            sound(world, at, school, 0.8F);
            thud(world, at, school);
            impact.accept(struck, at);
        });
        effect.fly(way.multiply(0.9));
        world.spawnEntity(effect);
    }

    /** Arco de golpe à frente de quem atacou. */
    public static void slash(ServerWorld world, LivingEntity caster, String school) {
        SpellEffectEntity effect = construct(world, caster.getPos().add(0, caster.getHeight() * 0.6, 0), "slash",
                school, 2.0F, 9);
        effect.setYaw(caster.getYaw());
    }

    private static void dot(ServerWorld world, ParticleEffect particle, double x, double y, double z) {
        world.spawnParticles(particle, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
    }

    /** Conjuração demorada: braços à frente, círculo grande e energia se juntando. */
    public static void charge(LivingEntity caster, String school, int ticks) {
        if (!(caster.getWorld() instanceof ServerWorld world)) return;
        attach(world, caster, "circle:charge", school, 2.0F, ticks + 2);
        world.playSound(null, caster.getX(), caster.getY(), caster.getZ(), SoundEvents.BLOCK_BEACON_ACTIVATE,
                SoundCategory.PLAYERS, 0.7F, 1.6F);
        during(ticks, age -> {
            if (!caster.isAlive()) return;
            double reach = 1.8 * (1.0 - (double) age / ticks) + 0.2;
            for (int point = 0; point < 4; point++) {
                double angle = age * 0.5 + point * Math.PI / 2;
                dot(world, main(school), caster.getX() + Math.cos(angle) * reach,
                        caster.getY() + 0.3 + age * 1.2 / ticks, caster.getZ() + Math.sin(angle) * reach);
            }
            if (age % 6 == 0) sound(world, caster.getPos(), school, 0.7F + age / (float) ticks);
        });
    }

    /** Baque do impacto, além do som da escola. */
    private static void thud(ServerWorld world, Vec3d at, String school) {
        SoundEvent hit = switch (school) {
            case "fire" -> SoundEvents.ENTITY_GENERIC_EXPLODE.value();
            case "frost" -> SoundEvents.BLOCK_GLASS_BREAK;
            case "storm" -> SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT;
            case "earth" -> SoundEvents.ENTITY_IRON_GOLEM_DAMAGE;
            case "steel" -> SoundEvents.BLOCK_ANVIL_LAND;
            default -> SoundEvents.ENTITY_WARDEN_ATTACK_IMPACT;
        };
        world.playSound(null, at.x, at.y, at.z, hit, SoundCategory.PLAYERS, 0.45F, 1.3F);
    }

    /** Círculo rúnico que gira sob os pés enquanto o braço se move. */
    public static void cast(LivingEntity caster, String school) {
        cast(caster, school, "thrust");
    }

    public static void cast(LivingEntity caster, String school, String gesture) {
        if (!(caster.getWorld() instanceof ServerWorld world)) return;
        caster.swingHand(Hand.MAIN_HAND, true);
        sound(world, caster.getPos(), school, 1.1F);
        attach(world, caster, "circle:" + gesture, school, 1.3F, 24);
        ParticleEffect ring = main(school);
        during(12, age -> {
            double turn = age * 0.35;
            dot(world, ring, caster.getX() + Math.cos(turn) * 1.1, caster.getY() + 0.12,
                    caster.getZ() + Math.sin(turn) * 1.1);
            double climb = age / 12.0 * caster.getHeight();
            dot(world, accent(school), caster.getX() + Math.cos(turn * 2) * 0.6, caster.getY() + climb,
                    caster.getZ() + Math.sin(turn * 2) * 0.6);
        });
    }

    /** Projétil visível: viaja até o alvo em espiral e só então executa o acerto. */
    public static void travel(ServerWorld world, Vec3d from, Vec3d to, String school, Runnable onHit) {
        int ticks = Math.max(2, (int) Math.ceil(from.distanceTo(to) / 1.4));
        Vec3d way = to.subtract(from);
        Vec3d step = way.multiply(1.0 / ticks);
        construct(world, from, SpellMesh.projectile(school), school, 0.8F, ticks + 1).fly(step);
        during(ticks, age -> {
            Vec3d at = from.add(step.multiply(age));
            dot(world, accent(school), at.x, at.y, at.z);
            if (age == ticks - 1) {
                burst(world, to, school, 26, 0.45);
                construct(world, to.add(0, -0.3, 0), "wave", school, 1.1F, 9);
                sound(world, to, school, 0.8F);
                onHit.run();
            }
        });
    }

    public static void burst(ServerWorld world, Vec3d at, String school, int count, double spread) {
        world.spawnParticles(main(school), at.x, at.y, at.z, count, spread, spread, spread, 0.09);
        world.spawnParticles(accent(school), at.x, at.y, at.z, Math.max(4, count / 3), spread, spread, spread, 0.04);
    }

    /** Onda que se abre pelo chão. */
    public static void shockwave(ServerWorld world, Vec3d center, String school, double radius) {
        sound(world, center, school, 0.7F);
        construct(world, center, "wave", school, (float) radius, 14);
        if (radius >= 4.0) thud(world, center, school);
        during(10, age -> {
            double reach = radius * (age + 1) / 10.0;
            int points = (int) (reach * 2) + 4;
            for (int point = 0; point < points; point++) {
                double angle = Math.PI * 2 * point / points;
                dot(world, main(school), center.x + Math.cos(angle) * reach, center.y + 0.2,
                        center.z + Math.sin(angle) * reach);
                if (point % 5 == 0) dot(world, accent(school), center.x + Math.cos(angle) * reach,
                        center.y + 0.9, center.z + Math.sin(angle) * reach);
            }
        });
    }

    /** Chuva de energia sobre uma área, por alguns segundos. */
    public static void rain(ServerWorld world, Vec3d center, String school, double radius, int ticks) {
        construct(world, center, "circle", school, (float) radius, ticks + 6);
        during(ticks, age -> {
            if (age % 3 == 0) {
                double angle = world.random.nextDouble() * Math.PI * 2;
                double reach = Math.sqrt(world.random.nextDouble()) * radius;
                Vec3d above = center.add(Math.cos(angle) * reach, 7.0, Math.sin(angle) * reach);
                construct(world, above, SpellMesh.projectile(school), school, 0.7F, 10).fly(new Vec3d(0, -0.75, 0));
            }
            for (int drop = 0; drop < 3; drop++) {
                double angle = world.random.nextDouble() * Math.PI * 2;
                double reach = Math.sqrt(world.random.nextDouble()) * radius;
                double x = center.x + Math.cos(angle) * reach;
                double z = center.z + Math.sin(angle) * reach;
                double y = center.y + 4.0 - (age % 8) * 0.5;
                dot(world, main(school), x, y, z);
                dot(world, accent(school), x, y - 1.2, z);
            }
            if (age % 10 == 0) sound(world, center, school, 0.9F);
        });
    }

    /** Cúpula que acompanha quem está protegido. */
    public static void dome(LivingEntity owner, String school, int ticks) {
        if (!(owner.getWorld() instanceof ServerWorld world)) return;
        attach(world, owner, "shield", school, 1.1F, ticks);
        during(ticks, age -> {
            if (!owner.isAlive() || age % 12 != 0) return;
            for (int point = 0; point < 3; point++) {
                double angle = age * 0.12 + point * Math.PI * 2 / 9;
                double lift = (point % 3) * 0.55;
                double reach = 1.15 - lift * 0.18;
                dot(world, main(school), owner.getX() + Math.cos(angle) * reach, owner.getY() + 0.35 + lift,
                        owner.getZ() + Math.sin(angle) * reach);
            }
        });
    }

    /** Pequeno brilho que mostra que alguém está sob efeito de magia. */
    public static void aura(ServerWorld world, Entity entity, String school) {
        world.spawnParticles(main(school), entity.getX(), entity.getY() + entity.getHeight() * 0.6, entity.getZ(),
                2, entity.getWidth() * 0.5, entity.getHeight() * 0.3, entity.getWidth() * 0.5, 0.01);
    }

    /** Fios de energia do alvo até quem conjurou. */
    public static void siphon(ServerWorld world, LivingEntity from, LivingEntity to, String school) {
        during(16, age -> {
            Vec3d start = from.getPos().add(0, from.getHeight() * 0.6, 0);
            Vec3d end = to.getPos().add(0, to.getHeight() * 0.6, 0);
            for (int part = 0; part < 3; part++) {
                Vec3d at = start.lerp(end, ((age + part * 5) % 16) / 16.0);
                dot(world, main(school), at.x, at.y + Math.sin(age + part) * 0.15, at.z);
            }
        });
    }
}
