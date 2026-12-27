package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.FastTravelPolicy;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.minecraft.block.BlockState;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

/** Viagem até um lugar conhecido, de qualquer ponto, quando não há perigo por perto. */
public final class FastTravelService {
    private static final Map<UUID, Long> LAST = new HashMap<>();

    private FastTravelService() { }

    static void travel(ServerPlayerEntity player, String destination) {
        ServerWorld world = player.getServerWorld();
        VerdenTerrain terrain = VerdenWorldMod.terrain();
        Location location = terrain.byId.get(destination);
        if (location == null || world.getRegistryKey() != World.OVERWORLD
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) {
            refuse(player, "Não há como viajar para lá a partir daqui.");
            return;
        }
        PlayerProgressState progress = PlayerProgressState.get(world);
        // Quem recebe um encargo aprende o caminho até onde precisa ir.
        boolean errand = io.github.lukvi.verdenworld.player.ErrandState.get(world).active(player.getUuid()).stream()
                .anyMatch(active -> active.destination().equals(location.id));
        if (!FastTravelPolicy.allowed(errand || progress.hasDiscoveredLocation(player.getUuid(), location.id),
                location.isCapital(), location.pending)) {
            refuse(player, "Você ainda não conhece o caminho.");
            return;
        }
        travelTo(player, location.name, location.x, location.z, () -> arrival(world, terrain, location));
    }

    /** Cobra e leva o jogador, se não houver perigo por perto. */
    static void travelTo(ServerPlayerEntity player, String name, int x, int z, Supplier<BlockPos> destination) {
        ServerWorld world = player.getServerWorld();
        if (world.getRegistryKey() != World.OVERWORLD) {
            refuse(player, "Não há como viajar para lá a partir daqui.");
            return;
        }
        if (player.getRecentDamageSource() != null || !world.getEntitiesByClass(HostileEntity.class,
                player.getBoundingBox().expand(16), HostileEntity::isAlive).isEmpty()) {
            refuse(player, "Há perigo por perto. Resolva isso antes de viajar.");
            return;
        }
        long now = world.getTime();
        Long last = LAST.get(player.getUuid());
        if (last != null && now >= last && now - last < FastTravelPolicy.COOLDOWN_TICKS) {
            refuse(player, "Descanse um instante antes de viajar de novo.");
            return;
        }
        double distance = Math.hypot(x - player.getX(), z - player.getZ());
        int price = FastTravelPolicy.price(distance, player.isCreative());
        if (price > 0 && money(player) < price) {
            refuse(player, "A viagem custa " + price + " Mønters.");
            return;
        }
        BlockPos arrival = destination.get();
        if (price > 0) pay(player, price);
        LAST.put(player.getUuid(), now);
        player.stopRiding();
        player.fallDistance = 0;
        player.teleport(world, arrival.getX() + 0.5, arrival.getY(), arrival.getZ() + 0.5,
                player.getYaw(), player.getPitch());
        player.sendMessage(Text.literal("Você chegou a " + name
                + (price > 0 ? " (" + price + " Mønters)." : ".")), true);
    }

    /** Chão a céu aberto perto do centro, para não chegar no telhado, dentro de casa ou na água. */
    private static BlockPos arrival(ServerWorld world, VerdenTerrain terrain, Location location) {
        for (int radius = 0; radius <= 48; radius += 4) {
            for (int dx = -radius; dx <= radius; dx += 4) {
                for (int dz = -radius; dz <= radius; dz += 4) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) continue;
                    int x = location.x + dx, z = location.z + dz;
                    world.getChunk(x >> 4, z >> 4);
                    int ground = terrain.surfaceY(x, z);
                    for (int y = ground + 1; y <= ground + 3; y++) {
                        BlockPos feet = new BlockPos(x, y, z);
                        BlockState below = world.getBlockState(feet.down());
                        if (below.isSideSolidFullSquare(world, feet.down(), net.minecraft.util.math.Direction.UP)
                                && world.getBlockState(feet).isAir() && world.getBlockState(feet.up()).isAir()
                                && world.isSkyVisible(feet)) return feet;
                    }
                }
            }
        }
        world.getChunk(location.x >> 4, location.z >> 4);
        return new BlockPos(location.x, world.getTopY(Heightmap.Type.MOTION_BLOCKING, location.x, location.z), location.z);
    }

    static int money(ServerPlayerEntity player) {
        var inventory = player.getInventory();
        int total = 0;
        for (int slot = 0; slot < inventory.size(); slot++) {
            if (inventory.getStack(slot).isOf(VerdenWorldMod.MONTER)) total += inventory.getStack(slot).getCount();
        }
        return total;
    }

    static void pay(ServerPlayerEntity player, int price) {
        var inventory = player.getInventory();
        for (int slot = 0; slot < inventory.size() && price > 0; slot++) {
            var stack = inventory.getStack(slot);
            if (!stack.isOf(VerdenWorldMod.MONTER)) continue;
            int taken = Math.min(price, stack.getCount());
            stack.decrement(taken);
            price -= taken;
        }
        inventory.markDirty();
    }

    private static void refuse(ServerPlayerEntity player, String reason) {
        player.sendMessage(Text.literal(reason), false);
    }
}
