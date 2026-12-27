package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.MedievalContent;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.entity.VerdenRaiderEntity;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.Heightmap;

/**
 * Emboscadas noturnas longe das localidades: bandidos na maioria das vezes,
 * cavaleiros renegados de vez em quando e, raramente, um troll. Frequências são gameplay.
 */
public final class MedievalEncounterService {
    private static final int CHECK_INTERVAL = 900;
    private static final int MAX_NEARBY = 4;
    private static final double SETTLEMENT_DISTANCE = 220.0;

    private MedievalEncounterService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(MedievalEncounterService::tick);
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % CHECK_INTERVAL != 0L || !world.isNight()
                || world.getDifficulty() == Difficulty.PEACEFUL
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isSpectator() || player.isCreative() || world.random.nextInt(4) != 0) continue;
            if (world.getEntitiesByClass(VerdenRaiderEntity.class,
                    player.getBoundingBox().expand(128.0, 48.0, 128.0), e -> true).size() >= MAX_NEARBY) continue;
            double angle = world.random.nextDouble() * Math.PI * 2.0;
            int x = player.getBlockX() + (int) Math.round(Math.cos(angle) * 36.0);
            int z = player.getBlockZ() + (int) Math.round(Math.sin(angle) * 36.0);
            if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4) || nearSettlement(x, z)) continue;
            int roll = world.random.nextInt(100);
            if (roll < 4) {
                spawn(world, MedievalContent.TROLL, x, z);
            } else if (roll < 9) {
                spawn(world, MedievalContent.STONE_GOLEM, x, z);
            } else if (roll < 22) {
                spawn(world, MedievalContent.RENEGADE_KNIGHT, x, z);
            } else if (roll < 30) {
                spawn(world, MedievalContent.RENEGADE_WARLOCK, x, z);
            } else if (roll < 40) {
                for (int i = 0; i < 3; i++) spawn(world, MedievalContent.DIRE_WOLF, x + i * 2, z + (i % 2) * 2);
            } else {
                if (roll < 50) spawn(world, MedievalContent.BANDIT_CHIEF, x - 2, z);
                spawn(world, MedievalContent.BANDIT, x, z);
                spawn(world, MedievalContent.BANDIT_ARCHER, x + 2, z + 1);
            }
        }
    }

    private static void spawn(ServerWorld world, EntityType<? extends VerdenRaiderEntity> type, int x, int z) {
        BlockPos feet = new BlockPos(x, world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z), z);
        if (!world.getBlockState(feet.down()).isSolidBlock(world, feet.down())
                || !world.getFluidState(feet).isEmpty()) return;
        VerdenRaiderEntity creature = type.create(world);
        if (creature == null) return;
        creature.refreshPositionAndAngles(x + 0.5, feet.getY(), z + 0.5, world.random.nextFloat() * 360.0F, 0.0F);
        if (!world.isSpaceEmpty(creature)) return;
        creature.initialize(world, world.getLocalDifficulty(feet), SpawnReason.EVENT, null);
        world.spawnEntity(creature);
    }

    private static boolean nearSettlement(int x, int z) {
        for (var location : VerdenWorldMod.terrain().locations) {
            if (location.pending || !location.isSettlement()) continue;
            double dx = location.x - x;
            double dz = location.z - z;
            if (dx * dx + dz * dz < SETTLEMENT_DISTANCE * SETTLEMENT_DISTANCE) return true;
        }
        return false;
    }
}
