package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.MedievalContent;
import io.github.lukvi.verdenworld.core.ArcaneArts;
import io.github.lukvi.verdenworld.core.DiceRollPolicy;
import io.github.lukvi.verdenworld.core.SpellMesh;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Blocks;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Efeitos das magias do Grimório. Só monstros e jogadores adversários são alvo. */
final class SpellCaster {
    private record Wall(ServerWorld world, List<BlockPos> blocks, long expiresAt) { }
    private static final List<Wall> WALLS = new ArrayList<>();
    private static final Map<UUID, Integer> BARRIERS = new HashMap<>();

    private SpellCaster() { }

    static void register() {
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            Integer hits = BARRIERS.get(entity.getUuid());
            // Só golpes de alguém: fome, afogamento e queda não gastam a barreira.
            if (hits == null || source.getAttacker() == null) return true;
            if (hits <= 1) BARRIERS.remove(entity.getUuid()); else BARRIERS.put(entity.getUuid(), hits - 1);
            entity.getWorld().playSound(null, entity.getBlockPos(), SoundEvents.ITEM_SHIELD_BLOCK,
                    SoundCategory.PLAYERS, 0.8F, 1.4F);
            return false;
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> WALLS.removeIf(wall -> {
            if (wall.world().getTime() < wall.expiresAt()) return false;
            crumble(wall);
            return true;
        }));
        // Muralhas temporárias não podem ficar salvas no mundo.
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            WALLS.forEach(SpellCaster::crumble);
            WALLS.clear();
            BARRIERS.clear();
        });
    }

    private static void crumble(Wall wall) {
        for (BlockPos pos : wall.blocks())
            if (wall.world().getBlockState(pos).isOf(Blocks.COBBLESTONE_WALL))
                wall.world().removeBlock(pos, false);
    }

    /** Devolve false quando nada aconteceu, para não cobrar Aura nem recarga. */
    static boolean cast(ServerPlayerEntity player, String key, LivingEntity target) {
        if (PROJECTILES.contains(key)) return shoot(player, key, target);
        if (!apply(player, key, target)) return false;
        show(player, key);
        return true;
    }

    private static final Set<String> PROJECTILES =
            Set.of("pirocinese", "gelo", "telecinese", "hipnose", "aura_explosiva", "magia_negra");

    /** Magias de alvo saem como projétil, com ou sem inimigo na mira. */
    private static boolean shoot(ServerPlayerEntity player, String key, LivingEntity target) {
        if (key.equals("magia_negra")) {
            if (!player.getInventory().contains(stack -> stack.isOf(MedievalContent.TRIQUETRA)))
                return fail(player, "message.verden_world.spell.need_triquetra");
            if (player.getHealth() <= 6.0F) return fail(player, "message.verden_world.spell.too_weak");
        }
        if (key.equals("aura_explosiva") && player.getHealth() <= 4.0F)
            return fail(player, "message.verden_world.spell.too_weak");
        String school = ArcaneArts.look("spell:" + key)[0];
        ServerWorld world = player.getServerWorld();
        int level = CastContext.level;
        float power = CastContext.power;
        float size = CastContext.size;
        boolean fan = level >= 3 && (key.equals("pirocinese") || key.equals("gelo"));
        for (float turn : fan ? new float[] {0.0F, -0.22F, 0.22F} : new float[] {0.0F}) {
            MagicVfx.launch(world, player, player.getRotationVec(1.0F).rotateY(turn),
                    SpellMesh.projectile(school), school, turn == 0.0F ? target : null,
                    other -> io.github.lukvi.verdenworld.core.AbilityEffectPolicy.canSelectCombatTarget(
                            other instanceof Monster, other instanceof PlayerEntity, player.isTeammate(other)),
                    (struck, at) -> {
                        if (struck == null || !player.isAlive()) return;
                        if (key.equals("gelo")) MagicVfx.construct(world, struck.getPos(), "spikes", school, 0.9F, 40);
                        if (key.equals("telecinese") || key.equals("hipnose"))
                            MagicVfx.construct(world, struck.getPos(), "cage", school, 1.0F, 50);
                        CastContext.set(level, power, size);
                        try {
                            apply(player, key, struck);
                        } finally {
                            CastContext.clear();
                        }
                    });
        }
        return true;
    }

    /** Onda, cúpula ou pilar na cor da escola, por cima do efeito de cada magia. */
    private static void show(ServerPlayerEntity player, String key) {
        ServerWorld world = player.getServerWorld();
        String school = ArcaneArts.look("spell:" + key)[0];
        switch (key) {
            case "vento", "hidrocinese", "areia", "pragas" -> {
                MagicVfx.shockwave(world, player.getPos(), school, 7.0);
                MagicVfx.construct(world, player.getPos(), "pillar", school, 1.4F, 30).follow(player);
            }
            case "luz", "crono" -> {
                MagicVfx.shockwave(world, player.getPos(), school, 9.0);
                MagicVfx.construct(world, player.getPos(), "circle", school, 4.0F, 60);
            }
            case "nevoa" -> MagicVfx.rain(world, player.getPos(), school, 6.0, 40);
            case "defesa" -> MagicVfx.dome(player, school, 200);
            case "cura" -> {
                MagicVfx.dome(player, school, 40);
                MagicVfx.construct(world, player.getPos(), "pillar", school, 1.0F, 40).follow(player);
            }
            case "thuum" -> {
                MagicVfx.shockwave(world, player.getPos(), school, 4.0);
                for (int i = 1; i <= 4; i++) MagicVfx.travel(world, player.getEyePos(),
                        player.getEyePos().add(player.getRotationVec(1.0F).multiply(2.5 * i)), school, () -> { });
            }
            default -> MagicVfx.burst(world, player.getPos().add(0, 1, 0), school, 40, 0.7);
        }
    }

    private static boolean apply(ServerPlayerEntity player, String key, LivingEntity target) {
        ServerWorld world = player.getServerWorld();
        switch (key) {
            case "pirocinese" -> {
                if (target == null) return noTarget(player);
                int damage = DiceRollPolicy.roll(new DiceRollPolicy.Expression(1, 12, 0),
                        sides -> player.getRandom().nextInt(sides) + 1);
                damage = Math.round(damage * CastContext.power);
                if (!CombatReactionService.strike(player, target, key, damage)) return false;
                target.setOnFireFor(4);
                burst(world, target, ParticleTypes.FLAME, 30);
                sound(player, SoundEvents.ITEM_FIRECHARGE_USE, 0.8F);
            }
            case "gelo" -> {
                if (target == null) return noTarget(player);
                if (!CombatReactionService.strike(player, target, key, 4.0F * CastContext.power)) return false;
                target.setFrozenTicks(300);
                effect(target, StatusEffects.SLOWNESS, 100, 3);
                burst(world, target, ParticleTypes.SNOWFLAKE, 30);
                sound(player, SoundEvents.BLOCK_GLASS_BREAK, 0.6F);
            }
            case "telecinese" -> {
                if (target == null) return noTarget(player);
                effect(target, StatusEffects.LEVITATION, 40, 3);
                burst(world, target, ParticleTypes.ENCHANT, 30);
                sound(player, SoundEvents.ENTITY_EVOKER_CAST_SPELL, 1.2F);
            }
            case "hipnose" -> {
                if (target == null) return noTarget(player);
                if (target instanceof MobEntity mob) {
                    mob.setTarget(null);
                    mob.getNavigation().stop();
                }
                effect(target, StatusEffects.WEAKNESS, 600, 9);
                effect(target, StatusEffects.SLOWNESS, 600, 3);
                burst(world, target, ParticleTypes.ENCHANT, 40);
                sound(player, SoundEvents.ENTITY_EVOKER_PREPARE_SUMMON, 1.3F);
            }
            case "vento", "hidrocinese" -> {
                boolean water = key.equals("hidrocinese");
                for (LivingEntity enemy : enemies(player, 7.0)) {
                    push(player, enemy, water ? 1.3 : 1.8);
                    CombatReactionService.pressure(player, enemy, 10.0F);
                    ComboService.touch(player, enemy, water ? "water" : "wind");
                }
                if (water) {
                    player.extinguish();
                    effect(player, StatusEffects.WATER_BREATHING, 400, 0);
                    effect(player, StatusEffects.DOLPHINS_GRACE, 400, 0);
                }
                burst(world, player, water ? ParticleTypes.SPLASH : ParticleTypes.CLOUD, 90);
                sound(player, water ? SoundEvents.ENTITY_PLAYER_SPLASH_HIGH_SPEED : SoundEvents.ENTITY_BREEZE_SHOOT, 1.0F);
            }
            case "geocinese" -> {
                Direction facing = player.getHorizontalFacing();
                BlockPos base = player.getBlockPos().offset(facing, 3);
                List<BlockPos> raised = new ArrayList<>();
                for (int side = -2; side <= 2; side++) {
                    for (int height = 0; height < 3; height++) {
                        BlockPos pos = base.offset(facing.rotateYClockwise(), side).up(height);
                        if (!world.getBlockState(pos).isAir() || !player.canModifyAt(world, pos)) continue;
                        world.setBlockState(pos, Blocks.COBBLESTONE_WALL.getDefaultState());
                        raised.add(pos);
                    }
                }
                if (raised.isEmpty()) return false;
                WALLS.add(new Wall(world, raised, world.getTime() + 600));
                sound(player, SoundEvents.BLOCK_STONE_PLACE, 0.5F);
            }
            case "defesa" -> {
                BARRIERS.put(player.getUuid(), 10);
                burst(world, player, ParticleTypes.ENCHANTED_HIT, 60);
                sound(player, SoundEvents.BLOCK_BEACON_ACTIVATE, 1.5F);
            }
            case "areia" -> {
                for (LivingEntity enemy : enemies(player, 6.0)) {
                    effect(enemy, StatusEffects.SLOWNESS, 100, 2);
                    effect(enemy, StatusEffects.BLINDNESS, 60, 0);
                    enemy.damage(player.getDamageSources().magic(), 3.0F * CastContext.power);
                    ComboService.touch(player, enemy, "earth");
                }
                burst(world, player, new net.minecraft.particle.BlockStateParticleEffect(
                        ParticleTypes.BLOCK, Blocks.SAND.getDefaultState()), 150);
                sound(player, SoundEvents.BLOCK_SAND_BREAK, 0.6F);
            }
            case "nevoa" -> {
                effect(player, StatusEffects.INVISIBILITY, 200, 0);
                effect(player, StatusEffects.SPEED, 200, 1);
                for (LivingEntity enemy : enemies(player, 6.0)) {
                    effect(enemy, StatusEffects.WEAKNESS, 120, 1);
                    effect(enemy, StatusEffects.BLINDNESS, 80, 0);
                    if (enemy instanceof MobEntity mob) mob.setTarget(null);
                }
                burst(world, player, ParticleTypes.CRIMSON_SPORE, 140);
                sound(player, SoundEvents.ENTITY_WITCH_CELEBRATE, 0.5F);
            }
            case "invisibilidade" -> {
                effect(player, StatusEffects.INVISIBILITY, 6000, 0);
                burst(world, player, ParticleTypes.POOF, 30);
                sound(player, SoundEvents.ENTITY_ILLUSIONER_MIRROR_MOVE, 1.0F);
            }
            case "luz" -> {
                player.heal(4.0F);
                for (LivingEntity enemy : enemies(player, 9.0)) {
                    effect(enemy, StatusEffects.BLINDNESS, 100, 0);
                    effect(enemy, StatusEffects.GLOWING, 200, 0);
                }
                burst(world, player, ParticleTypes.END_ROD, 80);
                sound(player, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 1.5F);
            }
            case "metamorfose" -> {
                if (!world.isNight()) return fail(player, "message.verden_world.spell.only_night");
                effect(player, StatusEffects.SPEED, 600, 2);
                effect(player, StatusEffects.JUMP_BOOST, 600, 2);
                effect(player, StatusEffects.NIGHT_VISION, 600, 0);
                effect(player, StatusEffects.SLOW_FALLING, 600, 0);
                burst(world, player, ParticleTypes.POOF, 30);
                sound(player, SoundEvents.ENTITY_CAT_AMBIENT, 1.2F);
            }
            case "aura_explosiva" -> {
                if (target == null) return noTarget(player);
                if (player.getHealth() <= 4.0F) return fail(player, "message.verden_world.spell.too_weak");
                player.damage(player.getDamageSources().magic(), 2.0F);
                for (LivingEntity enemy : enemies(player, 20.0))
                    if (enemy.squaredDistanceTo(target) <= 9.0) enemy.damage(player.getDamageSources().magic(), 8.0F * CastContext.power);
                burst(world, target, ParticleTypes.EXPLOSION, 6);
                sound(player, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 1.1F);
            }
            case "pragas" -> {
                for (LivingEntity enemy : enemies(player, 8.0)) {
                    effect(enemy, StatusEffects.POISON, 160, 1);
                    effect(enemy, StatusEffects.WEAKNESS, 100, 0);
                }
                burst(world, player, ParticleTypes.WITCH, 120);
                sound(player, SoundEvents.ENTITY_WITCH_AMBIENT, 0.6F);
            }
            case "crono" -> {
                for (LivingEntity enemy : enemies(player, 10.0)) {
                    enemy.setVelocity(Vec3d.ZERO);
                    enemy.velocityModified = true;
                    effect(enemy, StatusEffects.SLOWNESS, 100, 9);
                    effect(enemy, StatusEffects.MINING_FATIGUE, 100, 4);
                }
                burst(world, player, ParticleTypes.REVERSE_PORTAL, 100);
                sound(player, SoundEvents.BLOCK_BEACON_DEACTIVATE, 0.5F);
            }
            case "cura" -> {
                player.heal(player.getMaxHealth());
                player.removeStatusEffect(StatusEffects.POISON);
                player.removeStatusEffect(StatusEffects.WITHER);
                player.removeStatusEffect(StatusEffects.NAUSEA);
                player.removeStatusEffect(StatusEffects.WEAKNESS);
                burst(world, player, ParticleTypes.HEART, 12);
                sound(player, SoundEvents.BLOCK_BEACON_POWER_SELECT, 1.4F);
            }
            case "magia_negra" -> {
                if (!player.getInventory().contains(stack -> stack.isOf(MedievalContent.TRIQUETRA)))
                    return fail(player, "message.verden_world.spell.need_triquetra");
                if (player.getHealth() <= 6.0F) return fail(player, "message.verden_world.spell.too_weak");
                if (target == null) return noTarget(player);
                player.damage(player.getDamageSources().magic(), 4.0F);
                target.damage(player.getDamageSources().magic(), 14.0F * CastContext.power);
                effect(target, StatusEffects.WITHER, 120, 2);
                burst(world, target, ParticleTypes.SQUID_INK, 30);
                sound(player, SoundEvents.ENTITY_WITHER_SHOOT, 0.7F);
            }
            case "thuum" -> {
                Vec3d eye = player.getEyePos();
                Vec3d look = player.getRotationVec(1.0F).normalize();
                for (double d = 1.0; d <= 10.0; d += 0.5) {
                    Vec3d at = eye.add(look.multiply(d));
                    world.spawnParticles(ParticleTypes.FLAME, at.x, at.y, at.z, 3, d * 0.05, d * 0.05, d * 0.05, 0.02);
                }
                for (LivingEntity enemy : enemies(player, 10.0)) {
                    Vec3d to = enemy.getBoundingBox().getCenter().subtract(eye).normalize();
                    if (to.dotProduct(look) <= 0.6 || !player.canSee(enemy)) continue;
                    enemy.setOnFireFor(6);
                    CombatReactionService.strike(player, enemy, key, 8.0F * CastContext.power);
                }
                sound(player, SoundEvents.ENTITY_ENDER_DRAGON_GROWL, 1.2F);
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    private static List<LivingEntity> enemies(ServerPlayerEntity player, double radius) {
        Box area = player.getBoundingBox().expand(radius);
        return player.getServerWorld().getEntitiesByClass(LivingEntity.class, area,
                entity -> entity != player && entity.isAlive() && !entity.isSpectator()
                        && entity.squaredDistanceTo(player) <= radius * radius
                        && io.github.lukvi.verdenworld.core.AbilityEffectPolicy.canSelectCombatTarget(
                                entity instanceof Monster, entity instanceof PlayerEntity, player.isTeammate(entity)));
    }

    private static void push(ServerPlayerEntity player, LivingEntity enemy, double strength) {
        enemy.takeKnockback(strength, player.getX() - enemy.getX(), player.getZ() - enemy.getZ());
        enemy.velocityModified = true;
    }

    private static void effect(LivingEntity entity, RegistryEntry<StatusEffect> type, int ticks, int level) {
        entity.addStatusEffect(new StatusEffectInstance(type, ticks, level));
    }

    private static void burst(ServerWorld world, LivingEntity at, ParticleEffect particle, int count) {
        world.spawnParticles(particle, at.getX(), at.getBodyY(0.5), at.getZ(), count, 0.6, 0.6, 0.6, 0.05);
    }

    private static void sound(ServerPlayerEntity player, net.minecraft.sound.SoundEvent sound, float pitch) {
        player.getServerWorld().playSound(null, player.getBlockPos(), sound, SoundCategory.PLAYERS, 0.9F, pitch);
    }

    private static boolean noTarget(ServerPlayerEntity player) {
        return fail(player, "message.verden_world.ability.no_target");
    }

    private static boolean fail(ServerPlayerEntity player, String key) {
        player.sendMessage(Text.translatable(key), true);
        return false;
    }
}
