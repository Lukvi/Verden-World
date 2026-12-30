package io.github.lukvi.verdenworld.clothing;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.block.HearthBlock;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.item.Items;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.state.property.Properties;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import io.github.lukvi.verdenworld.world.ShopSpots;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Frio e calor por região e hora. Os efeitos atrapalham, mas nunca causam dano. */
final class ClimateService {
    private static final Map<UUID, Integer> LAST = new HashMap<>();
    private static final Map<UUID, Integer> OUTSIDE = new HashMap<>();
    private static final Map<UUID, Long> WARM = new HashMap<>(), COOL = new HashMap<>();
    private static final Map<UUID, Integer> WET = new HashMap<>();
    private static final DustParticleEffect SAND =
            new DustParticleEffect(new org.joml.Vector3f(0.85F, 0.68F, 0.42F), 2.2F);
    private static VerdenTerrain terrain;

    static void register() {
        PayloadTypeRegistry.playS2C().register(TemperaturePayload.ID, TemperaturePayload.CODEC);
        try {
            terrain = VerdenTerrain.loadFromClasspath();
        } catch (IOException e) {
            VerdenWorldMod.LOG.warn("Clima regional indisponível", e);
        }
        ServerTickEvents.END_WORLD_TICK.register(ClimateService::tick);
    }

    private static void tick(ServerWorld world) {
        if (world.getRegistryKey() != World.OVERWORLD) return;
        for (ServerPlayerEntity player : world.getPlayers()) {
            boolean exempt = player.isCreative() || player.isSpectator();
            if (!exempt) {
                meals(world, player);
                signs(world, player);
                storms(world, player);
            }
            if (world.getTime() % 100 == 0) placeShops(world, player);
            if (world.getTime() % 20 != 0) continue;
            if (exempt) {
                LAST.remove(player.getUuid());
                OUTSIDE.remove(player.getUuid());
                ServerPlayNetworking.send(player, new TemperaturePayload(99, 0));
            } else feel(world, player);
        }
    }

    private static boolean near(double x, double z, String id, int reach) {
        Location at = terrain == null ? null : terrain.byId.get(id);
        return at != null && Math.hypot(x - at.x, z - at.z) < reach;
    }

    private static int environment(ServerWorld world, BlockPos pos) {
        boolean night = world.getTimeOfDay() % 24000 > 13000;
        if (near(pos.getX(), pos.getZ(), "flerin", 700)) return night ? -3 : 6;
        if (near(pos.getX(), pos.getZ(), "veroogh", 700)) return night ? -8 : -6;
        if (near(pos.getX(), pos.getZ(), "montainezz", 500)) return night ? -6 : -4;
        float biome = world.getBiome(pos).value().getTemperature();
        if (biome < 0.2F) return -5;
        if (biome > 1.5F) return night ? -2 : 5;
        return 0;
    }

