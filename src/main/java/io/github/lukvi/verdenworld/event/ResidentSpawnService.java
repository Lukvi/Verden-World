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

    private ResidentSpawnService() { }

    public static void spawnInitialResidents(ServerWorld world, Location village) {
        PlayerProgressState saved = PlayerProgressState.get(world);
        if (saved.initialResidentsSpawned()) return;
        Box villageArea = new Box(village.x - 72, world.getBottomY(), village.z - 72,
                village.x + 72, world.getTopY(), village.z + 72);

        boolean allReady = true;
        ResidentProfile[] profiles = ResidentProfile.startingResidents();
        for (int i = 0; i < profiles.length; i++) {
            ResidentProfile profile = profiles[i];
            boolean alreadyExists = !world.getEntitiesByType(VerdenWorldMod.RESIDENT, villageArea,
                    resident -> resident.getProfileId().equals(profile.id())).isEmpty();
            if (alreadyExists) continue;

            int x = village.x + OFFSETS[i][0];
            int z = village.z + OFFSETS[i][1];
            world.getChunk(x >> 4, z >> 4);
            int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
            VerdenResidentEntity resident = VerdenWorldMod.RESIDENT.create(world);
            if (resident == null) {
                allReady = false;
                continue;
            }

            resident.assignProfile(profile);
            resident.refreshPositionAndAngles(x + 0.5, y, z + 0.5, (i * 120.0F), 0.0F);
            if (world.spawnEntity(resident)) {
                VerdenWorldMod.LOG.info("Morador {} criado em Flerin ({}, {}, {})",
                        profile.displayName(), x, y, z);
            } else {
                allReady = false;
            }
        }
        if (allReady) saved.markInitialResidentsSpawned();
    }
}
