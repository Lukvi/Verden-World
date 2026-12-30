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

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

/**
 * Atribui a cada habitante permanente uma cama de uma casa já construída.
 * Moradores da mesma residência podem ocupar camas distintas; a reserva é
 * individual por cama, não por edifício. O serviço nunca cria casas ou camas.
 */
public final class ResidentHomeAssignmentService {
    private static final int MAX_DISCOVERY_RETRIES = 2048;
    private static final Map<UUID, Long> DISCOVERY_RETRY_AFTER = new LinkedHashMap<>(64, 0.75F, true);

    private ResidentHomeAssignmentService() { }

    private static void deferDiscovery(UUID residentId, long now) {
        DISCOVERY_RETRY_AFTER.put(residentId, ResidentHomePolicy.nextDiscoveryRetry(now));
        while (DISCOVERY_RETRY_AFTER.size() > MAX_DISCOVERY_RETRIES) {
            UUID eldest = DISCOVERY_RETRY_AFTER.keySet().iterator().next();
            DISCOVERY_RETRY_AFTER.remove(eldest);
        }
    }

    public static boolean ensureHome(ServerWorld world, VerdenResidentEntity resident, Location locality) {
        if (resident == null || !resident.isAlive() || locality == null
                || "traveler".equals(resident.getProfileId())
                || resident.getProfileId().endsWith("_patrol")
                || resident.getCommandTags().contains(RelationshipService.MOVED_TAG)) return false;

        BlockPos current = resident.getHomeAnchor();
        long now = world.getTime();
        // Moradores sem endereço aguardam o prazo antes de repetir a varredura
        // e a consulta espacial de todos os residentes próximos.
        if (current == null) {
            Long retryAfter = DISCOVERY_RETRY_AFTER.get(resident.getUuid());
            if (retryAfter != null && ResidentHomePolicy.isDiscoveryCoolingDown(now, retryAfter)) return false;
            if (retryAfter != null) DISCOVERY_RETRY_AFTER.remove(resident.getUuid());
        }

        // Só consulta a população vizinha quando uma validação/busca realmente
        // precisa comparar reservas. Endereços persistidos em chunks descarregados
        // retornam sem consultar entidades nem forçar carregamento.
        List<VerdenResidentEntity> residents = null;
        if (current != null) {
            if (!world.getChunkManager().isChunkLoaded(current.getX() >> 4, current.getZ() >> 4)) {
                return true; // endereço persistido, chunk ainda não carregado
            }
            BlockPos normalized = normalizeBed(world, current);
            if (normalized != null && !world.getChunkManager().isChunkLoaded(
                    normalized.getX() >> 4, normalized.getZ() >> 4)) {
                return true; // a metade oposta da cama ainda está em chunk não carregado
            }
            if (normalized != null) {
                residents = nearbyResidents(world, resident, locality);
                if (isAvailable(world, normalized, residents)) {
                    resident.setHomeAnchor(normalized);
                    DISCOVERY_RETRY_AFTER.remove(resident.getUuid());
                    return true;
                }
            }
            resident.clearHomeAnchor(); // migra endereços antigos e libera camas ocupadas
        }
        Long retryAfter = DISCOVERY_RETRY_AFTER.get(resident.getUuid());
        if (retryAfter != null && ResidentHomePolicy.isDiscoveryCoolingDown(now, retryAfter)) return false;
        if (retryAfter != null) DISCOVERY_RETRY_AFTER.remove(resident.getUuid());

        // Moradores sem endereço só chegam aqui após o cooldown. Consulta os
        // residentes carregados uma vez e reutiliza a lista em toda a busca.
        if (residents == null) residents = nearbyResidents(world, resident, locality);

        // HashSet evita buscas lineares repetidas quando camas de um mesmo edifício
        // são encontradas em mais de uma varredura de bloco.
        Set<BlockPos> homes = new HashSet<>();
        BlockPos origin = resident.getBlockPos();
        for (int dx = -ResidentHomePolicy.HOME_ASSIGNMENT_RADIUS;
             dx <= ResidentHomePolicy.HOME_ASSIGNMENT_RADIUS; dx++) {
            int candidateX = origin.getX() + dx;
            for (int dz = -ResidentHomePolicy.HOME_ASSIGNMENT_RADIUS;
                 dz <= ResidentHomePolicy.HOME_ASSIGNMENT_RADIUS; dz++) {
                int candidateZ = origin.getZ() + dz;
                // Uma consulta por coluna horizontal, não por bloco vertical.
                // Chunks descarregados são ignorados sem provocar carregamento.
                if (!world.getChunkManager().isChunkLoaded(candidateX >> 4, candidateZ >> 4)) continue;
                for (int dy = ResidentHomePolicy.HOME_ASSIGNMENT_MIN_VERTICAL_OFFSET;
                     dy <= ResidentHomePolicy.HOME_ASSIGNMENT_MAX_VERTICAL_OFFSET; dy++) {
                    BlockPos candidate = origin.add(dx, dy, dz);
                    if (!ResidentHomePolicy.isWithinAssignmentBounds(origin.getX(), origin.getY(), origin.getZ(),
                            candidate.getX(), candidate.getY(), candidate.getZ())) continue;
                    var state = world.getBlockState(candidate);
                    if (!state.isIn(BlockTags.BEDS)) continue;
                    BlockPos head = state.get(BedBlock.PART) == BedPart.FOOT
                            ? candidate.offset(state.get(BedBlock.FACING)) : candidate;
                    if (!isAvailable(world, head, residents)) continue;
                    homes.add(head.toImmutable());
                }
            }
        }

        BlockPos chosen = homes.stream().min(Comparator.comparingDouble(
                pos -> resident.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5)))
                .orElse(null);
        if (chosen == null) {
            deferDiscovery(resident.getUuid(), now);
            return false;
        }
        DISCOVERY_RETRY_AFTER.remove(resident.getUuid());
        resident.setHomeAnchor(chosen);
        return true;
    }

    private static List<VerdenResidentEntity> nearbyResidents(ServerWorld world,
                                                                  VerdenResidentEntity resident,
                                                                  Location locality) {
        // Inclui moradores que trabalham fora do bairro, mas continuam reservando a casa.
        Box localityArea = new Box(locality.x - 512, world.getBottomY(), locality.z - 512,
                locality.x + 512, world.getTopY(), locality.z + 512);
        return world.getEntitiesByType(io.github.lukvi.verdenworld.VerdenWorldMod.RESIDENT,
                localityArea, candidate -> candidate.isAlive() && candidate != resident);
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
        // As camas do castelo são da corte.
        if (io.github.lukvi.verdenworld.world.CastleStructures.reserved(
                io.github.lukvi.verdenworld.VerdenWorldMod.terrain(), head.getX(), head.getZ())) return false;
        // Cama de casa comprada é do dono: o morador procura outra.
        if (io.github.lukvi.verdenworld.player.PropertyState.get(world).at(head) != null) return false;
        // Uma residência pode abrigar vários moradores. Reserve somente a cama
        // específica (incluindo saves antigos que gravaram a metade dos pés),
        // não o edifício inteiro: assim cada familiar pode ter seu próprio leito.
        BlockPos foot = head.offset(state.get(BedBlock.FACING).getOpposite());
        for (VerdenResidentEntity other : residents) {
            BlockPos assigned = other.getHomeAnchor();
            if (assigned != null && ResidentHomePolicy.isSameBedReservation(
                    head.getX(), head.getY(), head.getZ(),
                    foot.getX(), foot.getY(), foot.getZ(),
                    assigned.getX(), assigned.getY(), assigned.getZ())) return false;
        }
        return true;
    }
}
