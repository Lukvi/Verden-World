package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import net.minecraft.entity.EntityType;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.server.world.ServerWorld;

/** Cria o pequeno grupo inicial de moradores uma única vez, no início de um mundo Verden. */
public final class ResidentSpawnService {
    private static final int[][] OFFSETS = {{-12, -7}, {13, -4}, {2, 14}};
    private static final int[][] SAFE_SEARCH_OFFSETS = {
            {0, 0}, {1, 0}, {0, 1}, {-1, 0}, {0, -1},
            {1, 1}, {-1, 1}, {-1, -1}, {1, -1},
            {2, 0}, {0, 2}, {-2, 0}, {0, -2},
            {2, 1}, {-2, 1}, {2, -1}, {-2, -1},
            {1, 2}, {-1, 2}, {1, -2}, {-1, -2}
    };

    private ResidentSpawnService() { }

    /** Procura um ponto livre próximo ao ponto previsto, sem carregar chunks adicionais. */
    private static boolean spawnAtSafePosition(ServerWorld world, VerdenResidentEntity resident,
                                               int targetX, int targetZ, float yaw, Location locality) {
        for (int[] offset : SAFE_SEARCH_OFFSETS) {
            int x = targetX + offset[0];
            int z = targetZ + offset[1];
            if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) continue;

            int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos feet = new BlockPos(x, y, z);
            BlockPos head = feet.up();
            BlockPos floor = feet.down();
            if (!world.getBlockState(feet).isAir() || !world.getBlockState(head).isAir()) continue;
            if (!ResidentPopulationService.isSafeResidentGround(world, floor)) continue;
            if (!world.getFluidState(feet).isEmpty() || !world.getFluidState(head).isEmpty()) continue;

            resident.refreshPositionAndAngles(x + 0.5, y, z + 0.5, yaw, 0.0F);
            if (!world.isSpaceEmpty(resident)) continue;
            if (!ResidentHomeAssignmentService.ensureHome(world, resident, locality)) continue;
            if (world.spawnEntity(resident)) return true;
            resident.clearHomeAnchor();
        }
        resident.discard();
        return false;
    }

    public static void spawnInitialResidents(ServerWorld world, Location village) {
        PlayerProgressState saved = PlayerProgressState.get(world);
        if (saved.initialResidentsSpawned()) return;
        Box villageArea = new Box(village.x - 72, world.getBottomY(), village.z - 72,
                village.x + 72, world.getTopY(), village.z + 72);

        boolean allReady = true;
        ResidentProfile[] profiles = ResidentProfile.startingResidents();
        for (int i = 0; i < profiles.length; i++) {
            ResidentProfile profile = profiles[i];
            int x = village.x + OFFSETS[i][0];
            int z = village.z + OFFSETS[i][1];
            world.getChunk(x >> 4, z >> 4);
            boolean alreadyExists = !world.getEntitiesByType(VerdenWorldMod.RESIDENT, villageArea,
                    resident -> resident.getProfileId().equals(profile.id())).isEmpty();
            if (alreadyExists) continue;
            int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
            VerdenResidentEntity resident = VerdenWorldMod.RESIDENT.create(world);
            if (resident == null) {
                allReady = false;
                continue;
            }

            resident.assignProfile(profile);
            if (spawnAtSafePosition(world, resident, x, z, i * 120.0F, village)) {
                VerdenWorldMod.LOG.info("Morador {} criado perto do ponto inicial ({}, {})",
                        profile.displayName(), resident.getBlockX(), resident.getBlockZ());
            } else {
                allReady = false;
            }
        }
        if (allReady) saved.markInitialResidentsSpawned();
    }
}
