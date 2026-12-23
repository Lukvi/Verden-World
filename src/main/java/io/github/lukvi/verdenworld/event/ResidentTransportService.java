package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.TransportCatalog;
import io.github.lukvi.verdenworld.entity.ResidentPopulationCatalog;
import io.github.lukvi.verdenworld.entity.ResidentPopulationCatalog.Entry;
import io.github.lukvi.verdenworld.entity.VerdenCargoCartEntity;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.HorseEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.Heightmap;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Materializa pequenas caravanas perto dos jogadores, usando moradores existentes.
 * Circuitos locais são adaptações de gameplay, não rotas canônicas dos livros.
 */
public final class ResidentTransportService {
    private static final String HORSE_TAG = "verden_npc_vehicle_horse";
    private static final String CART_TAG = "verden_npc_caravan_cart";
    private static final String ORIGIN_X_PREFIX = "verden_origin_x_";
    private static final String ORIGIN_Z_PREFIX = "verden_origin_z_";
    private static final int MAX_CARAVANS_NEAR_PLAYER = 2;
    private static final int[][] ROUTE = {{16, 0}, {0, 16}, {-16, 0}, {0, -16}};
    private static final Map<String, Entry> ENTRY_BY_ID = indexEntries();

    private ResidentTransportService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(ResidentTransportService::tick);
    }

    private static Map<String, Entry> indexEntries() {
        Map<String, Entry> entries = new HashMap<>();
        for (Entry entry : ResidentPopulationCatalog.entries()) entries.put(entry.profile().id(), entry);
        return Map.copyOf(entries);
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 80L != 0L
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        tickLoadedCaravans(world);

        for (ServerPlayerEntity player : world.getPlayers()) {
            Box activeArea = player.getBoundingBox().expand(128.0, 40.0, 128.0);
            int active = world.getEntitiesByType(EntityType.HORSE, activeArea,
                    horse -> horse.isAlive() && horse.getCommandTags().contains(HORSE_TAG)).size();
            if (active >= MAX_CARAVANS_NEAR_PLAYER) continue;

            Box residentArea = player.getBoundingBox().expand(40.0, 24.0, 40.0);
            List<VerdenResidentEntity> residents = world.getEntitiesByType(
                    VerdenWorldMod.RESIDENT, residentArea,
                    resident -> resident.isAlive() && !resident.hasVehicle());
            for (VerdenResidentEntity resident : residents) {
                if (active >= MAX_CARAVANS_NEAR_PLAYER) break;
                Entry entry = ENTRY_BY_ID.get(resident.getProfileId());
                if (entry == null) continue;
                TransportCatalog.Kind kind = TransportCatalog.forOccupation(
                        resident.getResidentProfile().occupation());
                if (kind == null || hasNearbyVehicle(world, resident)) continue;
                if (spawnVehicle(world, resident, kind, entry)) active++;
            }
        }
    }

    private static boolean hasNearbyVehicle(ServerWorld world, VerdenResidentEntity resident) {
        Box area = resident.getBoundingBox().expand(72.0, 24.0, 72.0);
        return !world.getEntitiesByType(EntityType.HORSE, area,
                horse -> horse.isAlive() && horse.getCommandTags().contains(HORSE_TAG)).isEmpty();
    }

    private static boolean spawnVehicle(ServerWorld world, VerdenResidentEntity driver,
                                        TransportCatalog.Kind kind, Entry entry) {
        BlockPos spawn = findSafeGround(world, driver.getBlockPos().getX() + 2,
                driver.getBlockPos().getZ() + 1, 5);
        if (spawn == null) return false;
        HorseEntity horse = EntityType.HORSE.create(world);
        if (horse == null) return false;
        horse.refreshPositionAndAngles(spawn.getX() + 0.5, spawn.getY(),
                spawn.getZ() + 0.5, driver.getYaw(), 0.0F);
        horse.setTame(true);
        horse.setPersistent();
        horse.addCommandTag(HORSE_TAG);
        horse.addCommandTag("verden_route_" + entry.settlementId());
        horse.addCommandTag(ORIGIN_X_PREFIX + spawn.getX());
        horse.addCommandTag(ORIGIN_Z_PREFIX + spawn.getZ());
        horse.setCustomName(Text.literal("Montaria de viagem"));
        horse.setCustomNameVisible(false);
        if (!world.isSpaceEmpty(horse) || !world.spawnEntity(horse)) return false;

        VerdenCargoCartEntity cart = null;
        if (kind == TransportCatalog.Kind.CARGO_CART) {
            cart = VerdenWorldMod.CARGO_CART_ENTITY.create(world);
            if (cart == null) {
                horse.discard();
                return false;
            }
            cart.setPosition(horse.getX(), horse.getY(), horse.getZ() + 2.2);
            cart.addCommandTag("verden_cargo_cart");
            cart.addCommandTag(CART_TAG);
            cart.setCustomName(Text.literal("Carroça de carga"));
            cart.setCustomNameVisible(false);
            if (!world.isSpaceEmpty(cart) || !world.spawnEntity(cart)) {
                horse.discard();
                return false;
            }
            cart.attachLeash(horse, true);
        }

        if (!driver.startRiding(horse, true)) {
            if (cart != null) cart.discard();
            horse.discard();
            return false;
        }
        return true;
    }

    private static void tickLoadedCaravans(ServerWorld world) {
        Set<UUID> visited = new HashSet<>();
        for (ServerPlayerEntity player : world.getPlayers()) {
            Box area = player.getBoundingBox().expand(160.0, 48.0, 160.0);
            for (HorseEntity horse : world.getEntitiesByType(EntityType.HORSE, area,
                    candidate -> candidate.isAlive() && candidate.getCommandTags().contains(HORSE_TAG))) {
                if (!visited.add(horse.getUuid()) || !horse.getNavigation().isIdle()) continue;
                int originX = tagInt(horse.getCommandTags(), ORIGIN_X_PREFIX, horse.getBlockPos().getX());
                int originZ = tagInt(horse.getCommandTags(), ORIGIN_Z_PREFIX, horse.getBlockPos().getZ());
                int step = (int) ((world.getTime() / 400L) % ROUTE.length);
                BlockPos target = findSafeGround(world, originX + ROUTE[step][0],
                        originZ + ROUTE[step][1], 5);
                if (target == null || horse.squaredDistanceTo(target.getX() + 0.5,
                        target.getY(), target.getZ() + 0.5) <= 9.0) continue;
                horse.getNavigation().startMovingTo(target.getX() + 0.5,
                        target.getY(), target.getZ() + 0.5, 0.78);
            }
        }
    }

    private static int tagInt(Set<String> tags, String prefix, int fallback) {
        for (String tag : tags) {
            if (!tag.startsWith(prefix)) continue;
            try { return Integer.parseInt(tag.substring(prefix.length())); }
            catch (NumberFormatException ignored) { return fallback; }
        }
        return fallback;
    }

    /** Busca apenas em chunks carregados; nunca força geração ou carregamento. */
    private static BlockPos findSafeGround(ServerWorld world, int centerX, int centerZ, int radius) {
        for (int distance = 0; distance <= radius; distance++) {
            for (int dx = -distance; dx <= distance; dx++) {
                for (int dz = -distance; dz <= distance; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != distance) continue;
                    int x = centerX + dx, z = centerZ + dz;
                    if (world.getChunkManager().getWorldChunk(x >> 4, z >> 4, false) == null) continue;
                    int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
                    if (y <= world.getBottomY()) continue;
                    BlockPos feet = new BlockPos(x, y, z);
                    if (!world.getBlockState(feet).isAir() || !world.getBlockState(feet.up()).isAir()
                            || !world.getBlockState(feet.down()).isSolidBlock(world, feet.down())) continue;
                    return feet;
                }
            }
        }
        return null;
    }
}
