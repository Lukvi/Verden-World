package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Mobiliário interno determinístico para moradias e estabelecimentos.
 * Os layouts são adaptações de gameplay; não inventam plantas canônicas.
 */
public final class SettlementInteriorStructures {
    private SettlementInteriorStructures() { }

    public static void furnishHome(VerdenTerrain terrain, int cx, int cz, int width, int depth,
                                   int variant, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        if (width < 7 || depth < 7) return;
        Column column = terrain.sample(cx, cz);
        if (column.sea || column.hasWater()) return;
        int floor = column.surface + 1;
        int west = cx - width / 2 + 2, east = cx + width / 2 - 2;
        int north = cz - depth / 2 + 2, south = cz + depth / 2 - 2;
        int style = Math.floorMod(variant, 4);

        // Zona de descanso: a cama fica encostada à parede do fundo e não bloqueia a entrada.
        String[] beds = {"minecraft:red_bed", "minecraft:blue_bed", "minecraft:green_bed", "minecraft:brown_bed"};
        String bed = beds[style];
        put(out, west, floor + 1, north, bed + "[facing=east,part=foot,occupied=false]", minX, minZ, maxX, maxZ);
        put(out, west + 1, floor + 1, north, bed + "[facing=east,part=head,occupied=false]", minX, minZ, maxX, maxZ);
        put(out, west + 2, floor + 1, north, "handcrafted:oak_nightstand", minX, minZ, maxX, maxZ);
        put(out, east, floor + 1, north, "minecraft:chest", minX, minZ, maxX, maxZ);
        put(out, east - 1, floor + 1, north, "another_furniture:oak_drawer", minX, minZ, maxX, maxZ);

        // Sala: mesa, assentos e tapete formam um conjunto, deixando o corredor central livre.
        put(out, cx, floor + 1, cz, "verden_world:tavern_table", minX, minZ, maxX, maxZ);
        put(out, cx - 1, floor + 1, cz, "minecraft:brown_carpet", minX, minZ, maxX, maxZ);
        put(out, cx + 1, floor + 1, cz, "minecraft:brown_carpet", minX, minZ, maxX, maxZ);
        put(out, cx, floor + 1, cz - 1, "another_furniture:oak_chair", minX, minZ, maxX, maxZ);
        put(out, cx + 1, floor + 1, cz, "handcrafted:oak_chair", minX, minZ, maxX, maxZ);
        put(out, cx, floor + 1, cz + 1, "handcrafted:oak_bench", minX, minZ, maxX, maxZ);

        // A cozinha muda conforme a planta; não é apenas uma cópia de baús e bancadas.
        switch (style) {
            case 0 -> {
                put(out, east, floor + 1, south, "minecraft:smoker[facing=north,lit=false]", minX, minZ, maxX, maxZ);
                put(out, east - 1, floor + 1, south, "minecraft:crafting_table", minX, minZ, maxX, maxZ);
                put(out, east, floor + 1, south - 1, "minecraft:barrel[facing=up,open=false]", minX, minZ, maxX, maxZ);
                put(out, east - 1, floor + 1, south - 1, "minecraft:cauldron", minX, minZ, maxX, maxZ);
            }
            case 1 -> {
                put(out, east, floor + 1, south, "minecraft:loom[facing=north]", minX, minZ, maxX, maxZ);
                put(out, east - 1, floor + 1, south, "minecraft:barrel[facing=up,open=false]", minX, minZ, maxX, maxZ);
                put(out, east, floor + 1, south - 1, "handcrafted:oak_shelf", minX, minZ, maxX, maxZ);
            }
            case 2 -> {
                put(out, east, floor + 1, south, "minecraft:cartography_table", minX, minZ, maxX, maxZ);
                put(out, east - 1, floor + 1, south, "minecraft:bookshelf", minX, minZ, maxX, maxZ);
                put(out, east, floor + 1, south - 1, "minecraft:lectern[facing=north]", minX, minZ, maxX, maxZ);
            }
            default -> {
                put(out, east, floor + 1, south, "minecraft:crafting_table", minX, minZ, maxX, maxZ);
                put(out, east - 1, floor + 1, south, "minecraft:composter", minX, minZ, maxX, maxZ);
                put(out, east, floor + 1, south - 1, "minecraft:barrel[facing=up,open=false]", minX, minZ, maxX, maxZ);
            }
        }

        // Armazenamento e iluminação variam sem bloquear portas ou áreas de circulação.
        put(out, west, floor + 1, south, "minecraft:barrel[facing=up,open=false]", minX, minZ, maxX, maxZ);
        put(out, west + 1, floor + 1, south, "handcrafted:oak_shelf", minX, minZ, maxX, maxZ);
        put(out, cx, floor + 4, cz, "minecraft:lantern[hanging=true]", minX, minZ, maxX, maxZ);
        if (width >= 9 && depth >= 9) {
            put(out, west, floor + 1, cz, "minecraft:bookshelf", minX, minZ, maxX, maxZ);
            put(out, east, floor + 1, cz, "minecraft:flower_pot", minX, minZ, maxX, maxZ);
        }
    }

