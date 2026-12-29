package io.github.lukvi.verdenworld.clothing;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Frio e calor por região e hora. Os efeitos atrapalham, mas nunca causam dano. */
final class ClimateService {
    private static final Map<UUID, Integer> LAST = new HashMap<>();
    private static VerdenTerrain terrain;

    static void register() {
        try {
            terrain = VerdenTerrain.loadFromClasspath();
        } catch (IOException e) {
            VerdenWorldMod.LOG.warn("Clima regional indisponível", e);
        }
        ServerTickEvents.END_WORLD_TICK.register(ClimateService::tick);
    }

    private static void tick(ServerWorld world) {
        if (world.getRegistryKey() != World.OVERWORLD || world.getTime() % 100 != 0) return;
        for (ServerPlayerEntity player : world.getPlayers()) {
            placeShops(world, player);
            if (!player.isCreative() && !player.isSpectator()) feel(world, player);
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
        // Teto protege: sombra no calor e abrigo no frio.
        if (!world.isSkyVisible(pos.up())) outside /= 3;
        int clothes = 0;
        for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            var stack = player.getEquippedStack(slot);
            if (stack.getItem() instanceof ClothingItem piece) clothes += piece.warmth;
            else if (!stack.isEmpty()) clothes += 1;
        }
        int body = outside + clothes;
        int state = outside < 0 && body < -2 ? (body < -5 ? -2 : -1)
                : outside > 0 && body > 2 ? (body > 5 ? 2 : 1) : 0;
        if (state < 0) {
            effect(player, StatusEffects.SLOWNESS);
            if (state == -2) effect(player, StatusEffects.MINING_FATIGUE);
        } else if (state > 0) {
            effect(player, StatusEffects.HUNGER);
            if (state == 2) effect(player, StatusEffects.WEAKNESS);
        }
        Integer before = LAST.put(player.getUuid(), state);
        if (state != 0 || (before != null && before != 0)) {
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

    /** Monta os balcões junto aos mercados quando um jogador chega perto. Também vale em mundos antigos. */
    private static void placeShops(ServerWorld world, ServerPlayerEntity player) {
        shop(world, player, "flerin", 235, 78);
        shop(world, player, "veroogh", -105, 104);
        shop(world, player, "jord", -145, 119);
        shop(world, player, "nagdaar", 8, 40);
    }

    private static void shop(ServerWorld world, ServerPlayerEntity player, String id, int dx, int dz) {
        Location at = terrain == null ? null : terrain.byId.get(id);
        if (at == null || Math.hypot(player.getX() - at.x - dx, player.getZ() - at.z - dz) > 64) return;
        counter(world, at.x + dx, at.z + dz, Clothing.SHOP);
        counter(world, at.x + dx + 3, at.z + dz, Clothing.ATELIER);
    }

    private static void counter(ServerWorld world, int x, int z, net.minecraft.block.Block block) {
        BlockPos top = new BlockPos(x, world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z), z);
        if (!world.getBlockState(top.down()).isOf(block)) world.setBlockState(top, block.getDefaultState());
    }
}
