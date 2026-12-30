package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.minecraft.world.Heightmap;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.PopulationPolicy;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.Box;

import java.util.HashSet;
import java.util.Set;

/**
 * População ambiente genérica, criada em volta de cada jogador por toda a localidade
 * (limites em {@link PopulationPolicy}). São figurantes de gameplay, não personagens,
 * profissões ou costumes atribuídos pelo cânone. Só usa chunks já carregados.
 */
public final class ResidentPopulationService {
    private ResidentPopulationService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(ResidentPopulationService::tick);
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 200L != 0L) return;
        if (!(world.getChunkManager().getChunkGenerator() instanceof io.github.lukvi.verdenworld.world.VerdenChunkGenerator)) return;

        VerdenTerrain terrain = VerdenWorldMod.terrain();
        Set<String> servedThisTick = new HashSet<>();
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isSpectator()) continue;
            Location nearby = nearestSettlement(terrain, player);
            if (nearby == null) continue;
            if (servedThisTick.add(nearby.id)) {
                spawnNamedResidents(world, nearby);
                if ("nagdaar".equals(nearby.id)) spawnNagdaarPatrol(world, nearby);
            }
            int batch = PopulationPolicy.batch(nearby.isCapital(), nearby.kind);
            for (int i = 0; i < batch; i++) populateOne(world, nearby, player);
        }
    }

    private static Location nearestSettlement(VerdenTerrain terrain, ServerPlayerEntity player) {
        Location nearest = null;
        double bestDistance = Double.MAX_VALUE;
        for (Location location : terrain.locations) {
            if (!isSettlement(location)) continue;
            double reach = PopulationPolicy.extent(location.isCapital(), location.kind)
                    + PopulationPolicy.LOCAL_RADIUS;
            double dx = location.x - player.getX();
            double dz = location.z - player.getZ();
            double distance = dx * dx + dz * dz;
            if (distance <= reach * reach && distance < bestDistance) {
                bestDistance = distance;
                nearest = location;
            }
        }
        return nearest;
    }

    private static boolean isSettlement(Location location) {
        return !location.pending && location.isSettlement();
    }

    /**
     * Conteúdo original de gameplay em Villaes: Lina recebe visitantes junto à
     * entrada da taverna. O perfil não é personagem dos livros.
     */
    private static void spawnNamedResidents(ServerWorld world, Location location) {
        if (!"villaes".equals(location.id)) return;

        Box area = new Box(location.x - 96, world.getBottomY(), location.z - 96,
                location.x + 96, world.getTopY(), location.z + 96);
        boolean alreadyExists = !world.getEntitiesByType(VerdenWorldMod.RESIDENT, area,
                resident -> resident.isAlive()
                        && ResidentProfile.VILLAES_TAVERN_HOST.id().equals(resident.getProfileId())).isEmpty();
        if (alreadyExists) return;

        // A porta da taverna fica no lado sul do edifício. Procuramos um ponto
        // livre diante da entrada, sem forçar o carregamento de chunks.
        int[][] offsets = {{58, 60}, {56, 60}, {60, 60}, {58, 63}, {54, 60}};
        for (int[] offset : offsets) {
            int x = location.x + offset[0];
            int z = location.z + offset[1];
            if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) continue;

            BlockPos feet = findSafeStandPosition(world, x, z);
            if (feet == null) continue;
            int y = feet.getY();

            VerdenResidentEntity resident = VerdenWorldMod.RESIDENT.create(world);
            if (resident == null) continue;
            resident.assignProfile(ResidentProfile.VILLAES_TAVERN_HOST);
            resident.assignIdentity(location.id);
            resident.refreshPositionAndAngles(x + 0.5, y, z + 0.5, 180.0F, 0.0F);
            if (!ResidentHomeAssignmentService.ensureHome(world, resident, location)) {
                resident.discard();
                continue;
            }
            // A checagem de dois blocos livres não cobre toda a hitbox do NPC.
            // Rejeita toldos, paredes e móveis que avancem sobre a entrada.
            if (!world.isSpaceEmpty(resident)) {
                resident.discard();
                continue;
            }
            if (world.spawnEntity(resident)) {
                VerdenWorldMod.LOG.info("NPC de gameplay {} criado em Villaes ({}, {}, {})",
                        ResidentProfile.VILLAES_TAVERN_HOST.displayName(), x, y, z);
                return;
            }
            resident.discard();
        }
    }

    /**
     * Procura o piso caminhável a partir da superfície geográfica, não do topo
     * absoluto do terreno. Heightmap/MOTION_BLOCKING colocava moradores sobre
     * telhados e muralhas quando o ponto candidato caía dentro de uma construção.
     * O limite vertical permite entrar no piso térreo, mas impede subir até o telhado.
     */
    static BlockPos findSafeStandPosition(ServerWorld world, int x, int z) {
        if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) return null;
        int terrainSurface = VerdenWorldMod.terrain().sample(x, z).surface;
        int maxY = Math.min(world.getTopY() - 2, terrainSurface + 2);
        for (int y = terrainSurface + 1; y <= maxY; y++) {
            BlockPos feet = new BlockPos(x, y, z);
            BlockPos head = feet.up();
            var feetState = world.getBlockState(feet);
            var headState = world.getBlockState(head);
            if (!(feetState.isAir() || feetState.isReplaceable())
                    || !(headState.isAir() || headState.isReplaceable())) continue;
            if (!isSafeResidentGround(world, feet.down())) continue;
            if (!world.getFluidState(feet).isEmpty() || !world.getFluidState(head).isEmpty()) continue;
            return feet;
        }
        return null;
    }

    static boolean isSafeResidentGround(ServerWorld world, BlockPos floor) {
        var state = world.getBlockState(floor);
        return state.isSolidBlock(world, floor) && !state.isOf(Blocks.CACTUS)
                && !state.isOf(Blocks.MAGMA_BLOCK) && !state.isOf(Blocks.CAMPFIRE)
                && !state.isOf(Blocks.SOUL_CAMPFIRE) && !state.isOf(Blocks.FIRE)
                && !state.isOf(Blocks.SOUL_FIRE) && !state.isOf(Blocks.WITHER_ROSE);
    }

    /**
     * Representação de gameplay das patrulhas mencionadas no texto de Nagdaar.
     * O pequeno grupo fica junto ao portão; a rota exata é uma adaptação.
     */
    private static void spawnNagdaarPatrol(ServerWorld world, Location location) {
        Box area = new Box(location.x - 310, world.getBottomY(), location.z - 245,
                location.x + 310, world.getTopY(), location.z + 245);
        long existing = world.getEntitiesByType(VerdenWorldMod.RESIDENT, area,
                resident -> resident.isAlive()
                        && ResidentProfile.NAGDAAR_PATROL.id().equals(resident.getProfileId())).size();
        if (existing >= 2) return;

        int gateX = location.x - 95;
        int gateSouth = location.z + 218;
        int[][] offsets = {{-9, -24}, {9, -24}, {-9, -42}, {9, -42}};
        for (int[] offset : offsets) {
            int x = gateX + offset[0];
            int z = gateSouth + offset[1];
            if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) continue;
            BlockPos feet = findSafeStandPosition(world, x, z);
            if (feet == null) continue;
            int y = feet.getY();

            VerdenResidentEntity guard = VerdenWorldMod.RESIDENT.create(world);
            if (guard == null) continue;
            guard.assignProfile(ResidentProfile.NAGDAAR_PATROL);
            guard.assignIdentity(location.id);
            guard.setCustomNameVisible(false);
            guard.refreshPositionAndAngles(x + 0.5, y, z + 0.5,
                    offset[0] < 0 ? 90.0F : -90.0F, 0.0F);
            if (!world.isSpaceEmpty(guard)) {
                guard.discard();
                continue;
            }
            if (world.spawnEntity(guard)) return;
            guard.discard();
        }
    }

    /** Cria no máximo um figurante perto do jogador, respeitando os limites locais e da localidade. */
    private static void populateOne(ServerWorld world, Location location, ServerPlayerEntity player) {
        boolean capital = location.isCapital();
        int extent = PopulationPolicy.extent(capital, location.kind);
        Box whole = new Box(location.x - extent, world.getBottomY(), location.z - extent,
                location.x + extent, world.getTopY(), location.z + extent);
        int total = world.getEntitiesByType(VerdenWorldMod.RESIDENT, whole, VerdenResidentEntity::isAlive).size();
        if (total >= PopulationPolicy.totalCap(capital, location.kind)) return;
        int radius = PopulationPolicy.LOCAL_RADIUS;
        Box around = new Box(player.getX() - radius, world.getBottomY(), player.getZ() - radius,
                player.getX() + radius, world.getTopY(), player.getZ() + radius);
        if (world.getEntitiesByType(VerdenWorldMod.RESIDENT, around, VerdenResidentEntity::isAlive).size()
                >= PopulationPolicy.localCap(capital, location.kind)) return;

        for (int attempt = 0; attempt < 24; attempt++) {
            int[] offset = PopulationPolicy.ringOffset(world.getTime() * 31L + attempt * 7919L
                    + total * 131L + player.getUuid().hashCode());
            int x = player.getBlockX() + offset[0];
            int z = player.getBlockZ() + offset[1];
            if (Math.abs(x - location.x) > extent || Math.abs(z - location.z) > extent) continue;
            // O castelo é da corte e dos guardas: o povo nasce do lado de fora.
            if (io.github.lukvi.verdenworld.world.CastleStructures.reserved(VerdenWorldMod.terrain(), x, z)) continue;

            BlockPos feet = findSafeStandPosition(world, x, z);
            if (feet == null) continue;
            VerdenResidentEntity resident = VerdenWorldMod.RESIDENT.create(world);
            if (resident == null) continue;
            // Um figurante ocasional recebe o arquétipo de viajante; os demais
            // continuam habitantes neutros, sem nome ou história predefinidos.
            boolean traveler = Math.floorMod(location.id.hashCode() * 31 + total * 17, 6) == 0;
            resident.assignProfile(traveler ? ResidentProfile.TRAVELER
                    : ResidentProfile.ambientLocal(location.id, total));
            // Viajantes ambientes também são encontros temporários: sem prazo, o perfil
            // seria permanente, pois entidades recém-criadas não passam pela leitura NBT.
            if (traveler) resident.scheduleTravelerDeparture(world.getTime(),
                    io.github.lukvi.verdenworld.core.TravelerDeparturePolicy.DEFAULT_LIFETIME_TICKS);
            resident.assignIdentity(location.id);
            resident.setCustomNameVisible(false);
            resident.setAmbientAnchor(feet);
            resident.refreshPositionAndAngles(x + 0.5, feet.getY(), z + 0.5,
                    (float) Math.floorMod(location.id.hashCode() * 31 + total * 47, 360), 0.0F);
            // Uma cama é desejável, mas não requisito para a população ambiente.
            if (!traveler) ResidentHomeAssignmentService.ensureHome(world, resident, location);
            if (!world.isSpaceEmpty(resident)) {
                resident.discard();
                continue;
            }
            if (world.spawnEntity(resident)) {
                VerdenWorldMod.LOG.debug("Habitante ambiente criado perto de {} em ({}, {}, {})",
                        location.name, x, feet.getY(), z);
                return;
            }
            resident.discard();
        }
    }
}
