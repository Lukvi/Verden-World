package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.block.StairsBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.chunk.Chunk;

/**
 * Primeira camada do tecido urbano de Verden.
 *
 * A planta é determinística e calculada a partir da localidade; cada chunk desenha
 * apenas a parte das construções que lhe pertence. Assim, a ordem de geração dos
 * chunks não altera o resultado e estruturas podem atravessar limites de chunk.
 */
final class SettlementGenerator {
    private static final int MIN_BUILDING_DISTANCE = 22;
    private static final int MAX_BUILDINGS_PER_SETTLEMENT = 220;
    private static final ConcurrentHashMap<String, List<House>> PLANS = new ConcurrentHashMap<>();

    private SettlementGenerator() {}

    static void render(VerdenTerrain terrain, Chunk chunk, ChunkPos cp) {
        int minX = cp.getStartX(), maxX = cp.getEndX();
        int minZ = cp.getStartZ(), maxZ = cp.getEndZ();
        for (Location location : terrain.locations) {
            if (!isSettlement(location)) continue;
            int radius = radius(location);
            if (location.x + radius < minX || location.x - radius > maxX
                    || location.z + radius < minZ || location.z - radius > maxZ) continue;
            renderSquare(terrain, chunk, cp, location);
            renderRoads(terrain, chunk, cp, location, radius);
            renderBuildings(terrain, chunk, cp, location, radius);
        }
    }

    private static boolean isSettlement(Location l) {
        if (l.pending || l.flatRadius <= 0) return false;
        return switch (l.kind) {
            case "capital", "cidade-montanha", "vila", "vila-porto", "vila-militar",
                    "ilha-vila", "ilha-cidade", "ilha-porto (piratas)" -> true;
            default -> false;
        };
    }

    private static int radius(Location l) {
        if (l.isCapital()) return 190;
        if (l.kind.contains("montanha")) return 105;
        if (l.kind.contains("porto") || l.kind.contains("fortaleza")) return 125;
        if (l.kind.equals("torre") || l.kind.equals("fortaleza-torre")) return 65;
        if (l.kind.equals("minas")) return 85;
        return 76;
    }

