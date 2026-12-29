package io.github.lukvi.verdenworld.event;

import com.mojang.brigadier.arguments.StringArgumentType;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.CityRelief;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.MarkPolicy;
import io.github.lukvi.verdenworld.core.YongChiPolicy;
import io.github.lukvi.verdenworld.entity.VerdenBossEntity;
import io.github.lukvi.verdenworld.entity.VerdenMentorEntity;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Mestre Yonjii (Templo Yak) e o Marcador (praça de Flerin). */
public final class MentorService {
    public static final EntityType<VerdenMentorEntity> YONJII = type("yonjii", 1.0F, 1.9F);
    public static final EntityType<VerdenMentorEntity> MARKER = type("marcador", 0.6F, 1.95F);

    private record Running(YongChiPolicy.Trial trial, Vec3d start, int masterId) { }

    private static final Map<UUID, Running> TRIALS = new HashMap<>();
    private static final Map<UUID, Long> READY = new HashMap<>();

    private MentorService() { }

    private static EntityType<VerdenMentorEntity> type(String name, float width, float height) {
        return Registry.register(Registries.ENTITY_TYPE, VerdenWorldMod.id(name),
                EntityType.Builder.<VerdenMentorEntity>create(VerdenMentorEntity::new, SpawnGroup.MISC)
                        .dimensions(width, height).build(name));
    }

