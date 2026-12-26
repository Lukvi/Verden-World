package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.Registries;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.StructureWorldAccess;

/** Materiais e enfeites próprios de cada cidade, aplicados sobre as construções prontas. */
final class CityDecor {
    private static final int RADIUS = 270;

    private CityDecor() { }

    private static Block block(String name) {
        return Registries.BLOCK.get(VerdenWorldMod.id(name));
    }

    private static Map<Block, String> palette(String city) {
        return switch (city) {
            case "montainezz" -> Map.of(Blocks.STONE_BRICKS, "marmore_tijolos",
                    Blocks.CHISELED_STONE_BRICKS, "marmore_lavrado",
                    Blocks.STONE_BRICK_STAIRS, "marmore_escada", Blocks.STONE_BRICK_SLAB, "marmore_laje");
            case "nagdaar" -> Map.of(Blocks.STONE_BRICKS, "pedra_negra_tijolos",
                    Blocks.CHISELED_STONE_BRICKS, "pedra_negra_lavrada",
                    Blocks.STONE_BRICK_STAIRS, "pedra_negra_escada", Blocks.STONE_BRICK_SLAB, "pedra_negra_laje",
                    Blocks.STONE_BRICK_WALL, "pedra_negra_muro");
            case "veroogh" -> Map.of(Blocks.QUARTZ_PILLAR, "marmore_coluna",
                    Blocks.LIGHT_BLUE_STAINED_GLASS, "vitral_purpura");
            case "flerin" -> Map.of(Blocks.CHISELED_SANDSTONE, "arenito_lavrado_flerin",
                    Blocks.RED_CARPET, "tapete_real");
            default -> Map.of();
        };
    }

    static BlockState lampFor(String city) {
        return switch (city) {
            case "veroogh" -> block("candelabro_veroogh").getDefaultState();
            case "montainezz" -> block("poste_chama_palida").getDefaultState();
            case "jord", "nagdaar" -> block("braseiro_ferro").getDefaultState();
            default -> Blocks.LANTERN.getDefaultState();
        };
    }

    static void materials(StructureWorldAccess world, VerdenTerrain terrain, ChunkPos cp, Location city) {
        Map<Block, String> swaps = palette(city.id);
        boolean capital = city.isCapital();
        if (swaps.isEmpty() && !capital) return;
        BlockPos.Mutable pos = new BlockPos.Mutable();
        for (int x = cp.getStartX(); x <= cp.getEndX(); x++) for (int z = cp.getStartZ(); z <= cp.getEndZ(); z++) {
            if (!within(city, x, z)) continue;
            int surface = terrain.surfaceY(x, z);
            for (int y = surface; y <= surface + 48; y++) {
                BlockState old = world.getBlockState(pos.set(x, y, z));
                String name = swaps.get(old.getBlock());
                // Nos salões das capitais, o lampião pendurado vira lustre.
                if (capital && old.isOf(Blocks.LANTERN) && old.get(Properties.HANGING)) name = "lustre_cristal";
                if (old.isOf(Blocks.BOOKSHELF) && capital) {
                    shelve(world, cp, pos, x, y, z);
                    continue;
                }
                if (name == null) continue;
                // Parte dos tijolos negros vem rachada, para a fortaleza parecer antiga.
                if (name.equals("pedra_negra_tijolos") && Math.floorMod(x * 31 + y * 7 + z * 17, 8) == 0)
                    name = "pedra_negra_rachada";
                world.setBlockState(pos, block(name).getStateWithProperties(old), 2);
            }
        }
    }

    /** Só troca a estante que tem parede atrás e sala à frente, para não abrir buracos. */
    private static void shelve(StructureWorldAccess world, ChunkPos cp, BlockPos.Mutable pos, int x, int y, int z) {
        for (Direction front : Direction.Type.HORIZONTAL) {
            int ax = x + front.getOffsetX(), az = z + front.getOffsetZ();
            int bx = x - front.getOffsetX(), bz = z - front.getOffsetZ();
            if (ax >> 4 != cp.x || az >> 4 != cp.z || bx >> 4 != cp.x || bz >> 4 != cp.z) continue;
            if (!world.getBlockState(pos.set(ax, y, az)).isAir() || !solid(world, bx, y, bz)) continue;
            world.setBlockState(pos.set(x, y, z), block("estante_grimorios").getDefaultState()
                    .with(Properties.HORIZONTAL_FACING, front), 2);
            return;
        }
    }

    /** No máximo um enfeite por célula de 8x8: estandarte na fachada ou vaso ao pé dela. */
    static void ornaments(StructureWorldAccess world, VerdenTerrain terrain, ChunkPos cp, Location city) {
        String name = switch (city.id) {
            case "jord" -> "estandarte_jord";
            case "flerin" -> "estandarte_flerin";
            case "montainezz" -> "vaso_ipe";
            default -> null;
        };
        if (name == null) return;
        boolean vase = name.equals("vaso_ipe");
        BlockPos.Mutable pos = new BlockPos.Mutable();
        for (int cellX = cp.getStartX(); cellX < cp.getEndX(); cellX += 8) {
            for (int cellZ = cp.getStartZ(); cellZ < cp.getEndZ(); cellZ += 8) {
                if (((cellX >> 3) + (cellZ >> 3)) % 2 == 0) continue;
                search:
                for (int x = cellX + 1; x < cellX + 7; x++) for (int z = cellZ + 1; z < cellZ + 7; z++) {
                    if (!within(city, x, z)) continue;
                    int y = terrain.surfaceY(x, z) + (vase ? 1 : 4);
                    if (!world.getBlockState(pos.set(x, y, z)).isAir() || !openAbove(world, x, y, z)) continue;
                    // Vaso precisa de chão; estandarte, de um vão livre para o pano.
                    BlockState below = world.getBlockState(pos.set(x, y - 1, z));
                    if (vase ? !below.isOpaqueFullCube(world, pos) : !below.isAir()) continue;
                    for (Direction wall : Direction.Type.HORIZONTAL) {
                        if (!solid(world, x + wall.getOffsetX(), y, z + wall.getOffsetZ())) continue;
                        if (!vase && !solid(world, x + wall.getOffsetX(), y - 1, z + wall.getOffsetZ())) continue;
                        BlockState state = block(name).getDefaultState();
                        if (!vase) state = state.with(Properties.HORIZONTAL_FACING, wall.getOpposite());
                        world.setBlockState(pos.set(x, y, z), state, 2);
                        break search;
                    }
                }
            }
        }
    }

    private static boolean solid(StructureWorldAccess world, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        return world.getBlockState(pos).isOpaqueFullCube(world, pos);
    }

    private static boolean openAbove(StructureWorldAccess world, int x, int y, int z) {
        BlockPos.Mutable pos = new BlockPos.Mutable();
        for (int dy = 1; dy <= 12; dy++) if (!world.getBlockState(pos.set(x, y + dy, z)).isAir()) return false;
        return true;
    }

    private static boolean within(Location city, int x, int z) {
        long dx = x - city.x, dz = z - city.z;
        return dx * dx + dz * dz <= (long) RADIUS * RADIUS;
    }
}