    private static void feel(ServerWorld world, ServerPlayerEntity player) {
        BlockPos pos = player.getBlockPos();
        int outside = environment(world, pos);
        boolean open = world.isSkyVisible(pos.up());
        int storm = open ? storm(world, outside) : 0;
        outside += storm * 4;
        // Teto protege: sombra no calor e abrigo no frio.
        if (!open) outside /= 3;
        boolean wet = wetness(world, player, pos);
        int clothes = 0;
        for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            var stack = player.getEquippedStack(slot);
            if (stack.getItem() instanceof ClothingItem piece) clothes += piece.warmth;
            else if (!stack.isEmpty()) clothes += 1;
        }
        long now = world.getTime();
        if (WARM.getOrDefault(player.getUuid(), 0L) > now) clothes += 4;
        if (COOL.getOrDefault(player.getUuid(), 0L) > now) clothes -= 4;
        if (outside < 0 && nearFire(world, pos)) clothes += 6;
        // Roupa molhada gela; no calor, refresca.
        if (wet) clothes -= 3;
        int body = outside + clothes;
        OUTSIDE.put(player.getUuid(), outside);
        ServerPlayNetworking.send(player, new TemperaturePayload(outside == 0 && !wet ? 0 : body,
                (wet ? 1 : 0) | (storm < 0 ? 2 : storm > 0 ? 4 : 0)));
        int state = (outside < 0 || wet && outside == 0) && body < -2 ? (body < -5 ? -2 : -1)
                : outside > 0 && body > 2 ? (body > 5 ? 2 : 1) : 0;
        if (state < 0) {
            effect(player, StatusEffects.SLOWNESS);
            if (state == -2) effect(player, StatusEffects.MINING_FATIGUE);
        } else if (state > 0) {
            effect(player, StatusEffects.HUNGER);
            if (state == 2) effect(player, StatusEffects.WEAKNESS);
        }
        Integer before = LAST.put(player.getUuid(), state);
        if (before == null ? state != 0 : before != state) {
            player.sendMessage(Text.literal(switch (state) {
                case -2 -> "Você está congelando. Vista roupas quentes ou procure abrigo.";
                case -1 -> "Você está com frio.";
                case 1 -> "Você está com calor.";
                case 2 -> "O calor está sufocante. Vista roupas leves ou procure sombra.";
                default -> "Sua temperatura está agradável.";
            }).formatted(state < 0 ? Formatting.AQUA : state > 0 ? Formatting.GOLD : Formatting.GREEN), true);
        }
    }

    private static void effect(ServerPlayerEntity player,
                               net.minecraft.registry.entry.RegistryEntry<net.minecraft.entity.effect.StatusEffect> type) {
        player.addStatusEffect(new StatusEffectInstance(type, 140, 0, true, false, true));
    }

    private static void placeShops(ServerWorld world, ServerPlayerEntity player) {
        if (terrain == null) return;
        var shared = VerdenWorldMod.terrain();
        for (Location town : shared.locations) {
            if (town.pending || !town.isSettlement()
                    || Math.abs(player.getX() - town.x) > 700 || Math.abs(player.getZ() - town.z) > 700) continue;
            for (ShopSpots.Shop shop : ShopSpots.of(shared, town.id)) {
                if (shop.trade().equals("TAILOR") && Math.hypot(player.getX() - shop.attendant().x(),
                        player.getZ() - shop.attendant().z()) < 48)
                    TailorShops.furnish(world, shop, TailorGoods.region(town));
            }
        }
    }

    private static boolean nearFire(ServerWorld world, BlockPos pos) {
        for (BlockPos at : BlockPos.iterate(pos.add(-3, -1, -3), pos.add(3, 2, 3))) {
            BlockState state = world.getBlockState(at);
            if (state.isOf(Blocks.FIRE) || state.isOf(Blocks.LAVA) || state.getBlock() instanceof HearthBlock) return true;
            if (state.isIn(BlockTags.CAMPFIRES) && state.get(Properties.LIT)) return true;
        }
        return false;
    }

    static void drink(ServerPlayerEntity player, boolean hot) {
        long until = player.getServerWorld().getTime() + 2400;
        (hot ? WARM : COOL).put(player.getUuid(), until);
    }

    /** Sopas aquecem; bebidas e frutas refrescam. Cada efeito dura dois minutos. */
    private static void meals(ServerWorld world, ServerPlayerEntity player) {
        if (!player.isUsingItem() || player.getItemUseTimeLeft() > 1) return;
        var stack = player.getActiveItem();
        String id = Registries.ITEM.getId(stack.getItem()).getPath();
        long until = world.getTime() + 2400;
        if (id.contains("stew") || id.contains("soup") || id.contains("ensopado")) WARM.put(player.getUuid(), until);
        else if (stack.isOf(Items.POTION) || stack.isOf(Items.MELON_SLICE) || stack.isOf(Items.SWEET_BERRIES))
            COOL.put(player.getUuid(), until);
    }

    /** -1 nevasca, 1 tempestade de areia, 0 tempo calmo. Cada janela dura três minutos. */
    private static int storm(ServerWorld world, int outside) {
        if (outside > -4 && outside < 4) return 0;
        long window = world.getTime() / 3600;
        if (Math.floorMod(window * 7919 + (outside < 0 ? 1 : 3), 5) != 0) return 0;
        return outside < 0 ? -1 : 1;
    }

    /** Água e chuva molham; fogo seca depressa, o tempo seca devagar. */
    private static boolean wetness(ServerWorld world, ServerPlayerEntity player, BlockPos pos) {
        int left = WET.getOrDefault(player.getUuid(), 0);
        if (player.isTouchingWater() || world.hasRain(pos.up())) left = 90;
        else left -= nearFire(world, pos) ? 15 : 1;
        WET.put(player.getUuid(), Math.max(0, left));
        return left > 0;
    }

    /** Vento com neve ou nuvens de areia em volta de quem está ao relento. */
    private static void storms(ServerWorld world, ServerPlayerEntity player) {
        if (world.getTime() % 4 != 0 || !world.isSkyVisible(player.getBlockPos().up())) return;
        int storm = storm(world, OUTSIDE.getOrDefault(player.getUuid(), 0));
        if (storm == 0) return;
        var random = world.getRandom();
        for (int i = 0; i < 24; i++) {
            double x = player.getX() + random.nextDouble() * 16 - 10, y = player.getY() + random.nextDouble() * 5,
                    z = player.getZ() + random.nextDouble() * 16 - 8;
            if (storm < 0)
                world.spawnParticles(player, ParticleTypes.SNOWFLAKE, false, x, y, z, 0, 1.0, -0.15, 0.3, 0.55);
            else
                world.spawnParticles(player, SAND, false, x, y, z, 2, 0.5, 0.3, 0.5, 0.0);
        }
        if (world.getTime() % 60 == 0) player.playSoundToPlayer(SoundEvents.ITEM_ELYTRA_FLYING,
                SoundCategory.WEATHER, 0.25F, storm < 0 ? 0.6F : 0.8F);
    }

    /** Geada na borda da tela, vapor da respiração e suor. */
    private static void signs(ServerWorld world, ServerPlayerEntity player) {
        int state = LAST.getOrDefault(player.getUuid(), 0);
        // Abaixo de 140 a geada aparece sem causar dano.
        if (state < 0) player.setFrozenTicks(Math.max(player.getFrozenTicks(), state == -2 ? 115 : 60));
        if (world.getTime() % 50 != 0) return;
        double x = player.getX() + player.getRotationVector().x * 0.4, z = player.getZ() + player.getRotationVector().z * 0.4;
        if (OUTSIDE.getOrDefault(player.getUuid(), 0) < 0)
            world.spawnParticles(ParticleTypes.CLOUD, x, player.getEyeY() - 0.2, z, 3, 0.05, 0.03, 0.05, 0.005);
        if (state > 0)
            world.spawnParticles(ParticleTypes.FALLING_WATER, player.getX(), player.getEyeY() + 0.2, player.getZ(),
                    state * 3, 0.25, 0.1, 0.25, 0);
    }
}
