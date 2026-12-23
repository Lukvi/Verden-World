package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.RpgCanon;
import io.github.lukvi.verdenworld.network.VerdenAbilityPayload;
import io.github.lukvi.verdenworld.network.VerdenAuraPayload;
import io.github.lukvi.verdenworld.network.VerdenAbilityStatePayload;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.LivingEntity;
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
        ServerWorld world = player.getServerWorld();
        switch (ability.effect()) {
            case "light_ray" -> {
                LivingEntity target = findTarget(player, 18.0);
                if (target == null) {
                    player.sendMessage(Text.literal("Não há alvo à sua frente."), true);
                    return false;
                }
                Vec3d start = player.getEyePos();
                Vec3d end = target.getEyePos();
                spawnBeam(world, start, end);
                target.damage(player.getDamageSources().magic(), 6.0F);
                world.spawnParticles(ParticleTypes.FLASH, target.getX(), target.getBodyY(0.55),
                        target.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
                world.spawnParticles(ParticleTypes.END_ROD, target.getX(), target.getBodyY(0.55),
                        target.getZ(), 18, 0.25, 0.35, 0.25, 0.035);
                world.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.BLOCK_BEACON_POWER_SELECT, SoundCategory.PLAYERS, 0.75F, 1.65F);
                world.playSound(null, target.getX(), target.getY(), target.getZ(),
                        SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 0.9F, 1.8F);
            }
            case "fireball" -> {
                LivingEntity target = findTarget(player, 18.0);
                if (target == null) {
                    player.sendMessage(Text.literal("Não há alvo à sua frente."), true);
                    return false;
                }
                Vec3d start = player.getEyePos();
                Vec3d end = target.getEyePos();
                spawnFireTrail(world, start, end);
                target.damage(player.getDamageSources().magic(), 8.0F);
                target.setOnFireFor(4);
                world.spawnParticles(ParticleTypes.EXPLOSION, target.getX(), target.getBodyY(0.5),
                        target.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
                world.spawnParticles(ParticleTypes.FLAME, target.getX(), target.getBodyY(0.5),
                        target.getZ(), 32, 0.45, 0.4, 0.45, 0.07);
                world.spawnParticles(ParticleTypes.LAVA, target.getX(), target.getBodyY(0.5),
                        target.getZ(), 6, 0.25, 0.25, 0.25, 0.02);
                world.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.ENTITY_BLAZE_SHOOT, SoundCategory.PLAYERS, 0.9F, 0.8F);
                world.playSound(null, target.getX(), target.getY(), target.getZ(),
                        SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 0.65F, 1.35F);
            }
            case "healing" -> {
                player.heal(6.0F);
                world.spawnParticles(ParticleTypes.HEART, player.getX(), player.getBodyY(0.7),
                        player.getZ(), 8, 0.45, 0.5, 0.45, 0.02);
                world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getBodyY(0.55),
                        player.getZ(), 22, 0.55, 0.7, 0.55, 0.025);
                world.spawnParticles(ParticleTypes.END_ROD, player.getX(), player.getBodyY(0.5),
                        player.getZ(), 12, 0.35, 0.65, 0.35, 0.015);
                world.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 0.85F, 1.15F);
                world.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 0.35F, 1.8F);
            }
            default -> {
                player.sendMessage(Text.literal("Essa habilidade ainda não recebeu uma adaptação jogável."), true);
                return false;
            }
        }
        return true;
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
                    return switch (ability.name()) {
                        case "Raio de Luz" -> new AbilityInfo(key, characterClass.name(), subclass.name(),
                                ability.name(), 3, 15, 40, "light_ray");
                        case "Bola de Fogo" -> new AbilityInfo(key, characterClass.name(), subclass.name(),
                                ability.name(), 4, 22, 80, "fireball");
                        case "Cura" -> new AbilityInfo(key, characterClass.name(), subclass.name(),
                                ability.name(), 3, 18, 100, "healing");
                        default -> new AbilityInfo(key, characterClass.name(), subclass.name(),
                                ability.name(), 3, 15, 60, "unimplemented");
                    };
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
