package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.particle.VerdenParticles;
import io.github.lukvi.verdenworld.core.RpgCanon;
import io.github.lukvi.verdenworld.core.DiceRollPolicy;
import io.github.lukvi.verdenworld.core.CharacterProgress;
import io.github.lukvi.verdenworld.core.CharacterAttributePolicy;
import io.github.lukvi.verdenworld.network.VerdenAbilityPayload;
import io.github.lukvi.verdenworld.network.VerdenAuraPayload;
import io.github.lukvi.verdenworld.network.VerdenAbilityStatePayload;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.BlockState;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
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
    /** Os livros falam em minutos; em jogo isso deixava o personagem intocável tempo demais. */
    private static final int MAX_INVULNERABLE_SECONDS = 30;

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
        ComboService.register();
        ClassArts.register();
        MagicVfx.register();
        // O tick é global: jogadores em Nether/End também regeneram Aura.
        // O relógio do Overworld mantém uma única referência temporal persistente.
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            ServerWorld overworld = server.getOverworld();
            PlayerProgressState state = PlayerProgressState.get(overworld);
            long worldTime = overworld.getTime();
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                CharacterProgress progress = state.characterProgress(player.getUuid());
                int maximumAura = state.maxAura(CharacterAttributePolicy.spiritMaximumAuraBonus(
                        progress.attribute(CharacterProgress.Attribute.SPIRIT)));
                int regenerationInterval = CharacterAttributePolicy.auraRegenerationInterval(
                        progress.attribute(CharacterProgress.Attribute.WISDOM));
                state.regenerateAura(player.getUuid(), worldTime, maximumAura, regenerationInterval);
                if (worldTime % 10L == 0L) {
                    var equipped = state.equippedAbilities(player.getUuid());
                    ServerPlayNetworking.send(player, new VerdenAuraPayload(
                            state.aura(player.getUuid(), maximumAura), maximumAura,
                            equippedAbilityName(equipped, 0), equippedAbilityName(equipped, 1),
                            equippedAbilityName(equipped, 2), equippedAbilityName(equipped, 3),
                            packCooldownSeconds(state, player, equipped, worldTime)));
                }
            }
        });
        ServerPlayNetworking.registerGlobalReceiver(VerdenAbilityPayload.ID, (payload, context) ->
                context.server().execute(() -> handle(context.player(), payload)));
    }

    /** Classe, subclasse, magias aprendidas e espaços, para o Grimório. */
    private static void sendPathState(ServerPlayerEntity player, PlayerProgressState state) {
        var sheet = state.characterSheet(player.getUuid());
        ServerPlayNetworking.send(player, new VerdenAbilityStatePayload(sheet.getString("class") + "\n"
                + sheet.getString("subclass") + "\n"
                + String.join(",", state.learnedAbilities(player.getUuid())) + "\n"
                + String.join(",", state.equippedAbilities(player.getUuid())) + "\n" + uses(player, state)));
    }

    /** "id=usos" das magias aprendidas ou equipadas, para o Grimório mostrar o nível. */
    private static String uses(ServerPlayerEntity player, PlayerProgressState state) {
        var ids = new java.util.LinkedHashSet<String>(state.learnedAbilities(player.getUuid()));
        ids.addAll(state.equippedAbilities(player.getUuid()));
        var chosen = VerdenWorldMod.rpgCanon().characterClass(state.characterSheet(player.getUuid()).getString("class"));
        if (chosen != null) {
            var trail = chosen.subclasses().get(state.characterSheet(player.getUuid()).getString("subclass"));
            if (trail != null) for (var ability : trail.abilities())
                ids.add(id(chosen.name(), trail.name(), ability.name()));
        }
        StringBuilder out = new StringBuilder();
        for (String id : ids) {
            int count = state.abilityUses(player.getUuid(), id);
            if (count > 0) out.append(out.length() == 0 ? "" : ",").append(id).append('=').append(count);
        }
        return out.toString();
    }

    public static void sendAbilityState(ServerPlayerEntity player) {
        PlayerProgressState state = PlayerProgressState.get(player.getServerWorld());
        CharacterProgress progress = state.characterProgress(player.getUuid());
        int maximumAura = state.maxAura(CharacterAttributePolicy.spiritMaximumAuraBonus(
                progress.attribute(CharacterProgress.Attribute.SPIRIT)));
        long worldTime = player.getServer().getOverworld().getTime();
        var equipped = state.equippedAbilities(player.getUuid());
        ServerPlayNetworking.send(player, new VerdenAuraPayload(
                state.aura(player.getUuid(), maximumAura), maximumAura,
                equippedAbilityName(equipped, 0), equippedAbilityName(equipped, 1),
                equippedAbilityName(equipped, 2), equippedAbilityName(equipped, 3),
                packCooldownSeconds(state, player, equipped, worldTime)));
        sendPathState(player, state);
    }

    /**
     * Páginas de classe registram conhecimento, mas não concedem habilidades inatas.
     * Apenas páginas de magias do Grimório podem ensinar e ser consumidas.
     */
    public static void studyFromPage(ServerPlayerEntity player, String abilityId, ItemStack page) {
        AbilityInfo ability = find(abilityId);
        if (ability == null) {
            player.sendMessage(Text.translatable("message.verden_world.ability.unknown"), true);
            return;
        }
        if (ability.origin() != io.github.lukvi.verdenworld.core.AbilityOwnershipPolicy.Origin.GRIMOIRE_PURCHASED) {
            player.sendMessage(Text.translatable("message.verden_world.ability.innate"), true);
            return;
        }
        PlayerProgressState state = PlayerProgressState.get(player.getServerWorld());
        if (state.knowsGrimoireAbility(player.getUuid(), abilityId)) {
            player.sendMessage(Text.translatable("message.verden_world.ability.already_learned"), true);
            return;
        }
        if (ability.effect().equals("unimplemented")) {
            player.sendMessage(Text.translatable("message.verden_world.ability.not_adapted"), true);
            return;
        }
        if (state.learnGrimoireAbility(player.getUuid(), abilityId)) {
            if (!player.getAbilities().creativeMode) page.decrement(1);
            player.sendMessage(Text.translatable("message.verden_world.ability.learned", ability.name())
                    .formatted(net.minecraft.util.Formatting.GREEN), true);
        }
        sendAbilityState(player);
    }

    private static void handle(ServerPlayerEntity player, VerdenAbilityPayload payload) {
        if (payload.action() == null || payload.abilityId() == null || payload.abilityId().length() > 160) return;
        PlayerProgressState state = PlayerProgressState.get(player.getServerWorld());
        switch (payload.action()) {
            case "learn" -> learn(player, state, payload.abilityId());
            case "equip" -> equip(player, state, payload.abilityId(), payload.slot());
            case "use" -> use(player, state, payload.slot(), false);
            case "path" -> choosePath(player, state, payload.abilityId());
            case "clear" -> {
                if (payload.slot() >= 0 && payload.slot() < SLOT_COUNT) state.clearSlot(player.getUuid(), payload.slot());
                sendAbilityState(player);
            }
            case "state" -> sendAbilityState(player);
            default -> { }
        }
    }

    private static void learn(ServerPlayerEntity player, PlayerProgressState state, String abilityId) {
        AbilityInfo ability = find(abilityId);
        if (ability == null) {
            player.sendMessage(Text.translatable("message.verden_world.ability.unknown"), true);
            return;
        }
        if (!io.github.lukvi.verdenworld.core.AbilityOwnershipPolicy.canLearn(ability.origin())) {
            player.sendMessage(Text.translatable("message.verden_world.ability.innate"), true);
            return;
        }
        if (state.knowsGrimoireAbility(player.getUuid(), abilityId)) {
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
        boolean grimoireAbility = ability.origin() == io.github.lukvi.verdenworld.core.AbilityOwnershipPolicy.Origin.GRIMOIRE_PURCHASED;
        if (!grimoireAbility && (!sheet.getString("class").equals(ability.characterClass())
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
        state.learnGrimoireAbility(player.getUuid(), abilityId);
        player.sendMessage(Text.translatable("message.verden_world.ability.learned", ability.name()).formatted(net.minecraft.util.Formatting.GREEN), true);
        sendAbilityState(player);
    }

    /** Trocar de caminho depois da primeira escolha custa Mønters (valor de gameplay). */
    public static final int PATH_CHANGE_PRICE = 20;

    private static void choosePath(ServerPlayerEntity player, PlayerProgressState state, String path) {
        String[] parts = path.split("\\|", -1);
        if (parts.length != 2 || !VerdenWorldMod.rpgCanon().hasSubclass(parts[0], parts[1])) {
            player.sendMessage(Text.translatable("message.verden_world.ability.unknown"), true);
            return;
        }
        var sheet = state.characterSheet(player.getUuid());
        String current = sheet.getString("subclass");
        if (current.equals(parts[1]) && sheet.getString("class").equals(parts[0])) return;
        boolean paid = !current.isEmpty() && !player.getAbilities().creativeMode;
        if (paid && countMonters(player) < PATH_CHANGE_PRICE) {
            player.sendMessage(Text.translatable("message.verden_world.path.price", PATH_CHANGE_PRICE), true);
            return;
        }
        if (paid) removeMonters(player, PATH_CHANGE_PRICE);
        state.choosePath(player.getUuid(), parts[0], parts[1]);
        CharacterHealthService.apply(player);
        // Habilidades do caminho antigo saem dos espaços; magias compradas continuam.
        var equipped = state.equippedAbilities(player.getUuid());
        for (int slot = 0; slot < equipped.size(); slot++) {
            AbilityInfo old = find(equipped.get(slot));
            if (old != null && old.origin() == io.github.lukvi.verdenworld.core.AbilityOwnershipPolicy.Origin.CLASS_INNATE
                    && !matchesCharacterPath(state, player.getUuid(), old)) state.clearSlot(player.getUuid(), slot);
        }
        MagicVfx.cast(player, "arcane");
        player.sendMessage(Text.translatable("message.verden_world.path.chosen", parts[0], parts[1])
                .formatted(net.minecraft.util.Formatting.GOLD), false);
        autoEquip(player, state, parts[0], parts[1]);
        sendAbilityState(player);
    }

    /** Quem escolhe um caminho já sai com as primeiras habilidades prontas para usar. */
    private static void autoEquip(ServerPlayerEntity player, PlayerProgressState state,
                                  String characterClass, String subclass) {
        var chosen = VerdenWorldMod.rpgCanon().characterClass(characterClass).subclasses().get(subclass);
        for (RpgCanon.Ability ability : chosen.abilities()) {
            var equipped = state.equippedAbilities(player.getUuid());
            int free = 0;
            while (free < equipped.size() && !equipped.get(free).isBlank()) free++;
            if (free >= SLOT_COUNT) return;
            AbilityInfo info = find(id(characterClass, subclass, ability.name()));
            if (info != null && !info.effect().equals("unimplemented") && !equipped.contains(info.id()))
                state.equipAbility(player.getUuid(), free, info.id(), SLOT_COUNT, true);
        }
    }

    private static void equip(ServerPlayerEntity player, PlayerProgressState state, String abilityId, int slot) {
        if (slot < 0 || slot >= SLOT_COUNT) return;
        AbilityInfo ability = find(abilityId);
        if (ability == null) return;
        boolean innatePath = matchesCharacterPath(state, player.getUuid(), ability);
        boolean owned = io.github.lukvi.verdenworld.core.AbilityOwnershipPolicy.canUse(
                ability.origin(), state.knowsGrimoireAbility(player.getUuid(), abilityId), innatePath);
        if (!owned) {
            player.sendMessage(Text.translatable("message.verden_world.ability.wrong_path"), true);
            return;
        }
        if (state.equipAbility(player.getUuid(), slot, abilityId, SLOT_COUNT, innatePath))
            player.sendMessage(Text.translatable("message.verden_world.ability.equipped", slot + 1), true);
        sendAbilityState(player);
    }

    private static final java.util.Set<java.util.UUID> CHARGING = new java.util.HashSet<>();

    /** Conjuração das magias fortes; ao terminar, todas as regras são conferidas de novo. */
    private static void charge(ServerPlayerEntity player, PlayerProgressState state, int slot, AbilityInfo ability,
                               int ticks) {
        java.util.UUID id = player.getUuid();
        CHARGING.add(id);
        String school = io.github.lukvi.verdenworld.core.ArcaneArts.look(ability.effect())[0];
        MagicVfx.charge(player, school, ticks);
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, ticks, 2, false, false, false));
        MagicVfx.during(ticks, age -> {
            if (age != ticks - 1) return;
            CHARGING.remove(id);
            var equipped = state.equippedAbilities(id);
            if (player.isDisconnected() || !player.isAlive() || slot >= equipped.size()
                    || !equipped.get(slot).equals(ability.id())) return;
            use(player, state, slot, true);
        });
    }

    private static void use(ServerPlayerEntity player, PlayerProgressState state, int slot, boolean charged) {
        if (CHARGING.contains(player.getUuid())) return;
        if (!io.github.lukvi.verdenworld.core.AbilityActivationPolicy.canActivate(
                player.isAlive(), player.isSpectator())) {
            player.sendMessage(Text.translatable("message.verden_world.ability.not_playable"), true);
            return;
        }
        if (slot < 0 || slot >= SLOT_COUNT) return;
        var equipped = state.equippedAbilities(player.getUuid());
        if (slot >= equipped.size() || equipped.get(slot).isBlank()) {
            player.sendMessage(state.characterSheet(player.getUuid()).getString("class").isEmpty()
                    ? Text.translatable("message.verden_world.path.hint")
                    : Text.translatable("message.verden_world.ability.empty_slot"), true);
            return;
        }
        AbilityInfo ability = find(equipped.get(slot));
        if (ability == null || !io.github.lukvi.verdenworld.core.AbilityOwnershipPolicy.canUse(
                ability.origin(), state.knowsGrimoireAbility(player.getUuid(), ability.id()),
                matchesCharacterPath(state, player.getUuid(), ability))) {
            player.sendMessage(Text.translatable("message.verden_world.ability.not_owned"), true);
            return;
        }
        // Cooldowns persistem no estado do Overworld: use o mesmo relógio
        // para impedir que trocar de dimensão altere a duração da recuperação.
        long now = player.getServerWorld().getServer().getOverworld().getTime();
        if (state.isAbilityOnCooldown(player.getUuid(), ability.id(), now)) {
            player.sendMessage(Text.translatable("message.verden_world.ability.cooldown"), true);
            return;
        }
        CharacterProgress progress = state.characterProgress(player.getUuid());
        int maximumAura = state.maxAura(CharacterAttributePolicy.spiritMaximumAuraBonus(
                progress.attribute(CharacterProgress.Attribute.SPIRIT)));
        int currentAura = state.aura(player.getUuid(), maximumAura);
        int auraCost = CharacterAttributePolicy.effectiveAuraCost(
                ability.auraCost(), progress.attribute(CharacterProgress.Attribute.INTELLIGENCE));
        if (currentAura < auraCost) {
            player.sendMessage(Text.translatable("message.verden_world.ability.insufficient_aura", currentAura, auraCost), true);
            return;
        }
        var ruleProfile = io.github.lukvi.verdenworld.core.AbilityRuleProfile.parse(ability.description());
        int dailyLimit = ruleProfile.usesPerDay().orElse(0);
        long currentDay = io.github.lukvi.verdenworld.core.VerdenCalendar.atWorldTicks(now).dayOfWorld();
        if (dailyLimit > 0 && !state.canUseDailyAbility(player.getUuid(), ability.id(), currentDay, dailyLimit)) {
            player.sendMessage(Text.translatable("message.verden_world.ability.daily_limit", dailyLimit), true);
            return;
        }
        int wait = io.github.lukvi.verdenworld.core.SpellMastery.chargeTicks(ability.auraCost());
        if (wait > 0 && !charged) {
            charge(player, state, slot, ability, wait);
            return;
        }
        String school = io.github.lukvi.verdenworld.core.ArcaneArts.look(ability.effect())[0];
        int level = io.github.lukvi.verdenworld.core.SpellMastery.level(
                state.abilityUses(player.getUuid(), ability.id()));
        float focus = Math.max(focus(player.getMainHandStack(), school), focus(player.getOffHandStack(), school));
        focus = Math.max(focus, focus(player.getEquippedStack(net.minecraft.entity.EquipmentSlot.HEAD), school));
        CastContext.set(level, io.github.lukvi.verdenworld.core.SpellMastery.power(level) * focus,
                focus > 1.0F ? 1.35F : 1.0F);
        boolean done;
        try {
            done = execute(player, ability);
        } finally {
            CastContext.clear();
        }
        if (!done) return;
        MagicVfx.cast(player, school, gesture(ability.effect()));
        DungeonService.onCast(player, school);
        io.github.lukvi.verdenworld.morke.Morke.onCast(player, school);
        if (dailyLimit > 0 && !state.recordDailyAbilityUse(player.getUuid(), ability.id(), currentDay, dailyLimit)) {
            player.sendMessage(Text.translatable("message.verden_world.ability.daily_limit", dailyLimit), true);
            return;
        }
        spawnCastingMotes(player, ability.effect());
        state.spendAura(player.getUuid(), auraCost, maximumAura);
        state.setAbilityCooldown(player.getUuid(), ability.id(), now
                + io.github.lukvi.verdenworld.core.SpellMastery.cooldown(ability.cooldownTicks(), level));
        player.sendMessage(Text.translatable("message.verden_world.ability.used", ability.name(), auraCost), true);
        int raised = io.github.lukvi.verdenworld.core.SpellMastery.level(
                state.addAbilityUse(player.getUuid(), ability.id()));
        if (raised > level) {
            player.sendMessage(Text.translatable("message.verden_world.ability.level_up", ability.name(), raised)
                    .formatted(net.minecraft.util.Formatting.GOLD), false);
            MagicVfx.construct(player.getServerWorld(), player.getPos(), "pillar", school, 1.2F, 40).follow(player);
        }
        sendAbilityState(player);
    }

    private static float focus(ItemStack stack, String school) {
        return io.github.lukvi.verdenworld.core.SpellFocus.bonus(
                net.minecraft.registry.Registries.ITEM.getId(stack.getItem()).getPath(), school);
    }

    /** Gesto dos braços conforme o tipo de magia. */
    private static String gesture(String effect) {
        var aim = io.github.lukvi.verdenworld.core.SpellAim.of(effect);
        if (effect.contains(":cleave:") || effect.contains(":flurry:")) return "sweep";
        if (effect.contains(":summon:") || effect.contains(":tempest:") || effect.contains(":revive:")
                || effect.equals("spell:crono")) return "raise";
        if (aim.range() == 0 && aim.radius() >= 5) return "slam";
        return "thrust";
    }

    private static boolean execute(ServerPlayerEntity player, AbilityInfo ability) {
        ServerWorld world = player.getServerWorld();
        if (ability.effect().startsWith("art:"))
            return ClassArts.perform(player, ability.effect(), ability.description());
        if (ability.effect().startsWith("spell:"))
            return SpellCaster.cast(player, ability.effect().substring(6), findTarget(player, 18.0, false));
        switch (ability.effect()) {
            case "light_ray" -> {
                LivingEntity target = findTarget(player, 18.0, false);
                if (impactBlockIfFirst(player, target, 18.0, 1.0F, VerdenParticles.LIGHT_SHARD)) break;
                if (target == null) {
                    player.sendMessage(Text.translatable("message.verden_world.ability.no_target"), true);
                    return false;
                }
                float damage = rollCanonicalDamage(ability, player);
                if (damage <= 0.0F) return false;
                if (!CombatReactionService.strike(player, target, ability.effect(), damage)) return false;
                spawnTravelTrail(world, VerdenParticles.LIGHT_SHARD, player.getEyePos(),
                        new Vec3d(target.getX(), target.getBodyY(0.55), target.getZ()), 9);
                world.spawnParticles(VerdenParticles.LIGHT_SHARD, target.getX(), target.getBodyY(0.55),
                        target.getZ(), 18, 0.25, 0.35, 0.25, 0.035);
                world.playSound(null, target.getBlockPos(), net.minecraft.sound.SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,
                        net.minecraft.sound.SoundCategory.PLAYERS, 0.75F, 1.35F);
            }
            case "fireball" -> {
                LivingEntity target = findTarget(player, 18.0, false);
                if (impactBlockIfFirst(player, target, 18.0, 2.0F, VerdenParticles.FIRE_SPARK)) break;
                if (target == null) {
                    player.sendMessage(Text.translatable("message.verden_world.ability.no_target"), true);
                    return false;
                }
                float damage = rollCanonicalDamage(ability, player);
                if (damage <= 0.0F) return false;
                if (!CombatReactionService.strike(player, target, ability.effect(), damage)) return false;
                spawnTravelTrail(world, VerdenParticles.FIRE_SPARK, player.getEyePos(),
                        new Vec3d(target.getX(), target.getBodyY(0.5), target.getZ()), 11);
                world.spawnParticles(VerdenParticles.FIRE_SPARK, target.getX(), target.getBodyY(0.5),
                        target.getZ(), 28, 0.45, 0.4, 0.45, 0.06);
                
                world.playSound(null, target.getBlockPos(), net.minecraft.sound.SoundEvents.ENTITY_BLAZE_SHOOT,
                        net.minecraft.sound.SoundCategory.PLAYERS, 0.85F, 0.8F);
            }
            case "soul_steal", "life_drain" -> {
                LivingEntity target = findTarget(player, 18.0, false);
                if (target == null) {
                    player.sendMessage(Text.translatable("message.verden_world.ability.no_target"), true);
                    return false;
                }
                float damage = rollCanonicalDamage(ability, player);
                if (damage <= 0.0F) return false;
                float healthBefore = target.getHealth();
                if (!CombatReactionService.strike(player, target, ability.effect(), damage)) return false;
                // "Rouba vida": recupera no máximo o que o alvo realmente perdeu.
                if (ability.effect().equals("life_drain"))
                    player.heal(Math.max(0.0F, healthBefore - target.getHealth()));
                world.spawnParticles(VerdenParticles.LIGHT_SHARD, target.getX(),
                        target.getBodyY(0.55), target.getZ(), 20, 0.3, 0.4, 0.3, 0.05);
            }
            case "healing_ally" -> {
                LivingEntity target = findTarget(player, 8.0, true);
                if (target == null || !io.github.lukvi.verdenworld.core.AbilityEffectPolicy
                        .canApplyAllyHealing(player.isTeammate(target), target.getHealth(), target.getMaxHealth())) {
                    player.sendMessage(Text.translatable("message.verden_world.ability.ally_heal_target"), true);
                    return false;
                }
                target.heal(2.0F);
                world.spawnParticles(VerdenParticles.HEALING_MOTE, target.getX(), target.getBodyY(0.7),
                        target.getZ(), 6, 0.35, 0.4, 0.35, 0.02);
                world.playSound(null, target.getBlockPos(), net.minecraft.sound.SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,
                        net.minecraft.sound.SoundCategory.PLAYERS, 0.8F, 1.0F);
            }
            case "timed_invulnerability" -> {
                var profile = io.github.lukvi.verdenworld.core.AbilityRuleProfile.parse(ability.description());
                int durationSeconds = profile.durationSeconds().orElse(0);
                if (durationSeconds <= 0) {
                    player.sendMessage(Text.translatable("message.verden_world.ability.not_adapted"), true);
                    return false;
                }
                long now = PlayerProgressState.persistentWorldTime(world);
                PlayerProgressState.get(world).applyAbilityInvulnerability(
                        player.getUuid(), now + Math.min(durationSeconds, MAX_INVULNERABLE_SECONDS) * 20L);
                world.spawnParticles(VerdenParticles.LIGHT_SHARD, player.getX(), player.getBodyY(0.7),
                        player.getZ(), 28, 0.48, 0.58, 0.48, 0.04);
                world.playSound(null, player.getBlockPos(), net.minecraft.sound.SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,
                        net.minecraft.sound.SoundCategory.PLAYERS, 1.0F, 1.3F);
                player.sendMessage(Text.translatable("message.verden_world.combat.invulnerability_created",
                        Math.min(durationSeconds, MAX_INVULNERABLE_SECONDS)), true);
            }
            case "hit_shield" -> {
                var profile = io.github.lukvi.verdenworld.core.AbilityRuleProfile.parse(ability.description());
                if (profile.hitsToBreak().isEmpty()) {
                    player.sendMessage(Text.translatable("message.verden_world.ability.not_adapted"), true);
                    return false;
                }
                int hits = profile.hitsToBreak().getAsInt();
                int durationSeconds = profile.durationSeconds().orElse(0);
                long now = PlayerProgressState.persistentWorldTime(world);
                long expiresAt = durationSeconds > 0 ? now + durationSeconds * 20L : 0L;
                PlayerProgressState.get(world).applyCombatShield(player.getUuid(), hits, expiresAt);
                SimpleParticleType shieldParticle = ability.name().equals("Escudo de Fogo")
                        ? VerdenParticles.FIRE_SPARK : VerdenParticles.LIGHT_SHARD;
                world.spawnParticles(shieldParticle, player.getX(), player.getBodyY(0.7), player.getZ(),
                        18, 0.42, 0.55, 0.42, 0.035);
                world.playSound(null, player.getBlockPos(), net.minecraft.sound.SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,
                        net.minecraft.sound.SoundCategory.PLAYERS, 0.9F, 1.15F);
                if (durationSeconds > 0) {
                    player.sendMessage(Text.translatable("message.verden_world.combat.shield_created_timed",
                            hits, durationSeconds / 60), true);
                } else {
                    player.sendMessage(Text.translatable("message.verden_world.combat.shield_created", hits), true);
                }
            }
            case "invisibility" -> {
                var profile = io.github.lukvi.verdenworld.core.AbilityRuleProfile.parse(ability.description());
                int durationSeconds = profile.durationSeconds().orElse(0);
                if (durationSeconds <= 0) {
                    player.sendMessage(Text.translatable("message.verden_world.ability.not_adapted"), true);
                    return false;
                }
                applyInvisibility(player, world, durationSeconds * 20);
            }
            case "night_invisibility" -> {
                long dayTime = world.getServer().getOverworld().getTimeOfDay() % 24000L;
                if (dayTime < 13000L || dayTime >= 23000L) {
                    player.sendMessage(Text.translatable("message.verden_world.ability.not_night"), true);
                    return false;
                }
                int ticks = (int) Math.min(23000L - dayTime, 12000L);
                applyInvisibility(player, world, ticks);
            }
            case "blink" -> {
                if (!blinkForward(player, world, 50.0)) return false;
            }
            case "sonic_note" -> {
                LivingEntity target = findTarget(player, 18.0, false);
                if (impactBlockIfFirst(player, target, 18.0, 0.6F, VerdenParticles.LIGHT_SHARD)) break;
                if (target == null) {
                    player.sendMessage(Text.translatable("message.verden_world.ability.no_target"), true);
                    return false;
                }
                float damage = rollCanonicalDamage(ability, player);
                if (damage <= 0.0F) return false;
                if (!CombatReactionService.strike(player, target, ability.effect(), damage)) return false;
                spawnTravelTrail(world, VerdenParticles.LIGHT_SHARD, player.getEyePos(),
                        new Vec3d(target.getX(), target.getBodyY(0.55), target.getZ()), 8);
                world.spawnParticles(VerdenParticles.LIGHT_SHARD, target.getX(), target.getBodyY(0.6),
                        target.getZ(), 14, 0.28, 0.32, 0.28, 0.03);
                world.playSound(null, target.getBlockPos(), net.minecraft.sound.SoundEvents.BLOCK_NOTE_BLOCK_HARP.value(),
                        net.minecraft.sound.SoundCategory.PLAYERS, 0.9F, 1.4F);
            }
            default -> {
                player.sendMessage(Text.translatable("message.verden_world.ability.not_playable"), true);
                return false;
            }
        }
        return true;
    }

    private static void applyInvisibility(ServerPlayerEntity player, ServerWorld world, int ticks) {
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.INVISIBILITY, ticks, 0, false, false, true));
        world.spawnParticles(VerdenParticles.LIGHT_SHARD, player.getX(), player.getBodyY(0.6), player.getZ(),
                16, 0.35, 0.5, 0.35, 0.02);
        world.playSound(null, player.getBlockPos(), net.minecraft.sound.SoundEvents.ENTITY_ILLUSIONER_MIRROR_MOVE,
                net.minecraft.sound.SoundCategory.PLAYERS, 0.7F, 1.2F);
        player.sendMessage(Text.translatable("message.verden_world.ability.invisible",
                Math.max(1, ticks / 20)), true);
    }

    /** Teleporte ao longo do olhar, até o alcance do texto, parando antes de atravessar blocos. */
    static boolean blinkForward(ServerPlayerEntity player, ServerWorld world, double maxBlocks) {
        Vec3d look = player.getRotationVec(1.0F).normalize();
        Vec3d eye = player.getEyePos();
        BlockHitResult hit = world.raycast(new RaycastContext(eye, eye.add(look.multiply(maxBlocks)),
                RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.ANY, player));
        double travel = maxBlocks;
        if (hit.getType() == HitResult.Type.BLOCK) {
            travel = Math.max(0.0, eye.distanceTo(hit.getPos()) - 0.75);
        }
        Vec3d origin = player.getPos();
        for (double distance = travel; distance >= 1.0; distance -= 0.5) {
            Vec3d candidate = origin.add(look.multiply(distance));
            BlockPos feet = BlockPos.ofFloored(candidate.x, candidate.y, candidate.z);
            BlockPos head = feet.up();
            if (!world.getFluidState(feet).isEmpty() || !world.getFluidState(head).isEmpty()) continue;
            if (!world.getBlockState(feet).getCollisionShape(world, feet).isEmpty()) continue;
            if (!world.getBlockState(head).getCollisionShape(world, head).isEmpty()) continue;
            world.spawnParticles(VerdenParticles.LIGHT_SHARD, origin.x, origin.y + 0.8, origin.z,
                    12, 0.25, 0.4, 0.25, 0.02);
            player.requestTeleport(candidate.x, candidate.y, candidate.z);
            world.spawnParticles(VerdenParticles.LIGHT_SHARD, candidate.x, candidate.y + 0.8, candidate.z,
                    18, 0.3, 0.45, 0.3, 0.03);
            world.playSound(null, player.getBlockPos(), net.minecraft.sound.SoundEvents.ENTITY_ENDERMAN_TELEPORT,
                    net.minecraft.sound.SoundCategory.PLAYERS, 0.7F, 1.1F);
            return true;
        }
        player.sendMessage(Text.translatable("message.verden_world.ability.no_space"), true);
        return false;
    }

    /** Linha visual segmentada entre conjurador e alvo; a resolução do acerto continua no servidor. */
    private static void spawnTravelTrail(ServerWorld world, SimpleParticleType particle,
                                         Vec3d start, Vec3d end, int segments) {
        for (int step = 1; step <= segments; step++) {
            double progress = step / (double) (segments + 1);
            Vec3d point = start.lerp(end, progress);
            world.spawnParticles(particle, point.x, point.y, point.z,
                    1, 0.018, 0.018, 0.018, 0.002);
        }
    }

    /** Pequena manifestação no instante da conjuração, distinta do impacto no alvo. */
    private static void spawnCastingMotes(ServerPlayerEntity player, String effect) {
        SimpleParticleType particle = switch (effect) {
            case "fireball" -> VerdenParticles.FIRE_SPARK;
            case "light_ray", "sonic_note", "blink", "invisibility", "night_invisibility" -> VerdenParticles.LIGHT_SHARD;
            case "healing_ally" -> VerdenParticles.HEALING_MOTE;
            default -> null;
        };
        if (particle == null) return;
        int count = effect.equals("light_ray") ? 9 : 7;
        player.getServerWorld().spawnParticles(particle,
                player.getX(), player.getBodyY(0.72), player.getZ(),
                count, 0.24, 0.22, 0.24, 0.018);
    }

    private static float rollCanonicalDamage(AbilityInfo ability, ServerPlayerEntity player) {
        var expression = DiceRollPolicy.parseFirst(ability.description());
        if (expression.isEmpty()) {
            player.sendMessage(Text.translatable("message.verden_world.ability.no_damage_roll"), true);
            return 0.0F;
        }
        DiceRollPolicy.Expression dice = expression.get();
        int rolled = DiceRollPolicy.roll(dice, sides -> player.getRandom().nextInt(sides) + 1);
        int result = Math.round(CharacterAttributePolicy.scaleMagicDamage(rolled,
                PlayerProgressState.get(player.getServerWorld()).characterProgress(player.getUuid())
                        .attribute(CharacterProgress.Attribute.INTELLIGENCE)));
        String notation = dice.dice() + "d" + dice.sides()
                + (dice.modifier() > 0 ? "+" + dice.modifier()
                : dice.modifier() < 0 ? Integer.toString(dice.modifier()) : "");
        player.sendMessage(Text.translatable("message.verden_world.ability.damage_roll", notation, result)
                .formatted(net.minecraft.util.Formatting.GOLD), false);
        return result;
    }

    static LivingEntity findTarget(ServerPlayerEntity player, double range, boolean alliesOnly) {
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
                                               double range, float maxHardness, SimpleParticleType impactParticle) {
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
            player.getServerWorld().spawnParticles(impactParticle,
                    hit.getPos().x, hit.getPos().y, hit.getPos().z,
                    8, 0.18, 0.18, 0.18, 0.025);
            player.sendMessage(Text.translatable("message.verden_world.ability.block_broken", state.getBlock().getName()), true);
        }
        return true;
    }

    private record AbilityInfo(String id, String characterClass, String subclass, String name,
                               String description, int price, int auraCost, int cooldownTicks,
                               String effect, io.github.lukvi.verdenworld.core.AbilityOwnershipPolicy.Origin origin) { }

    private static boolean matchesCharacterPath(PlayerProgressState state, java.util.UUID playerId,
                                                AbilityInfo ability) {
        var sheet = state.characterSheet(playerId);
        return sheet.getString("class").equals(ability.characterClass())
                && sheet.getString("subclass").equals(ability.subclass());
    }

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
        if (spell != null) {
            return new AbilityInfo(id, io.github.lukvi.verdenworld.core.GrimoireSpells.BOOK,
                    spell.category(), spell.name(), spell.description(), spell.price(), spell.auraCost(),
                    spell.cooldownTicks(), "spell:" + spell.key(),
                    io.github.lukvi.verdenworld.core.AbilityOwnershipPolicy.Origin.GRIMOIRE_PURCHASED);
        }
        RpgCanon canon = VerdenWorldMod.rpgCanon();
        for (RpgCanon.CharacterClass characterClass : canon.classes().values()) {
            for (RpgCanon.Subclass subclass : characterClass.subclasses().values()) {
                for (RpgCanon.Ability ability : subclass.abilities()) {
                    String key = id(characterClass.name(), subclass.name(), ability.name());
                    if (!key.equals(id)) continue;
                    var adaptation = io.github.lukvi.verdenworld.core.AbilityAdaptationPolicy.resolve(
                            characterClass.name(), subclass.name(), ability.name(), ability.description());
                    if (adaptation.isEmpty()) {
                        return new AbilityInfo(key, characterClass.name(), subclass.name(),
                                ability.name(), ability.description(), 0, 0, 0, "unimplemented",
                                io.github.lukvi.verdenworld.core.AbilityOwnershipPolicy.Origin.CLASS_INNATE);
                    }
                    var supported = adaptation.get();
                    return new AbilityInfo(key, characterClass.name(), subclass.name(),
                            ability.name(), ability.description(), 0, supported.auraCost(),
                            supported.cooldownTicks(), supported.effect(),
                            io.github.lukvi.verdenworld.core.AbilityOwnershipPolicy.Origin.CLASS_INNATE);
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
