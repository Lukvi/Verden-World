package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.ResidentHomePolicy;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import net.minecraft.block.BedBlock;
import net.minecraft.block.enums.BedPart;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Atribui a cada habitante permanente uma cama de uma casa já construída.
 * A posição atribuída é persistida na entidade; nenhuma cama/casa é criada
 * pelo serviço e dois habitantes não recebem a mesma cama.
 */
public final class ResidentHomeAssignmentService {
    private ResidentHomeAssignmentService() { }

    public static boolean ensureHome(ServerWorld world, VerdenResidentEntity resident, Location locality) {
        if (resident == null || !resident.isAlive() || locality == null
                || "traveler".equals(resident.getProfileId())
                || resident.getProfileId().endsWith("_patrol")) return false;

        // Inclui residentes que estão trabalhando fora do bairro, mas continuam
        // reservando sua casa. A busca é só de entidades residentes já carregadas.
        Box localityArea = new Box(locality.x - 512, world.getBottomY(), locality.z - 512,
                locality.x + 512, world.getTopY(), locality.z + 512);
        List<VerdenResidentEntity> residents = world.getEntitiesByType(
                io.github.lukvi.verdenworld.VerdenWorldMod.RESIDENT, localityArea,
                candidate -> candidate.isAlive() && candidate != resident);

        BlockPos current = resident.getHomeAnchor();
        if (current != null) {
            if (!world.getChunkManager().isChunkLoaded(current.getX() >> 4, current.getZ() >> 4)) {
                return true; // endereço persistido, chunk ainda não carregado
            }
            BlockPos normalized = normalizeBed(world, current);
            if (normalized != null && !world.getChunkManager().isChunkLoaded(
                    normalized.getX() >> 4, normalized.getZ() >> 4)) {
                return true; // a metade oposta da cama ainda está em chunk não carregado
            }
            if (normalized != null && isAvailable(world, normalized, residents)) {
                resident.setHomeAnchor(normalized);
                return true;
            }
            resident.clearHomeAnchor(); // migra endereços antigos e libera camas ocupadas
        }
        List<BlockPos> homes = new ArrayList<>();
        BlockPos origin = resident.getBlockPos();
        for (int dx = -ResidentHomePolicy.HOME_ASSIGNMENT_RADIUS;
             dx <= ResidentHomePolicy.HOME_ASSIGNMENT_RADIUS; dx++) {
            for (int dz = -ResidentHomePolicy.HOME_ASSIGNMENT_RADIUS;
                 dz <= ResidentHomePolicy.HOME_ASSIGNMENT_RADIUS; dz++) {
                for (int dy = ResidentHomePolicy.HOME_ASSIGNMENT_MIN_VERTICAL_OFFSET;
                     dy <= ResidentHomePolicy.HOME_ASSIGNMENT_MAX_VERTICAL_OFFSET; dy++) {
                    BlockPos candidate = origin.add(dx, dy, dz);
                    if (!ResidentHomePolicy.isWithinAssignmentBounds(origin.getX(), origin.getY(), origin.getZ(),
                            candidate.getX(), candidate.getY(), candidate.getZ())) continue;
                    if (!world.getChunkManager().isChunkLoaded(candidate.getX() >> 4, candidate.getZ() >> 4)) continue;
                    var state = world.getBlockState(candidate);
                    if (!state.isIn(BlockTags.BEDS)) continue;
                    BlockPos head = state.get(BedBlock.PART) == BedPart.FOOT
                            ? candidate.offset(state.get(BedBlock.FACING)) : candidate;
                    if (!isAvailable(world, head, residents)) continue;
                    if (!homes.contains(head)) homes.add(head);
                }
            }
        }

        BlockPos chosen = homes.stream().min(Comparator.comparingDouble(
                pos -> resident.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5)))
                .orElse(null);
        if (chosen == null) return false;
        resident.setHomeAnchor(chosen);
        return true;
    }

    private static BlockPos normalizeBed(ServerWorld world, BlockPos position) {
        if (!world.getChunkManager().isChunkLoaded(position.getX() >> 4, position.getZ() >> 4)) return null;
        var state = world.getBlockState(position);
        if (!state.isIn(BlockTags.BEDS)) return null;
        return state.get(BedBlock.PART) == BedPart.FOOT
                ? position.offset(state.get(BedBlock.FACING)) : position.toImmutable();
    }

    private static boolean isAvailable(ServerWorld world, BlockPos head, List<VerdenResidentEntity> residents) {
        // Uma cama atravessando a borda de chunks só é válida quando sua cabeceira
        // está carregada; nunca consulte getBlockState em chunk não carregado.
        if (!world.getChunkManager().isChunkLoaded(head.getX() >> 4, head.getZ() >> 4)) return false;
        var state = world.getBlockState(head);
        if (!state.isIn(BlockTags.BEDS) || state.get(BedBlock.PART) != BedPart.HEAD) return false;
        BlockPos foot = head.offset(state.get(BedBlock.FACING).getOpposite());
        for (VerdenResidentEntity other : residents) {
            BlockPos assigned = other.getHomeAnchor();
            if (assigned != null && ResidentHomePolicy.isSameHouseReservation(
                    head.getX(), head.getY(), head.getZ(),
                    assigned.getX(), assigned.getY(), assigned.getZ())) return false;
        }
        return true;
    }
}