    public static void furnishWorkplace(VerdenTerrain terrain, int cx, int cz, int width, int depth,
                                        int role, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        if (width < 7 || depth < 7) return;
        Column column = terrain.sample(cx, cz);
        if (column.sea || column.hasWater()) return;
        int floor = column.surface + 1;
        int west = cx - width / 2 + 2, east = cx + width / 2 - 2;
        int north = cz - depth / 2 + 2, south = cz + depth / 2 - 2;
        int profession = Math.floorMod(role, 7);

        put(out, cx, floor + 1, north, "verden_world:tavern_table", minX, minZ, maxX, maxZ);
        put(out, cx - 1, floor + 1, north + 1, "another_furniture:oak_chair", minX, minZ, maxX, maxZ);
        put(out, cx + 1, floor + 1, north + 1, "handcrafted:oak_chair", minX, minZ, maxX, maxZ);
        put(out, west, floor + 1, south, "minecraft:chest", minX, minZ, maxX, maxZ);
        put(out, west + 1, floor + 1, south, "minecraft:barrel[facing=up,open=false]", minX, minZ, maxX, maxZ);
        put(out, east, floor + 1, south, "another_furniture:oak_drawer", minX, minZ, maxX, maxZ);
        put(out, east, floor + 1, north, "handcrafted:oak_desk", minX, minZ, maxX, maxZ);
        put(out, west, floor + 1, north, "another_furniture:oak_shelf", minX, minZ, maxX, maxZ);

        String station = switch (profession) {
            case 0 -> "minecraft:smithing_table";
            case 1 -> "minecraft:loom";
            case 2 -> "minecraft:lectern";
            case 3 -> "minecraft:cartography_table";
            case 4 -> "minecraft:composter";
            case 5 -> "minecraft:smoker";
            default -> "minecraft:stonecutter";
        };
        put(out, cx, floor + 1, south, station, minX, minZ, maxX, maxZ);
        put(out, west + 1, floor + 1, north, "minecraft:bookshelf", minX, minZ, maxX, maxZ);
        put(out, cx, floor + 4, cz, "minecraft:lantern[hanging=true]", minX, minZ, maxX, maxZ);

        // Cada oficina recebe uma bancada auxiliar e materiais coerentes com sua atividade.
        switch (profession) {
            case 0 -> {
                put(out, cx + 1, floor + 1, south, "minecraft:anvil", minX, minZ, maxX, maxZ);
                put(out, east, floor + 1, cz, "minecraft:lava_cauldron", minX, minZ, maxX, maxZ);
            }
            case 1 -> {
                put(out, cx + 1, floor + 1, south, "minecraft:loom", minX, minZ, maxX, maxZ);
                put(out, east, floor + 1, cz, "minecraft:white_wool", minX, minZ, maxX, maxZ);
            }
            case 2 -> {
                put(out, cx + 1, floor + 1, south, "minecraft:bookshelf", minX, minZ, maxX, maxZ);
                put(out, east, floor + 1, cz, "minecraft:lectern", minX, minZ, maxX, maxZ);
            }
            case 3 -> {
                put(out, cx + 1, floor + 1, south, "minecraft:barrel[facing=up,open=false]", minX, minZ, maxX, maxZ);
                put(out, east, floor + 1, cz, "minecraft:barrel[facing=up,open=false]", minX, minZ, maxX, maxZ);
            }
            case 4 -> {
                put(out, cx + 1, floor + 1, south, "minecraft:hay_block", minX, minZ, maxX, maxZ);
                put(out, east, floor + 1, cz, "minecraft:composter", minX, minZ, maxX, maxZ);
            }
            case 5 -> {
                put(out, cx + 1, floor + 1, south, "minecraft:campfire[lit=false]", minX, minZ, maxX, maxZ);
                put(out, east, floor + 1, cz, "minecraft:cauldron", minX, minZ, maxX, maxZ);
            }
            default -> {
                put(out, cx + 1, floor + 1, south, "minecraft:crafting_table", minX, minZ, maxX, maxZ);
                put(out, east, floor + 1, cz, "minecraft:stonecutter", minX, minZ, maxX, maxZ);
                put(out, east - 1, floor + 1, cz, "minecraft:barrel[facing=up,open=false]", minX, minZ, maxX, maxZ);
                put(out, cx + 1, floor + 1, cz - 1, "minecraft:spruce_log[axis=x]", minX, minZ, maxX, maxZ);
            }
        }
    }

    private static void put(Trees.Sink out, int x, int y, int z, String block,
                            int minX, int minZ, int maxX, int maxZ) {
        if (x >= minX && x <= maxX && z >= minZ && z <= maxZ
                && y > VerdenTerrain.MIN_Y && y < VerdenTerrain.MAX_Y) out.set(x, y, z, block);
    }
}
