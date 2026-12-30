package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.PlacementPolicy;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.world.CastleStructures;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Tira moradores de telhados e de dentro dos castelos, seja qual for o caminho que os levou até lá
 * (aparecimento, rotina ou pulos da própria IA).
 */
public final class PlacementService {
    private PlacementService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(PlacementService::tick);
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 40 != 20 || world.getServer().getOverworld() != world
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        Set<VerdenResidentEntity> near = new LinkedHashSet<>();
        for (ServerPlayerEntity player : world.getPlayers())
            near.addAll(world.getEntitiesByType(VerdenWorldMod.RESIDENT,
                    player.getBoundingBox().expand(48.0, 48.0, 48.0),
                    r -> r.isAlive() && PlacementPolicy.movable(r.getProfileId())));
        for (VerdenResidentEntity resident : near) {
            if (resident.isAiDisabled() || resident.hasVehicle() || resident.isSleeping()
                    || resident.isIntroductionCrowd() || PartyService.inParty(resident)
                    || resident.getCommandTags().contains(RelationshipService.MOVED_TAG)
                    || resident.getCommandTags().contains(PrisonService.INMATE)) continue;
            if (CastleStructures.reserved(VerdenWorldMod.terrain(), resident.getBlockX(), resident.getBlockZ()))
                leaveCastle(world, resident);
            else if (resident.isOnGround() && PlacementPolicy.onRoof(resident.getBlockY(),
                    VerdenWorldMod.terrain().surfaceY(resident.getBlockX(), resident.getBlockZ()),
                    world.isSkyVisible(resident.getBlockPos())))
                comeDown(world, resident);
        }
    }

    private static void leaveCastle(ServerWorld world, VerdenResidentEntity resident) {
        for (CastleStructures.Site site : CastleStructures.SITES) {
            Location at = VerdenWorldMod.terrain().byId.get(site.location());
            if (at == null) continue;
            int cx = at.x + site.dx(), cz = at.z + site.dz();
            int x = resident.getBlockX() - cx, z = resident.getBlockZ() - cz;
            if (Math.abs(x) > site.halfX() || Math.abs(z) > site.halfZ()) continue;
            resident.clearHomeAnchor();
            for (int margin = 4; margin <= 16; margin += 6)
                for (int[] exit : PlacementPolicy.exits(x, z, site.halfX(), site.halfZ(), margin))
                    if (move(world, resident, cx + exit[0], cz + exit[1])) return;
            return;
        }
    }

    /** Desce para a rua mais próxima: chão do terreno e a céu aberto, para não cair na sala de ninguém. */
    private static void comeDown(ServerWorld world, VerdenResidentEntity resident) {
        BlockPos from = resident.getBlockPos();
        for (int reach = 1; reach <= 12; reach++)
            for (int dx = -reach; dx <= reach; dx++)
                for (int dz = -reach; dz <= reach; dz++)
                    if (Math.max(Math.abs(dx), Math.abs(dz)) == reach
                            && move(world, resident, from.getX() + dx, from.getZ() + dz)) return;
    }

    private static boolean move(ServerWorld world, VerdenResidentEntity resident, int x, int z) {
        BlockPos feet = ResidentPopulationService.findSafeStandPosition(world, x, z);
        if (feet == null || !world.isSkyVisible(feet)
                || CastleStructures.reserved(VerdenWorldMod.terrain(), x, z)) return false;
        resident.getNavigation().stop();
        resident.requestTeleport(x + 0.5, feet.getY(), z + 0.5);
        return true;
    }
}
