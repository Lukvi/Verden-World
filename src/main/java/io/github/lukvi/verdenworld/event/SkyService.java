package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.PlayerProgress;
import io.github.lukvi.verdenworld.core.SkyPolicy;
import io.github.lukvi.verdenworld.core.SkyPolicy.Sign;
import io.github.lukvi.verdenworld.network.VerdenEventPayload;
import io.github.lukvi.verdenworld.network.VerdenSkyPayload;
import io.github.lukvi.verdenworld.network.VerdenStarPayload;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import io.github.lukvi.verdenworld.player.SkyState;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.Block;
import net.minecraft.block.CropBlock;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** O Céu de Verden no servidor: acender estrelas e fazer cada uma valer. */
public final class SkyService {
    private SkyService() { }

    private static final Map<UUID, Long> SHELTERED = new HashMap<>();
    private static final long SHELTER_REST = 20L * 180L;

    private record Boon(String star, RegistryEntry<EntityAttribute> attribute, double value, Operation operation) { }

    private static List<Boon> boons() {
        return List.of(
                new Boon("braco", EntityAttributes.GENERIC_ATTACK_DAMAGE, 2.0, Operation.ADD_VALUE),
                new Boon("couraca", EntityAttributes.GENERIC_ARMOR, 4.0, Operation.ADD_VALUE),
                new Boon("passo", EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.08, Operation.ADD_MULTIPLIED_TOTAL),
                new Boon("gato", EntityAttributes.GENERIC_SAFE_FALL_DISTANCE, 3.0, Operation.ADD_VALUE),
                new Boon("punho", EntityAttributes.PLAYER_BLOCK_BREAK_SPEED, 0.25, Operation.ADD_MULTIPLIED_TOTAL),
                new Boon("alcance", EntityAttributes.PLAYER_BLOCK_INTERACTION_RANGE, 1.0, Operation.ADD_VALUE),
                new Boon("anzol", EntityAttributes.GENERIC_LUCK, 2.0, Operation.ADD_VALUE),
                new Boon("fartura", EntityAttributes.GENERIC_MAX_HEALTH, 4.0, Operation.ADD_VALUE));
    }

