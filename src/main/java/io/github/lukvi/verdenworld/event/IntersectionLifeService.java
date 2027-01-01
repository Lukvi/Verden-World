package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.particle.VerdenParticles;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.passive.FishEntity;
import net.minecraft.registry.tag.FluidTags;
import io.github.lukvi.verdenworld.world.IntersectionStructures;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

/** Pescadores nos cais e vendedores nas bancas da Interseção dos Rios. */
public final class IntersectionLifeService {
    private static final int NEAR = 140;

    private IntersectionLifeService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(IntersectionLifeService::tick);
        ServerTickEvents.END_WORLD_TICK.register(IntersectionLifeService::nature);
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 100L != 7L || world.getRegistryKey() != World.OVERWORLD
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)
                || world.getPlayers().stream().noneMatch(p -> Math.abs(p.getX()) < NEAR && Math.abs(p.getZ()) < NEAR))
            return;
        VerdenTerrain terrain = VerdenWorldMod.terrain();
        // No máximo um morador novo por ciclo, para o lugar encher aos poucos.
        for (int[] dock : IntersectionStructures.DOCKS) {
            int x = IntersectionStructures.shore(terrain, dock[0], dock[1]) + dock[0];
            if (ensure(world, ResidentProfile.RIVER_FISHER, x, dock[1])) return;
        }
        for (int[] stall : IntersectionStructures.STALLS) {
            if (ensure(world, ResidentProfile.SPICE_VENDOR, stall[0], stall[1] - 1)) return;
        }
    }

    /** Vaga-lumes sobre as águas ao anoitecer e peixes à vista no lago, como o livro descreve. */
    private static void nature(ServerWorld world) {
        if (world.getTime() % 10L != 3L || world.getRegistryKey() != World.OVERWORLD
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        var random = world.getRandom();
        for (var player : world.getPlayers()) {
            if (Math.abs(player.getX()) > NEAR || Math.abs(player.getZ()) > NEAR) continue;
            if (world.isNight()) {
                for (int i = 0; i < 6; i++)
                    world.spawnParticles(player, VerdenParticles.FIREFLY, false,
                            random.nextInt(141) - 70, 76.0 + random.nextDouble() * 6, random.nextInt(141) - 70,
                            1, 0.6, 0.4, 0.6, 0.0);
            }
            if (world.getTime() % 200L != 3L) continue;
            Box lake = new Box(-60, 60, -50, 60, 76, 50);
            if (world.getEntitiesByClass(FishEntity.class, lake, fish -> true).size() >= 16) continue;
            var type = random.nextBoolean() ? EntityType.SALMON : EntityType.TROPICAL_FISH;
            for (int tries = 0; tries < 8; tries++) {
                BlockPos at = new BlockPos(random.nextInt(61) - 30, 73, random.nextInt(51) - 25);
                if (!world.getChunkManager().isChunkLoaded(at.getX() >> 4, at.getZ() >> 4)
                        || !world.getFluidState(at).isIn(FluidTags.WATER)) continue;
                type.spawn(world, at, SpawnReason.EVENT);
                break;
            }
        }
    }

    /** Cria o morador do posto se não houver um do mesmo ofício por perto. */
    private static boolean ensure(ServerWorld world, ResidentProfile profile, int x, int z) {
        if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) return false;
        Box area = new Box(x - 24, world.getBottomY(), z - 14, x + 24, world.getTopY(), z + 14);
        if (!world.getEntitiesByType(VerdenWorldMod.RESIDENT, area,
                resident -> resident.isAlive() && profile.id().equals(resident.getProfileId())).isEmpty())
            return false;
        int ground = VerdenWorldMod.terrain().surfaceY(x, z);
        for (int y = Math.max(ground + 1, 75); y <= Math.max(ground + 1, 75) + 2; y++) {
            BlockPos feet = new BlockPos(x, y, z);
            if (world.getBlockState(feet.down()).isAir() || !world.getBlockState(feet).isAir()
                    || !world.getBlockState(feet.up()).isAir()) continue;
            VerdenResidentEntity resident = VerdenWorldMod.RESIDENT.create(world);
            if (resident == null) return false;
            resident.assignProfile(profile);
            resident.assignIdentity("intersecao_rios");
            resident.setCustomNameVisible(false);
            resident.setAmbientAnchor(feet);
            resident.refreshPositionAndAngles(x + 0.5, y, z + 0.5, 0.0F, 0.0F);
            return world.spawnEntity(resident);
        }
        return false;
    }
}
