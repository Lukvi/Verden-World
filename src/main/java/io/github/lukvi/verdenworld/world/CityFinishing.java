package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.chunk.ChunkGenerator;

import java.util.Set;

/**
 * Acabamento das cidades, aplicado depois das features vanilla (que é quando a
 * neve e a vegetação do bioma aparecem): postes, neve aparada
 * e cerejeiras normais do Minecraft em Montainezz.
 */
final class CityFinishing {
    private static final Set<String> DIM_CITIES = Set.of("jord", "veroogh", "nagdaar", "montainezz");
    private static final Set<net.minecraft.block.Block> PAVEMENT = Set.of(
            Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS, Blocks.COBBLESTONE, Blocks.MOSSY_COBBLESTONE,
            Blocks.POLISHED_ANDESITE, Blocks.POLISHED_DIORITE, Blocks.GRAVEL, Blocks.DIRT_PATH,
            Blocks.DEEPSLATE_BRICKS, Blocks.POLISHED_BLACKSTONE, Blocks.SMOOTH_QUARTZ, Blocks.QUARTZ_BRICKS,
            Blocks.SANDSTONE, Blocks.CUT_SANDSTONE);

    private CityFinishing() { }

    static void apply(StructureWorldAccess world, Chunk chunk, ChunkGenerator generator) {
        VerdenTerrain terrain = VerdenWorldMod.terrain();
        ChunkPos cp = chunk.getPos();
        for (Location city : terrain.locations) {
            if (!city.isSettlement() || Math.abs(cp.getCenterX() - city.x) > 320
                    || Math.abs(cp.getCenterZ() - city.z) > 320) continue;
            if ("montainezz".equals(city.id)) {
                trimSnow(world, terrain, cp, city);
                cherries(world, terrain, generator, cp, city);
            }
            // Materiais primeiro: postes e enfeites já se apoiam nas paredes trocadas.
            CityDecor.materials(world, terrain, cp, city);
            if (DIM_CITIES.contains(city.id)) lamps(world, terrain, cp, city);
            CityDecor.ornaments(world, terrain, cp, city);
        }
    }