    public static void register() {
        PayloadTypeRegistry.playS2C().register(VerdenSkyPayload.ID, VerdenSkyPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(VerdenStarPayload.ID, VerdenStarPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(VerdenStarPayload.ID,
                (payload, context) -> light(context.player(), payload.star()));
        CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) ->
                dispatcher.register(CommandManager.literal("ceu").executes(context -> {
                    open(context.getSource().getPlayerOrThrow());
                    return 1;
                })));
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 10 != 0) return;
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) tick(player);
        });
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (!(source.getAttacker() instanceof ServerPlayerEntity player) || !(entity instanceof HostileEntity))
                return;
            if (lit(player, "folego")) player.heal(3.0F);
            if (lit(player, "sorte") && player.getRandom().nextInt(10) == 0)
                ShopTradeService.give(player, VerdenWorldMod.MONTER, 1);
        });
        PlayerBlockBreakEvents.AFTER.register((world, breaker, pos, state, blockEntity) -> {
            if (!(world instanceof ServerWorld server) || !(breaker instanceof ServerPlayerEntity player)
                    || player.isCreative()) return;
            if (state.getBlock() instanceof CropBlock crop && crop.isMature(state)) {
                if (lit(player, "verde") && player.getRandom().nextInt(2) == 0) Block.dropStacks(state, server, pos);
            } else if (Registries.BLOCK.getId(state.getBlock()).getPath().endsWith("_ore")
                    && lit(player, "veio") && player.getRandom().nextInt(4) == 0) {
                ItemStack tool = player.getMainHandStack();
                if (!player.canHarvest(state)) return;
                List<ItemStack> drops = Block.getDroppedStacks(state, server, pos, blockEntity, player, tool);
                // Com Toque Suave o próprio minério cai; dobrar isso o multiplicaria sem fim.
                if (drops.stream().anyMatch(stack -> stack.isOf(state.getBlock().asItem()))) return;
                drops.forEach(stack -> Block.dropStack(server, pos, stack));
            }
        });
    }

    static boolean lit(ServerPlayerEntity player, String star) {
        return SkyState.get(player.getServerWorld()).of(player.getUuid()).lit.contains(star);
    }

    /** Quem tem Boa Lábia recebe mais pelo trabalho. */
    static int wage(ServerPlayerEntity player, int pay) {
        return lit(player, "labia") ? Math.round(pay * 1.1F) : pay;
    }

    private static PlayerProgress progress(ServerPlayerEntity player) {
        return PlayerProgressState.get(player.getServerWorld()).get(player.getUuid());
    }

    static void open(ServerPlayerEntity player) {
        NbtCompound data = new NbtCompound(), xp = new NbtCompound();
        PlayerProgress progress = progress(player);
        progress.skills().forEach((skill, value) -> xp.putLong(skill.name(), value.experience()));
        data.put("xp", xp);
        data.putString("lit", String.join(",",
                SkyState.get(player.getServerWorld()).of(player.getUuid()).lit));
        ServerPlayNetworking.send(player, new VerdenSkyPayload(data));
    }

    static void light(ServerPlayerEntity player, String id) {
        SkyState state = SkyState.get(player.getServerWorld());
        SkyState.Sky sky = state.of(player.getUuid());
        PlayerProgress progress = progress(player);
        int points = SkyPolicy.points(progress.totalLevels(), sky.lit.size());
        for (Sign sign : Sign.values())
            for (int tier = 0; tier < sign.stars.size(); tier++) {
                var star = sign.stars.get(tier);
                if (!star.id().equals(id)) continue;
                if (SkyPolicy.state(sign, tier, sign.level(progress), sky.lit, points) != SkyPolicy.State.READY)
                    return;
                sky.lit.add(id);
                sky.announced = points - 1;
                state.markDirty();
                apply(player, sky);
                player.playSoundToPlayer(SoundEvents.BLOCK_BEACON_POWER_SELECT, SoundCategory.PLAYERS, 0.9F, 1.4F);
                open(player);
                return;
            }
    }

    /** Põe os bônus de atributo que faltam; depois de morrer eles voltam por aqui. */
    private static void apply(ServerPlayerEntity player, SkyState.Sky sky) {
        for (Boon boon : boons()) {
            if (!sky.lit.contains(boon.star())) continue;
            EntityAttributeInstance attribute = player.getAttributeInstance(boon.attribute());
            Identifier id = Identifier.of("verden_world", "sky_" + boon.star());
            if (attribute != null && !attribute.hasModifier(id))
                attribute.addPersistentModifier(new EntityAttributeModifier(id, boon.value(), boon.operation()));
        }
    }

    private static void tick(ServerPlayerEntity player) {
        if (!player.isAlive()) return;
        ServerWorld world = player.getServerWorld();
        SkyState state = SkyState.get(world);
        SkyState.Sky sky = state.of(player.getUuid());
        apply(player, sky);
        long time = Math.floorMod(world.getTimeOfDay(), 24000L);
        if (sky.lit.contains("coruja") && time >= 13000L && time < 23000L)
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 320, 0, true, false, true));
        if (sky.lit.contains("amparo") && player.getHealth() <= 6.0F
                && world.getServer().getOverworld().getTime() >= SHELTERED.getOrDefault(player.getUuid(), 0L)) {
            SHELTERED.put(player.getUuid(), world.getServer().getOverworld().getTime() + SHELTER_REST);
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 120, 1));
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 400, 0));
            banner(player, "AMPARO", "A Lanterna não deixa você cair");
        }
        int total = progress(player).totalLevels();
        int points = SkyPolicy.points(total, sky.lit.size());
        int all = Sign.values().length * 3;
        if (total > 0 && points > sky.announced && sky.lit.size() < all) {
            banner(player, "UMA ESTRELA ESPERA", "Olhe o céu: quadro da cidade ou /ceu");
        }
        if (total > 0 && points != sky.announced) {
            sky.announced = points;
            state.markDirty();
        }
    }

    private static void banner(ServerPlayerEntity player, String title, String sub) {
        NbtCompound data = new NbtCompound();
        data.putString("banner", title);
        data.putString("sub", sub);
        data.putInt("color", 0xFF9CB8F0);
        data.putBoolean("good", true);
        ServerPlayNetworking.send(player, new VerdenEventPayload(data));
    }
}
