package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.MedievalContent;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.entity.VerdenMercenaryEntity;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.SpawnReason;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;

/** De vez em quando um mercenário aparece nas localidades, à procura de contrato. */
public final class MercenaryService {
    private MercenaryService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(MercenaryService::tick);
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 600L != 0L
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isSpectator() || !inSettlement(player)) continue;
            if (!world.getEntitiesByClass(VerdenMercenaryEntity.class,
                    player.getBoundingBox().expand(96.0, 48.0, 96.0), e -> true).isEmpty()) continue;
            double angle = world.random.nextDouble() * Math.PI * 2.0;
            int x = player.getBlockX() + (int) Math.round(Math.cos(angle) * 14.0);
            int z = player.getBlockZ() + (int) Math.round(Math.sin(angle) * 14.0);
            if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) continue;
            BlockPos feet = new BlockPos(x, world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            // Evita telhados e água: só aparece perto da altura do jogador.
            if (Math.abs(feet.getY() - player.getBlockY()) > 3 || !world.getFluidState(feet.down()).isEmpty()
                    || !world.getBlockState(feet.down()).isSolidBlock(world, feet.down())) continue;
            VerdenMercenaryEntity mercenary = (world.random.nextBoolean()
                    ? MedievalContent.MERCENARY : MedievalContent.MERCENARY_ARCHER).create(world);
            if (mercenary == null) continue;
            mercenary.refreshPositionAndAngles(x + 0.5, feet.getY(), z + 0.5,
                    world.random.nextFloat() * 360.0F, 0.0F);
            if (!world.isSpaceEmpty(mercenary)) continue;
            mercenary.initialize(world, world.getLocalDifficulty(feet), SpawnReason.EVENT, null);
            world.spawnEntity(mercenary);
        }
    }

    private static boolean inSettlement(ServerPlayerEntity player) {
        for (var location : VerdenWorldMod.terrain().locations) {
            if (location.pending || !location.isSettlement()) continue;
            double dx = location.x - player.getX();
            double dz = location.z - player.getZ();
            if (dx * dx + dz * dz < 120.0 * 120.0) return true;
        }
        return false;
    }
}
