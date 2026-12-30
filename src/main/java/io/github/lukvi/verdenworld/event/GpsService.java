package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.network.VerdenGpsTeleportPayload;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

/** Teleporte do mapa GPS: livre no jogo solo; em servidor, só para criativo ou operadores. */
public final class GpsService {
    private static final int LIMIT = 1_000_000;

    private GpsService() { }

    public static void register() {
        PayloadTypeRegistry.playC2S().register(VerdenGpsTeleportPayload.ID, VerdenGpsTeleportPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(VerdenGpsTeleportPayload.ID,
                (payload, context) -> travel(context.player(), payload.x(), payload.z()));
    }

    private static void travel(ServerPlayerEntity player, int x, int z) {
        ServerWorld world = player.getServerWorld();
        if (world.getRegistryKey() != World.OVERWORLD
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)
                || Math.abs(x) > LIMIT || Math.abs(z) > LIMIT) return;
        if (!player.server.isSingleplayer() && !player.isCreative() && !player.hasPermissionLevel(2)) {
            player.sendMessage(Text.literal("Neste servidor só operadores podem teleportar pelo mapa."), true);
            return;
        }
        BlockPos feet = landing(world, x, z);
        player.stopRiding();
        player.fallDistance = 0;
        player.teleport(world, feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5, player.getYaw(), player.getPitch());
    }

    /** O chão a céu aberto mais próximo do ponto pedido; se não houver, o alto da coluna. */
    private static BlockPos landing(ServerWorld world, int x, int z) {
        for (int radius = 0; radius <= 16; radius++)
            for (int dx = -radius; dx <= radius; dx++)
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) continue;
                    int px = x + dx, pz = z + dz;
                    world.getChunk(px >> 4, pz >> 4);
                    int top = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, px, pz);
                    if (top <= VerdenWorldMod.terrain().surfaceY(px, pz) + 3) return new BlockPos(px, top, pz);
                }
        world.getChunk(x >> 4, z >> 4);
        return new BlockPos(x, world.getTopY(Heightmap.Type.MOTION_BLOCKING, x, z), z);
    }
}
