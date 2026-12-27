package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.MedievalContent;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.CharacterAttributePolicy;
import io.github.lukvi.verdenworld.core.CharacterProgress;
import io.github.lukvi.verdenworld.core.DiceRollPolicy;
import io.github.lukvi.verdenworld.core.SpellMastery;
import io.github.lukvi.verdenworld.core.SpellMesh;
import io.github.lukvi.verdenworld.entity.VerdenSummonEntity;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Executa no servidor as habilidades de classe ("art:tipo:escola:variante").
 * Números de dano, duração e alcance são adaptações de gameplay; quando o Tomo traz dados, eles valem.
 */
public final class ClassArts {
    private record Imbue(String kind, long until) { }

    private record Mark(ServerWorld world, Vec3d pos) { }

    private record Placed(ServerWorld world, BlockPos pos) { }

    private static final Map<UUID, Imbue> IMBUES = new HashMap<>();
    private static final Map<UUID, Long> SECOND_CHANCE = new HashMap<>();
    private static final Map<UUID, Long> FLIGHT = new HashMap<>();
    private static final Map<UUID, Mark> MARKS = new HashMap<>();
    private static final Set<Placed> WALLS = new HashSet<>();
    private static final List<VerdenSummonEntity> SUMMONS = new ArrayList<>();
    private static final Set<UUID> ROBBED = new HashSet<>();

    private ClassArts() { }

