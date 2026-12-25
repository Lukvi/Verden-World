package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.RpgCanon;
import io.github.lukvi.verdenworld.core.DiceRollPolicy;
import io.github.lukvi.verdenworld.network.VerdenAbilityPayload;
import io.github.lukvi.verdenworld.network.VerdenAuraPayload;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.BlockState;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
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
        SpellCaster.register();
        // O tick é global: jogadores em Nether/End também regeneram Aura.
        // O relógio do Overworld mantém uma única referência temporal persistente.
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            ServerWorld overworld = server.getOverworld();
            PlayerProgressState state = PlayerProgressState.get(overworld);
            long worldTime = overworld.getTime();
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                state.regenerateAura(player.getUuid(), worldTime);
                if (worldTime % 10L == 0L) {
                    var equipped = state.equippedAbilities(player.getUuid());
                    ServerPlayNetworking.send(player, new VerdenAuraPayload(
                            state.aura(player.getUuid()), state.maxAura(),
                            equippedAbilityName(equipped, 0), equippedAbilityName(equipped, 1),
                            equippedAbilityName(equipped, 2), equippedAbilityName(equipped, 3),
                            packCooldownSeconds(state, player, equipped, worldTime)));
                }
            }
        });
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
    }

    private static void learn(ServerPlayerEntity player, PlayerProgressState state, String abilityId) {
        AbilityInfo ability = find(abilityId);
        if (ability == null) {
            player.sendMessage(Text.translatable("message.verden_world.ability.unknown"), true);
            return;
        }
        if (state.knowsAbility(player.getUuid(), abilityId)) {
            player.sendMessage(Text.translatable("message.verden_world.ability.already_learned"), true);
            return;
        }
        if (ability.effect().equals("unimplemented")) {
            player.sendMessage(Text.translatable("message.verden_world.ability.not_adapted"), true);
            return;
        }
        // Magias do Grimório podem ser aprendidas por qualquer personagem.
        boolean spell = ability.effect().startsWith("spell:");
        var sheet = state.characterSheet(player.getUuid());
        if (!spell && (!sheet.getString("class").equals(ability.characterClass())
                || !sheet.getString("subclass").equals(ability.subclass()))) {
            player.sendMessage(Text.translatable("message.verden_world.ability.wrong_path"), true);
            return;
        }
        // O Thu'um não se compra: exige o coração de um dragão, consumido no aprendizado.
        if (ability.effect().equals("spell:thuum") && !player.getAbilities().creativeMode) {
            var heart = io.github.lukvi.verdenworld.MedievalContent.DRAGON_HEART;
            if (player.getInventory().count(heart) == 0) {
                player.sendMessage(Text.translatable("message.verden_world.spell.need_heart"), true);
                return;
            }
            net.minecraft.inventory.Inventories.remove(player.getInventory(),
                    stack -> stack.isOf(heart), 1, false);
        }
        int price = ability.price();
        if (!player.getAbilities().creativeMode && countMonters(player) < price) {
            player.sendMessage(Text.translatable("message.verden_world.ability.price", price), true);
            return;
        }
        if (!player.getAbilities().creativeMode) removeMonters(player, price);
        state.learnAbility(player.getUuid(), abilityId);
        player.sendMessage(Text.translatable("message.verden_world.ability.learned", ability.name()).formatted(net.minecraft.util.Formatting.GREEN), true);
    }

    private static void equip(ServerPlayerEntity player, PlayerProgressState state, String abilityId, int slot) {
        if (slot < 0 || slot >= SLOT_COUNT || !state.knowsAbility(player.getUuid(), abilityId)) return;
        if (state.equipAbility(player.getUuid(), slot, abilityId, SLOT_COUNT))
            player.sendMessage(Text.translatable("message.verden_world.ability.equipped", slot + 1), true);
    }

    private static void use(ServerPlayerEntity player, PlayerProgressState state, int slot) {
        if (slot < 0 || slot >= SLOT_COUNT) return;
        var equipped = state.equippedAbilities(player.getUuid());
        if (slot >= equipped.size() || equipped.get(slot).isBlank()) {
            player.sendMessage(Text.translatable("message.verden_world.ability.empty_slot"), true);
            return;
        }
        AbilityInfo ability = find(equipped.get(slot));
        if (ability == null || !state.knowsAbility(player.getUuid(), ability.id())) return;
        // Cooldowns persistem no estado do Overworld: use o mesmo relógio
        // para impedir que trocar de dimensão altere a duração da recuperação.
        long now = player.getServerWorld().getServer().getOverworld().getTime();
        if (state.isAbilityOnCooldown(player.getUuid(), ability.id(), now)) {
            player.sendMessage(Text.translatable("message.verden_world.ability.cooldown"), true);
            return;
        }
        if (state.aura(player.getUuid()) < ability.auraCost()) {
            player.sendMessage(Text.translatable("message.verden_world.ability.insufficient_aura", state.aura(player.getUuid()), ability.auraCost()), true);
            return;
        }
        if (!execute(player, ability)) return;
        state.spendAura(player.getUuid(), ability.auraCost());
        state.setAbilityCooldown(player.getUuid(), ability.id(), now + ability.cooldownTicks());
        player.sendMessage(Text.translatable("message.verden_world.ability.used", ability.name(), ability.auraCost()), true);
    }

    private static boolean execute(ServerPlayerEntity player, AbilityInfo ability) {
        ServerWorld world = player.getServerWorld();
        if (ability.effect().startsWith("spell:"))
            return SpellCaster.cast(player, ability.effect().substring(6), findTarget(player, 18.0, false));
        switch (ability.effect()) {
            case "light_ray" -> {
                LivingEntity target = findTarget(player, 18.0, false);
                if (impactBlockIfFirst(player, target, 18.0, 1.0F)) break;
                if (target == null) {
                    player.sendMessage(Text.translatable("message.verden_world.ability.no_target"), true);
                    return false;
                }
                float damage = rollCanonicalDamage(ability, player);
                if (damage <= 0.0F) return false;
                if (!target.damage(player.getDamageSources().magic(), damage)) return false;
                world.spawnParticles(ParticleTypes.END_ROD, target.getX(), target.getBodyY(0.55),
                        target.getZ(), 18, 0.25, 0.35, 0.25, 0.035);
                world.playSound(null, target.getBlockPos(), net.minecraft.sound.SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,
                        net.minecraft.sound.SoundCategory.PLAYERS, 0.75F, 1.35F);
            }
            case "fireball" -> {
                LivingEntity target = findTarget(player, 18.0, false);
                if (impactBlockIfFirst(player, target, 18.0, 2.0F)) break;
                if (target == null) {
                    player.sendMessage(Text.translatable("message.verden_world.ability.no_target"), true);
                    return false;
                }
                float damage = rollCanonicalDamage(ability, player);
                if (damage <= 0.0F) return false;
                if (!target.damage(player.getDamageSources().magic(), damage)) return false;
                world.spawnParticles(ParticleTypes.FLAME, target.getX(), target.getBodyY(0.5),
                        target.getZ(), 28, 0.45, 0.4, 0.45, 0.06);
                world.spawnParticles(ParticleTypes.LAVA, target.getX(), target.getBodyY(0.5),
                        target.getZ(), 5, 0.25, 0.25, 0.25, 0.02);
                world.playSound(null, target.getBlockPos(), net.minecraft.sound.SoundEvents.ENTITY_BLAZE_SHOOT,
                        net.minecraft.sound.SoundCategory.PLAYERS, 0.85F, 0.8F);
            }
            case "black_flame", "soul_steal", "life_drain" -> {
                LivingEntity target = findTarget(player, 18.0, false);
                if (target == null) {
                    player.sendMessage(Text.translatable("message.verden_world.ability.no_target"), true);
                    return false;
                }
                float damage = rollCanonicalDamage(ability, player);
                float healthBefore = target.getHealth();
                if (damage <= 0.0F || !target.damage(player.getDamageSources().magic(), damage)) return false;
                // "Rouba vida": o conjurador recupera no máximo o que o alvo realmente tinha.
                if (ability.effect().equals("life_drain")) player.heal(Math.min(damage, healthBefore));
                var particle = switch (ability.effect()) {
                    case "black_flame" -> ParticleTypes.SQUID_INK;
                    case "soul_steal" -> ParticleTypes.SOUL;
                    default -> ParticleTypes.DAMAGE_INDICATOR;
                };
                world.spawnParticles(particle, target.getX(), target.getBodyY(0.55), target.getZ(),
                        20, 0.3, 0.4, 0.3, 0.05);
                world.playSound(null, target.getBlockPos(), net.minecraft.sound.SoundEvents.ENTITY_BLAZE_SHOOT,
                        net.minecraft.sound.SoundCategory.PLAYERS, 0.8F, 0.55F);
            }
            case "invisibility" -> {
                // O Tomo fixa a duração: até 4 minutos.
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.INVISIBILITY, 4 * 60 * 20, 0));
                world.spawnParticles(ParticleTypes.POOF, player.getX(), player.getBodyY(0.5), player.getZ(),
                        18, 0.3, 0.6, 0.3, 0.03);
            }
            case "blink" -> {
                if (!blink(player, 50.0)) {
                    player.sendMessage(Text.translatable("message.verden_world.ability.blink_blocked"), true);
                    return false;
                }
            }
            case "healing_ally" -> {
                LivingEntity target = findTarget(player, 8.0, true);
                if (target == null || !io.github.lukvi.verdenworld.core.AbilityEffectPolicy
                        .canApplyAllyHealing(player.isTeammate(target), target.getHealth(), target.getMaxHealth())) {
                    player.sendMessage(Text.translatable("message.verden_world.ability.ally_heal_target"), true);
                    return false;
                }
                target.heal(2.0F);
                world.spawnParticles(ParticleTypes.HEART, target.getX(), target.getBodyY(0.7),
                        target.getZ(), 6, 0.35, 0.4, 0.35, 0.02);
                world.playSound(null, target.getBlockPos(), net.minecraft.sound.SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,
                        net.minecraft.sound.SoundCategory.PLAYERS, 0.8F, 1.0F);
            }
            default -> {
                player.sendMessage(Text.translatable("message.verden_world.ability.not_playable"), true);
                return false;
            }
        }
        return true;
    }

    /** Teleporte até o alcance do Tomo, sem atravessar paredes e sem largar o conjurador no ar. */
    private static boolean blink(ServerPlayerEntity player, double range) {
        ServerWorld world = player.getServerWorld();
        Vec3d eye = player.getEyePos();
        Vec3d look = player.getRotationVec(1.0F).normalize();
        BlockHitResult wall = world.raycast(new RaycastContext(eye, eye.add(look.multiply(range)),
                RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, player));
        double reach = wall.getType() == HitResult.Type.BLOCK ? eye.distanceTo(wall.getPos()) : range;
        for (double distance = reach; distance >= 2.0; distance -= 0.5) {
            Vec3d target = player.getPos().add(look.multiply(distance));
            Box body = player.getBoundingBox().offset(target.subtract(player.getPos()));
            Box footing = body.stretch(0.0, -3.0, 0.0);
            if (!world.getChunkManager().isChunkLoaded(BlockPos.ofFloored(target).getX() >> 4,
                    BlockPos.ofFloored(target).getZ() >> 4)
                    || !world.getWorldBorder().contains(BlockPos.ofFloored(target))
                    || !world.isSpaceEmpty(player, body)
                    || world.isSpaceEmpty(player, footing)
                    || world.containsFluid(footing)) continue;
            world.spawnParticles(ParticleTypes.LARGE_SMOKE, player.getX(), player.getBodyY(0.5), player.getZ(),
                    24, 0.3, 0.6, 0.3, 0.02);
            player.stopRiding();
            player.requestTeleport(target.x, target.y, target.z);
            player.fallDistance = 0.0F;
            world.spawnParticles(ParticleTypes.LARGE_SMOKE, target.x, target.y + 1.0, target.z,
                    24, 0.3, 0.6, 0.3, 0.02);
            world.playSound(null, BlockPos.ofFloored(target), net.minecraft.sound.SoundEvents.ENTITY_ENDERMAN_TELEPORT,
                    net.minecraft.sound.SoundCategory.PLAYERS, 0.8F, 0.7F);
            return true;
        }
        return false;
    }

    private static float rollCanonicalDamage(AbilityInfo ability, ServerPlayerEntity player) {
        var expression = DiceRollPolicy.parseFirst(ability.description());
        if (expression.isEmpty()) {
            player.sendMessage(Text.translatable("message.verden_world.ability.no_damage_roll"), true);
            return 0.0F;
        }
        DiceRollPolicy.Expression dice = expression.get();
        int result = DiceRollPolicy.roll(dice, sides -> player.getRandom().nextInt(sides) + 1);
        String notation = dice.dice() + "d" + dice.sides()
                + (dice.modifier() > 0 ? "+" + dice.modifier()
                : dice.modifier() < 0 ? Integer.toString(dice.modifier()) : "");
        player.sendMessage(Text.translatable("message.verden_world.ability.damage_roll", notation, result)
                .formatted(net.minecraft.util.Formatting.GOLD), false);
        return result;
    }

    private static LivingEntity findTarget(ServerPlayerEntity player, double range, boolean alliesOnly) {
        Vec3d look = player.getRotationVec(1.0F).normalize();
        Box search = player.getBoundingBox().stretch(look.multiply(range)).expand(1.4);
        return player.getWorld().getOtherEntities(player, search,
                        entity -> entity instanceof LivingEntity living && living.isAlive() && !living.isSpectator()
                                && (alliesOnly
                                        ? io.github.lukvi.verdenworld.core.AbilityEffectPolicy
                                                .canSelectTarget(player.isTeammate(living), true)
                                        : io.github.lukvi.verdenworld.core.AbilityEffectPolicy
                                                .canSelectCombatTarget(living instanceof Monster,
                                                        living instanceof PlayerEntity,
                                                        player.isTeammate(living)))
)
                .stream().map(entity -> (LivingEntity) entity)
                .filter(entity -> {
                    Vec3d start = player.getEyePos();
                    Vec3d end = entity.getEyePos();
                    Vec3d direction = end.subtract(start);
                    double distance = direction.length();
                    if (distance <= 1.0E-4) return false;
                    Vec3d normalized = direction.normalize();
                    if (look.dotProduct(normalized) <= 0.88 || distance > range) return false;
                    BlockHitResult sight = player.getWorld().raycast(new RaycastContext(start, end,
                            RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, player));
                    return sight.getType() != HitResult.Type.BLOCK
                            || !io.github.lukvi.verdenworld.core.AbilityEffectPolicy.isObstructed(
                                    start.distanceTo(sight.getPos()), distance);
                })
                .min(Comparator.comparingDouble(player::squaredDistanceTo)).orElse(null);
    }

    /**
     * O primeiro obstáculo na linha de visão recebe o impacto antes de qualquer
     * criatura atrás dele. Feitiços não atravessam paredes nem ignoram moradores.
     */
    private static boolean impactBlockIfFirst(ServerPlayerEntity player, LivingEntity target,
                                               double range, float maxHardness) {
        Vec3d start = player.getEyePos();
        Vec3d end = start.add(player.getRotationVec(1.0F).normalize().multiply(range));
        BlockHitResult hit = player.getWorld().raycast(new RaycastContext(start, end,
                RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, player));
        if (hit.getType() != HitResult.Type.BLOCK) return false;
        double blockDistance = start.distanceTo(hit.getPos());
        if (target != null && player.getEyePos().distanceTo(target.getEyePos()) < blockDistance) return false;

        BlockPos pos = hit.getBlockPos();
        BlockState state = player.getWorld().getBlockState(pos);
        float hardness = state.getHardness(player.getWorld(), pos);
        if (hardness < 0.0F || hardness > maxHardness
                || player.getWorld().getBlockEntity(pos) != null
                || !player.canModifyAt(player.getWorld(), pos)) {
            player.sendMessage(Text.translatable("message.verden_world.ability.block_resisted", state.getBlock().getName()), true);
            return true;
        }
        boolean broken = player.getWorld().breakBlock(pos, true, player);
        if (broken) {
            player.getServerWorld().spawnParticles(ParticleTypes.POOF,
                    hit.getPos().x, hit.getPos().y, hit.getPos().z,
                    8, 0.18, 0.18, 0.18, 0.025);
            player.sendMessage(Text.translatable("message.verden_world.ability.block_broken", state.getBlock().getName()), true);
        }
        return true;
    }

    private record AbilityInfo(String id, String characterClass, String subclass, String name,
                               String description, int price, int auraCost, int cooldownTicks, String effect) { }

    private static String equippedAbilityName(java.util.List<String> equipped, int slot) {
        if (slot < 0 || slot >= equipped.size()) return "";
        AbilityInfo ability = find(equipped.get(slot));
        return ability == null ? "" : ability.effect() + "|" + ability.name();
    }

    /** Quatro contadores de segundos em bytes, sem criar um payload por espaço. */
    private static int packCooldownSeconds(PlayerProgressState state, ServerPlayerEntity player,
                                           java.util.List<String> equipped, long worldTime) {
        int[] seconds = new int[SLOT_COUNT];
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            if (slot < equipped.size()) {
                long ticks = state.remainingAbilityCooldownTicks(player.getUuid(), equipped.get(slot), worldTime);
                seconds[slot] = io.github.lukvi.verdenworld.core.AbilityCooldownHudPolicy.secondsFromTicks(ticks);
            }
        }
        return io.github.lukvi.verdenworld.core.AbilityCooldownHudPolicy.packSeconds(seconds);
    }

    private static AbilityInfo find(String id) {
        var spell = io.github.lukvi.verdenworld.core.GrimoireSpells.byId(id);
        if (spell != null)
            return new AbilityInfo(id, io.github.lukvi.verdenworld.core.GrimoireSpells.BOOK, spell.category(),
                    spell.name(), spell.description(), spell.price(), spell.auraCost(), spell.cooldownTicks(),
                    "spell:" + spell.key());
        RpgCanon canon = VerdenWorldMod.rpgCanon();
        for (RpgCanon.CharacterClass characterClass : canon.classes().values()) {
            for (RpgCanon.Subclass subclass : characterClass.subclasses().values()) {
                for (RpgCanon.Ability ability : subclass.abilities()) {
                    String key = id(characterClass.name(), subclass.name(), ability.name());
                    if (!key.equals(id)) continue;
                    return switch (ability.name()) {
                        case "Raio de Luz" -> new AbilityInfo(key, characterClass.name(), subclass.name(),
                                ability.name(), ability.description(), 5, 15, 40, "light_ray");
                        case "Bola de Fogo" -> new AbilityInfo(key, characterClass.name(), subclass.name(),
                                ability.name(), ability.description(), 7, 22, 80, "fireball");
                        case "Cura" -> new AbilityInfo(key, characterClass.name(), subclass.name(),
                                ability.name(), ability.description(), 6, 18, 100,
                                ability.description().contains("2 HP por aliado") ? "healing_ally" : "unimplemented");
                        case "Chamas Negras" -> new AbilityInfo(key, characterClass.name(), subclass.name(),
                                ability.name(), ability.description(), 7, 22, 80, "black_flame");
                        case "Roubo de Alma" -> new AbilityInfo(key, characterClass.name(), subclass.name(),
                                ability.name(), ability.description(), 7, 24, 100, "soul_steal");
                        case "Dreno Vital" -> new AbilityInfo(key, characterClass.name(), subclass.name(),
                                ability.name(), ability.description(), 8, 28, 140, "life_drain");
                        case "Invisibilidade" -> new AbilityInfo(key, characterClass.name(), subclass.name(),
                                ability.name(), ability.description(), 8, 30, 6000, "invisibility");
                        case "Vórtice Sombrio", "Névoa do Vazio" -> new AbilityInfo(key, characterClass.name(),
                                subclass.name(), ability.name(), ability.description(), 7, 20, 100, "blink");
                        default -> new AbilityInfo(key, characterClass.name(), subclass.name(),
                                ability.name(), ability.description(), 5, 15, 60, "unimplemented");
                    };
                }
            }
        }
        return null;
    }

    private static int countMonters(ServerPlayerEntity player) {
        int count = 0;
        for (int i = 0; i < player.getInventory().size(); i++) {
            var stack = player.getInventory().getStack(i);
            if (stack.isOf(VerdenWorldMod.MONTER)) count += stack.getCount();
        }
        return count;
    }

    private static void removeMonters(ServerPlayerEntity player, int amount) {
        int remaining = amount;
        for (int i = 0; i < player.getInventory().size() && remaining > 0; i++) {
            var stack = player.getInventory().getStack(i);
            if (!stack.isOf(VerdenWorldMod.MONTER)) continue;
            int removed = Math.min(remaining, stack.getCount());
            stack.decrement(removed);
            remaining -= removed;
        }
    }
}