    /** Sobra neve em manchas (uma em cada cinco colunas), para as ruas e casas aparecerem. */
    private static void trimSnow(StructureWorldAccess world, VerdenTerrain terrain, ChunkPos cp, Location city) {
        BlockPos.Mutable pos = new BlockPos.Mutable();
        for (int x = cp.getStartX(); x <= cp.getEndX(); x++) for (int z = cp.getStartZ(); z <= cp.getEndZ(); z++) {
            if (!within(city, x, z, 260)) continue;
            int surface = terrain.surfaceY(x, z);
            if (world.getBlockState(pos.set(x, surface, z)).isOf(Blocks.SNOW_BLOCK))
                world.setBlockState(pos, Blocks.GRASS_BLOCK.getDefaultState(), 2);
            if (Math.floorMod(x * 31 + z * 17, 5) == 0) continue;
            int top = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, x, z) - 1;
            if (!world.getBlockState(pos.set(x, top, z)).isOf(Blocks.SNOW)) continue;
            world.setBlockState(pos, Blocks.AIR.getDefaultState(), 2);
            BlockState below = world.getBlockState(pos.set(x, top - 1, z));
            if (below.contains(Properties.SNOWY))
                world.setBlockState(pos, below.with(Properties.SNOWY, false), 2);
        }
    }

    private static void cherries(StructureWorldAccess world, VerdenTerrain terrain, ChunkGenerator generator,
                                 ChunkPos cp, Location city) {
        BlockPos.Mutable pos = new BlockPos.Mutable();
        for (int[] spot : MontainezzStructures.cherrySpots(city.x, city.z)) {
                int x = spot[0], z = spot[1];
                if (x < cp.getStartX() || x > cp.getEndX() || z < cp.getStartZ() || z > cp.getEndZ()) continue;
                int surface = terrain.surfaceY(x, z);
                if (!openSky(world, x, surface, z)) continue;
                BlockState ground = world.getBlockState(pos.set(x, surface, z));
                if (!ground.isOf(Blocks.GRASS_BLOCK) && !ground.isOf(Blocks.DIRT)
                        && !ground.isOf(Blocks.SNOW_BLOCK) && !ground.isOf(Blocks.STONE)) continue;
                world.setBlockState(pos, Blocks.GRASS_BLOCK.getDefaultState(), 2);
                world.setBlockState(pos.set(x, surface + 1, z), Blocks.AIR.getDefaultState(), 2);
                ipe(world, x, surface + 1, z, Random.create(x * 341873128712L + z));
            }
    }

    /** Ipê-rosa: tronco alto e levemente torto, copa larga em cachos e pétalas no chão. */
    private static void ipe(StructureWorldAccess world, int x, int y, int z, Random random) {
        int height = 6 + random.nextInt(3);
        int leanX = random.nextInt(3) - 1, leanZ = random.nextInt(3) - 1;
        BlockState wood = Blocks.JUNGLE_WOOD.getDefaultState();
        BlockState leaves = net.minecraft.registry.Registries.BLOCK.get(VerdenWorldMod.id("ipe_folhas"))
                .getDefaultState().with(net.minecraft.block.LeavesBlock.PERSISTENT, true);
        int tx = x, tz = z;
        for (int i = 0; i < height; i++) {
            if (i == height / 2) { tx += leanX; tz += leanZ; grow(world, tx, y + i - 1, tz, wood); }
            grow(world, tx, y + i, tz, wood);
        }
        int top = y + height;
        // Um cacho central e quatro nas pontas dos galhos.
        int[][] clusters = {{0, 1, 0, 3}, {3, -1, 0, 2}, {-3, 0, 1, 2}, {0, 0, 3, 2}, {1, -1, -3, 2}};
        for (int[] c : clusters) {
            for (int step = 1; step <= 2; step++)
                grow(world, tx + c[0] * step / 3, top - 2 + (step == 2 ? c[1] : 0), tz + c[2] * step / 3, wood);
            int r = c[3];
            for (int dx = -r; dx <= r; dx++) for (int dy = -1; dy <= r - 1; dy++) for (int dz = -r; dz <= r; dz++) {
                double d = dx * dx + dz * dz + dy * dy * 2.2;
                if (d <= r * r + 0.5 && (d < r * r - 1 || random.nextInt(3) > 0))
                    grow(world, tx + c[0] + dx, top + c[1] + dy, tz + c[2] + dz, leaves);
            }
        }
        BlockPos.Mutable pos = new BlockPos.Mutable();
        for (int i = 0; i < 24; i++) {
            pos.set(x + random.nextInt(9) - 4, y, z + random.nextInt(9) - 4);
            BlockState petals = Blocks.PINK_PETALS.getDefaultState();
            if (world.getBlockState(pos).isAir() && petals.canPlaceAt(world, pos)) world.setBlockState(pos, petals, 2);
        }
    }

    private static void grow(StructureWorldAccess world, int x, int y, int z, BlockState state) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockState old = world.getBlockState(pos);
        if (old.isReplaceable() || old.isOf(state.getBlock())
                || old.getBlock() instanceof net.minecraft.block.LeavesBlock) world.setBlockState(pos, state, 2);
    }

    /** Um poste por quadrícula de 12 blocos, na beira de um piso a céu aberto. */
    private static void lamps(StructureWorldAccess world, VerdenTerrain terrain, ChunkPos cp, Location city) {
        BlockPos.Mutable pos = new BlockPos.Mutable();
        for (int cellX = cp.getStartX(); cellX < cp.getEndX(); cellX += 8)
            for (int cellZ = cp.getStartZ(); cellZ < cp.getEndZ(); cellZ += 8) {
                // Metade das células, em xadrez, para não virar paliteiro.
                if (((cellX >> 3) + (cellZ >> 3)) % 2 != 0) continue;
                search:
                for (int x = cellX + 1; x < cellX + 7; x++) for (int z = cellZ + 1; z < cellZ + 7; z++) {
                    if (!within(city, x, z, 270)) continue;
                    int surface = terrain.surfaceY(x, z);
                    if (!paved(world, pos.set(x, surface, z)) || !openSky(world, x, surface, z)) continue;
                    boolean edge = !paved(world, pos.set(x + 1, surface, z)) || !paved(world, pos.set(x - 1, surface, z))
                            || !paved(world, pos.set(x, surface, z + 1)) || !paved(world, pos.set(x, surface, z - 1));
                    if (!edge) continue;
                    world.setBlockState(pos.set(x, surface + 1, z), Blocks.DARK_OAK_FENCE.getDefaultState(), 2);
                    world.setBlockState(pos.set(x, surface + 2, z), Blocks.DARK_OAK_FENCE.getDefaultState(), 2);
                    world.setBlockState(pos.set(x, surface + 3, z), CityDecor.lampFor(city.id), 2);
                    break search;
                }
            }
    }

    private static boolean paved(StructureWorldAccess world, BlockPos pos) {
        return PAVEMENT.contains(world.getBlockState(pos).getBlock());
    }

    private static boolean openSky(StructureWorldAccess world, int x, int surface, int z) {
        BlockPos.Mutable pos = new BlockPos.Mutable();
        for (int y = surface + 1; y <= surface + 14; y++) {
            BlockState state = world.getBlockState(pos.set(x, y, z));
            if (!state.isAir() && !state.isReplaceable()) return false;
        }
        return true;
    }

    private static boolean within(Location city, int x, int z, int radius) {
        long dx = x - city.x, dz = z - city.z;
        return dx * dx + dz * dz <= (long) radius * radius;
    }
}