    public static void register() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (player instanceof ServerPlayerEntity attacker && entity instanceof LivingEntity target)
                onStrike(attacker, target);
            return ActionResult.PASS;
        });
        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
            Long until = SECOND_CHANCE.get(entity.getUuid());
            if (until == null || until < entity.getWorld().getTime()) return true;
            SECOND_CHANCE.remove(entity.getUuid());
            entity.setHealth(entity.getMaxHealth() * 0.5F);
            entity.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 100, 1));
            if (entity.getWorld() instanceof ServerWorld world) {
                MagicVfx.burst(world, entity.getPos().add(0, 1, 0), "light", 60, 0.8);
                MagicVfx.sound(world, entity.getPos(), "light", 1.6F);
            }
            return false;
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> land(handler.player));
        ServerLifecycleEvents.SERVER_STOPPING.register(ClassArts::cleanUp);
    }

    private static void cleanUp(MinecraftServer server) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) land(player);
        for (Placed placed : WALLS) removeWall(placed);
        WALLS.clear();
        SUMMONS.clear();
        IMBUES.clear();
        SECOND_CHANCE.clear();
        MARKS.clear();
        ROBBED.clear();
    }

    /** Devolve falso quando nada aconteceu, para não cobrar Aura nem recarga. */
    static boolean perform(ServerPlayerEntity player, String effect, String description) {
        String[] parts = effect.split(":");
        if (parts.length < 4) return false;
        String kind = parts[1];
        String school = parts[2];
        String arg = parts[3];
        ServerWorld world = player.getServerWorld();
        Vec3d here = player.getPos();
        switch (kind) {
            case "bolt" -> {
                LivingEntity target = aimed(player, 24.0);
                float damage = damage(player, description, 6.0F);
                shootFan(player, school, target, struck -> {
                    if (!hit(player, struck, school, damage)) return;
                    if (arg.equals("stun")) stun(world, struck, 40);
                    if (arg.equals("root")) root(world, struck, 80);
                    if (arg.equals("push")) shove(struck, player.getPos(), 1.4);
                });
            }
            case "barrage" -> {
                List<LivingEntity> targets = hostiles(player, player.getPos(), 16.0);
                LivingEntity first = aimed(player, 20.0);
                if (first != null) {
                    targets.remove(first);
                    targets.add(0, first);
                }
                int count = parse(arg, 3);
                float damage = damage(player, description, 4.0F);
                MagicVfx.during(count * 4, age -> {
                    if (age % 4 != 0 || !player.isAlive()) return;
                    int shot = age / 4;
                    LivingEntity target = targets.isEmpty() ? null : targets.get(shot % targets.size());
                    if (target != null && !target.isAlive()) target = null;
                    // Sem alvo, o leque se abre à frente.
                    float spread = (shot - (count - 1) / 2.0F) * 0.12F;
                    Vec3d way = target != null ? center(target).subtract(player.getEyePos())
                            : player.getRotationVec(1.0F).rotateY(spread);
                    MagicVfx.launch(world, player, way, arg.equals("8") ? "sound" : "card", school, target,
                            other -> other instanceof Monster, (struck, at) -> {
                                if (struck == null) return;
                                struck.timeUntilRegen = 0;
                                hit(player, struck, school, damage);
                            });
                });
            }
            case "nova" -> {
                float damage = damage(player, description, 7.0F);
                double reach = 6.0 * SpellMastery.reach(CastContext.level);
                MagicVfx.shockwave(world, here, school, reach);
                MagicVfx.construct(world, here, "spikes", school, 2.6F, 24);
                for (LivingEntity target : hostiles(player, here, reach)) {
                    if (hit(player, target, school, damage)) shove(target, here, 0.8);
                }
            }
            case "tempest" -> {
                Vec3d spot = aimedSpot(player, 20.0);
                float damage = damage(player, description, 3.0F);
                MagicVfx.rain(world, spot, school, 4.0, 80);
                MagicVfx.during(80, age -> {
                    if (age % 20 != 0) return;
                    for (LivingEntity target : hostiles(player, spot, 4.0)) {
                        if (hit(player, target, school, damage) && school.equals("frost"))
                            status(target, StatusEffects.SLOWNESS, 60, 1);
                    }
                });
            }
            case "drain" -> {
                float damage = damage(player, description, 6.0F);
                shoot(player, school, player.getRotationVec(1.0F), aimed(player, 24.0), struck -> {
                    float before = struck.getHealth();
                    if (!hit(player, struck, school, damage)) return;
                    player.heal(Math.max(0.0F, before - struck.getHealth()));
                    MagicVfx.siphon(world, struck, player, school);
                });
            }
            case "cleave" -> {
                List<LivingEntity> targets = hostiles(player, here, 4.0);
                Vec3d look = player.getRotationVec(1.0F);
                targets.removeIf(target -> look.dotProduct(target.getPos().subtract(here).normalize()) < 0.2);
                player.swingHand(net.minecraft.util.Hand.MAIN_HAND, true);
                MagicVfx.slash(world, player, school);
                float damage = damage(player, description, arg.equals("heavy") ? 11.0F : 7.0F);
                for (LivingEntity target : targets) {
                    if (!hit(player, target, school, damage)) continue;
                    shove(target, here, arg.equals("heavy") ? 1.3 : 0.5);
                    MagicVfx.burst(world, center(target), "steel", 14, 0.4);
                }
            }
            case "flurry" -> {
                LivingEntity target = aimed(player, 5.0);
                float damage = damage(player, description, 3.0F);
                MagicVfx.during(20, age -> {
                    if (age % 4 != 0 || !player.isAlive()) return;
                    player.swingHand(net.minecraft.util.Hand.MAIN_HAND, true);
                    MagicVfx.slash(world, player, school);
                    if (target == null || !target.isAlive()) return;
                    target.timeUntilRegen = 0;
                    hit(player, target, school, damage);
                    MagicVfx.burst(world, center(target), school, 10, 0.3);
                });
            }
            case "breath" -> {
                Vec3d look = player.getRotationVec(1.0F);
                float damage = damage(player, description, 4.0F);
                MagicVfx.during(16, age -> {
                    double reach = 1.0 + age % 8;
                    Vec3d at = player.getEyePos().add(look.multiply(reach)).add(0, -0.3, 0);
                    MagicVfx.burst(world, at, school, 12, 0.12 * reach);
                });
                for (LivingEntity target : hostiles(player, here, 7.0)) {
                    if (look.dotProduct(target.getPos().subtract(here).normalize()) < 0.6) continue;
                    if (hit(player, target, school, damage)) target.setOnFireFor(4);
                }
            }
            case "stunburst", "blind", "curse", "root", "fear", "dance" -> {
                if (kind.equals("root") && arg.equals("single")) {
                    shoot(player, school, player.getRotationVec(1.0F), aimed(player, 20.0), struck -> {
                        MagicVfx.construct(world, struck.getPos(), "cage", school, 1.1F, 160);
                        root(world, struck, 160);
                    });
                    break;
                }
                double reach = 7.0 * SpellMastery.reach(CastContext.level);
                MagicVfx.shockwave(world, here, school, reach);
                for (LivingEntity target : hostiles(player, here, reach)) {
                    MagicVfx.burst(world, center(target), school, 14, 0.4);
                    if (kind.equals("root")) MagicVfx.construct(world, target.getPos(), "cage", school,
                            Math.max(0.8F, target.getWidth() * 1.4F), 100);
                    else MagicVfx.construct(world, target.getPos(), "spikes", school, 0.8F, 30);
                    switch (kind) {
                        case "stunburst" -> stun(world, target, 60);
                        case "blind" -> {
                            status(target, StatusEffects.BLINDNESS, 160, 0);
                            calm(target);
                        }
                        case "curse" -> {
                            status(target, StatusEffects.POISON, 160, 1);
                            status(target, StatusEffects.WEAKNESS, 160, 0);
                        }
                        case "root" -> root(world, target, 100);
                        case "fear" -> flee(world, player, target, 100);
                        default -> dance(world, target, 80);
                    }
                }
            }
            case "charm" -> shoot(player, school, player.getRotationVec(1.0F), aimed(player, 20.0), struck -> {
                if (!(struck instanceof MobEntity mob)) return;
                List<LivingEntity> others = hostiles(player, struck.getPos(), 12.0);
                others.remove(struck);
                MagicVfx.construct(world, mob.getPos(), "circle", school, 1.0F, 200).follow(mob);
                MagicVfx.during(200, age -> {
                    if (!mob.isAlive()) return;
                    others.removeIf(other -> !other.isAlive());
                    mob.setTarget(others.isEmpty() ? null : others.get(0));
                    if (age % 10 == 0) MagicVfx.aura(world, mob, school);
                });
            });
            case "swap" -> shoot(player, school, player.getRotationVec(1.0F), aimed(player, 20.0), struck -> {
                if (!player.isAlive()) return;
                Vec3d from = player.getPos();
                Vec3d there = struck.getPos();
                struck.requestTeleport(from.x, from.y, from.z);
                player.requestTeleport(there.x, there.y, there.z);
                MagicVfx.burst(world, from.add(0, 1, 0), school, 30, 0.5);
                MagicVfx.burst(world, there.add(0, 1, 0), school, 30, 0.5);
            });
            case "push" -> {
                MagicVfx.shockwave(world, here, school, 5.0);
                float damage = damage(player, description, 4.0F);
                for (LivingEntity target : hostiles(player, here, 5.0)) {
                    hit(player, target, school, damage);
                    shove(target, here, arg.equals("strong") ? 2.0 : 1.0);
                }
            }
            case "summon" -> summon(player, school, arg);
            case "heal" -> {
                List<LivingEntity> allies = allies(player, 8.0);
                float amount = arg.equals("full") ? 1000.0F : 7.0F;
                allies.removeIf(ally -> ally.getHealth() >= ally.getMaxHealth());
                if (allies.isEmpty()) allies = new ArrayList<>(List.of(player));
                if (!arg.equals("group")) {
                    LivingEntity aimed = aimedAlly(player, 10.0);
                    LivingEntity chosen = aimed != null && allies.contains(aimed) ? aimed : allies.get(0);
                    allies = List.of(chosen);
                }
                for (LivingEntity ally : allies) {
                    ally.heal(amount);
                    MagicVfx.dome(ally, school, 20);
                    MagicVfx.burst(world, center(ally), school, 16, 0.5);
                }
                if (arg.equals("group")) MagicVfx.shockwave(world, here, school, 8.0);
            }
            case "cleanse" -> {
                for (LivingEntity ally : allies(player, 8.0)) {
                    cleanse(ally);
                    MagicVfx.dome(ally, school, 30);
                }
                if (arg.equals("immune")) MagicVfx.during(600, age -> {
                    if (age % 10 == 0 && player.isAlive()) cleanse(player);
                });
                MagicVfx.shockwave(world, here, school, 5.0);
            }
            case "ward" -> ward(player, school, arg);
            case "brace" -> {
                status(player, StatusEffects.RESISTANCE, 300, 1);
                if (arg.equals("lifesteal")) {
                    IMBUES.put(player.getUuid(), new Imbue("lifesteal", world.getTime() + 300));
                    status(player, StatusEffects.STRENGTH, 300, 0);
                } else {
                    status(player, StatusEffects.SLOWNESS, 300, 1);
                }
                MagicVfx.dome(player, school, 300);
            }
            case "imbue" -> {
                IMBUES.put(player.getUuid(), new Imbue(arg, world.getTime() + 400));
                status(player, StatusEffects.STRENGTH, 400, arg.equals("fatal") ? 2 : 0);
                if (arg.equals("focus")) status(player, StatusEffects.HASTE, 400, 1);
                MagicVfx.dome(player, school, 40);
                MagicVfx.during(400, age -> {
                    if (age % 8 == 0 && player.isAlive()) MagicVfx.aura(world, player, school);
                });
            }
            case "form" -> form(player, school, arg);
            case "speed" -> {
                int amplifier = arg.equals("extreme") ? 3 : arg.equals("mount") ? 1 : 2;
                status(player, StatusEffects.SPEED, 300, amplifier);
                if (arg.equals("mount")) status(player, StatusEffects.RESISTANCE, 300, 0);
                MagicVfx.during(300, age -> {
                    if (age % 4 == 0 && player.isAlive()) MagicVfx.burst(world, player.getPos(), school, 2, 0.2);
                });
            }
            case "stealth" -> {
                status(player, StatusEffects.INVISIBILITY, 200, 0);
                status(player, StatusEffects.SPEED, 200, 0);
                for (LivingEntity target : hostiles(player, here, 16.0)) calm(target);
            }
            case "invis" -> {
                status(player, StatusEffects.INVISIBILITY, 600, 0);
                for (LivingEntity target : hostiles(player, here, 16.0)) calm(target);
                MagicVfx.burst(world, center(player), school, 40, 0.6);
            }
            case "leap" -> {
                Vec3d look = player.getRotationVec(1.0F);
                player.setVelocity(look.x * 1.3, Math.max(0.55, look.y * 0.9 + 0.35), look.z * 1.3);
                player.velocityModified = true;
                status(player, StatusEffects.SLOW_FALLING, 80, 0);
                if (arg.equals("water")) {
                    status(player, StatusEffects.DOLPHINS_GRACE, 400, 0);
                    status(player, StatusEffects.WATER_BREATHING, 400, 0);
                }
                MagicVfx.shockwave(world, here, school, 2.5);
            }
            case "flight" -> {
                if (player.isCreative()) return nothing(player, "message.verden_world.art.already_flying");
                long until = world.getTime() + 300;
                FLIGHT.put(player.getUuid(), until);
                player.getAbilities().allowFlying = true;
                player.sendAbilitiesUpdate();
                MagicVfx.during(301, age -> {
                    if (!Long.valueOf(until).equals(FLIGHT.get(player.getUuid()))) return;
                    if (age % 3 == 0) MagicVfx.aura(player.getServerWorld(), player, school);
                    if (age == 240) player.sendMessage(Text.translatable("message.verden_world.art.flight_ending"), true);
                    if (age == 300) land(player);
                });
            }
            case "blink" -> {
                MagicVfx.burst(world, center(player), school, 30, 0.5);
                if (!AbilityService.blinkForward(player, world, 20.0)) return false;
                MagicVfx.burst(world, center(player), school, 30, 0.5);
            }
            case "recall" -> {
                Mark mark = MARKS.remove(player.getUuid());
                if (mark == null || mark.world() != world) {
                    MARKS.put(player.getUuid(), new Mark(world, here));
                    MagicVfx.shockwave(world, here, school, 2.0);
                    player.sendMessage(Text.translatable("message.verden_world.art.marked"), true);
                } else {
                    MagicVfx.burst(world, center(player), school, 40, 0.6);
                    player.requestTeleport(mark.pos().x, mark.pos().y, mark.pos().z);
                    MagicVfx.burst(world, mark.pos().add(0, 1, 0), school, 40, 0.6);
                }
            }
            case "vision" -> {
                status(player, StatusEffects.NIGHT_VISION, 1200, 0);
                double radius = arg.equals("far") ? 48.0 : 24.0;
                for (LivingEntity target : hostiles(player, here, radius))
                    status(target, StatusEffects.GLOWING, 300, 0);
                MagicVfx.shockwave(world, here, school, 8.0);
            }
            case "revive" -> {
                List<LivingEntity> saved = arg.equals("group") ? allies(player, 10.0) : List.of(player);
                for (LivingEntity ally : saved) {
                    SECOND_CHANCE.put(ally.getUuid(), ally.getWorld().getTime() + 2400);
                    ally.heal(6.0F);
                    MagicVfx.dome(ally, school, 60);
                }
                player.sendMessage(Text.translatable("message.verden_world.art.second_chance", 120), true);
            }
            case "sacrifice" -> {
                if (player.getHealth() <= 8.0F) return nothing(player, "message.verden_world.art.too_weak");
                player.damage(player.getDamageSources().magic(), 6.0F);
                if (arg.equals("ally")) {
                    for (LivingEntity ally : allies(player, 8.0)) if (ally != player) ally.heal(12.0F);
                } else {
                    PlayerProgressState state = PlayerProgressState.get(world);
                    state.restoreAura(player.getUuid(), 40, state.maxAura(
                            CharacterAttributePolicy.spiritMaximumAuraBonus(state.characterProgress(player.getUuid())
                                    .attribute(CharacterProgress.Attribute.SPIRIT))));
                }
                MagicVfx.shockwave(world, here, school, 4.0);
            }
            case "meal" -> {
                if (!player.getHungerManager().isNotFull()) return nothing(player, "message.verden_world.art.full");
                player.getHungerManager().add(arg.equals("fast") ? 20 : 10, 0.6F);
                if (arg.equals("fast")) status(player, StatusEffects.REGENERATION, 200, 0);
                MagicVfx.dome(player, school, 30);
            }
            case "drink" -> {
                status(player, StatusEffects.STRENGTH, 600, 1);
                status(player, StatusEffects.RESISTANCE, 600, 0);
                status(player, StatusEffects.NAUSEA, 140, 0);
            }
            case "pickpocket" -> {
                LivingEntity target = aimed(player, 4.0);
                if (target == null) {
                    MagicVfx.slash(world, player, school);
                    return true;
                }
                if (!ROBBED.add(target.getUuid())) return nothing(player, "message.verden_world.art.robbed");
                player.giveItemStack(new ItemStack(VerdenWorldMod.MONTER, 1 + player.getRandom().nextInt(3)));
                MagicVfx.burst(world, center(target), school, 12, 0.3);
            }
            case "coin" -> {
                player.giveItemStack(new ItemStack(VerdenWorldMod.MONTER, 1 + player.getRandom().nextInt(3)));
                MagicVfx.burst(world, center(player), school, 30, 0.6);
            }
            case "treasure" -> {
                List<Vec3d> found = new ArrayList<>();
                for (BlockPos pos : BlockPos.iterateOutwards(player.getBlockPos(), 16, 8, 16)) {
                    if (world.getBlockEntity(pos) instanceof LootableContainerBlockEntity)
                        found.add(Vec3d.ofCenter(pos));
                    if (found.size() >= 12) break;
                }
                if (found.isEmpty()) return nothing(player, "message.verden_world.art.no_treasure");
                MagicVfx.during(200, age -> {
                    if (age % 6 != 0) return;
                    for (Vec3d chest : found)
                        for (int step = 0; step < 4; step++)
                            MagicVfx.burst(world, chest.add(0, 0.8 + step * 0.6, 0), school, 2, 0.05);
                });
                player.sendMessage(Text.translatable("message.verden_world.art.treasure", found.size()), true);
            }
            case "unlock" -> {
                BlockHitResult sight = sight(player, 6.0);
                var block = world.getBlockState(sight.getBlockPos());
                if (sight.getType() == HitResult.Type.BLOCK && block.getBlock() instanceof DoorBlock door
                        && player.canModifyAt(world, sight.getBlockPos())) {
                    door.setOpen(player, world, block, sight.getBlockPos(), !door.isOpen(block));
                    MagicVfx.burst(world, sight.getPos(), school, 16, 0.3);
                } else {
                    LivingEntity target = aimed(player, 6.0);
                    if (target == null) {
                        MagicVfx.burst(world, sight.getPos(), school, 16, 0.3);
                        return true;
                    }
                    status(target, StatusEffects.WEAKNESS, 200, 2);
                    MagicVfx.burst(world, center(target), school, 20, 0.4);
                }
            }
            case "wall" -> {
                if (!wall(player, world, school)) return nothing(player, "message.verden_world.ability.no_space");
            }
            case "trap" -> {
                Vec3d spot = aimedSpot(player, 10.0);
                float damage = damage(player, description, 6.0F);
                boolean[] sprung = {false};
                MagicVfx.construct(world, spot, "circle", school, 1.4F, 600);
                MagicVfx.during(600, age -> {
                    if (sprung[0]) return;
                    if (age % 20 == 0) MagicVfx.burst(world, spot.add(0, 0.1, 0), school, 4, 0.3);
                    if (age % 5 != 0) return;
                    for (LivingEntity target : hostiles(player, spot, 1.8)) {
                        sprung[0] = true;
                        hit(player, target, school, damage);
                        root(world, target, 100);
                        MagicVfx.shockwave(world, spot, school, 2.0);
                        MagicVfx.construct(world, spot, "spikes", school, 1.0F, 30);
                        break;
                    }
                });
            }
            case "totem" -> totem(player, world, school, arg, damage(player, description, 4.0F));
            default -> {
                return nothing(player, "message.verden_world.ability.not_playable");
            }
        }
        return true;
    }

    private static void ward(ServerPlayerEntity player, String school, String arg) {
        ServerWorld world = player.getServerWorld();
        long now = PlayerProgressState.persistentWorldTime(world);
        PlayerProgressState state = PlayerProgressState.get(world);
        int ticks = 400;
        switch (arg) {
            case "iceblock" -> {
                ticks = 100;
                state.applyAbilityInvulnerability(player.getUuid(), now + ticks);
                status(player, StatusEffects.SLOWNESS, ticks, 9);
                status(player, StatusEffects.REGENERATION, ticks, 1);
            }
            case "dome" -> {
                state.applyCombatShield(player.getUuid(), 8, now + ticks);
                for (LivingEntity ally : allies(player, 6.0)) status(ally, StatusEffects.RESISTANCE, ticks, 1);
            }
            case "heal" -> {
                state.applyCombatShield(player.getUuid(), 4, now + ticks);
                status(player, StatusEffects.REGENERATION, 200, 1);
            }
            case "dodge" -> {
                state.applyCombatShield(player.getUuid(), 2, now + ticks);
                status(player, StatusEffects.SPEED, ticks, 1);
            }
            case "element" -> {
                state.applyCombatShield(player.getUuid(), 3, now + ticks);
                status(player, StatusEffects.FIRE_RESISTANCE, ticks, 0);
                status(player, StatusEffects.WATER_BREATHING, ticks, 0);
            }
            case "blood" -> {
                state.applyCombatShield(player.getUuid(), 3, now + ticks);
                status(player, StatusEffects.FIRE_RESISTANCE, ticks, 0);
                MagicVfx.during(ticks, age -> {
                    if (age % 20 != 0) return;
                    for (LivingEntity target : hostiles(player, player.getPos(), 3.0)) target.setOnFireFor(2);
                });
            }
            default -> {
                state.applyCombatShield(player.getUuid(), 4, now + ticks);
                status(player, StatusEffects.RESISTANCE, 200, 0);
                MagicVfx.during(ticks, age -> {
                    if (age % 20 != 0) return;
                    for (LivingEntity target : hostiles(player, player.getPos(), 2.5))
                        shove(target, player.getPos(), 0.9);
                });
            }
        }
        MagicVfx.dome(player, school, ticks);
    }

    private static void form(ServerPlayerEntity player, String school, String arg) {
        int ticks = 600;
        switch (arg) {
            case "bear" -> {
                status(player, StatusEffects.STRENGTH, ticks, 1);
                status(player, StatusEffects.RESISTANCE, ticks, 1);
                status(player, StatusEffects.ABSORPTION, ticks, 2);
            }
            case "panther" -> {
                status(player, StatusEffects.SPEED, ticks, 2);
                status(player, StatusEffects.JUMP_BOOST, ticks, 1);
                status(player, StatusEffects.STRENGTH, ticks, 0);
                status(player, StatusEffects.NIGHT_VISION, ticks, 0);
            }
            case "holy" -> {
                status(player, StatusEffects.STRENGTH, ticks, 0);
                status(player, StatusEffects.REGENERATION, ticks, 0);
                status(player, StatusEffects.ABSORPTION, ticks, 1);
                status(player, StatusEffects.GLOWING, ticks, 0);
            }
            case "brutal" -> {
                status(player, StatusEffects.STRENGTH, ticks, 2);
                status(player, StatusEffects.SPEED, ticks, 0);
                status(player, StatusEffects.HASTE, ticks, 1);
            }
            default -> {
                status(player, StatusEffects.INVISIBILITY, ticks, 0);
                status(player, StatusEffects.SPEED, ticks, 1);
                status(player, StatusEffects.SLOW_FALLING, ticks, 0);
            }
        }
        ServerWorld world = player.getServerWorld();
        MagicVfx.shockwave(world, player.getPos(), school, 3.0);
        MagicVfx.during(ticks, age -> {
            if (age % 5 == 0 && player.isAlive()) MagicVfx.aura(player.getServerWorld(), player, school);
        });
    }

    private static void totem(ServerPlayerEntity player, ServerWorld world, String school, String arg, float damage) {
        Vec3d spot = arg.equals("book") ? player.getPos() : aimedSpot(player, 8.0);
        if (!arg.equals("book")) MagicVfx.construct(world, spot, "totem", school, 1.0F, 200);
        MagicVfx.during(200, age -> {
            Vec3d base = arg.equals("book") ? player.getPos().add(0.8, 1.6, 0.8) : spot;
            if (age % 4 == 0) {
                for (int step = 0; step < 4; step++)
                    MagicVfx.burst(world, base.add(0, step * 0.35, 0), school, 2, 0.08);
            }
            if (age % 20 != 0) return;
            if (arg.equals("heal")) {
                for (LivingEntity ally : allies(player, 24.0))
                    if (ally.getPos().distanceTo(spot) <= 6.0) ally.heal(2.0F);
                MagicVfx.shockwave(world, spot, school, 6.0);
                return;
            }
            for (LivingEntity target : hostiles(player, base, 9.0)) {
                MagicVfx.travel(world, base.add(0, 1.0, 0), center(target), school, () -> {
                    if (hit(player, target, school, damage) && school.equals("fire")) target.setOnFireFor(3);
                });
                break;
            }
        });
    }

    private static boolean wall(ServerPlayerEntity player, ServerWorld world, String school) {
        Direction facing = player.getHorizontalFacing();
        Direction side = facing.rotateYClockwise();
        BlockPos base = player.getBlockPos().offset(facing, 2);
        List<Placed> raised = new ArrayList<>();
        for (int across = -2; across <= 2; across++) {
            for (int up = 0; up < 3; up++) {
                BlockPos pos = base.offset(side, across).up(up);
                if (!world.getBlockState(pos).isReplaceable() || !world.getFluidState(pos).isEmpty()
                        || !player.canModifyAt(world, pos)) continue;
                world.setBlockState(pos, Blocks.COBBLESTONE.getDefaultState());
                raised.add(new Placed(world, pos));
                MagicVfx.burst(world, Vec3d.ofCenter(pos), school, 3, 0.4);
            }
        }
        if (raised.isEmpty()) return false;
        WALLS.addAll(raised);
        MagicVfx.sound(world, Vec3d.ofCenter(base), school, 0.6F);
        MagicVfx.during(301, age -> {
            if (age != 300) return;
            for (Placed placed : raised) if (WALLS.remove(placed)) removeWall(placed);
        });
        return true;
    }

    private static void removeWall(Placed placed) {
        if (placed.world().getBlockState(placed.pos()).isOf(Blocks.COBBLESTONE))
            placed.world().removeBlock(placed.pos(), false);
    }

    private static void summon(ServerPlayerEntity player, String school, String arg) {
        ServerWorld world = player.getServerWorld();
        EntityType<VerdenSummonEntity> type = switch (arg) {
            case "wolf" -> MedievalContent.SUMMON_WOLF;
            case "demon", "demon3" -> MedievalContent.SUMMON_DEMON;
            case "succubus" -> MedievalContent.SUMMON_SUCCUBUS;
            case "bones" -> MedievalContent.SUMMON_BONES;
            case "troll" -> MedievalContent.SUMMON_TROLL;
            case "titan" -> MedievalContent.SUMMON_TITAN;
            case "icegolem" -> MedievalContent.SUMMON_ICEGOLEM;
            case "magma", "magma2" -> MedievalContent.SUMMON_MAGMA;
            case "golemites" -> MedievalContent.SUMMON_GOLEMITE;
            case "spectre", "spectre1" -> MedievalContent.SUMMON_SPECTRE;
            case "illusion" -> MedievalContent.SUMMON_ILLUSION;
            default -> MedievalContent.SUMMON_GOLEM;
        };
        int count = switch (arg) {
            case "golemites" -> 4;
            case "demon3", "bones" -> 3;
            case "magma2", "wolf", "illusion" -> 2;
            default -> 1;
        };
        // Cada conjurador mantém no máximo seis criaturas; as mais antigas se desfazem.
        SUMMONS.removeIf(summon -> summon.isRemoved() || !summon.isAlive());
        List<VerdenSummonEntity> mine = new ArrayList<>(SUMMONS.stream()
                .filter(summon -> player.getUuid().equals(summon.employer())).toList());
        while (mine.size() + count > 6 && !mine.isEmpty()) {
            VerdenSummonEntity oldest = mine.remove(0);
            oldest.discard();
            SUMMONS.remove(oldest);
        }
        for (int i = 0; i < count; i++) {
            VerdenSummonEntity summon = type.create(world);
            if (summon == null) continue;
            double angle = Math.toRadians(player.getYaw()) + (i - (count - 1) / 2.0) * 0.9;
            Vec3d at = player.getPos().add(-Math.sin(angle) * 2.0, 0, Math.cos(angle) * 2.0);
            summon.refreshPositionAndAngles(at.x, at.y, at.z, player.getYaw(), 0.0F);
            if (!world.isSpaceEmpty(summon)) summon.refreshPositionAndAngles(player.getX(), player.getY(),
                    player.getZ(), player.getYaw(), 0.0F);
            summon.summonedBy(player, arg.equals("titan") ? 900 : 1200, school);
            summon.setPersistent();
            summon.setCustomName(Text.translatable(type.getTranslationKey()));
            world.spawnEntity(summon);
            SUMMONS.add(summon);
            MagicVfx.shockwave(world, summon.getPos(), school, 1.6);
            MagicVfx.burst(world, center(summon), school, 30, 0.6);
        }
    }

    private static void onStrike(ServerPlayerEntity player, LivingEntity target) {
        Imbue imbue = IMBUES.get(player.getUuid());
        if (imbue == null) return;
        ServerWorld world = player.getServerWorld();
        if (imbue.until() < world.getTime()) {
            IMBUES.remove(player.getUuid());
            return;
        }
        if (player.getAttackCooldownProgress(0.5F) < 0.8F || !(target instanceof Monster)) return;
        switch (imbue.kind()) {
            case "poison" -> status(target, StatusEffects.POISON, 80, 1);
            case "fatal" -> status(target, StatusEffects.WITHER, 60, 1);
            case "lifesteal" -> player.heal(2.0F);
            default -> status(target, StatusEffects.GLOWING, 80, 0);
        }
        MagicVfx.burst(world, center(target), imbue.kind().equals("poison") ? "nature" : "blood", 10, 0.3);
    }

    private static void land(ServerPlayerEntity player) {
        if (FLIGHT.remove(player.getUuid()) == null || player.isCreative() || player.isSpectator()) return;
        player.getAbilities().allowFlying = false;
        player.getAbilities().flying = false;
        player.sendAbilitiesUpdate();
        status(player, StatusEffects.SLOW_FALLING, 200, 0);
    }

    private static void shoot(ServerPlayerEntity player, String school, Vec3d way, LivingEntity homing,
                              Consumer<LivingEntity> onHit) {
        MagicVfx.launch(player.getServerWorld(), player, way, SpellMesh.projectile(school), school, homing,
                other -> other instanceof Monster, (struck, at) -> {
                    if (struck != null && player.isAlive()) onHit.accept(struck);
                });
    }

    /** No nível máximo o projétil sai em leque de três. */
    private static void shootFan(ServerPlayerEntity player, String school, LivingEntity homing,
                                 Consumer<LivingEntity> onHit) {
        shoot(player, school, player.getRotationVec(1.0F), homing, onHit);
        if (CastContext.level < 3) return;
        for (float turn : new float[] {-0.22F, 0.22F})
            shoot(player, school, player.getRotationVec(1.0F).rotateY(turn), null, onHit);
    }

    private static boolean hit(ServerPlayerEntity player, LivingEntity target, String school, float damage) {
        if (!target.isAlive()) return false;
        String element = switch (school) {
            case "fire" -> "fireball";
            case "frost" -> "gelo";
            case "light" -> "light_ray";
            case "sound" -> "sonic_note";
            default -> school;
        };
        return CombatReactionService.strike(player, target, element, damage);
    }

    private static float damage(ServerPlayerEntity player, String description, float fallback) {
        var expression = DiceRollPolicy.parseFirst(description);
        float base = fallback;
        if (expression.isPresent()) {
            var dice = expression.get();
            base = DiceRollPolicy.roll(dice, sides -> player.getRandom().nextInt(sides) + 1);
        }
        return CharacterAttributePolicy.scaleMagicDamage(Math.round(base * CastContext.power),
                PlayerProgressState.get(player.getServerWorld()).characterProgress(player.getUuid())
                        .attribute(CharacterProgress.Attribute.INTELLIGENCE));
    }

    private static void status(LivingEntity entity, RegistryEntry<StatusEffect> effect, int ticks, int amplifier) {
        entity.addStatusEffect(new StatusEffectInstance(effect, ticks, amplifier));
    }

    private static void cleanse(LivingEntity entity) {
        for (StatusEffectInstance instance : List.copyOf(entity.getStatusEffects()))
            if (!instance.getEffectType().value().isBeneficial()) entity.removeStatusEffect(instance.getEffectType());
        entity.extinguish();
    }

    private static void calm(LivingEntity entity) {
        if (entity instanceof MobEntity mob) {
            mob.setTarget(null);
            mob.getNavigation().stop();
        }
    }

    private static void stun(ServerWorld world, LivingEntity target, int ticks) {
        status(target, StatusEffects.SLOWNESS, ticks, 9);
        status(target, StatusEffects.WEAKNESS, ticks, 4);
        MagicVfx.during(ticks, age -> {
            if (!target.isAlive()) return;
            calm(target);
            if (age % 8 == 0) MagicVfx.burst(world, target.getPos().add(0, target.getHeight() + 0.3, 0), "light", 3, 0.2);
        });
    }

    private static void root(ServerWorld world, LivingEntity target, int ticks) {
        status(target, StatusEffects.SLOWNESS, ticks, 9);
        MagicVfx.during(ticks, age -> {
            if (!target.isAlive()) return;
            target.setVelocity(0.0, Math.min(0.0, target.getVelocity().y), 0.0);
            if (age % 6 == 0) MagicVfx.burst(world, target.getPos().add(0, 0.2, 0), "nature", 5, 0.3);
        });
    }

    private static void flee(ServerWorld world, ServerPlayerEntity player, LivingEntity target, int ticks) {
        if (!(target instanceof MobEntity mob)) return;
        MagicVfx.during(ticks, age -> {
            if (!mob.isAlive() || age % 10 != 0) return;
            mob.setTarget(null);
            Vec3d away = mob.getPos().subtract(player.getPos()).normalize().multiply(8.0).add(mob.getPos());
            mob.getNavigation().startMovingTo(away.x, away.y, away.z, 1.35);
            MagicVfx.aura(world, mob, "shadow");
        });
    }

    private static void dance(ServerWorld world, LivingEntity target, int ticks) {
        MagicVfx.during(ticks, age -> {
            if (!target.isAlive()) return;
            calm(target);
            target.setYaw(target.getYaw() + 24.0F);
            target.setBodyYaw(target.getYaw());
            if (age % 10 == 0 && target.isOnGround()) {
                target.setVelocity(0.0, 0.32, 0.0);
                target.velocityModified = true;
                MagicVfx.burst(world, target.getPos().add(0, target.getHeight(), 0), "sound", 3, 0.3);
            }
        });
    }

    private static void shove(LivingEntity target, Vec3d from, double strength) {
        target.takeKnockback(strength, from.x - target.getX(), from.z - target.getZ());
        target.velocityModified = true;
    }

    private static Vec3d center(LivingEntity entity) {
        return entity.getPos().add(0, entity.getHeight() * 0.55, 0);
    }

    private static List<LivingEntity> hostiles(ServerPlayerEntity player, Vec3d at, double radius) {
        var box = net.minecraft.util.math.Box.of(at, radius * 2, radius * 2, radius * 2);
        return new ArrayList<>(player.getServerWorld().getEntitiesByClass(LivingEntity.class, box,
                entity -> entity instanceof Monster && entity.isAlive() && entity.getPos().distanceTo(at) <= radius + 0.5));
    }

    /** Quem conjurou, os companheiros de time e as próprias invocações. */
    private static List<LivingEntity> allies(ServerPlayerEntity player, double radius) {
        return new ArrayList<>(player.getServerWorld().getEntitiesByClass(LivingEntity.class,
                player.getBoundingBox().expand(radius),
                entity -> entity.isAlive() && (entity == player || player.isTeammate(entity)
                        || entity instanceof VerdenSummonEntity summon
                        && player.getUuid().equals(summon.employer()))));
    }

    private static LivingEntity aimed(ServerPlayerEntity player, double range) {
        return AbilityService.findTarget(player, range, false);
    }

    private static LivingEntity aimedAlly(ServerPlayerEntity player, double range) {
        return AbilityService.findTarget(player, range, true);
    }

    private static BlockHitResult sight(ServerPlayerEntity player, double range) {
        Vec3d start = player.getEyePos();
        return player.getWorld().raycast(new net.minecraft.world.RaycastContext(start,
                start.add(player.getRotationVec(1.0F).multiply(range)),
                net.minecraft.world.RaycastContext.ShapeType.OUTLINE,
                net.minecraft.world.RaycastContext.FluidHandling.NONE, player));
    }

    private static Vec3d aimedSpot(ServerPlayerEntity player, double range) {
        LivingEntity target = aimed(player, range);
        if (target != null) return target.getPos();
        return sight(player, range).getPos();
    }

    private static int parse(String value, int fallback) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static boolean noTarget(ServerPlayerEntity player) {
        return nothing(player, "message.verden_world.ability.no_target");
    }

    private static boolean nothing(ServerPlayerEntity player, String key) {
        player.sendMessage(Text.translatable(key), true);
        return false;
    }
}
