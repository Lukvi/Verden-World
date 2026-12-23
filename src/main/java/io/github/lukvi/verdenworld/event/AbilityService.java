package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.entity.VerdenMagicProjectileEntity;
import io.github.lukvi.verdenworld.core.RpgCanon;
import io.github.lukvi.verdenworld.network.VerdenAbilityPayload;
import io.github.lukvi.verdenworld.network.VerdenAuraPayload;
import io.github.lukvi.verdenworld.network.VerdenAbilityStatePayload;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.text.Normalizer;
import java.util.Comparator;
import java.util.Locale;

/**
 * Primeira camada jogável do sistema de Aura e habilidades.
 * Custos e efeitos aqui são valores de adaptação Minecraft, não regras originais do Tomo.
 */
public final class AbilityService {
    public static final int SLOT_COUNT = 4;
    private AbilityService() { }

    public static String id(String characterClass, String subclass, String ability) {
        return slug(characterClass) + "." + slug(subclass) + "." + slug(ability);
    }

    private static String slug(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "_").replaceAll("^_|_$", "");
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            ServerWorld overworld = server.getOverworld();
            long worldTick = overworld.getTime();
            PlayerProgressState state = PlayerProgressState.get(overworld);
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                state.regenerateAura(player.getUuid(), worldTick);
                if (worldTick % 10L == 0L)
                    ServerPlayNetworking.send(player,
                            new VerdenAuraPayload(state.aura(player.getUuid()), state.maxAura()));
            }
        });
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                server.execute(() -> sendAbilityState(handler.player)));
        ServerPlayNetworking.registerGlobalReceiver(VerdenAbilityPayload.ID, (payload, context) ->
                context.server().execute(() -> handle(context.player(), payload)));
    }

    private static void handle(ServerPlayerEntity player, VerdenAbilityPayload payload) {
        if (payload.action() == null || payload.abilityId() == null || payload.abilityId().length() > 160) return;
        PlayerProgressState state = PlayerProgressState.get(player.getServerWorld());
        switch (payload.action()) {
            case "learn" -> learn(player, state, payload.abilityId());
            case "equip" -> equip(player, state, payload.abilityId(), payload.slot());
            case "use" -> use(player, state, payload.slot());
            default -> { }
        }
        sendAbilityState(player);
    }

    public static void sendAbilityState(ServerPlayerEntity player) {
        PlayerProgressState state = PlayerProgressState.get(player.getServerWorld());
        String learned = state.learnedAbilities(player.getUuid()).stream().sorted()
                .collect(java.util.stream.Collectors.joining(","));
        String equipped = String.join(",", state.equippedAbilities(player.getUuid()));
        String pages = state.pageLearnedAbilities(player.getUuid()).stream().sorted()
                .collect(java.util.stream.Collectors.joining(","));
        String lore = state.discoveredLore(player.getUuid()).stream().sorted()
                .collect(java.util.stream.Collectors.joining(","));
        ServerPlayNetworking.send(player, new VerdenAbilityStatePayload(
                learned + ";" + equipped + ";" + pages + ";" + lore));
    }

    private static void learn(ServerPlayerEntity player, PlayerProgressState state, String abilityId) {
        AbilityInfo ability = find(abilityId);
        if (ability == null) {
            player.sendMessage(Text.literal("Essa habilidade não consta no Tomo."), true);
            return;
        }
        if (state.knowsAbility(player.getUuid(), abilityId)) {
            player.sendMessage(Text.literal("Você já aprendeu essa habilidade."), true);
            return;
        }
        if (ability.effect().equals("unimplemented")) {
            player.sendMessage(Text.literal("Essa habilidade ainda está recebendo sua adaptação para Minecraft."), true);
            return;
        }
        var sheet = state.characterSheet(player.getUuid());
        if (!sheet.getString("class").equals(ability.characterClass())
                || !sheet.getString("subclass").equals(ability.subclass())) {
            player.sendMessage(Text.literal("Você precisa da classe e subclasse correspondentes para aprender essa habilidade."), true);
            return;
        }
        int studyLevels = ability.studyLevels();
        if (!player.getAbilities().creativeMode && player.experienceLevel < studyLevels) {
            player.sendMessage(Text.literal("Estudar essa habilidade exige " + studyLevels
                    + " níveis de experiência. Continue suas aventuras e tente novamente."), true);
            return;
        }
        if (!player.getAbilities().creativeMode) player.addExperienceLevels(-studyLevels);
        state.learnAbility(player.getUuid(), abilityId);
        player.sendMessage(Text.literal("Conhecimento assimilado: " + ability.name())
                .formatted(net.minecraft.util.Formatting.GREEN), true);
    }

    /**
     * Estuda uma página consumível. A página é validada no servidor e só é consumida
     * depois que a habilidade canônica e a ficha do personagem forem confirmadas.
     */
    public static boolean studyFromPage(ServerPlayerEntity player, String abilityId,
                                        net.minecraft.item.ItemStack page) {
        if (page == null || page.isEmpty()) return false;
        AbilityInfo ability = find(abilityId);
        if (ability == null || ability.effect().equals("unimplemented")) {
            player.sendMessage(Text.literal("Esta página ainda não contém um conhecimento utilizável."), true);
            return false;
        }
        PlayerProgressState state = PlayerProgressState.get(player.getServerWorld());
        if (state.knowsAbility(player.getUuid(), abilityId)) {
            player.sendMessage(Text.literal("Você já assimilou o conhecimento desta página."), true);
            return false;
        }
        var sheet = state.characterSheet(player.getUuid());
        if (!sheet.getString("class").equals(ability.characterClass())
                || !sheet.getString("subclass").equals(ability.subclass())) {
            player.sendMessage(Text.literal("Seu caminho atual não permite compreender esta página."), true);
            return false;
        }
        if (!state.learnAbilityFromPage(player.getUuid(), abilityId)) return false;
        if (!player.getAbilities().creativeMode) page.decrement(1);
        player.sendMessage(Text.literal("A página se desfaz em partículas. Conhecimento assimilado: "
                + ability.name()).formatted(net.minecraft.util.Formatting.GREEN), true);
        player.getServerWorld().spawnParticles(ParticleTypes.ENCHANT,
                player.getX(), player.getBodyY(0.65), player.getZ(),
                24, 0.45, 0.55, 0.45, 0.6);
        player.getServerWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE, SoundCategory.PLAYERS, 0.8F, 1.2F);
        sendAbilityState(player);
        return true;
    }

    private static void equip(ServerPlayerEntity player, PlayerProgressState state, String abilityId, int slot) {
        if (slot < 0 || slot >= SLOT_COUNT || !state.knowsAbility(player.getUuid(), abilityId)) return;
        if (state.equipAbility(player.getUuid(), slot, abilityId, SLOT_COUNT))
            player.sendMessage(Text.literal("Habilidade equipada no espaço " + (slot + 1) + "."));
    }

    private static void use(ServerPlayerEntity player, PlayerProgressState state, int slot) {
        if (slot < 0 || slot >= SLOT_COUNT) return;
        var equipped = state.equippedAbilities(player.getUuid());
        if (slot >= equipped.size() || equipped.get(slot).isBlank()) {
            player.sendMessage(Text.literal("Esse espaço de habilidade está vazio."), true);
            return;
        }
        AbilityInfo ability = find(equipped.get(slot));
        if (ability == null || !state.knowsAbility(player.getUuid(), ability.id())) return;
        long now = player.getWorld().getTime();
        if (state.isAbilityOnCooldown(player.getUuid(), ability.id(), now)) {
            player.sendMessage(Text.literal("Essa habilidade ainda está se recuperando."), true);
            return;
        }
        if (state.aura(player.getUuid()) < ability.auraCost()) {
            player.sendMessage(Text.literal("Aura insuficiente: " + state.aura(player.getUuid())
                    + "/" + ability.auraCost() + "."), true);
            return;
        }
        if (!execute(player, ability)) return;
        state.spendAura(player.getUuid(), ability.auraCost());
        state.setAbilityCooldown(player.getUuid(), ability.id(), now + ability.cooldownTicks());
        player.sendMessage(Text.literal(ability.name() + "  ·  -" + ability.auraCost() + " Aura"), true);
    }

    private static boolean execute(ServerPlayerEntity player, AbilityInfo ability) {
        if (ability.effect().equals("light_ray") || ability.effect().equals("fireball")
                || ability.effect().equals("dark_fire") || ability.effect().equals("elemental_lightning"))
            return launchProjectile(player, ability);

        ServerWorld world = player.getServerWorld();
        LivingEntity target;
        int damage;
        switch (ability.effect()) {
            case "light_ray", "fireball", "dark_fire", "elemental_lightning",
                    "wind_punch", "nature_roots", "earth_control", "lifesteal",
                    "life_drain", "soul_steal", "priest_attack", "priest_drain", "offensive_notes" -> {
                target = findTarget(player, 18.0);
                if (target == null) {
                    player.sendMessage(Text.literal("Não há alvo à sua frente."), true);
                    return false;
                }
                int sides = switch (ability.effect()) {
                    case "offensive_notes" -> 10;
                    case "earth_control", "priest_attack", "priest_drain" -> 12;
                    default -> 16;
                };
                damage = rollDamage(world, sides);
                Vec3d start = player.getEyePos();
                Vec3d finish = target.getEyePos();
                switch (ability.effect()) {
                    case "light_ray" -> {
                        spawnBeam(world, start, finish);
                        world.spawnParticles(ParticleTypes.FLASH, target.getX(), target.getBodyY(0.55),
                                target.getZ(), 1, 0, 0, 0, 0);
                        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                                SoundEvents.BLOCK_BEACON_POWER_SELECT, SoundCategory.PLAYERS, 0.75F, 1.65F);
                    }
                    case "fireball", "dark_fire" -> {
                        spawnFireTrail(world, start, finish);
                        if (ability.effect().equals("dark_fire"))
                            world.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, target.getX(), target.getBodyY(0.5),
                                    target.getZ(), 28, 0.4, 0.35, 0.4, 0.025);
                        else
                            world.spawnParticles(ParticleTypes.FLAME, target.getX(), target.getBodyY(0.5),
                                    target.getZ(), 28, 0.4, 0.35, 0.4, 0.04);
                        target.setOnFireFor(ability.effect().equals("dark_fire") ? 3 : 4);
                        world.spawnParticles(ParticleTypes.EXPLOSION, target.getX(), target.getBodyY(0.5),
                                target.getZ(), 1, 0, 0, 0, 0);
                        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                                SoundEvents.ENTITY_BLAZE_SHOOT, SoundCategory.PLAYERS, 0.9F,
                                ability.effect().equals("dark_fire") ? 0.65F : 0.8F);
                    }
                    case "elemental_lightning" -> {
                        spawnBeam(world, start, finish);
                        world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getBodyY(0.5),
                                target.getZ(), 32, 0.45, 0.5, 0.45, 0.08);
                        world.playSound(null, target.getX(), target.getY(), target.getZ(),
                                SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.PLAYERS, 0.55F, 1.5F);
                    }
                    case "wind_punch" -> {
                        spawnBeam(world, start, finish);
                        world.spawnParticles(ParticleTypes.CLOUD, target.getX(), target.getBodyY(0.5),
                                target.getZ(), 24, 0.4, 0.35, 0.4, 0.08);
                        Vec3d push = player.getRotationVec(1.0F).normalize().multiply(1.15);
                        target.addVelocity(push.x, 0.28, push.z);
                    }
                    case "nature_roots" -> {
                        world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, target.getX(), target.getY(),
                                target.getZ(), 24, 0.5, 0.1, 0.5, 0.02);
                        target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 80, 3));
                    }
                    case "earth_control" -> {
                        world.spawnParticles(ParticleTypes.CLOUD, target.getX(), target.getY(),
                                target.getZ(), 28, 0.5, 0.3, 0.5, 0.025);
                    }
                    case "lifesteal", "life_drain", "soul_steal", "priest_drain" -> {
                        world.spawnParticles(ParticleTypes.SOUL, target.getX(), target.getBodyY(0.5),
                                target.getZ(), 20, 0.3, 0.4, 0.3, 0.025);
                    }
                    case "priest_attack" -> {
                        spawnBeam(world, start, finish);
                        world.spawnParticles(ParticleTypes.END_ROD, target.getX(), target.getBodyY(0.5),
                                target.getZ(), 18, 0.3, 0.4, 0.3, 0.025);
                    }
                    case "offensive_notes" -> {
                        world.spawnParticles(ParticleTypes.NOTE, target.getX(), target.getBodyY(0.5),
                                target.getZ(), 18, 0.4, 0.4, 0.4, 1.0);
                        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                                SoundEvents.BLOCK_NOTE_BLOCK_CHIME, SoundCategory.PLAYERS, 1.0F, 1.2F);
                    }
                    default -> { }
                }
                target.damage(player.getDamageSources().magic(), damage);
                if (ability.effect().equals("lifesteal") || ability.effect().equals("life_drain")
                        || ability.effect().equals("soul_steal") || ability.effect().equals("priest_drain"))
                    player.heal(damage);
                world.spawnParticles(ParticleTypes.CRIT, target.getX(), target.getBodyY(0.55),
                        target.getZ(), 10, 0.25, 0.3, 0.25, 0.12);
                player.sendMessage(Text.literal(ability.name() + " · " + damage + " de dano (1d" + sides + ")"),
                        true);
            }
            case "healing" -> {
                ServerPlayerEntity ally = world.getPlayers().stream()
                        .filter(candidate -> candidate != player && candidate.isAlive()
                                && candidate.squaredDistanceTo(player) <= 64.0)
                        .min(Comparator.comparingDouble(player::squaredDistanceTo)).orElse(player);
                ally.heal(2.0F);
                world.spawnParticles(ParticleTypes.HEART, ally.getX(), ally.getBodyY(0.7), ally.getZ(),
                        8, 0.45, 0.5, 0.45, 0.02);
                world.spawnParticles(ParticleTypes.END_ROD, ally.getX(), ally.getBodyY(0.5), ally.getZ(),
                        12, 0.35, 0.65, 0.35, 0.015);
                world.playSound(null, ally.getX(), ally.getY(), ally.getZ(),
                        SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 0.85F, 1.15F);
            }
            case "green_heal" -> {
                for (ServerPlayerEntity ally : world.getPlayers()) {
                    if (ally.isAlive() && ally.squaredDistanceTo(player) <= 144.0) {
                        ally.heal(3.0F);
                        world.spawnParticles(ParticleTypes.HEART, ally.getX(), ally.getBodyY(0.7), ally.getZ(),
                                6, 0.4, 0.45, 0.4, 0.02);
                    }
                }
                world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getBodyY(0.55),
                        player.getZ(), 30, 1.5, 0.8, 1.5, 0.03);
            }
            case "invisibility" -> {
                if (ability.name().equals("Camuflagem das Sombras")
                        && (world.getTimeOfDay() % 24000L < 13000L
                        || world.getTimeOfDay() % 24000L > 23000L)) {
                    player.sendMessage(Text.literal("A camuflagem das sombras só funciona durante a noite."), true);
                    return false;
                }
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.INVISIBILITY, 4800, 0, false, true));
                world.spawnParticles(ParticleTypes.SMOKE, player.getX(), player.getBodyY(0.5), player.getZ(),
                        18, 0.45, 0.7, 0.45, 0.015);
                world.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 0.6F, 0.7F);
            }
            case "keen_senses" -> {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 4800, 0, false, false));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 1200, 0, false, true));
                world.spawnParticles(ParticleTypes.ENCHANT, player.getX(), player.getBodyY(0.55), player.getZ(),
                        22, 0.45, 0.55, 0.45, 0.35);
            }
            case "parkour" -> {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 2400, 1, false, true));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 2400, 1, false, true));
                world.spawnParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.1, player.getZ(),
                        18, 0.35, 0.1, 0.35, 0.025);
                world.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 0.5F, 1.7F);
            }
            case "speed_burst" -> {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 2400, 1, false, true));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 400, 0, false, true));
                world.spawnParticles(ParticleTypes.CLOUD, player.getX(), player.getBodyY(0.35), player.getZ(),
                        14, 0.35, 0.35, 0.35, 0.04);
            }
            case "protective_ward" -> {
                int duration = ability.name().equals("Aura Protetora") ? 6000 : 1200;
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, duration, 1, false, true));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, duration, 1, false, true));
                if (ability.name().equals("Escudo de Fogo"))
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, duration, 0, false, true));
                world.spawnParticles(ParticleTypes.END_ROD, player.getX(), player.getBodyY(0.55), player.getZ(),
                        28, 0.7, 0.8, 0.7, 0.03);
                world.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 0.55F, 1.25F);
            }
            case "holy_mode" -> {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 6000, 1, false, true));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 6000, 1, false, true));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 6000, 0, false, true));
                world.spawnParticles(ParticleTypes.END_ROD, player.getX(), player.getBodyY(0.55), player.getZ(),
                        40, 0.8, 0.9, 0.8, 0.05);
            }
            case "brutal_mode" -> {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.HEALTH_BOOST, 6000, 1, false, true));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 6000, 0, false, true));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 6000, 1, false, true));
                world.spawnParticles(ParticleTypes.SOUL, player.getX(), player.getBodyY(0.55), player.getZ(),
                        34, 0.7, 0.8, 0.7, 0.04);
            }
            case "poison_guard" -> {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 2400, 0, false, true));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 2400, 0, false, true));
                world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getBodyY(0.55), player.getZ(),
                        20, 0.5, 0.6, 0.5, 0.03);
            }
            case "short_teleport" -> {
                Vec3d direction = player.getRotationVec(1.0F).normalize();
                Vec3d destination = player.getPos().add(direction.multiply(12.0));
                Box destinationBox = player.getBoundingBox().offset(destination.subtract(player.getPos()));
                if (!world.isSpaceEmpty(player, destinationBox)
                        || !world.getBlockState(net.minecraft.util.math.BlockPos.ofFloored(destination)).isAir()) {
                    player.sendMessage(Text.literal("O destino está bloqueado."), true);
                    return false;
                }
                player.requestTeleport(destination.x, destination.y, destination.z);
                world.spawnParticles(ParticleTypes.PORTAL, player.getX(), player.getBodyY(0.5), player.getZ(),
                        28, 0.45, 0.7, 0.45, 0.15);
                world.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 0.7F, 1.1F);
            }
            case "venom_strike" -> {
                target = findTarget(player, 12.0);
                if (target == null) {
                    player.sendMessage(Text.literal("Não há alvo à sua frente."), true);
                    return false;
                }
                target.damage(player.getDamageSources().magic(), rollDamage(world, 8));
                target.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 240, 0));
                target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 1));
                world.spawnParticles(ParticleTypes.SPORE_BLOSSOM_AIR, target.getX(), target.getBodyY(0.5),
                        target.getZ(), 20, 0.35, 0.45, 0.35, 0.02);
            }
            case "stagger" -> {
                target = findTarget(player, 14.0);
                if (target == null) {
                    player.sendMessage(Text.literal("Não há alvo à sua frente."), true);
                    return false;
                }
                target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 4));
                target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 100, 1));
                target.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 60, 0));
                world.spawnParticles(ParticleTypes.SONIC_BOOM, target.getX(), target.getBodyY(0.55), target.getZ(),
                        1, 0, 0, 0, 0);
                world.playSound(null, target.getX(), target.getY(), target.getZ(),
                        SoundEvents.ENTITY_WARDEN_SONIC_BOOM, SoundCategory.PLAYERS, 0.5F, 1.4F);
            }
            case "purify" -> {
                player.removeStatusEffect(StatusEffects.POISON);
                player.removeStatusEffect(StatusEffects.WITHER);
                player.removeStatusEffect(StatusEffects.WEAKNESS);
                player.removeStatusEffect(StatusEffects.SLOWNESS);
                player.removeStatusEffect(StatusEffects.BLINDNESS);
                player.heal(2.0F);
                world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getBodyY(0.55),
                        player.getZ(), 26, 0.6, 0.7, 0.6, 0.04);
            }
            case "mass_heal" -> {
                int healed = 0;
                for (ServerPlayerEntity ally : world.getPlayers()) {
                    if (ally.isAlive() && ally.squaredDistanceTo(player) <= 144.0 && healed < 3) {
                        ally.heal(4.0F);
                        healed++;
                        world.spawnParticles(ParticleTypes.HEART, ally.getX(), ally.getBodyY(0.7), ally.getZ(),
                                10, 0.35, 0.5, 0.35, 0.02);
                    }
                }
                world.spawnParticles(ParticleTypes.END_ROD, player.getX(), player.getBodyY(0.55), player.getZ(),
                        32, 1.1, 0.8, 1.1, 0.03);
            }
            case "tracking_sense" -> {
                int marked = 0;
                for (LivingEntity entity : world.getEntitiesByClass(LivingEntity.class,
                        player.getBoundingBox().expand(32.0), entity -> entity != player && entity.isAlive())) {
                    entity.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 400, 0, false, true));
                    marked++;
                }
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 1200, 0, false, false));
                player.sendMessage(Text.literal(marked + " presenças reveladas."), true);
                world.spawnParticles(ParticleTypes.ENCHANT, player.getX(), player.getBodyY(0.55), player.getZ(),
                        24, 0.6, 0.7, 0.6, 0.2);
            }
            case "quiet_movement" -> {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.INVISIBILITY, 600, 0, false, false));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 1200, 0, false, true));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 1200, 0, false, true));
                world.spawnParticles(ParticleTypes.SMOKE, player.getX(), player.getBodyY(0.5), player.getZ(),
                        14, 0.3, 0.5, 0.3, 0.01);
            }
            default -> {
                player.sendMessage(Text.literal("Essa habilidade ainda não recebeu uma adaptação jogável."), true);
                return false;
            }
        }
        return true;
    }

    private static boolean launchProjectile(ServerPlayerEntity player, AbilityInfo ability) {
        ServerWorld world = player.getServerWorld();
        int sides = switch (ability.effect()) {
            case "light_ray", "fireball", "dark_fire", "elemental_lightning" -> 16;
            default -> 12;
        };
        int damage = rollDamage(world, sides);
        VerdenMagicProjectileEntity projectile = new VerdenMagicProjectileEntity(
                VerdenWorldMod.MAGIC_PROJECTILE, world);
        projectile.configure(player, ability.effect(), damage);
        projectile.refreshPositionAndAngles(player.getX(), player.getEyeY() - 0.12,
                player.getZ(), player.getYaw(), player.getPitch());
        projectile.setVelocity(player, player.getPitch(), player.getYaw(), 0.0F, 1.85F, 0.25F);
        world.spawnEntity(projectile);
        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                ability.effect().equals("fireball") || ability.effect().equals("dark_fire")
                        ? SoundEvents.ENTITY_BLAZE_SHOOT : SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,
                SoundCategory.PLAYERS, 0.9F, ability.effect().equals("dark_fire") ? 0.65F : 1.2F);
        player.sendMessage(Text.literal(ability.name() + " lançado · dano potencial 1d" + sides),
                true);
        return true;
    }

    private static int rollDamage(ServerWorld world, int sides) {
        return world.random.nextInt(sides) + 1;
    }

    private static void spawnBeam(ServerWorld world, Vec3d start, Vec3d end) {
        double distance = start.distanceTo(end);
        int steps = Math.max(2, (int) Math.ceil(distance * 5.0));
        for (int i = 0; i <= steps; i++) {
            Vec3d point = start.lerp(end, i / (double) steps);
            world.spawnParticles(ParticleTypes.END_ROD, point.x, point.y, point.z,
                    1, 0.015, 0.015, 0.015, 0.0);
            if (i % 3 == 0) {
                world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, point.x, point.y, point.z,
                        1, 0.025, 0.025, 0.025, 0.0);
            }
        }
    }

    private static void spawnFireTrail(ServerWorld world, Vec3d start, Vec3d end) {
        double distance = start.distanceTo(end);
        int steps = Math.max(2, (int) Math.ceil(distance * 2.5));
        for (int i = 0; i <= steps; i++) {
            Vec3d point = start.lerp(end, i / (double) steps);
            world.spawnParticles(ParticleTypes.FLAME, point.x, point.y, point.z,
                    2, 0.06, 0.06, 0.06, 0.015);
            if (i % 2 == 0) {
                world.spawnParticles(ParticleTypes.SMOKE, point.x, point.y, point.z,
                        1, 0.035, 0.035, 0.035, 0.005);
            }
        }
    }

    private static LivingEntity findTarget(ServerPlayerEntity player, double range) {
        Vec3d look = player.getRotationVec(1.0F).normalize();
        Box search = player.getBoundingBox().stretch(look.multiply(range)).expand(1.4);
        return player.getWorld().getOtherEntities(player, search,
                        entity -> entity instanceof LivingEntity living && living.isAlive() && !living.isSpectator())
                .stream().map(entity -> (LivingEntity) entity)
                .filter(entity -> {
                    Vec3d direction = entity.getEyePos().subtract(player.getEyePos()).normalize();
                    return look.dotProduct(direction) > 0.88
                            && player.getEyePos().distanceTo(entity.getEyePos()) <= range
                            && hasLineOfSight(player, entity);
                })
                .min(Comparator.comparingDouble(player::squaredDistanceTo)).orElse(null);
    }

    /**
     * Verifica colisão com blocos entre o conjurador e o alvo.
     * A habilidade só alcança a entidade se nenhum bloco sólido interceptar o raio.
     */
    private static boolean hasLineOfSight(ServerPlayerEntity player, LivingEntity target) {
        Vec3d start = player.getEyePos();
        Vec3d end = target.getEyePos();
        var hit = player.getServerWorld().raycast(new RaycastContext(
                start, end,
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE,
                player
        ));
        return hit.getType() == HitResult.Type.MISS
                || hit.getPos().squaredDistanceTo(start) >= end.squaredDistanceTo(start) - 0.25;
    }

    private record AbilityInfo(String id, String characterClass, String subclass, String name,
                               int studyLevels, int auraCost, int cooldownTicks, String effect) { }

    private static AbilityInfo find(String id) {
        RpgCanon canon = VerdenWorldMod.rpgCanon();
        for (RpgCanon.CharacterClass characterClass : canon.classes().values()) {
            for (RpgCanon.Subclass subclass : characterClass.subclasses().values()) {
                for (RpgCanon.Ability ability : subclass.abilities()) {
                    String key = id(characterClass.name(), subclass.name(), ability.name());
                    if (!key.equals(id)) continue;
                    String effect = "unimplemented";
                    int aura = 15;
                    int cooldown = 60;
                    switch (characterClass.name() + "|" + subclass.name() + "|" + ability.name()) {
                        case "Feiticeiro|Feiticeiro Evocador|Raio de Luz",
                             "Mago|Mago Arcano|Raio de Luz" -> { effect = "light_ray"; aura = 15; cooldown = 40; }
                        case "Mago|Mago Vulcânico|Bola de Fogo" -> { effect = "fireball"; aura = 22; cooldown = 80; }
                        case "Bruxo|Bruxo Controlador|Chamas Negras" -> { effect = "dark_fire"; aura = 22; cooldown = 80; }
                        case "Xamã|Xamã Elemental|Magia Elemental" -> { effect = "elemental_lightning"; aura = 18; cooldown = 80; }
                        case "Monge|Monge Espiritual|Punho Ventoso" -> { effect = "wind_punch"; aura = 14; cooldown = 50; }
                        case "Druida|Druida Verdeal|Natureza Ofensiva" -> { effect = "nature_roots"; aura = 18; cooldown = 70; }
                        case "Druida|Druida Verdeal|Controle da Terra" -> { effect = "earth_control"; aura = 16; cooldown = 70; }
                        case "Feiticeiro|Feiticeiro Rúnico|Assalto Vital",
                             "Bruxo|Bruxo Necromante|Dreno Vital",
                             "Bruxo|Bruxo Ceifador|Roubo de Alma",
                             "Sacerdote|Sacerdote Sombrio|Magia" -> { effect = "lifesteal"; aura = 20; cooldown = 90; }
                        case "Sacerdote|Sacerdote Sombrio|Cura" -> { effect = "healing"; aura = 12; cooldown = 100; }
                        case "Druida|Druida Verdeal|Cura Verdeal" -> { effect = "green_heal"; aura = 20; cooldown = 12000; }
                        case "Bardo|Bardo Banjista|Notas Ofensivas",
                             "Bardo|Bardo Flautista|Notas Ofensivas" -> { effect = "offensive_notes"; aura = 12; cooldown = 50; }
                        case "Bardo|Bardo Tamborista|Tambores Tempestuosos" -> { effect = "elemental_lightning"; aura = 18; cooldown = 80; }
                        case "Sacerdote|Sacerdote da Luz|Ataques",
                             "Sacerdote|Sacerdote Purificante|Ataques" -> { effect = "priest_attack"; aura = 14; cooldown = 60; }
                        case "Assassino|Assassino Salafrário|Invisibilidade",
                             "Assassino|Assassino Venenoso|Invisibilidade",
                             "Assassino|Assassino das Sombras|Camuflagem das Sombras",
                             "Mago|Mago Arcano|Dimensão Alternativa",
                             "Caçador|Caçador Rastreador|Camuflagem Natural",
                             "Caçador|Caçador de Feras|Camuflagem Natural",
                             "Druida|Druida Feral|Camuflagem Natural" -> { effect = "invisibility"; aura = 18; cooldown = 1200; }
                        case "Caçador|Caçador Ágil|Visão de Águia",
                             "Druida|Druida Feral|Visão Noturna" -> { effect = "keen_senses"; aura = 14; cooldown = 900; }
                        case "Assassino|Assassino Salafrário|Parkour Exímio",
                             "Assassino|Assassino Venenoso|Parkour Exímio",
                             "Assassino|Assassino das Sombras|Parkour Exímio",
                             "Caçador|Caçador Ágil|Velocidade Altíssima",
                             "Caçador|Caçador Rastreador|Parkour Exímio",
                             "Pirata|Pirata Pistoleiro|Parkour Avançado",
                             "Pirata|Pirata Caçador de Tesouros|Perito em Parkour" -> { effect = "parkour"; aura = 16; cooldown = 900; }
                        case "Assassino|Assassino das Sombras|Velocidade Alta",
                             "Monge|Monge Espiritual|Agilidade Espiritual",
                             "Pirata|Pirata Pistoleiro|Reflexos Rápidos",
                             "Pirata|Pirata Caçador de Tesouros|Movimentos Rápidos",
                             "Caçador|Caçador de Feras|Velocidade Extrema" -> { effect = "speed_burst"; aura = 14; cooldown = 600; }
                        case "Bardo|Bardo Banjista|Check de Proteção",
                             "Mago|Mago Vulcânico|Escudo de Fogo",
                             "Paladino|Paladino Divino|Aura Protetora",
                             "Monge|Monge Alcoólatra|Chi Etílico",
                             "Guerreiro|Guerreiro de Ferro|Escudo Defletor" -> { effect = "protective_ward"; aura = 20; cooldown = 1200; }
                        case "Paladino|Paladino Divino|Modo Santo" -> { effect = "holy_mode"; aura = 24; cooldown = 12000; }
                        case "Paladino|Paladino Sombrio|Modo Brutal" -> { effect = "brutal_mode"; aura = 24; cooldown = 12000; }
                        case "Sacerdote|Sacerdote Purificante|Imunidade" -> { effect = "poison_guard"; aura = 16; cooldown = 2400; }
                        case "Bruxo|Bruxo Controlador|Vórtice Sombrio",
                             "Bruxo|Bruxo Ceifador|Névoa do Vazio",
                             "Feiticeiro|Feiticeiro Rúnico|Runa do Teleporte",
                             "Mago|Mago Arcano|Teleporte",
                             "Mago|Mago Vulcânico|Teleporte",
                             "Mago|Mago de Gelo|Teleporte",
                             "Monge|Monge da Névoa|Passo da Névoa",
                             "Sacerdote|Sacerdote Purificante|Mobilidade" -> { effect = "short_teleport"; aura = 20; cooldown = 1200; }
                        case "Assassino|Assassino Venenoso|Veneno Mortal",
                             "Assassino|Assassino Venenoso|Cheiro Imobilizador",
                             "Pirata|Pirata Duelista|Rato de Navio" -> { effect = "venom_strike"; aura = 18; cooldown = 900; }
                        case "Assassino|Assassino das Sombras|Sussurros de Matador",
                             "Bardo|Bardo Banjista|Música Dançante",
                             "Bardo|Bardo Tamborista|Ritmos de Ruína",
                             "Bruxo|Bruxo Ceifador|Terror Psíquico",
                             "Cartomante|Cartomante Baralhista|Carta do Medo",
                             "Caçador|Caçador de Feras|Assobios Atordoantes",
                             "Druida|Druida Pele de Árvore|Rugido Ensurdecedor" -> { effect = "stagger"; aura = 18; cooldown = 900; }
                        case "Bardo|Bardo Tamborista|Ritmo Purificador",
                             "Sacerdote|Sacerdote Purificante|Cura" -> { effect = "purify"; aura = 12; cooldown = 600; }
                        case "Bardo|Bardo Tamborista|Cura Melódica",
                             "Sacerdote|Sacerdote da Luz|Cura em Massa",
                             "Monge|Monge da Névoa|Transe Curativo" -> { effect = "mass_heal"; aura = 20; cooldown = 2400; }
                        case "Druida|Druida Verdeal|Enredamento",
                             "Druida|Druida Pele de Árvore|Rugido Ensurdecedor" -> { effect = "nature_roots"; aura = 18; cooldown = 900; }
                        case "Caçador|Caçador Rastreador|Rastreador Instintivo",
                             "Druida|Druida Feral|Olfato Aguçado" -> { effect = "tracking_sense"; aura = 12; cooldown = 600; }
                        case "Caçador|Caçador Rastreador|Passos Leves",
                             "Assassino|Assassino Salafrário|Mãos Leves" -> { effect = "quiet_movement"; aura = 10; cooldown = 600; }
                        default -> { }
                    }
                    return new AbilityInfo(key, characterClass.name(), subclass.name(),
                            ability.name(), 3, aura, cooldown, effect);
                }
            }
        }
        return null;
    }

    private static int countEmeralds(ServerPlayerEntity player) {
        int count = 0;
        for (int i = 0; i < player.getInventory().size(); i++) {
            var stack = player.getInventory().getStack(i);
            if (stack.isOf(net.minecraft.item.Items.EMERALD)) count += stack.getCount();
        }
        return count;
    }

    private static void removeEmeralds(ServerPlayerEntity player, int amount) {
        int remaining = amount;
        for (int i = 0; i < player.getInventory().size() && remaining > 0; i++) {
            var stack = player.getInventory().getStack(i);
            if (!stack.isOf(net.minecraft.item.Items.EMERALD)) continue;
            int removed = Math.min(remaining, stack.getCount());
            stack.decrement(removed);
            remaining -= removed;
        }
    }
}