    public static void register() {
        FabricDefaultAttributeRegistry.register(YONJII, MobEntity.createMobAttributes());
        FabricDefaultAttributeRegistry.register(MARKER, MobEntity.createMobAttributes());
        egg("yonjii_spawn_egg", YONJII, 0xF2EFE8, 0x1C1B20);
        egg("marcador_spawn_egg", MARKER, 0x2A2633, 0xE8C454);
        ServerTickEvents.END_WORLD_TICK.register(MentorService::tick);
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (player instanceof ServerPlayerEntity server && !player.isSpectator() && player.isSneaking()
                    && player.getMainHandStack().isEmpty() && entity instanceof LivingEntity target
                    && target instanceof Monster && target.isAlive() && strike(server, target))
                return ActionResult.SUCCESS;
            return ActionResult.PASS;
        });
        CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) ->
                dispatcher.register(CommandManager.literal("verdenmarca")
                        .then(CommandManager.argument("marca", StringArgumentType.word()).executes(context -> {
                            ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                            return choose(player, StringArgumentType.getString(context, "marca")) ? 1 : 0;
                        }))));
    }

    static void egg(String path, EntityType<? extends MobEntity> type, int primary, int secondary) {
        Item egg = Registry.register(Registries.ITEM, VerdenWorldMod.id(path),
                new SpawnEggItem(type, primary, secondary, new Item.Settings()));
        for (var group : List.of(ItemGroups.SPAWN_EGGS,
                RegistryKey.of(RegistryKeys.ITEM_GROUP, VerdenWorldMod.id("verden"))))
            ItemGroupEvents.modifyEntriesEvent(group).register(entries -> entries.add(egg));
    }

    private static Text say(String key, Object... args) {
        return Text.translatable("message.verden_world.mentor." + key, args);
    }

    public static void talk(ServerPlayerEntity player, VerdenMentorEntity master) {
        if (master.getType() == LegendService.DAN) {
            LegendService.talk(player);
            return;
        }
        MentorState state = MentorState.get(player.server);
        if (master.getType() == YONJII) {
            if (state.knowsStrike(player.getUuid())) {
                player.sendMessage(say("yonjii.again").copy().formatted(Formatting.GREEN), false);
            } else if (!TRIALS.containsKey(player.getUuid())) {
                TRIALS.put(player.getUuid(), new Running(new YongChiPolicy.Trial(), player.getPos(), master.getId()));
                player.sendMessage(say("yonjii.intro").copy().formatted(Formatting.GREEN), false);
                player.sendMessage(say("yonjii.rules").copy().formatted(Formatting.GRAY), false);
            }
            return;
        }
        player.sendMessage(say("marker.intro", MarkPolicy.PRICE).copy().formatted(Formatting.GOLD), false);
        String current = state.mark(player.getUuid());
        for (MarkPolicy.Mark mark : MarkPolicy.Mark.values()) {
            MutableText line = Text.literal("[ ").append(say("mark." + mark.id)).append(" ]")
                    .formatted(mark.id.equals(current) ? Formatting.GREEN : Formatting.YELLOW)
                    .styled(style -> style.withClickEvent(
                            new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/verdenmarca " + mark.id)));
            player.sendMessage(line, false);
        }
    }

    /** Grava a marca escolhida; só vale perto do Marcador. */
    private static boolean choose(ServerPlayerEntity player, String id) {
        MarkPolicy.Mark mark = MarkPolicy.byId(id);
        if (mark == null || player.getServerWorld().getEntitiesByType(MARKER,
                player.getBoundingBox().expand(8.0D), entity -> entity.isAlive()).isEmpty()) {
            player.sendMessage(say("marker.far"), true);
            return false;
        }
        MentorState state = MentorState.get(player.server);
        if (mark.id.equals(state.mark(player.getUuid()))) return false;
        if (!player.getAbilities().creativeMode) {
            if (player.getInventory().count(Items.EMERALD) < MarkPolicy.PRICE) {
                player.sendMessage(say("marker.poor", MarkPolicy.PRICE), true);
                return false;
            }
            int left = MarkPolicy.PRICE;
            for (int slot = 0; slot < player.getInventory().size() && left > 0; slot++) {
                ItemStack stack = player.getInventory().getStack(slot);
                if (!stack.isOf(Items.EMERALD)) continue;
                int taken = Math.min(left, stack.getCount());
                stack.decrement(taken);
                left -= taken;
            }
        }
        state.setMark(player.getUuid(), mark.id);
        apply(player, mark.id);
        ServerWorld world = player.getServerWorld();
        MagicVfx.burst(world, player.getPos().add(0.0D, 1.1D, 0.0D), "light", 30, 0.4D);
        world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE, SoundCategory.PLAYERS, 1.0F, 1.2F);
        player.sendMessage(say("marker.done").copy().formatted(Formatting.GOLD), false);
        return true;
    }

    /** Mantém só o bônus da marca atual (a morte apaga os atributos, então é reposto). */
    private static void apply(ServerPlayerEntity player, String current) {
        for (MarkPolicy.Mark mark : MarkPolicy.Mark.values()) {
            RegistryEntry<EntityAttribute> attribute = switch (mark) {
                case VIGOR -> EntityAttributes.GENERIC_MAX_HEALTH;
                case PASSO -> EntityAttributes.GENERIC_MOVEMENT_SPEED;
                case GUARDA -> EntityAttributes.GENERIC_ARMOR;
                case FORCA -> EntityAttributes.GENERIC_ATTACK_DAMAGE;
            };
            EntityAttributeInstance instance = player.getAttributeInstance(attribute);
            if (instance == null) continue;
            Identifier key = VerdenWorldMod.id("mark_" + mark.id);
            if (!mark.id.equals(current)) instance.removeModifier(key);
            else if (!instance.hasModifier(key)) instance.addPersistentModifier(new EntityAttributeModifier(key,
                    mark.amount, mark == MarkPolicy.Mark.PASSO ? EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                    : EntityAttributeModifier.Operation.ADD_VALUE));
        }
    }

    /** Yong Chi Ang: acerta os pontos de pressão e desarma sem golpe pesado. */
    private static boolean strike(ServerPlayerEntity player, LivingEntity target) {
        ServerWorld world = player.getServerWorld();
        if (!MentorState.get(player.server).knowsStrike(player.getUuid())) return false;
        long now = world.getTime();
        Long ready = READY.get(player.getUuid());
        if (ready != null && now < ready && ready - now <= YongChiPolicy.COOLDOWN) return false;
        READY.put(player.getUuid(), now + YongChiPolicy.COOLDOWN);
        target.damage(player.getDamageSources().playerAttack(player), YongChiPolicy.DAMAGE);
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 100, 1));
        if (!(target instanceof VerdenBossEntity))
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 50, 3));
        player.swingHand(net.minecraft.util.Hand.MAIN_HAND, true);
        MagicVfx.burst(world, target.getPos().add(0.0D, target.getHeight() * 0.6D, 0.0D), "light", 18, 0.25D);
        world.playSound(null, target.getBlockPos(), SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, SoundCategory.PLAYERS, 1.0F, 0.7F);
        player.sendMessage(say("strike"), true);
        return true;
    }

    private static void tick(ServerWorld world) {
        for (ServerPlayerEntity player : world.getPlayers()) trial(world, player);
        if (world.getTime() % 20L == 0L)
            for (ServerPlayerEntity player : world.getPlayers())
                apply(player, MentorState.get(player.server).mark(player.getUuid()));
        if (world.getTime() % 100L != 60L || world.getRegistryKey() != World.OVERWORLD
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        Location montainezz = VerdenWorldMod.terrain().byId.get("montainezz");
        if (montainezz != null)
            place(world, YONJII, montainezz.x + CityRelief.YAK_X, montainezz.z + CityRelief.YAK_Z + 3, -90.0F);
        Location flerin = VerdenWorldMod.terrain().byId.get("flerin");
        if (flerin != null) place(world, MARKER, flerin.x - 8, flerin.z + 8, 0.0F);
    }

    /** Põe o mestre no seu lugar quando alguém chega perto e ele não está lá. */
    static void place(ServerWorld world, EntityType<VerdenMentorEntity> type, int x, int z, float yaw) {
        if (world.getPlayers().stream().noneMatch(p -> Math.abs(p.getX() - x) < 48 && Math.abs(p.getZ() - z) < 48)
                || !world.shouldTickEntity(new BlockPos(x, 64, z))) return;
        List<? extends VerdenMentorEntity> found = world.getEntitiesByType(type,
                new Box(x - 24, world.getBottomY(), z - 24, x + 24, world.getTopY(), z + 24), entity -> entity.isAlive()
                        && !entity.getCommandTags().contains("verden_egg"));
        if (!found.isEmpty()) {
            // Se os dados do mundo demoraram a carregar e nasceu outro, fica só um.
            for (int i = 1; i < found.size(); i++) found.get(i).discard();
            return;
        }
        spawnAt(world, type, x, z, yaw);
    }

    /** Há espaço para alguém ficar: neve fina, tapete e capim não atrapalham. */
    static boolean free(ServerWorld world, BlockPos pos) {
        return world.getBlockState(pos).getCollisionShape(world, pos).getMax(net.minecraft.util.math.Direction.Axis.Y) <= 0.25D
                && world.getFluidState(pos).isEmpty();
    }

    static void spawnAt(ServerWorld world, EntityType<VerdenMentorEntity> type, int x, int z, float yaw) {
        BlockPos.Mutable pos = new BlockPos.Mutable(x, VerdenWorldMod.terrain().sample(x, z).surface, z);
        for (int i = 0; i < 24; i++, pos.move(0, 1, 0)) {
            if (free(world, pos.down()) || !free(world, pos) || !free(world, pos.up())) continue;
            VerdenMentorEntity master = type.create(world);
            if (master == null) return;
            master.refreshPositionAndAngles(x + 0.5, pos.getY(), z + 0.5, yaw, 0.0F);
            master.setBodyYaw(yaw);
            master.setHeadYaw(yaw);
            world.spawnEntity(master);
            return;
        }
    }

    private static void trial(ServerWorld world, ServerPlayerEntity player) {
        Running running = TRIALS.get(player.getUuid());
        if (running == null) return;
        if (world.getEntityById(running.masterId()) == null || !player.isAlive()) {
            TRIALS.remove(player.getUuid());
            return;
        }
        Vec3d moved = player.getPos().subtract(running.start());
        YongChiPolicy.Result result = running.trial().step(player.isSneaking(), Math.hypot(moved.x, moved.z));
        int tick = running.trial().tick();
        if (YongChiPolicy.waveStarts(tick)) {
            player.sendMessage(say("yonjii.water").copy().formatted(Formatting.AQUA, Formatting.BOLD), true);
            world.spawnParticles(ParticleTypes.SPLASH, player.getX(), player.getY() + 1.8, player.getZ(), 60, 0.6, 0.2, 0.6, 0.1);
            world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_PLAYER_SPLASH_HIGH_SPEED, SoundCategory.NEUTRAL, 0.8F, 1.2F);
        } else if (result == YongChiPolicy.Result.GOING && tick % 20 == 0) {
            player.sendMessage(say("yonjii.focus", (YongChiPolicy.DURATION - tick) / 20), true);
        }
        if (result == YongChiPolicy.Result.GOING) return;
        TRIALS.remove(player.getUuid());
        if (result == YongChiPolicy.Result.PASSED) {
            MentorState.get(player.server).learnStrike(player.getUuid());
            MagicVfx.construct(world, player.getPos(), "pillar", "light", 1.0F, 40);
            player.sendMessage(say("yonjii.passed").copy().formatted(Formatting.GREEN), false);
        } else {
            player.sendMessage(say("yonjii.fail." + result.name().toLowerCase(java.util.Locale.ROOT))
                    .copy().formatted(Formatting.RED), false);
        }
    }
}