    private static void renderSquare(VerdenTerrain t, Chunk chunk, ChunkPos cp, Location l) {
        int x0 = l.x - 9, x1 = l.x + 9, z0 = l.z - 9, z1 = l.z + 9;
        if (!intersects(cp, x0, z0, x1, z1)) return;
        Column c = t.sample(l.x, l.z);
        if (c.sea || c.hasWater()) return;
        int y = c.surface + 1;
        BlockState paving = block(l.region.contains("Nagdaar") ? Blocks.COBBLED_DEEPSLATE : Blocks.STONE_BRICKS);
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
            if (inside(cp, x, z)) set(chunk, x, y, z, paving);
        }
        // Praça central pequena, com fonte simples e quatro pontos de luz.
        int fx = l.x, fz = l.z;
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
            if (inside(cp, fx + dx, fz + dz)) set(chunk, fx + dx, y, fz + dz, block(Blocks.POLISHED_ANDESITE));
        }
        if (inside(cp, fx, fz)) set(chunk, fx, y, fz, block(Blocks.WATER));
        for (int[] d : new int[][]{{-7,-7},{-7,7},{7,-7},{7,7}}) {
            int px = fx + d[0], pz = fz + d[1];
            if (!inside(cp, px, pz)) continue;
            set(chunk, px, y, pz, block(Blocks.COBBLESTONE_WALL));
            set(chunk, px, y + 1, pz, block(Blocks.LANTERN));
        }
    }

    private static void renderRoads(VerdenTerrain t, Chunk chunk, ChunkPos cp, Location l, int radius) {
        BlockState mainRoad = l.region.contains("Nagdaar") ? block(Blocks.COBBLED_DEEPSLATE)
                : l.region.contains("Veroogh") || l.region.contains("Koold") ? block(Blocks.GRAVEL)
                : block(Blocks.STONE_BRICKS);
        BlockState sideRoad = block(Blocks.GRAVEL);
        Column column = new Column();
        for (int x = cp.getStartX(); x <= cp.getEndX(); x++) {
            for (int z = cp.getStartZ(); z <= cp.getEndZ(); z++) {
                int dx = x - l.x, dz = z - l.z;
                if (Math.hypot(dx, dz) > radius) continue;
                double curvedLane = dz - Math.sin(dx / 58.0) * 17.0;
                boolean main = Math.abs(dx) <= 3 || Math.abs(dz) <= 3;
                boolean secondary = Math.abs(curvedLane) <= 2.0;
                if (!main && !secondary) continue;
                t.sample(x, z, column);
                if (column.sea || column.hasWater() || column.river || column.lake) continue;
                set(chunk, x, column.surface + 1, z, main ? mainRoad : sideRoad);
            }
        }
    }

    private static void renderBuildings(VerdenTerrain t, Chunk chunk, ChunkPos cp, Location l, int radius) {
        List<House> houses = PLANS.computeIfAbsent(l.id, ignored -> planBuildings(t, l, radius));
        for (House house : houses) {
            if (!intersects(cp, house.x - house.w / 2 - 2, house.z - house.d / 2 - 2,
                    house.x + house.w / 2 + 2, house.z + house.d / 2 + 3)) continue;
            renderHouse(chunk, cp, l, house);
        }
    }

    private static List<House> planBuildings(VerdenTerrain t, Location l, int radius) {
        long seed = seed(l.id);
        int cell = l.isCapital() ? 25 : 22;
        int maxCell = (radius * 2) / cell;
        List<House> houses = new ArrayList<>();
        for (int gx = -maxCell; gx <= maxCell; gx++) {
            for (int gz = -maxCell; gz <= maxCell; gz++) {
                long h = mix(seed, gx, gz);
                double jx = ((h >>> 8) & 1023) / 1023.0 * 8.0 - 4.0;
                double jz = ((h >>> 20) & 1023) / 1023.0 * 8.0 - 4.0;
                int x = l.x + gx * cell + (int) Math.round(jx);
                int z = l.z + gz * cell + (int) Math.round(jz);
                double distance = Math.hypot(x - l.x, z - l.z);
                if (distance < 26 || distance > radius) continue;
                // Ruas radiais e uma rua sinuosa preservam corredores contínuos.
                if (Math.abs(x - l.x) < 5 || Math.abs(z - l.z) < 5) continue;
                double lane = (z - l.z) - Math.sin((x - l.x) / 58.0) * 17.0;
                if (Math.abs(lane) < 4.5) continue;
                if (((h >>> 32) & 0xffff) / 65535.0 > density(l)) continue;
                int variant = (int) ((h >>> 40) & 7);
                if (distance < 90) variant = Math.floorMod(gx * 3 + gz * 5, 4);
                int w = variant == 0 || variant == 3 ? 13 : variant == 1 || variant == 2 ? 11
                        : 7 + (int) ((h >>> 48) & 3) * 2;
                int d = variant == 0 || variant == 2 ? 11 : variant == 1 || variant == 3 ? 9
                        : 7 + (int) ((h >>> 52) & 3) * 2;
                if (overlaps(houses, x, z, w, d)) continue;
                Column center = t.sample(x, z);
                if (center.sea || center.hasWater() || center.river || center.lake || center.beach) continue;
                if (Math.abs(center.surface - t.sample(x - w / 2, z - d / 2).surface) > 2
                        || Math.abs(center.surface - t.sample(x + w / 2, z + d / 2).surface) > 2) continue;
                houses.add(new House(x, z, w, d, 4 + (int) ((h >>> 56) & 1), center.surface + 1,
                        variant, Math.abs(x - l.x) > Math.abs(z - l.z)));
                if (houses.size() >= MAX_BUILDINGS_PER_SETTLEMENT) break;
            }
            if (houses.size() >= MAX_BUILDINGS_PER_SETTLEMENT) break;
        }
        return List.copyOf(houses);
    }

    private static double density(Location l) {
        String region = l.region.toLowerCase();
        if (region.contains("nagdaar")) return 0.88;
        if (region.contains("jord")) return 0.68;
        if (region.contains("flerin")) return 0.78;
        if (region.contains("veroogh") || region.contains("koold")) return 0.72;
        return l.isCapital() ? 0.72 : 0.58;
    }

    private static boolean overlaps(List<House> houses, int x, int z, int w, int d) {
        for (House h : houses) {
            if (Math.abs(x - h.x) < (w + h.w) / 2 + MIN_BUILDING_DISTANCE / 5
                    && Math.abs(z - h.z) < (d + h.d) / 2 + MIN_BUILDING_DISTANCE / 5) return true;
        }
        return false;
    }

    private static void renderHouse(Chunk chunk, ChunkPos cp, Location l, House h) {
        Palette p = palette(l, h.variant);
        int x0 = h.x - h.w / 2, x1 = h.x + h.w / 2;
        int z0 = h.z - h.d / 2, z1 = h.z + h.d / 2;
        int floor = h.y;
        // Fundação e piso.
        for (int x = x0 - 1; x <= x1 + 1; x++) for (int z = z0 - 1; z <= z1 + 1; z++) {
            if (inside(cp, x, z)) set(chunk, x, floor - 1, z, p.foundation);
        }
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
            if (inside(cp, x, z)) set(chunk, x, floor, z, p.floor);
        }
        // Paredes com pilares, janelas e entrada voltada para a rua mais próxima.
        int doorZ = h.alternate ? h.z : (h.z < l.z ? z1 : z0);
        int doorX = h.alternate ? (h.x < l.x ? x1 : x0) : h.x;
        for (int y = 1; y <= h.wallHeight; y++) {
            for (int x = x0; x <= x1; x++) {
                wall(chunk, cp, x, floor + y, z0, p.wall, p.log, x == x0 || x == x1);
                wall(chunk, cp, x, floor + y, z1, p.wall, p.log, x == x0 || x == x1);
            }
            for (int z = z0 + 1; z < z1; z++) {
                wall(chunk, cp, x0, floor + y, z, p.wall, p.log, z == z0 + 1 || z == z1 - 1);
                wall(chunk, cp, x1, floor + y, z, p.wall, p.log, z == z0 + 1 || z == z1 - 1);
            }
        }
        // Aberturas para portas e janelas.
        for (int y = 1; y <= 2; y++) {
            if (inside(cp, doorX, doorZ)) set(chunk, doorX, floor + y, doorZ, block(Blocks.AIR));
        }
        if (inside(cp, doorX, doorZ)) {
            Direction facing = h.alternate ? (h.x < l.x ? Direction.EAST : Direction.WEST)
                    : (doorZ == z1 ? Direction.SOUTH : Direction.NORTH);
            BlockState lowerDoor = Blocks.SPRUCE_DOOR.getDefaultState()
                    .with(DoorBlock.FACING, facing).with(DoorBlock.HALF, DoubleBlockHalf.LOWER);
            BlockState upperDoor = lowerDoor.with(DoorBlock.HALF, DoubleBlockHalf.UPPER);
            set(chunk, doorX, floor + 1, doorZ, lowerDoor);
            set(chunk, doorX, floor + 2, doorZ, upperDoor);
        }
        for (int y = 2; y <= 3; y++) {
            int wx = h.x - 2;
            if (inside(cp, wx, z0)) set(chunk, wx, floor + y, z0, block(Blocks.GLASS_PANE));
            if (inside(cp, wx, z1)) set(chunk, wx, floor + y, z1, block(Blocks.GLASS_PANE));
            int wz = h.z + 1;
            if (inside(cp, x0, wz)) set(chunk, x0, floor + y, wz, block(Blocks.GLASS_PANE));
            if (inside(cp, x1, wz)) set(chunk, x1, floor + y, wz, block(Blocks.GLASS_PANE));
        }
        // Interior funcional: divisão de cômodos, área de dormir, mesa e cozinha.
        int dividerX = h.x;
        for (int z = z0 + 1; z < z1; z++) {
            if (inside(cp, dividerX, z) && z != h.z) set(chunk, dividerX, floor + 1, z, p.wall);
        }
        furniture(chunk, cp, h, floor, p);
        // Beiral e telhado de duas águas em escadas; sem blocos flutuantes.
        for (int layer = 0; layer <= h.w / 2; layer++) {
            int y = floor + h.wallHeight + 1 + layer / 2;
            int left = x0 - 1 + layer, right = x1 + 1 - layer;
            BlockState leftStair = p.roofStair.with(StairsBlock.FACING, Direction.WEST);
            BlockState rightStair = p.roofStair.with(StairsBlock.FACING, Direction.EAST);
            for (int z = z0 - 1; z <= z1 + 1; z++) {
                if (inside(cp, left, z)) set(chunk, left, y, z, leftStair);
                if (inside(cp, right, z)) set(chunk, right, y, z, rightStair);
            }
        }
        int ridgeY = floor + h.wallHeight + 1 + h.w / 4;
        for (int z = z0 - 1; z <= z1 + 1; z++) if (inside(cp, h.x, z)) set(chunk, h.x, ridgeY, z, p.roof);
        // Chaminé e lanternas internas.
        int chimneyX = x1 - 1, chimneyZ = z0 + 1;
        for (int y = floor + h.wallHeight; y <= ridgeY + 1; y++) if (inside(cp, chimneyX, chimneyZ))
            set(chunk, chimneyX, y, chimneyZ, block(Blocks.BRICKS));
        if (inside(cp, h.x, h.z)) set(chunk, h.x, floor + 3, h.z, block(Blocks.LANTERN));
    }

    private static void wall(Chunk c, ChunkPos cp, int x, int y, int z, BlockState wall, BlockState log, boolean pillar) {
        if (inside(cp, x, z)) set(c, x, y, z, pillar ? log : wall);
    }

    private static void furniture(Chunk c, ChunkPos cp, House h, int floor, Palette p) {
        int leftRoom = h.x - h.w / 4, rightRoom = h.x + h.w / 4;
        // Núcleo doméstico comum: armazenamento, bancada, cozinha e assentos.
        place(c, cp, leftRoom, floor + 1, h.z - 1, block(Blocks.BARREL));
        place(c, cp, leftRoom, floor + 1, h.z, block(Blocks.CHEST));
        place(c, cp, rightRoom, floor + 1, h.z + 1, block(Blocks.CRAFTING_TABLE));
        place(c, cp, rightRoom + 1, floor + 1, h.z + 1, block(Blocks.FURNACE));
        place(c, cp, h.x - 1, floor + 1, h.z + 2, block(Blocks.OAK_STAIRS).with(StairsBlock.FACING, Direction.NORTH));
        place(c, cp, h.x + 1, floor + 1, h.z + 2, block(Blocks.OAK_STAIRS).with(StairsBlock.FACING, Direction.NORTH));
        place(c, cp, h.x, floor + 1, h.z + 2, block(Blocks.OAK_FENCE));
        place(c, cp, h.x, floor + 2, h.z + 2, block(Blocks.OAK_PRESSURE_PLATE));
        // Edifícios especiais garantidos perto do centro: hospedaria, comércio, oficina e estábulo.
        switch (h.variant) {
            case 0 -> { // Taverna / hospedaria
                place(c, cp, h.x - 3, floor + 1, h.z - 2, block(Blocks.BARREL));
                place(c, cp, h.x + 3, floor + 1, h.z - 2, block(Blocks.BARREL));
                place(c, cp, h.x, floor + 1, h.z - 3, block(Blocks.BREWING_STAND));
                place(c, cp, h.x - 2, floor + 1, h.z + 1, block(Blocks.OAK_STAIRS).with(StairsBlock.FACING, Direction.EAST));
                place(c, cp, h.x + 2, floor + 1, h.z + 1, block(Blocks.OAK_STAIRS).with(StairsBlock.FACING, Direction.WEST));
                place(c, cp, h.x, floor + 1, h.z, block(Blocks.CAMPFIRE));
            }
            case 1 -> { // Loja / armazém
                for (int dx = -2; dx <= 2; dx += 2) place(c, cp, h.x + dx, floor + 1, h.z - 2, block(Blocks.BARREL));
                place(c, cp, h.x - 2, floor + 1, h.z + 1, block(Blocks.CHEST));
                place(c, cp, h.x + 2, floor + 1, h.z + 1, block(Blocks.LECTERN));
                place(c, cp, h.x, floor + 1, h.z - 3, block(Blocks.LOOM));
            }
            case 2 -> { // Ferreiro / oficina
                place(c, cp, h.x - 2, floor + 1, h.z - 2, block(Blocks.BLAST_FURNACE));
                place(c, cp, h.x + 2, floor + 1, h.z - 2, block(Blocks.ANVIL));
                place(c, cp, h.x, floor + 1, h.z - 3, block(Blocks.GRINDSTONE));
                place(c, cp, h.x + 2, floor + 1, h.z + 1, block(Blocks.CAULDRON));
            }
            case 3 -> { // Estábulo / depósito
                place(c, cp, h.x - 3, floor + 1, h.z - 2, block(Blocks.HAY_BLOCK));
                place(c, cp, h.x - 2, floor + 1, h.z - 2, block(Blocks.HAY_BLOCK));
                place(c, cp, h.x + 3, floor + 1, h.z - 2, block(Blocks.BARREL));
                place(c, cp, h.x + 2, floor + 1, h.z + 1, block(Blocks.WATER));
                place(c, cp, h.x - 3, floor + 1, h.z + 1, block(Blocks.OAK_FENCE));
                place(c, cp, h.x + 3, floor + 1, h.z + 1, block(Blocks.OAK_FENCE));
            }
            default -> {
                place(c, cp, h.x - 1, floor + 1, h.z - 2, block(Blocks.BARREL));
                place(c, cp, h.x + 1, floor + 1, h.z - 2, block(Blocks.BOOKSHELF));
                if (h.variant % 3 == 0) place(c, cp, h.x, floor + 1, h.z - 2, block(Blocks.CAMPFIRE));
                if (h.variant % 3 == 1) place(c, cp, h.x, floor + 1, h.z - 2, block(Blocks.FLOWER_POT));
                if (h.variant % 3 == 2) place(c, cp, h.x, floor + 1, h.z - 2, block(Blocks.LOOM));
            }
        }
    }

    private static Palette palette(Location l, int variant) {
        String region = l.region.toLowerCase();
        if (region.contains("nagdaar")) return new Palette(Blocks.COBBLED_DEEPSLATE, Blocks.SPRUCE_PLANKS,
                Blocks.COBBLESTONE, Blocks.SPRUCE_LOG, Blocks.DARK_OAK_PLANKS, Blocks.DARK_OAK_STAIRS);
        if (region.contains("jord")) return new Palette(Blocks.STONE_BRICKS, Blocks.OAK_PLANKS,
                Blocks.SMOOTH_STONE, Blocks.STRIPPED_OAK_LOG, Blocks.DARK_OAK_PLANKS, Blocks.DARK_OAK_STAIRS);
        if (region.contains("flerin")) return new Palette(Blocks.COBBLESTONE, Blocks.OAK_PLANKS,
                Blocks.SPRUCE_PLANKS, Blocks.OAK_LOG, Blocks.BRICKS, Blocks.BRICK_STAIRS);
        if (region.contains("veroogh") || region.contains("koold")) return new Palette(Blocks.STONE_BRICKS,
                Blocks.SPRUCE_PLANKS, Blocks.COBBLED_DEEPSLATE, Blocks.SPRUCE_LOG, Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_STAIRS);
        return new Palette(Blocks.COBBLESTONE, Blocks.OAK_PLANKS, Blocks.OAK_PLANKS, Blocks.OAK_LOG,
                variant % 2 == 0 ? Blocks.BRICKS : Blocks.SPRUCE_PLANKS,
                variant % 2 == 0 ? Blocks.BRICK_STAIRS : Blocks.SPRUCE_STAIRS);
    }

    private static BlockState block(Block b) { return b.getDefaultState(); }
    private static void place(Chunk c, ChunkPos cp, int x, int y, int z, BlockState s) {
        if (inside(cp, x, z)) set(c, x, y, z, s);
    }
    private static void set(Chunk c, int x, int y, int z, BlockState s) {
        if (y >= VerdenTerrain.MIN_Y && y <= VerdenTerrain.MAX_Y) c.setBlockState(new BlockPos(x, y, z), s, false);
    }
    private static boolean inside(ChunkPos cp, int x, int z) {
        return x >= cp.getStartX() && x <= cp.getEndX() && z >= cp.getStartZ() && z <= cp.getEndZ();
    }
    private static boolean intersects(ChunkPos cp, int x0, int z0, int x1, int z1) {
        return x0 <= cp.getEndX() && x1 >= cp.getStartX() && z0 <= cp.getEndZ() && z1 >= cp.getStartZ();
    }
    private static long seed(String id) {
        long h = 0xcbf29ce484222325L;
        for (int i = 0; i < id.length(); i++) h = (h ^ id.charAt(i)) * 0x100000001b3L;
        return h;
    }
    private static long mix(long seed, int x, int z) {
        long h = seed ^ ((long) x * 0x9E3779B97F4A7C15L) ^ ((long) z * 0xC2B2AE3D27D4EB4FL);
        h ^= h >>> 30; h *= 0xBF58476D1CE4E5B9L; h ^= h >>> 27;
        h *= 0x94D049BB133111EBL; return h ^ (h >>> 31);
    }

    private record House(int x, int z, int w, int d, int wallHeight, int y, int variant, boolean alternate) {}
    private record Palette(BlockState foundation, BlockState floor, BlockState wall, BlockState log,
                           BlockState roof, BlockState roofStair) {
        Palette(Block foundation, Block floor, Block wall, Block log, Block roof, Block roofStair) {
            this(block(foundation), block(floor), block(wall), block(log), block(roof), block(roofStair));
        }
    }
}
