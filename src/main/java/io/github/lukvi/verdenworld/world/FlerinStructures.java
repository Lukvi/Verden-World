package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Composição arquitetônica de Flerin baseada nas descrições dos livros.
 * A posição exata de elementos sem coordenada canônica é uma adaptação de gameplay,
 * concentrada no platô já registrado para a capital.
 */
public final class FlerinStructures {
    private FlerinStructures() { }

    private static final int CITY_HALF_X = 360;
    private static final int CITY_HALF_Z = 300;

    public static void render(VerdenTerrain terrain, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        draw(terrain, minX, minZ, maxX, maxZ, true, out);
    }

    /** Só as muralhas, templos, praças, hospedarias e ofícios: as casas vêm de {@link CityStructures}. */
    public static void landmarks(VerdenTerrain terrain, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        draw(terrain, minX, minZ, maxX, maxZ, false, out);
    }

    private static void draw(VerdenTerrain terrain, int minX, int minZ, int maxX, int maxZ, boolean houses,
                             Trees.Sink out) {
        Location flerin = terrain.byId.get("flerin");
        if (flerin == null) return;
        if (maxX < flerin.x - CITY_HALF_X - 8 || minX > flerin.x + CITY_HALF_X + 8
                || maxZ < flerin.z - CITY_HALF_Z - 8 || minZ > flerin.z + CITY_HALF_Z + 8) return;

        // Planta provisória: relações cardeais e de vizinhança documentadas nos livros.
        int west = flerin.x - 220, north = flerin.z - 205;
        int royalX = flerin.x + 72, royalZ = flerin.z - 12;
        int lorosX = flerin.x - 235, lorosZ = flerin.z + 12;
        int djarX = flerin.x - 35, djarZ = flerin.z - 210;
        int khemiX = flerin.x + 52, khemiZ = flerin.z - 128;
        int akhenX = flerin.x + 235, akhenZ = flerin.z + 72;

        cityWalls(terrain, flerin.x, flerin.z, minX, minZ, maxX, maxZ, out);

        // A malha viária é desenhada antes dos lotes: edifícios e praças prevalecem
        // sobre o piso, impedindo que a pavimentação atravesse interiores.
        lorosAlleys(terrain, flerin.x - CITY_HALF_X + 1, flerin.z, lorosX, lorosZ,
                minX, minZ, maxX, maxZ, out);
        lorosSquare(terrain, lorosX, lorosZ, minX, minZ, maxX, maxZ, out);
        road(terrain, flerin.x, flerin.z - CITY_HALF_Z + 1, djarX, djarZ, 4, minX, minZ, maxX, maxZ, out);
        road(terrain, royalX - 58, royalZ + 70, khemiX, khemiZ, 3, minX, minZ, maxX, maxZ, out);
        road(terrain, khemiX + 65, khemiZ + 35, akhenX, akhenZ, 3, minX, minZ, maxX, maxZ, out);
        road(terrain, royalX, royalZ + 80, flerin.x, flerin.z, 4, minX, minZ, maxX, maxZ, out);
        road(terrain, royalX - 100, royalZ + 105, flerin.x - 15, flerin.z + 120, 3, minX, minZ, maxX, maxZ, out);
        ziggurat(terrain, royalX, royalZ, minX, minZ, maxX, maxZ, out);
        royalOasis(terrain, royalX, royalZ, minX, minZ, maxX, maxZ, out);
        sandChamber(terrain, royalX - 105, royalZ + 105, minX, minZ, maxX, maxZ, out);
        centralSquare(terrain, flerin.x + 8, flerin.z + 12, minX, minZ, maxX, maxZ, out);

        // Lóros: casas compactas e vielas próximas ao portão oeste.
        if (houses) districtHouses(terrain, lorosX, lorosZ, 112, 150, 15, 0, minX, minZ, maxX, maxZ, out);
        // Khemi: bairro residencial mais espaçoso, com hospedarias e tavernas.
        if (houses) districtHouses(terrain, khemiX, khemiZ, 104, 74, 20, 1, minX, minZ, maxX, maxZ, out);
        hospitalityBuildings(terrain, khemiX, khemiZ, minX, minZ, maxX, maxZ, out);
        // Djar: núcleo religioso ao norte, com templo e torre reconhecível no horizonte.
        if (houses) districtHouses(terrain, djarX, djarZ, 112, 82, 24, 2, minX, minZ, maxX, maxZ, out);
        djarTemple(terrain, djarX - 8, djarZ - 8, minX, minZ, maxX, maxZ, out);
        djarSquare(terrain, djarX - 8, djarZ - 8, minX, minZ, maxX, maxZ, out);
        decaistChurch(terrain, djarX + 70, djarZ + 15, minX, minZ, maxX, maxZ, out);
        // Akhen: setor comercial a leste, mais aberto e preenchido por bancas e lojas.
        if (houses) districtHouses(terrain, akhenX, akhenZ, 112, 98, 21, 3, minX, minZ, maxX, maxZ, out);
        marketStalls(terrain, akhenX, akhenZ, minX, minZ, maxX, maxZ, out);
        professionWorksites(terrain, flerin.x, flerin.z, minX, minZ, maxX, maxZ, out);
    }

    private static void cityWalls(VerdenTerrain t, int cx, int cz, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        int west = cx - CITY_HALF_X, east = cx + CITY_HALF_X;
        int north = cz - CITY_HALF_Z, south = cz + CITY_HALF_Z;
        for (int x = Math.max(minX, west); x <= Math.min(maxX, east); x++) {
            if (north >= minZ && north <= maxZ && Math.abs(x - cx) > 8) wallColumn(t, x, north, true, 1, minX, minZ, maxX, maxZ, out);
            if (south >= minZ && south <= maxZ) wallColumn(t, x, south, true, -1, minX, minZ, maxX, maxZ, out);
        }
        for (int z = Math.max(minZ, north); z <= Math.min(maxZ, south); z++) {
            if (west >= minX && west <= maxX && Math.abs(z - cz) > 8) wallColumn(t, west, z, false, 1, minX, minZ, maxX, maxZ, out);
            if (east >= minX && east <= maxX) wallColumn(t, east, z, false, -1, minX, minZ, maxX, maxZ, out);
        }
        // Portão norte (acesso a Djar), com duas torres e folha de madeira reforçada.
        if (north >= minZ && north <= maxZ) {
            gateTower(t, cx - 11, north + 2, minX, minZ, maxX, maxZ, out);
            gateTower(t, cx + 11, north + 2, minX, minZ, maxX, maxZ, out);
            for (int x = Math.max(minX, cx - 8); x <= Math.min(maxX, cx + 8); x++) {
                Column c = t.sample(x, north);
                if (c.sea || c.hasWater()) continue;
                int base = c.surface + 1;
                for (int y = 1; y <= 14; y++)
                    put(out, x, base + y, north, y <= 8 ? "verden_world:portao_flerin[open=false]" : "minecraft:cut_sandstone", minX, minZ, maxX, maxZ);
                put(out, x, base + 15, north, "minecraft:chiseled_sandstone", minX, minZ, maxX, maxZ);
            }
        }
        // Portão oeste para Yettus: mesma linguagem construtiva, girada para a rua.
        if (west >= minX && west <= maxX) {
            gateTower(t, west + 2, cz - 11, minX, minZ, maxX, maxZ, out);
            gateTower(t, west + 2, cz + 11, minX, minZ, maxX, maxZ, out);
            for (int z = Math.max(minZ, cz - 8); z <= Math.min(maxZ, cz + 8); z++) {
                Column c = t.sample(west, z);
                if (c.sea || c.hasWater()) continue;
                int base = c.surface + 1;
                for (int y = 1; y <= 14; y++)
                    put(out, west, base + y, z, y <= 8 ? "verden_world:portao_flerin[open=false]" : "minecraft:cut_sandstone", minX, minZ, maxX, maxZ);
                put(out, west, base + 15, z, "minecraft:chiseled_sandstone", minX, minZ, maxX, maxZ);
            }
        }
    }

    /** Torres de vigia compactas que enquadram os dois portões principais. */
    private static void gateTower(VerdenTerrain t, int cx, int cz, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
            int x = cx + dx, z = cz + dz;
            Column c = t.sample(x, z);
            if (c.sea || c.hasWater()) continue;
            int base = c.surface + 1;
            boolean edge = Math.abs(dx) == 2 || Math.abs(dz) == 2;
            if (edge) for (int dy = 1; dy <= 15; dy++) {
                String block = dy % 5 == 0 ? "minecraft:chiseled_sandstone" : "minecraft:cut_sandstone";
                if (dy == 8 && ((dx == 0 && Math.abs(dz) == 2) || (dz == 0 && Math.abs(dx) == 2))) block = "minecraft:iron_bars";
                put(out, x, base + dy, z, block, minX, minZ, maxX, maxZ);
            }
            if (edge) put(out, x, base + 16, z, "minecraft:cut_sandstone_slab", minX, minZ, maxX, maxZ);
            if (Math.abs(dx) == 2 && Math.abs(dz) == 2) put(out, x, base + 17, z, "minecraft:chiseled_sandstone", minX, minZ, maxX, maxZ);
        }
    }

    /**
     * Muralha principal em escala defensiva: cortina espessa, adarve contínuo,
     * contrafortes externos e ameias alternadas. A espessura é uma adaptação
     * arquitetônica de gameplay; a muralha monumental é parte da identidade de Flerin.
     */
    private static void wallColumn(VerdenTerrain t, int x, int z, boolean alongX, int inward,
                                   int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(x, z);
        if (c.sea || c.hasWater()) return;
        int base = c.surface + 1;
        for (int depth = 0; depth < 5; depth++) {
            int px = alongX ? x : x + inward * depth;
            int pz = alongX ? z + inward * depth : z;
            for (int dy = 0; dy <= 17; dy++) {
                boolean core = depth >= 1 && depth <= 3;
                String block;
                if (dy == 0 || dy == 5 || dy == 12 || dy == 17) block = "minecraft:cut_sandstone";
                else if (core) block = "minecraft:mud_bricks";
                else block = "minecraft:packed_mud";
                put(out, px, base + dy, pz, block, minX, minZ, maxX, maxZ);
            }
            // Parapeito com ameias alternadas no lado externo e interno.
            if (depth == 0 || depth == 4) {
                put(out, px, base + 18, pz, "minecraft:cut_sandstone_slab", minX, minZ, maxX, maxZ);
                if (Math.floorMod((alongX ? x : z) + depth, 2) == 0)
                    for (int dy = 18; dy <= 20; dy++)
                        put(out, px, base + dy, pz, "minecraft:cut_sandstone", minX, minZ, maxX, maxZ);
            }
        }
        // Merlões maiores a cada quatro blocos dão ritmo à silhueta vista de longe.
        if (Math.floorMod(alongX ? x : z, 4) == 0) {
            int px = alongX ? x : x + inward * 2;
            int pz = alongX ? z + inward * 2 : z;
            put(out, px, base + 19, pz, "minecraft:chiseled_sandstone", minX, minZ, maxX, maxZ);
            put(out, px, base + 20, pz, "minecraft:cut_sandstone", minX, minZ, maxX, maxZ);
        }
    }

    private static void ziggurat(VerdenTerrain t, int cx, int cz, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Column ground = t.sample(cx, cz);
        if (ground.sea || ground.hasWater()) return;
        int base = ground.surface + 1;
        int[] half = {42, 35, 28, 21, 14, 7};
        for (int level = 0; level < half.length; level++) {
            int r = half[level];
            int y = base + level * 5;
            int x0 = Math.max(minX, cx - r), x1 = Math.min(maxX, cx + r);
            int z0 = Math.max(minZ, cz - r), z1 = Math.min(maxZ, cz + r);
            for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
                boolean edge = x == cx - r || x == cx + r || z == cz - r || z == cz + r;
                if (edge) {
                    for (int dy = 0; dy < 5; dy++) {
                        // A escadaria encontra uma entrada central em cada terraço.
                        boolean entrance = z == cz + r && Math.abs(x - cx) <= 3 && dy < 4;
                        if (!entrance) {
                            boolean corner = (x == cx - r || x == cx + r) && (z == cz - r || z == cz + r);
                            boolean relief = dy == 2 && ((x == cx - r || x == cx + r)
                                    ? Math.floorMod(z - cz, 14) == 0 : Math.floorMod(x - cx, 14) == 0);
                            String wall = dy == 0 || dy == 4 ? "minecraft:cut_sandstone" : "minecraft:mud_bricks";
                            if (relief || (dy == 2 && corner)) wall = "minecraft:chiseled_sandstone";
                            put(out, x, y + dy, z, wall, minX, minZ, maxX, maxZ);
                        }
                    }
                }
                // Cada terraço recebe um piso contínuo, sustentando o nível superior.
                put(out, x, y + 4, z, edge ? "minecraft:cut_sandstone" : "minecraft:packed_mud", minX, minZ, maxX, maxZ);
                if (level == 0 && (x == cx - r + 1 || x == cx + r - 1 || z == cz - r + 1 || z == cz + r - 1))
                    put(out, x, y + 4, z, "minecraft:chiseled_sandstone", minX, minZ, maxX, maxZ);
            }
        }
        // Escadaria frontal contínua, larga e monumental.
        for (int step = 0; step < 30; step++) {
            int z = cz + 45 - step * 2;
            int y = base + step;
            for (int x = Math.max(minX, cx - 4); x <= Math.min(maxX, cx + 4); x++) {
                if (z >= minZ && z <= maxZ) put(out, x, y, z, step % 5 == 0 ? "minecraft:cut_sandstone" : "minecraft:sandstone", minX, minZ, maxX, maxZ);
            }
        }
        // Pequeno recinto ao redor do complexo real.
        int enclosure = 66;
        for (int x = Math.max(minX, cx - enclosure); x <= Math.min(maxX, cx + enclosure); x++) {
            if (cz - enclosure >= minZ && cz - enclosure <= maxZ) lowWall(t, x, cz - enclosure, minX, minZ, maxX, maxZ, out);
            if (cz + enclosure >= minZ && cz + enclosure <= maxZ) lowWall(t, x, cz + enclosure, minX, minZ, maxX, maxZ, out);
        }
        for (int z = Math.max(minZ, cz - enclosure); z <= Math.min(maxZ, cz + enclosure); z++) {
            if (cx - enclosure >= minX && cx - enclosure <= maxX && Math.abs(z - (cz + enclosure)) > 9)
                lowWall(t, cx - enclosure, z, minX, minZ, maxX, maxZ, out);
            if (cx + enclosure >= minX && cx + enclosure <= maxX) lowWall(t, cx + enclosure, z, minX, minZ, maxX, maxZ, out);
        }
    }

    private static void lowWall(VerdenTerrain t, int x, int z, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(x, z);
        if (c.sea || c.hasWater()) return;
        for (int y = c.surface + 1; y <= c.surface + 4; y++)
            put(out, x, y, z, y == c.surface + 4 ? "minecraft:cut_sandstone" : "minecraft:mud_bricks", minX, minZ, maxX, maxZ);
    }

    /**
     * A Câmara de Areia, como em Prelúdio e Agouro: salão retangular de arenito sob abóbada com vigas
     * escuras, lustres de cristal, piso de mármore, tapeçarias e bandeiras, mesa em U com uma cadeira
     * sozinha no centro, portas entalhadas com ferro sob um arco com o emblema e colunas jônicas.
     */
    private static void sandChamber(VerdenTerrain t, int cx, int cz, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        final int halfX = 31, halfZ = 21;
        if (cx + halfX < minX || cx - halfX > maxX || cz + halfZ + 8 < minZ || cz - halfZ > maxZ) return;
        Column ground = t.sample(cx, cz);
        if (ground.sea || ground.hasWater()) return;
        int base = ground.surface + 1, floor = base + 2;
        // Coordenadas relativas ao centro: u para leste, w para sul (a entrada).
        Trees.Sink set = (u, y, w, id) -> put(out, cx + u, y, cz + w, id, minX, minZ, maxX, maxZ);

        // Embasamento, piso de mármore em xadrez largo e a passadeira até o centro.
        for (int u = -halfX; u <= halfX; u++)
            for (int w = -halfZ; w <= halfZ + 4; w++) {
                for (int y = base; y < floor; y++) set.set(u, y, w, "minecraft:cut_sandstone");
                String tile = w > halfZ ? "minecraft:smooth_sandstone"
                        : Math.abs(u) <= 1 && w > 2 ? "minecraft:smooth_quartz"
                        : (Math.floorDiv(u, 3) + Math.floorDiv(w, 3)) % 2 == 0 ? "minecraft:smooth_quartz" : "minecraft:calcite";
                set.set(u, floor, w, tile);
                if (Math.abs(u) <= 1 && w > 2 && w < halfZ) set.set(u, floor + 1, w, "minecraft:red_carpet");
            }
        // Escadaria de acesso em toda a frente do pórtico.
        for (int k = 1; k <= 3; k++)
            for (int u = -halfX; u <= halfX; u++) {
                int w = halfZ + 4 + k, y = floor + 1 - k;
                for (int below = base; below < y; below++) set.set(u, below, w, "minecraft:cut_sandstone");
                set.set(u, y, w, "minecraft:sandstone_stairs[facing=north,half=bottom,shape=straight]");
            }

        // Abóbada: o salão é mais alto no meio; as vigas acompanham a curva a cada dez blocos.
        for (int u = -halfX; u <= halfX; u++)
            for (int w = -halfZ; w <= halfZ; w++) {
                int roof = vault(floor, w, halfZ);
                set.set(u, roof, w, "minecraft:smooth_sandstone");
                set.set(u, roof + 1, w, "minecraft:cut_sandstone");
                if (Math.floorMod(u, 10) == 5) set.set(u, roof - 1, w, "minecraft:dark_oak_wood");
                if (w == -halfZ || w == halfZ) set.set(u, floor + 13, w, "minecraft:chiseled_sandstone");
            }

        // Paredes, janelas altas, pilastras e, entre elas, tapeçarias e bandeiras.
        for (int u = -halfX; u <= halfX; u++)
            for (int w = -halfZ; w <= halfZ; w++) {
                boolean side = Math.abs(u) == halfX, end = Math.abs(w) == halfZ;
                if (!side && !end) continue;
                int along = side ? w : u;
                for (int y = floor + 1; y < vault(floor, w, halfZ); y++) {
                    boolean door = w == halfZ && u >= -1 && u <= 0 && y <= floor + 4;
                    boolean window = y >= floor + 7 && y <= floor + 10 && Math.floorMod(along, 6) >= 2
                            && Math.floorMod(along, 6) <= 4 && !(w == halfZ && Math.abs(u) <= 5);
                    if (door) continue;
                    set.set(u, y, w, window
                            ? "minecraft:orange_stained_glass_pane[" + (side ? "north=true,south=true" : "east=true,west=true") + "]"
                            : y == floor + 1 ? "minecraft:cut_sandstone" : "minecraft:smooth_sandstone");
                }
            }
        for (int u = -halfX + 1; u < halfX; u++)
            for (int w : new int[]{-halfZ + 1, halfZ - 1}) {
                if (w > 0 && Math.abs(u) <= 4) continue;
                String facing = w < 0 ? "south" : "north";
                if (Math.floorMod(u, 6) == 0) chamberPilaster(set, u, w, floor);
                else if (Math.floorMod(u, 6) == 3) set.set(u, floor + 5, w,
                        "minecraft:" + (Math.floorMod(u, 12) == 3 ? "red" : "yellow") + "_wall_banner[facing=" + facing + "]");
            }
        for (int w = -halfZ + 2; w < halfZ - 1; w++)
            for (int u : new int[]{-halfX + 1, halfX - 1}) {
                String facing = u < 0 ? "east" : "west";
                if (Math.floorMod(w, 6) == 0) chamberPilaster(set, u, w, floor);
                else if (Math.floorMod(w, 6) == 3) set.set(u, floor + 5, w,
                        "minecraft:" + (Math.floorMod(w, 12) == 3 ? "blue" : "yellow") + "_wall_banner[facing=" + facing + "]");
            }

        // Portas duplas entalhadas, com ferragens por cima, e o arco com o emblema.
        for (int u = -1; u <= 0; u++) {
            String hinge = u < 0 ? "left" : "right";
            for (int half = 0; half < 2; half++)
                set.set(u, floor + 1 + half, halfZ, "minecraft:dark_oak_door[facing=north,half=" + (half == 0 ? "lower" : "upper")
                        + ",hinge=" + hinge + ",open=false,powered=false]");
            for (int y = floor + 3; y <= floor + 4; y++) {
                set.set(u, y, halfZ, "minecraft:stripped_dark_oak_wood");
                set.set(u, y, halfZ + 1, "minecraft:iron_trapdoor[facing=south,half=bottom,open=true,powered=false,waterlogged=false]");
            }
        }
        for (int y = floor + 1; y <= floor + 6; y++)
            for (int u : new int[]{-3, 2}) set.set(u, y, halfZ + 1, "minecraft:chiseled_sandstone");
        for (int u = -3; u <= 2; u++) set.set(u, floor + 7, halfZ + 1, "minecraft:cut_sandstone");
        for (int u = -2; u <= 1; u++) set.set(u, floor + 8, halfZ + 1, "minecraft:chiseled_sandstone");
        for (int u = -1; u <= 0; u++) {
            set.set(u, floor + 6, halfZ + 1, "minecraft:gold_block");
            set.set(u, floor + 9, halfZ + 1, "minecraft:gold_block");
        }

        // Pórtico: colunas jônicas, entablamento e frontão.
        for (int u : new int[]{-28, -21, -14, -7, 7, 14, 21, 28})
            ionicColumn(cx + u, cz + halfZ + 3, floor, minX, minZ, maxX, maxZ, out);
        for (int u = -halfX; u <= halfX; u++) {
            for (int w = halfZ + 1; w <= halfZ + 4; w++) set.set(u, floor + 12, w, "minecraft:smooth_sandstone");
            set.set(u, floor + 13, halfZ + 4, "minecraft:chiseled_sandstone");
            for (int y = floor + 14; y <= floor + 14 + (halfX - Math.abs(u)) / 5; y++)
                set.set(u, y, halfZ + 3, "minecraft:cut_sandstone");
        }

        // A mesa em U, aberta para a porta: quinze lugares por fora e uma cadeira sozinha no meio.
        for (int u = -10; u <= 10; u++)
            for (int w = -8; w <= 6; w++)
                if (w <= -7 || Math.abs(u) >= 9)
                    set.set(u, floor + 1, w, "minecraft:dark_oak_slab[type=top,waterlogged=false]");
        for (int u = -8; u <= 8; u += 4)
            set.set(u, floor + 1, -10, u == 0 ? "verden_world:poltrona_real[facing=south]"
                    : "handcrafted:dark_oak_chair[facing=south]");
        for (int w : new int[]{-5, -2, 0, 3, 5}) {
            set.set(-12, floor + 1, w, "handcrafted:dark_oak_chair[facing=east]");
            set.set(12, floor + 1, w, "handcrafted:dark_oak_chair[facing=west]");
        }
        set.set(0, floor + 1, 1, "handcrafted:dark_oak_chair[facing=north]");

        // Arquibancadas junto às paredes laterais, três degraus cada.
        for (int w = -halfZ + 5; w <= halfZ - 5; w++)
            for (int tier = 0; tier < 3; tier++)
                for (int sign : new int[]{-1, 1}) {
                    int u = sign * (22 + tier * 2);
                    for (int y = floor + 1; y <= floor + tier; y++) {
                        set.set(u, y, w, "minecraft:smooth_sandstone");
                        set.set(u + sign, y, w, "minecraft:smooth_sandstone");
                    }
                    set.set(u, floor + tier + 1, w, "minecraft:sandstone_stairs[facing=" + (sign < 0 ? "west" : "east")
                            + ",half=bottom,shape=straight]");
                    set.set(u + sign, floor + tier + 1, w, "minecraft:smooth_sandstone_slab[type=bottom,waterlogged=false]");
                }
        // Tribuna ao fundo, sobre um estrado.
        for (int u = -9; u <= 9; u++)
            for (int w = -halfZ + 2; w <= -halfZ + 6; w++) set.set(u, floor + 1, w, "minecraft:cut_sandstone");
        set.set(0, floor + 2, -halfZ + 5, "minecraft:lectern[facing=south,has_book=false,powered=false]");

        // Lustres de cristal pendurados das vigas.
        for (int u : new int[]{-15, -5, 5, 15})
            for (int w : new int[]{-8, 8}) {
                for (int y = floor + 11; y <= vault(floor, w, halfZ) - 2; y++) set.set(u, y, w, "minecraft:chain[axis=y]");
                set.set(u, floor + 10, w, "minecraft:pearlescent_froglight[axis=y]");
                set.set(u, floor + 9, w, "minecraft:end_rod[facing=down]");
                set.set(u + 1, floor + 10, w, "minecraft:end_rod[facing=east]");
                set.set(u - 1, floor + 10, w, "minecraft:end_rod[facing=west]");
                set.set(u, floor + 10, w + 1, "minecraft:end_rod[facing=south]");
                set.set(u, floor + 10, w - 1, "minecraft:end_rod[facing=north]");
            }
        // Esculturas sobre pedestais nos cantos.
        for (int u : new int[]{-halfX + 4, -13, 13, halfX - 4})
            for (int w : new int[]{-halfZ + 3, halfZ - 3}) {
                set.set(u, floor + 1, w, "minecraft:chiseled_sandstone");
                set.set(u, floor + 2, w, "minecraft:cut_sandstone");
                set.set(u, floor + 3, w, "minecraft:sandstone_wall");
                set.set(u, floor + 4, w, "minecraft:gold_block");
            }
    }

    /** Altura do teto na linha {@code w}: cinco blocos mais alto no meio que junto às paredes. */
    private static int vault(int floor, int w, int halfZ) {
        double q = w / (double) halfZ;
        return floor + 13 + (int) Math.round(5 * Math.sqrt(Math.max(0, 1 - q * q)));
    }

    private static void chamberPilaster(Trees.Sink set, int u, int w, int floor) {
        set.set(u, floor + 1, w, "minecraft:chiseled_sandstone");
        for (int y = floor + 2; y <= floor + 10; y++) set.set(u, y, w, "minecraft:cut_sandstone");
        set.set(u, floor + 11, w, "minecraft:chiseled_sandstone");
        set.set(u, floor + 12, w, "minecraft:lantern");
    }

    /** Coluna jônica estilizada em blocos: fuste, base moldurada e capitel com volutas laterais. */
    private static void ionicColumn(int x, int z, int base, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
            if (Math.abs(dx) + Math.abs(dz) <= 1)
                put(out, x + dx, base + 1, z + dz, "minecraft:cut_sandstone", minX, minZ, maxX, maxZ);
        }
        for (int y = base + 2; y <= base + 8; y++)
            put(out, x, y, z, "minecraft:sandstone", minX, minZ, maxX, maxZ);
        put(out, x, base + 9, z, "minecraft:chiseled_sandstone", minX, minZ, maxX, maxZ);
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
            if (Math.abs(dx) + Math.abs(dz) <= 1)
                put(out, x + dx, base + 10, z + dz, "minecraft:cut_sandstone", minX, minZ, maxX, maxZ);
        }
        // Volutas laterais simplificadas, legíveis à distância sem importar uma fachada grega inteira.
        put(out, x - 1, base + 11, z, "minecraft:sandstone_stairs[facing=east,half=bottom,shape=straight]", minX, minZ, maxX, maxZ);
        put(out, x + 1, base + 11, z, "minecraft:sandstone_stairs[facing=west,half=bottom,shape=straight]", minX, minZ, maxX, maxZ);
        put(out, x, base + 11, z - 1, "minecraft:cut_sandstone", minX, minZ, maxX, maxZ);
        put(out, x, base + 11, z + 1, "minecraft:cut_sandstone", minX, minZ, maxX, maxZ);
    }

    private static void carvedColumn(int x, int z, int base, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        for (int dx = 0; dx <= 1; dx++) for (int dz = 0; dz <= 1; dz++) {
            put(out, x + dx, base + 1, z + dz, "minecraft:cut_sandstone", minX, minZ, maxX, maxZ);
            for (int y = base + 2; y <= base + 8; y++)
                put(out, x + dx, y, z + dz, "minecraft:sandstone", minX, minZ, maxX, maxZ);
            put(out, x + dx, base + 9, z + dz, "minecraft:chiseled_sandstone", minX, minZ, maxX, maxZ);
            put(out, x + dx, base + 10, z + dz, "minecraft:cut_sandstone", minX, minZ, maxX, maxZ);
        }
    }

    private static void royalOasis(VerdenTerrain t, int cx, int cz, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        // Quatro jardins internos à muralha baixa, enquadrando o zigurate.
        for (int sx : new int[]{-1, 1}) for (int sz : new int[]{-1, 1}) {
            int gx = cx + sx * 54, gz = cz + sz * 54;
            oasisGarden(t, gx, gz, minX, minZ, maxX, maxZ, out);
        }
        // Obeliscos e bancos marcam os caminhos do recinto real.
        for (int[] p : new int[][]{{0,-58},{0,58},{-58,0},{58,0}}) {
            Column c = t.sample(cx + p[0], cz + p[1]);
            if (c.sea || c.hasWater()) continue;
            int x = cx + p[0], z = cz + p[1], base = c.surface + 1;
            for (int y = 0; y < 9; y++) {
                put(out, x, base + y, z, y == 8 ? "minecraft:chiseled_sandstone" : "minecraft:cut_sandstone",
                        minX, minZ, maxX, maxZ);
            }
        }
    }

    private static void oasisGarden(VerdenTerrain t, int cx, int cz, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater()) return;
        int base = c.surface + 1;
        for (int dx = -7; dx <= 7; dx++) for (int dz = -7; dz <= 7; dz++) {
            boolean edge = Math.abs(dx) == 7 || Math.abs(dz) == 7;
            put(out, cx + dx, base, cz + dz, edge ? "minecraft:cut_sandstone" : "minecraft:grass_block",
                    minX, minZ, maxX, maxZ);
        }
        // Pequeno espelho d'água, com borda trabalhada.
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
            boolean edge = Math.abs(dx) == 2 || Math.abs(dz) == 2;
            put(out, cx + dx + 4, base + 1, cz + dz + 3, edge ? "minecraft:smooth_sandstone" : "minecraft:water",
                    minX, minZ, maxX, maxZ);
        }
        oasisPalm(t, cx, cz, base, minX, minZ, maxX, maxZ, out);
        for (int dx : new int[]{-5, 5}) for (int dz : new int[]{-5, 5})
            put(out, cx + dx, base + 1, cz + dz, "minecraft:flowering_azalea", minX, minZ, maxX, maxZ);
        // Assentos voltados para o jardim.
        for (int dx = -3; dx <= 3; dx += 6) {
            put(out, cx + dx, base + 1, cz - 5, "minecraft:sandstone_stairs", minX, minZ, maxX, maxZ);
            put(out, cx + dx, base + 1, cz + 5, "minecraft:sandstone_stairs", minX, minZ, maxX, maxZ);
        }
        for (int dx : new int[]{-6, 6}) for (int dz : new int[]{-6, 6}) {
            put(out, cx + dx, base + 3, cz + dz, "minecraft:cut_sandstone", minX, minZ, maxX, maxZ);
            put(out, cx + dx, base + 4, cz + dz, "minecraft:lantern[hanging=true]", minX, minZ, maxX, maxZ);
        }
    }

    private static void oasisPalm(VerdenTerrain t, int x, int z, int base, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        for (int y = 1; y <= 7; y++) put(out, x, base + y, z, "minecraft:stripped_jungle_log", minX, minZ, maxX, maxZ);
        // Copa aberta em frondes, deliberadamente diferente das árvores de floresta.
        int[][] fronds = {{2,0},{-2,0},{0,2},{0,-2},{2,2},{-2,2},{2,-2},{-2,-2}};
        for (int[] d : fronds) {
            put(out, x + d[0], base + 6, z + d[1], "minecraft:jungle_leaves", minX, minZ, maxX, maxZ);
            put(out, x + d[0] * 2, base + 5, z + d[1] * 2, "minecraft:jungle_leaves", minX, minZ, maxX, maxZ);
        }
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++)
            put(out, x + dx, base + 7, z + dz, "minecraft:jungle_leaves", minX, minZ, maxX, maxZ);
    }

    private static void djarSquare(VerdenTerrain t, int cx, int cz, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        for (int x = Math.max(minX, cx - 42); x <= Math.min(maxX, cx + 42); x++)
            for (int z = Math.max(minZ, cz - 34); z <= Math.min(maxZ, cz + 34); z++) {
                Column c = t.sample(x, z);
                if (!c.sea && !c.hasWater()) put(out, x, c.surface, z,
                        Math.floorMod(x + z, 11) == 0 ? "minecraft:cut_sandstone" : "minecraft:smooth_sandstone",
                        minX, minZ, maxX, maxZ);
            }

        // Escadaria cerimonial larga, alinhada ao portão norte e ao pórtico do templo.
        for (int step = 0; step < 12; step++) {
            int z = cz + 35 - step * 2, y = t.sample(cx, z).surface + 1 + step / 2;
            for (int x = cx - 6; x <= cx + 6; x++)
                put(out, x, y, z, "minecraft:sandstone_stairs", minX, minZ, maxX, maxZ);
            for (int x : new int[]{cx - 8, cx + 8}) {
                put(out, x, y, z, "minecraft:cut_sandstone", minX, minZ, maxX, maxZ);
                if (step % 3 == 0) put(out, x, y + 1, z, "minecraft:lantern", minX, minZ, maxX, maxZ);
            }
        }

        // Dois obeliscos baixos em arenito e ouro marcam o eixo da praça.
        for (int side : new int[]{-1, 1}) {
            int ox = cx + side * 31, oz = cz - 5;
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++)
                put(out, ox + dx, t.sample(ox, oz).surface + 1, oz + dz, "minecraft:cut_sandstone", minX, minZ, maxX, maxZ);
            int oy = t.sample(ox, oz).surface + 2;
            for (int y = oy; y <= oy + 7; y++)
                put(out, ox, y, oz, y == oy + 7 ? "minecraft:yellow_terracotta" : "minecraft:chiseled_sandstone",
                        minX, minZ, maxX, maxZ);
        }

        // Espelhos d'água rasos, cercados por bordas de arenito.
        for (int side : new int[]{-1, 1}) {
            int fx = cx + side * 27, fz = cz - 16;
            int fy = t.sample(fx, fz).surface + 1;
            for (int dx = -3; dx <= 3; dx++) for (int dz = -2; dz <= 2; dz++) {
                boolean rim = Math.abs(dx) == 3 || Math.abs(dz) == 2;
                put(out, fx + dx, fy, fz + dz, rim ? "minecraft:cut_sandstone" : "minecraft:water",
                        minX, minZ, maxX, maxZ);
            }
            put(out, fx, fy + 1, fz, "minecraft:sea_lantern", minX, minZ, maxX, maxZ);
        }

        // Bancos e luminárias baixas nos limites da praça, sem bloquear o eixo processional.
        for (int side : new int[]{-1, 1}) {
            int bx = cx + side * 20, bz = cz + 7;
            put(out, bx, t.sample(bx, bz).surface + 2, bz, "minecraft:sandstone_slab", minX, minZ, maxX, maxZ);
            put(out, bx + side, t.sample(bx + side, bz).surface + 2, bz, "minecraft:sandstone_slab", minX, minZ, maxX, maxZ);
            for (int y = 1; y <= 3; y++)
                put(out, cx + side * 37, t.sample(cx + side * 37, cz + 23).surface + y, cz + 23,
                        y == 3 ? "minecraft:lantern" : "minecraft:cut_sandstone", minX, minZ, maxX, maxZ);
        }
    }

    private static void decaistChurch(VerdenTerrain t, int cx, int cz, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater()) return;
        int base = c.surface + 1, hx = 15, hz = 11;

        // Nave de pedra com entrada frontal e vitral geométrico, sem impor símbolo religioso novo.
        for (int x = Math.max(minX, cx - hx); x <= Math.min(maxX, cx + hx); x++)
            for (int z = Math.max(minZ, cz - hz); z <= Math.min(maxZ, cz + hz); z++) {
                put(out, x, base, z, "minecraft:stone_bricks", minX, minZ, maxX, maxZ);
                boolean edge = x == cx - hx || x == cx + hx || z == cz - hz || z == cz + hz;
                if (edge) for (int y = base + 1; y <= base + 8; y++) {
                    boolean door = z == cz + hz && Math.abs(x - cx) <= 1 && y <= base + 3;
                    boolean window = z == cz + hz && Math.abs(x - cx) <= 3 && y >= base + 5 && y <= base + 7;
                    if (!door) put(out, x, y, z, window
                                    ? (Math.abs(x - cx) == 3 || y == base + 5 || y == base + 7
                                        ? "minecraft:blue_stained_glass" : "minecraft:yellow_stained_glass")
                                    : (y == base + 8 ? "minecraft:stone_brick_stairs" : "minecraft:stone_bricks"),
                            minX, minZ, maxX, maxZ);
                }
            }

        // Contrafortes laterais e cobertura em lajes, com moldura de pedra talhada.
        for (int side : new int[]{-1, 1}) for (int z : new int[]{cz - 7, cz, cz + 7})
            for (int y = base + 1; y <= base + 7; y++)
                put(out, cx + side * hx, y, z, y == base + 7 ? "minecraft:chiseled_stone_bricks" : "minecraft:stone_bricks",
                        minX, minZ, maxX, maxZ);
        for (int x = Math.max(minX, cx - hx); x <= Math.min(maxX, cx + hx); x++)
            for (int z = Math.max(minZ, cz - hz); z <= Math.min(maxZ, cz + hz); z++) {
                boolean towerBase = Math.abs(x - cx) <= 2 && Math.abs(z - (cz - 7)) <= 2;
                if (!towerBase) put(out, x, base + 9, z,
                        Math.abs(x - cx) == hx || Math.abs(z - cz) == hz
                                ? "minecraft:stone_brick_slab" : "minecraft:polished_andesite",
                        minX, minZ, maxX, maxZ);
            }

        // Bancos de madeira e corredor central até o altar.
        for (int row = 0; row < 3; row++) for (int side : new int[]{-1, 1}) {
            int x = cx + side * 7, z = cz + 4 - row * 4;
            put(out, x, base + 1, z, "minecraft:dark_oak_stairs", minX, minZ, maxX, maxZ);
            put(out, x + side, base + 1, z, "minecraft:dark_oak_stairs", minX, minZ, maxX, maxZ);
        }
        for (int x = cx - 3; x <= cx + 3; x++)
            put(out, x, base + 1, cz - 7, "minecraft:chiseled_stone_bricks", minX, minZ, maxX, maxZ);
        put(out, cx, base + 2, cz - 7, "minecraft:sea_lantern", minX, minZ, maxX, maxZ);

        // Campanário quadrado com frestas, sino e cobertura em cruz escalonada.
        int towerZ = cz - 7;
        for (int y = base + 9; y <= base + 18; y++)
            for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
                boolean edge = Math.abs(dx) == 2 || Math.abs(dz) == 2;
                boolean slit = edge && ((dx == 0 && Math.floorMod(y, 4) == 1) || (dz == 0 && Math.floorMod(y, 4) == 1));
                if (edge && !slit) put(out, cx + dx, y, towerZ + dz,
                        y == base + 18 ? "minecraft:chiseled_stone_bricks" : "minecraft:stone_bricks",
                        minX, minZ, maxX, maxZ);
            }
        put(out, cx, base + 16, towerZ, "minecraft:bell", minX, minZ, maxX, maxZ);
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++)
            if (Math.abs(dx) == 3 || Math.abs(dz) == 3)
                put(out, cx + dx, base + 19, towerZ + dz, "minecraft:stone_brick_slab", minX, minZ, maxX, maxZ);
        put(out, cx, base + 20, towerZ, "minecraft:stone_brick_wall", minX, minZ, maxX, maxZ);

        // Escadaria de acesso à igreja.
        for (int step = 0; step < 4; step++)
            for (int x = cx - 3 - step; x <= cx + 3 + step; x++)
                put(out, x, base + 1 - step / 2, cz + hz + 1 + step,
                        "minecraft:stone_brick_stairs", minX, minZ, maxX, maxZ);
    }

    private static void centralSquare(VerdenTerrain t, int cx, int cz, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        for (int x = Math.max(minX, cx - 32); x <= Math.min(maxX, cx + 32); x++)
            for (int z = Math.max(minZ, cz - 32); z <= Math.min(maxZ, cz + 32); z++) {
                Column c = t.sample(x, z);
                if (!c.sea && !c.hasWater()) put(out, x, c.surface, z,
                        (Math.floorMod(x + z, 9) == 0 ? "minecraft:cut_sandstone" : "minecraft:smooth_sandstone"),
                        minX, minZ, maxX, maxZ);
            }
    }

    private static void road(VerdenTerrain t, int x1, int z1, int x2, int z2, int halfWidth,
                             int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        // Avenidas principais têm nove blocos; ligações locais, sete.
        int pad = halfWidth + 4;
        if (Math.max(x1, x2) + pad < minX || Math.min(x1, x2) - pad > maxX
                || Math.max(z1, z2) + pad < minZ || Math.min(z1, z2) - pad > maxZ) return;
        double dx = x2 - x1, dz = z2 - z1;
        double length = Math.hypot(dx, dz);
        int steps = Math.max(1, (int) Math.ceil(length));
        double px = -dz / length, pz = dx / length;
        for (int i = 0; i <= steps; i++) {
            double f = i / (double) steps;
            int x = (int) Math.round(x1 + dx * f), z = (int) Math.round(z1 + dz * f);
            for (int side = -halfWidth; side <= halfWidth; side++) {
                int rx = x + (int) Math.round(px * side), rz = z + (int) Math.round(pz * side);
                if (rx < minX || rx > maxX || rz < minZ || rz > maxZ) continue;
                Column c = t.sample(rx, rz);
                if (c.sea || c.hasWater()) continue;
                String paving = Math.abs(side) == halfWidth ? "minecraft:cut_sandstone"
                        : (Math.abs(side) == halfWidth - 1 ? "minecraft:sandstone" : "minecraft:smooth_sandstone");
                put(out, rx, c.surface, rz, paving, minX, minZ, maxX, maxZ);
            }

            // Lanternas marcam as avenidas sem transformar cada viela em corredor iluminado.
            if (halfWidth >= 4 && i > 12 && i < steps - 12 && i % 48 == 0) {
                for (int side : new int[]{-1, 1}) {
                    int lx = x + (int) Math.round(px * (halfWidth + 2) * side);
                    int lz = z + (int) Math.round(pz * (halfWidth + 2) * side);
                    if (lx < minX || lx > maxX || lz < minZ || lz > maxZ) continue;
                    Column lampGround = t.sample(lx, lz);
                    if (lampGround.sea || lampGround.hasWater()) continue;
                    int y = lampGround.surface + 1;
                    put(out, lx, y, lz, "minecraft:cut_sandstone", minX, minZ, maxX, maxZ);
                    put(out, lx, y + 1, lz, "minecraft:cut_sandstone", minX, minZ, maxX, maxZ);
                    put(out, lx, y + 2, lz, "minecraft:oak_fence", minX, minZ, maxX, maxZ);
                    put(out, lx, y + 3, lz, "minecraft:oak_fence", minX, minZ, maxX, maxZ);
                    put(out, lx, y + 4, lz, "minecraft:lantern", minX, minZ, maxX, maxZ);
                }
            }
        }
    }

    private static void marketStalls(VerdenTerrain t, int cx, int cz, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        int[][] offsets = {{-22, -22}, {22, -22}, {-22, 22}, {22, 22}, {0, -25}, {0, 25}};
        String[] awnings = {"minecraft:red_wool", "minecraft:yellow_wool", "minecraft:orange_wool",
                "minecraft:light_blue_wool", "minecraft:white_wool", "minecraft:blue_wool"};
        for (int i = 0; i < offsets.length; i++) {
            int x0 = cx + offsets[i][0], z0 = cz + offsets[i][1];
            Column c = t.sample(x0, z0);
            if (c.sea || c.hasWater()) continue;
            int y = c.surface + 1;
            for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) {
                int x = x0 + dx, z = z0 + dz;
                boolean edge = Math.abs(dx) == 4 || Math.abs(dz) == 4;
                put(out, x, y, z, edge ? "minecraft:cut_sandstone" : "minecraft:smooth_sandstone", minX, minZ, maxX, maxZ);
                for (int dy = 1; dy <= 3; dy++) put(out, x, y + dy, z, "minecraft:air", minX, minZ, maxX, maxZ);
                String canopy = Math.floorMod(dx + 4, 4) == 0 ? "minecraft:white_wool" : awnings[i];
                put(out, x, y + 4, z, canopy, minX, minZ, maxX, maxZ);
            }
            // Quatro esteios contínuos sustentam a cobertura, em vez de toldos flutuantes.
            for (int dx : new int[]{-4, 4}) for (int dz : new int[]{-4, 4})
                for (int dy = 1; dy <= 3; dy++) put(out, x0 + dx, y + dy, z0 + dz, "minecraft:oak_fence", minX, minZ, maxX, maxZ);
            // Balcão, armazenamento e água para os comerciantes.
            for (int dx = -2; dx <= 2; dx++) put(out, x0 + dx, y + 1, z0 + 2, "minecraft:barrel", minX, minZ, maxX, maxZ);
            if (i % 2 == 0) put(out, x0 - 3, y + 1, z0 - 2, "verden_world:wooden_crate", minX, minZ, maxX, maxZ);
            put(out, x0, y + 1, z0 - 2, "minecraft:water_cauldron[level=3]", minX, minZ, maxX, maxZ);
            put(out, x0 + 2, y + 1, z0 - 2, "minecraft:composter", minX, minZ, maxX, maxZ);
            put(out, x0, y + 3, z0, "minecraft:lantern[hanging=true]", minX, minZ, maxX, maxZ);
        }
    }

    /**
     * Vielas estreitas de paralelepípedos em Lóros. O percurso sinuoso é uma
     * adaptação de gameplay; o pavimento e a relação com o portão oeste seguem o livro.
     */
    private static void lorosAlleys(VerdenTerrain t, int gateX, int gateZ, int cx, int cz,
                                    int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        int[][][] routes = {
                {{gateX + 4, gateZ}, {gateX + 32, gateZ - 3}, {cx - 36, cz + 4}, {cx, cz}},
                {{cx, cz}, {cx + 28, cz - 18}, {cx + 55, cz - 12}, {cx + 88, cz + 8}},
                {{cx - 8, cz + 8}, {cx + 12, cz + 38}, {cx + 42, cz + 52}, {cx + 76, cz + 88}},
                {{cx - 12, cz - 10}, {cx + 8, cz - 42}, {cx + 36, cz - 66}, {cx + 72, cz - 82}}
        };
        for (int[][] route : routes) for (int segment = 0; segment < route.length - 1; segment++) {
            int x1 = route[segment][0], z1 = route[segment][1];
            int x2 = route[segment + 1][0], z2 = route[segment + 1][1];
            int steps = Math.max(1, (int) Math.ceil(Math.hypot(x2 - x1, z2 - z1)));
            double dx = x2 - x1, dz = z2 - z1, length = Math.hypot(dx, dz);
            double px = -dz / length, pz = dx / length;
            for (int i = 0; i <= steps; i++) {
                double f = i / (double) steps;
                int x = (int) Math.round(x1 + dx * f), z = (int) Math.round(z1 + dz * f);
                for (int side = -1; side <= 1; side++) {
                    int ax = x + (int) Math.round(px * side), az = z + (int) Math.round(pz * side);
                    if (ax < minX || ax > maxX || az < minZ || az > maxZ) continue;
                    Column ground = t.sample(ax, az);
                    if (ground.sea || ground.hasWater()) continue;
                    String paving = side == 0 ? "minecraft:cobblestone" : "minecraft:mossy_cobblestone";
                    put(out, ax, ground.surface, az, paving, minX, minZ, maxX, maxZ);
                }
            }
        }
    }

    /** Pequena praça entre as casas, com a fonte antiga descrita no capítulo de Lóros. */
    private static void lorosSquare(VerdenTerrain t, int cx, int cz,
                                    int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        for (int dx = -9; dx <= 9; dx++) for (int dz = -8; dz <= 8; dz++) {
            int x = cx + dx, z = cz + dz;
            if (x < minX || x > maxX || z < minZ || z > maxZ) continue;
            Column ground = t.sample(x, z);
            if (ground.sea || ground.hasWater()) continue;
            boolean edge = Math.abs(dx) == 9 || Math.abs(dz) == 8;
            put(out, x, ground.surface, z, edge ? "minecraft:mossy_cobblestone" : "minecraft:cobblestone",
                    minX, minZ, maxX, maxZ);
        }
        Column center = t.sample(cx, cz);
        if (center.sea || center.hasWater()) return;
        int base = center.surface + 1;
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
            boolean rim = Math.abs(dx) == 2 || Math.abs(dz) == 2;
            put(out, cx + dx, base, cz + dz, rim ? "minecraft:mossy_cobblestone" : "minecraft:water",
                    minX, minZ, maxX, maxZ);
        }
        for (int dx : new int[]{-2, 2}) for (int dz : new int[]{-2, 2}) {
            put(out, cx + dx, base + 1, cz + dz, "minecraft:mossy_cobblestone", minX, minZ, maxX, maxZ);
            put(out, cx + dx, base + 2, cz + dz, "minecraft:mossy_cobblestone", minX, minZ, maxX, maxZ);
        }
        put(out, cx, base + 1, cz, "minecraft:water", minX, minZ, maxX, maxZ);
    }

    private static void districtHouses(VerdenTerrain t, int cx, int cz, int halfX, int halfZ, int spacing, int style,
                                        int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        int nx = Math.max(1, (halfX * 2) / spacing), nz = Math.max(1, (halfZ * 2) / spacing);
        for (int ix = -nx / 2; ix <= nx / 2; ix++) for (int iz = -nz / 2; iz <= nz / 2; iz++) {
            int hash = mix(ix + style * 97, iz - style * 131);
            if (Math.floorMod(hash, style == 0 ? 7 : 5) == 0) continue;
            int jitter = style == 0 ? 1 : 2;
            int hx = cx + ix * spacing + Math.floorMod(hash, jitter * 2 + 1) - jitter;
            int hz = cz + iz * spacing + Math.floorMod(hash >>> 5, jitter * 2 + 1) - jitter;
            // Reservar os grandes espaços públicos para evitar casas atravessando templos e mercados.
            if (style == 0 && Math.abs(hx - cx) < 19 && Math.abs(hz - cz) < 17) continue;
            if (style == 0 && Math.abs(hx - (cx - 65)) < 19
                    && Math.abs(hz - (cz - 112)) < 17) continue;
            if (style == 1 && ((Math.abs(hx - (cx - 48)) < 17 && Math.abs(hz - (cz + 30)) < 15)
                    || (Math.abs(hx - (cx + 48)) < 17 && Math.abs(hz - (cz + 30)) < 15))) continue;
            if (style == 2 && ((Math.abs(hx - (cx - 8)) < 34 && Math.abs(hz - (cz - 8)) < 27)
                    || (Math.abs(hx - (cx + 70)) < 23 && Math.abs(hz - (cz + 15)) < 20))) continue;
            if (style == 3 && Math.abs(hx - cx) < 38 && Math.abs(hz - cz) < 38) continue;
            int width = style == 0 ? 10 + Math.floorMod(hash >>> 8, 4) : 10 + Math.floorMod(hash >>> 8, 7);
            int depth = style == 0 ? 10 + Math.floorMod(hash >>> 12, 4) : 9 + Math.floorMod(hash >>> 12, 6);
            if (maxX < hx - width - 3 || minX > hx + width + 3 || maxZ < hz - depth - 3 || minZ > hz + depth + 3) continue;
            house(t, hx, hz, width, depth, hash, style, minX, minZ, maxX, maxZ, out);
        }
    }

    /** Nivelamento localizado: remove grama/vegetação do lote e cria fundação sob o piso. */
    private static void prepareHouseGround(VerdenTerrain t,int x0,int z0,int x1,int z1,int floor,int wallHeight,
                                           int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        for(int x=Math.max(minX,x0);x<=Math.min(maxX,x1);x++) for(int z=Math.max(minZ,z0);z<=Math.min(maxZ,z1);z++) {
            Column c=t.sample(x,z); if(c.sea||c.hasWater()) continue;
            for(int y=c.surface+1;y<floor;y++) put(out,x,y,z,"minecraft:stone",minX,minZ,maxX,maxZ);
            if(c.surface>=floor) for(int y=floor;y<=c.surface;y++) put(out,x,y,z,"minecraft:air",minX,minZ,maxX,maxZ);
            if(x>x0&&x<x1&&z>z0&&z<z1)
                for(int y=floor+1;y<floor+wallHeight;y++) put(out,x,y,z,"minecraft:air",minX,minZ,maxX,maxZ);
        }
    }

    private static void hospitalityBuildings(VerdenTerrain t, int cx, int cz, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        // Duas construções maiores, com pátio interno e varanda para identificar hospedarias.
        for (int i = 0; i < 2; i++) {
            int x = cx + (i == 0 ? -48 : 48), z = cz + 30;
            Column c = t.sample(x, z);
            if (c.sea || c.hasWater()) continue;
            int base = c.surface + 1;
            for (int dx = -10; dx <= 10; dx++) for (int dz = -8; dz <= 8; dz++) {
                boolean edge = Math.abs(dx) == 10 || Math.abs(dz) == 8;
                // Piso contínuo em pedra clara, com moldura de arenito cortado.
                put(out, x + dx, base, z + dz,
                        edge ? "minecraft:cut_sandstone" : "minecraft:smooth_sandstone", minX, minZ, maxX, maxZ);
                if (edge) for (int dy = 1; dy <= 7; dy++) {
                    boolean door = dz == 8 && Math.abs(dx) <= 1 && dy <= 3;
                    if (!door) put(out, x + dx, base + dy, z + dz,
                            dy == 7 ? "minecraft:cut_sandstone" : "minecraft:packed_mud", minX, minZ, maxX, maxZ);
                }
                if (dyRoofEdge(x + dx, z + dz, x - 10, x + 10, z - 8, z + 8))
                    put(out, x + dx, base + 8, z + dz, "minecraft:dark_oak_planks", minX, minZ, maxX, maxZ);
                else put(out, x + dx, base + 8, z + dz, "minecraft:smooth_sandstone", minX, minZ, maxX, maxZ);
            }
            // Janelas de vidro âmbar com moldura de madeira nas fachadas laterais.
            for (int side : new int[]{-10, 10}) for (int wz : new int[]{-4, 4}) {
                put(out, x + side, base + 3, z + wz, "minecraft:orange_stained_glass", minX, minZ, maxX, maxZ);
                put(out, x + side, base + 4, z + wz, "minecraft:dark_oak_planks", minX, minZ, maxX, maxZ);
            }
            // Varanda frontal com pilares, banco corrido e vasos.
            for (int dx = -4; dx <= 4; dx++) {
                put(out, x + dx, base, z + 9, "minecraft:cut_sandstone", minX, minZ, maxX, maxZ);
                if (dx == -4 || dx == 4) for (int dy = 1; dy <= 3; dy++)
                    put(out, x + dx, base + dy, z + 9, "minecraft:oak_fence", minX, minZ, maxX, maxZ);
                if (Math.abs(dx) <= 2) put(out, x + dx, base + 1, z + 10, "minecraft:cut_sandstone_slab", minX, minZ, maxX, maxZ);
            }
            put(out, x - 7, base + 1, z + 9, "minecraft:flower_pot", minX, minZ, maxX, maxZ);
            put(out, x + 7, base + 1, z + 9, "minecraft:flower_pot", minX, minZ, maxX, maxZ);
            hospitalityInterior(x, z, base, i == 0, minX, minZ, maxX, maxZ, out);
        }
    }

    /** Mobiliário decorativo das hospedarias de Khemi; a interação virá com o sistema de habitantes. */
    private static void hospitalityInterior(int x, int z, int base, boolean tavern,
                                             int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        // Três quartos no fundo, separados por divisórias de adobe e portas abertas.
        for (int dx : new int[]{-4, 4}) for (int dz = -7; dz <= -2; dz++)
            for (int dy = 1; dy <= 5; dy++)
                put(out, x + dx, base + dy, z + dz, "minecraft:packed_mud", minX, minZ, maxX, maxZ);
        for (int dx = -9; dx <= 9; dx++) if (Math.abs(dx + 7) > 1 && Math.abs(dx) > 1 && Math.abs(dx - 7) > 1)
            for (int dy = 1; dy <= 5; dy++)
                put(out, x + dx, base + dy, z - 1, "minecraft:packed_mud", minX, minZ, maxX, maxZ);

        // Camas baixas com cabeceira de madeira, roupa clara e tapete colorido.
        for (int room : new int[]{-7, 0, 7}) {
            int bedX = x + room;
            // Camas verdadeiras, utilizáveis pelo jogador, com cabeceira encostada à parede.
            put(out, bedX, base + 1, z - 5, "minecraft:orange_bed[part=foot,facing=north,occupied=false]",
                    minX, minZ, maxX, maxZ);
            put(out, bedX, base + 1, z - 6, "minecraft:orange_bed[part=head,facing=north,occupied=false]",
                    minX, minZ, maxX, maxZ);
            put(out, bedX + 1, base + 1, z - 5, "another_furniture:oak_drawer", minX, minZ, maxX, maxZ);
            put(out, bedX - 1, base + 1, z - 5, "handcrafted:oak_shelf", minX, minZ, maxX, maxZ);
            put(out, bedX, base + 1, z - 7, "minecraft:dark_oak_planks", minX, minZ, maxX, maxZ);
        }

        // Recepção e salão comum: balcão, mesas, bancos e iluminação quente.
        for (int dx = -5; dx <= 5; dx++) {
            put(out, x + dx, base + 1, z + 4, "minecraft:barrel", minX, minZ, maxX, maxZ);
            put(out, x + dx, base + 2, z + 4, "minecraft:dark_oak_planks", minX, minZ, maxX, maxZ);
        }
        for (int tx : new int[]{-6, 6}) {
            put(out, x + tx, base + 1, z + 1, "minecraft:oak_fence", minX, minZ, maxX, maxZ);
            put(out, x + tx, base + 2, z + 1, "minecraft:dark_oak_pressure_plate", minX, minZ, maxX, maxZ);
            for (int sx : new int[]{-1, 1})
                put(out, x + tx + sx, base + 1, z + 1, "minecraft:dark_oak_stairs", minX, minZ, maxX, maxZ);
        }
        for (int lx : new int[]{-6, 0, 6}) {
            put(out, x + lx, base + 6, z - 2, "minecraft:chain", minX, minZ, maxX, maxZ);
            put(out, x + lx, base + 5, z - 2, "minecraft:lantern[hanging=true]", minX, minZ, maxX, maxZ);
            put(out, x + lx, base + 6, z + 2, "minecraft:chain", minX, minZ, maxX, maxZ);
            put(out, x + lx, base + 5, z + 2, "minecraft:lantern[hanging=true]", minX, minZ, maxX, maxZ);
        }
        // Área comum mobiliada com peças dos mods, sem fechar o eixo entre a entrada e a recepção.
        for (int tx : new int[]{-5, 5}) {
            put(out, x + tx, base + 1, z - 1, "another_furniture:oak_table", minX, minZ, maxX, maxZ);
            put(out, x + tx, base + 1, z - 2, "another_furniture:oak_chair", minX, minZ, maxX, maxZ);
            put(out, x + tx, base + 1, z, "handcrafted:oak_bench", minX, minZ, maxX, maxZ);
        }
        put(out, x + 8, base + 1, z - 5, "handcrafted:oak_shelf", minX, minZ, maxX, maxZ);
        put(out, x - 8, base + 1, z - 5, "another_furniture:oak_drawer", minX, minZ, maxX, maxZ);
        put(out, x - 8, base + 1, z + 6, "minecraft:orange_carpet", minX, minZ, maxX, maxZ);
        put(out, x + 8, base + 1, z + 6, "minecraft:orange_carpet", minX, minZ, maxX, maxZ);

        if (tavern) {
            // Cozinha compacta da taverna: fornos, defumador, bancada e provisões.
            put(out, x - 8, base + 1, z + 1, "minecraft:smoker", minX, minZ, maxX, maxZ);
            put(out, x - 7, base + 1, z + 1, "minecraft:furnace", minX, minZ, maxX, maxZ);
            put(out, x - 8, base + 1, z + 2, "minecraft:cauldron", minX, minZ, maxX, maxZ);
            put(out, x - 7, base + 1, z + 2, "minecraft:crafting_table", minX, minZ, maxX, maxZ);
            put(out, x - 9, base + 1, z + 3, "minecraft:barrel", minX, minZ, maxX, maxZ);
            for (int dx : new int[]{-3, 3})
                put(out, x + dx, base + 3, z + 4, "verden_world:canecas", minX, minZ, maxX, maxZ);
            put(out, x + 8, base + 1, z + 2, "verden_world:lareira_pedra[facing=west]", minX, minZ, maxX, maxZ);
        } else {
            // A segunda hospedaria recebe uma pequena sala de leitura e atendimento.
            put(out, x - 9, base + 1, z + 2, "verden_world:estante_grimorios[facing=north]", minX, minZ, maxX, maxZ);
            put(out, x - 8, base + 1, z + 2, "verden_world:estante_grimorios[facing=north]", minX, minZ, maxX, maxZ);
            put(out, x - 9, base + 1, z + 1, "minecraft:lectern", minX, minZ, maxX, maxZ);
            put(out, x - 8, base + 1, z + 1, "minecraft:barrel", minX, minZ, maxX, maxZ);
            put(out, x - 7, base + 1, z + 1, "minecraft:smoker[facing=west,lit=false]", minX, minZ, maxX, maxZ);
            put(out, x - 7, base + 1, z + 2, "minecraft:furnace[facing=west]", minX, minZ, maxX, maxZ);
        }
    }

    private static void professionWorksites(VerdenTerrain terrain, int centerX, int centerZ,
                                             int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        carpentryYard(terrain, centerX - 300, centerZ - 100, minX, minZ, maxX, maxZ, out);
        farmWorkyard(terrain, centerX + 260, centerZ + 190, minX, minZ, maxX, maxZ, out);
    }

    private static void carpentryYard(VerdenTerrain terrain, int x, int z,
                                      int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        if (x + 5 < minX || x - 5 > maxX || z + 5 < minZ || z - 5 > maxZ) return;
        Column ground = terrain.sample(x, z);
        if (ground.sea || ground.hasWater()) return;
        int base = ground.surface + 1;
        for (int dx = -5; dx <= 5; dx++) for (int dz = -4; dz <= 4; dz++) {
            boolean edge = Math.abs(dx) == 5 || Math.abs(dz) == 4;
            put(out, x + dx, base, z + dz, edge ? "minecraft:cut_sandstone" : "minecraft:oak_planks",
                    minX, minZ, maxX, maxZ);
        }
        for (int dx : new int[]{-4, 4}) for (int dz : new int[]{-3, 3})
            for (int dy = 1; dy <= 3; dy++)
                put(out, x + dx, base + dy, z + dz, "minecraft:oak_log", minX, minZ, maxX, maxZ);
        for (int dx = -3; dx <= 3; dx++) for (int dz = -2; dz <= 2; dz++)
            put(out, x + dx, base + 4, z + dz, "minecraft:spruce_planks", minX, minZ, maxX, maxZ);
        put(out, x, base + 1, z, "minecraft:crafting_table", minX, minZ, maxX, maxZ);
        put(out, x + 2, base + 1, z, "minecraft:barrel[facing=up,open=false]", minX, minZ, maxX, maxZ);
        put(out, x - 3, base + 1, z + 1, "minecraft:oak_log", minX, minZ, maxX, maxZ);
        put(out, x - 2, base + 1, z + 1, "minecraft:oak_log", minX, minZ, maxX, maxZ);
        put(out, x + 3, base + 1, z - 1, "minecraft:lantern", minX, minZ, maxX, maxZ);
    }

    private static void farmWorkyard(VerdenTerrain terrain, int x, int z,
                                     int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        if (x + 12 < minX || x - 12 > maxX || z + 5 < minZ || z - 5 > maxZ) return;
        Column ground = terrain.sample(x, z);
        if (ground.sea || ground.hasWater()) return;
        int base = ground.surface + 1;
        for (int dx = -4; dx <= 4; dx++) for (int dz = -3; dz <= 3; dz++)
            put(out, x + dx, base, z + dz, "minecraft:coarse_dirt", minX, minZ, maxX, maxZ);
        put(out, x - 2, base + 1, z, "minecraft:composter", minX, minZ, maxX, maxZ);
        put(out, x + 2, base + 1, z, "minecraft:smoker[facing=west,lit=false]", minX, minZ, maxX, maxZ);
        put(out, x, base + 1, z + 2, "minecraft:barrel[facing=up,open=false]", minX, minZ, maxX, maxZ);
        for (int dx = -11; dx <= -7; dx++) for (int dz = -3; dz <= 3; dz++) {
            if (dx == -9 && dz == 0) {
                put(out, x + dx, base, z + dz, "minecraft:water", minX, minZ, maxX, maxZ);
                continue;
            }
            put(out, x + dx, base, z + dz, "minecraft:farmland[moisture=7]", minX, minZ, maxX, maxZ);
            put(out, x + dx, base + 1, z + dz,
                    (dz % 2 == 0) ? "minecraft:wheat[age=7]" : "minecraft:carrots[age=7]",
                    minX, minZ, maxX, maxZ);
        }
        for (int dx : new int[]{-12, -6}) for (int dz : new int[]{-4, 4})
            put(out, x + dx, base + 1, z + dz, "minecraft:oak_fence", minX, minZ, maxX, maxZ);
    }

    private static void djarTemple(VerdenTerrain t, int cx, int cz, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater()) return;
        int base = c.surface + 1;
        int hx = 24, hz = 18;

        // Plataforma e paredes do templo. A entrada frontal permanece aberta e monumental.
        for (int x = Math.max(minX, cx - hx); x <= Math.min(maxX, cx + hx); x++)
            for (int z = Math.max(minZ, cz - hz); z <= Math.min(maxZ, cz + hz); z++) {
                boolean edge = x == cx - hx || x == cx + hx || z == cz - hz || z == cz + hz;
                put(out, x, base, z, "minecraft:cut_sandstone", minX, minZ, maxX, maxZ);
                if (edge) for (int y = base + 1; y <= base + 10; y++) {
                    boolean entrance = z == cz + hz && Math.abs(x - cx) <= 4 && y <= base + 8;
                    if (!entrance) put(out, x, y, z,
                            y == base + 10 ? "minecraft:chiseled_sandstone" : "minecraft:smooth_sandstone",
                            minX, minZ, maxX, maxZ);
                }
            }

        // Pórtico frontal: quatro colunas, lintel e degraus largos para a praça.
        for (int x : new int[]{cx - 17, cx - 9, cx + 8, cx + 16})
            carvedColumn(x, cz + 13, base, minX, minZ, maxX, maxZ, out);
        for (int x = cx - 8; x <= cx + 8; x++) {
            put(out, x, base + 9, cz + hz, "minecraft:cut_sandstone", minX, minZ, maxX, maxZ);
            put(out, x, base + 10, cz + hz, "minecraft:chiseled_sandstone", minX, minZ, maxX, maxZ);
        }
        // Colunata interior que conduz o olhar até o santuário.
        for (int x : new int[]{cx - 15, cx + 15})
            for (int z : new int[]{cz - 9, cz, cz + 8})
                carvedColumn(x, z, base, minX, minZ, maxX, maxZ, out);

        // Altar elevado ao fundo, com moldura dourada discreta.
        for (int x = cx - 5; x <= cx + 5; x++)
            for (int z = cz - 14; z <= cz - 10; z++)
                put(out, x, base + 1, z, "minecraft:smooth_sandstone", minX, minZ, maxX, maxZ);
        for (int x = cx - 3; x <= cx + 3; x++) {
            put(out, x, base + 2, cz - 13, "minecraft:chiseled_sandstone", minX, minZ, maxX, maxZ);
            if (Math.abs(x - cx) == 3) put(out, x, base + 3, cz - 13, "minecraft:yellow_terracotta", minX, minZ, maxX, maxZ);
        }
        put(out, cx, base + 3, cz - 13, "minecraft:chiseled_sandstone", minX, minZ, maxX, maxZ);

        // Cobertura plana em arenito, com vigas e parapeito escalonado.
        for (int x = Math.max(minX, cx - hx); x <= Math.min(maxX, cx + hx); x++)
            for (int z = Math.max(minZ, cz - hz); z <= Math.min(maxZ, cz + hz); z++) {
                boolean rim = Math.abs(x - cx) >= hx - 1 || Math.abs(z - cz) >= hz - 1;
                boolean towerFootprint = Math.abs(x - (cx + 17)) <= 4 && Math.abs(z - (cz - 13)) <= 4;
                if (!towerFootprint)
                    put(out, x, base + 11, z, rim ? "minecraft:cut_sandstone" : "minecraft:smooth_sandstone",
                            minX, minZ, maxX, maxZ);
            }
        for (int x = cx - 20; x <= cx + 20; x += 10)
            put(out, x, base + 12, cz - hz + 2, "minecraft:chiseled_sandstone", minX, minZ, maxX, maxZ);

        // Torre de referência do distrito, com frestas e coroa escalonada.
        int tx = cx + 17, tz = cz - 13;
        for (int y = base + 1; y <= base + 34; y++) {
            for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                boolean edge = Math.abs(dx) == 3 || Math.abs(dz) == 3;
                boolean slit = (Math.abs(dx) == 3 && dz == 0 && Math.floorMod(y, 6) >= 2 && Math.floorMod(y, 6) <= 3)
                        || (Math.abs(dz) == 3 && dx == 0 && Math.floorMod(y, 6) >= 2 && Math.floorMod(y, 6) <= 3);
                if (edge && !slit) put(out, tx + dx, y, tz + dz,
                        y % 5 == 0 ? "minecraft:cut_sandstone" : "minecraft:mud_bricks", minX, minZ, maxX, maxZ);
            }
        }
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++)
            if (Math.abs(dx) == 4 || Math.abs(dz) == 4)
                put(out, tx + dx, base + 35, tz + dz, "minecraft:chiseled_sandstone", minX, minZ, maxX, maxZ);
        put(out, tx, base + 36, tz, "minecraft:yellow_terracotta", minX, minZ, maxX, maxZ);
    }

    private static void house(VerdenTerrain t, int cx, int cz, int width, int depth, int hash, int style,
                              int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Column ground = t.sample(cx, cz);
        if (ground.sea || ground.hasWater()) return;
        int base = ground.surface + 1;
        String adobe = style == 0 ? "minecraft:packed_mud" : ((hash & 1) == 0 ? "minecraft:mud_bricks" : "minecraft:packed_mud");
        String mosaic = style == 2 ? "minecraft:yellow_stained_glass_pane"
                : (style == 3 ? "minecraft:lime_stained_glass_pane"
                : ((hash & 2) == 0 ? "minecraft:cyan_stained_glass_pane" : "minecraft:orange_stained_glass_pane"));
        int wallHeight = style == 0 ? 7 : (style == 1 ? 8 : 6);
        int x0 = cx - width / 2, x1 = x0 + width - 1, z0 = cz - depth / 2, z1 = z0 + depth - 1;
        prepareHouseGround(t, x0, z0, x1, z1, base, wallHeight, minX, minZ, maxX, maxZ, out);
        for (int x = Math.max(minX, x0); x <= Math.min(maxX, x1); x++) {
            for (int z = Math.max(minZ, z0); z <= Math.min(maxZ, z1); z++) {
                put(out, x, base, z, "minecraft:packed_mud", minX, minZ, maxX, maxZ);
                boolean edge = x == x0 || x == x1 || z == z0 || z == z1;
                if (edge) for (int dy = 1; dy <= wallHeight - 1; dy++) {
                    // Entrada da frente e porta lateral: nas quadras apertadas, a casa vizinha
                    // pode encostar na frente e fechar a única saída.
                    boolean door = dy <= 2 && ((z == z1 && x == cx) || (x == x0 && z == cz + 2));
                    boolean window = dy == 3 && ((z == z0 || z == z1) && Math.abs(x - cx) <= 1
                            || (x == x0 || x == x1) && Math.abs(z - cz) <= 1);
                    if (!door) put(out, x, base + dy, z, window ? mosaic : (dy == wallHeight - 1 ? "minecraft:cut_sandstone" : adobe), minX, minZ, maxX, maxZ);
                }
                if (dyRoofEdge(x, z, x0, x1, z0, z1)) put(out, x, base + wallHeight, z,
                        style == 1 ? "minecraft:dark_oak_planks" : "minecraft:cut_sandstone", minX, minZ, maxX, maxZ);
                else put(out, x, base + wallHeight - 1, z, "minecraft:smooth_sandstone", minX, minZ, maxX, maxZ);
                if (style == 0 && (x == x0 || x == x1) && z == cz && wallHeight > 6)
                    put(out, x, base + wallHeight + 1, z, "minecraft:packed_mud", minX, minZ, maxX, maxZ);
            }
        }
        // Em Lóros, algumas casas se empilham em dois pavimentos, formando a silhueta apertada do bairro.
        if (style == 0 && (hash & 1) == 0) {
            for (int x = Math.max(minX, x0); x <= Math.min(maxX, x1); x++)
                for (int z = Math.max(minZ, z0); z <= Math.min(maxZ, z1); z++) {
                    boolean edge = x == x0 || x == x1 || z == z0 || z == z1;
                    if (!edge) {
                        put(out, x, base + wallHeight, z, "minecraft:smooth_sandstone", minX, minZ, maxX, maxZ);
                        put(out, x, base + wallHeight + 4, z, "minecraft:smooth_sandstone", minX, minZ, maxX, maxZ);
                    } else for (int dy = wallHeight + 1; dy <= wallHeight + 4; dy++) {
                        boolean window = dy == wallHeight + 2 && ((z == z0 || z == z1) && Math.abs(x - cx) <= 1
                                || (x == x0 || x == x1) && Math.abs(z - cz) <= 1);
                        put(out, x, base + dy, z, window ? mosaic : (dy == wallHeight + 4 ? "minecraft:cut_sandstone" : adobe),
                                minX, minZ, maxX, maxZ);
                    }
                    if (dyRoofEdge(x, z, x0, x1, z0, z1))
                        put(out, x, base + wallHeight + 5, z, "minecraft:cut_sandstone", minX, minZ, maxX, maxZ);
                }
        }
        // Interior contínuo: remove vegetação e terreno que ultrapassem a cota do piso.
        // A fundação é assentada na cota do centro da casa para evitar pisos "furados".
        for (int x = Math.max(minX, x0 + 1); x <= Math.min(maxX, x1 - 1); x++) {
            for (int z = Math.max(minZ, z0 + 1); z <= Math.min(maxZ, z1 - 1); z++) {
                Column interior = t.sample(x, z);
                if (interior.sea || interior.hasWater()) continue;
                for (int y = base + 1; y <= base + wallHeight - 1; y++)
                    put(out, x, y, z, "minecraft:air", minX, minZ, maxX, maxZ);
            }
        }

        // Divisória baixa cria dois cômodos reconhecíveis: dormitório ao fundo
        // e sala/cozinha na frente. A abertura central preserva circulação.
        for (int x = Math.max(minX, x0 + 1); x <= Math.min(maxX, x1 - 1); x++) {
            if (Math.abs(x - cx) <= 1) continue;
            for (int dy = 1; dy <= 3; dy++)
                put(out, x, base + dy, cz, adobe, minX, minZ, maxX, maxZ);
        }
        put(out, cx - 2, base + 3, cz, "minecraft:lantern", minX, minZ, maxX, maxZ);
        put(out, cx + 2, base + 3, cz, "minecraft:lantern", minX, minZ, maxX, maxZ);

        // Mobiliário organizado por cômodo; evita duplicar o mobiliário genérico
        // que antes era sobreposto ao layout específico de Flerin.
        houseInterior(cx, cz, base, hash, style, minX, minZ, maxX, maxZ, out);

        // Fachadas de lojas em Akhen: toldos listrados, pilares e balcões voltados para a rua.
        if (style == 3 && (hash & 3) == 0) {
            int front = cz + depth / 2 + 1;
            String[] accents = {"minecraft:red_wool", "minecraft:blue_wool", "minecraft:yellow_wool", "minecraft:green_wool"};
            String accent = accents[Math.floorMod(hash >>> 16, accents.length)];
            for (int dx = -3; dx <= 3; dx++) {
                String stripe = Math.floorMod(dx, 2) == 0 ? "minecraft:white_wool" : accent;
                put(out, cx + dx, base + 4, front, stripe, minX, minZ, maxX, maxZ);
            }
            for (int dx : new int[]{-3, 3}) for (int dy = 1; dy <= 3; dy++)
                put(out, cx + dx, base + dy, front, "minecraft:oak_fence", minX, minZ, maxX, maxZ);
            put(out, cx - 2, base + 1, front, "minecraft:barrel", minX, minZ, maxX, maxZ);
            put(out, cx + 2, base + 1, front, "minecraft:barrel", minX, minZ, maxX, maxZ);
            // Bancas diferentes sugerem ofícios e mercadorias sem definir estoques canônicos.
            switch (Math.floorMod(hash >>> 20, 4)) {
                case 0 -> put(out, cx, base + 1, front, "minecraft:cartography_table", minX, minZ, maxX, maxZ);
                case 1 -> put(out, cx, base + 1, front, "minecraft:loom", minX, minZ, maxX, maxZ);
                case 2 -> put(out, cx, base + 1, front, "minecraft:smithing_table", minX, minZ, maxX, maxZ);
                default -> put(out, cx, base + 1, front, "minecraft:fletching_table", minX, minZ, maxX, maxZ);
            }
        }
        // Vasos de recolha de água ficam no pátio, junto às paredes, não como ornamento aleatório no telhado.
        put(out, cx + width / 2 - 2, base + 1, cz - depth / 2 - 2, "minecraft:water_cauldron[level=3]", minX, minZ, maxX, maxZ);
        put(out, cx - width / 2 + 2, base + 1, cz - depth / 2 - 2, "minecraft:decorated_pot", minX, minZ, maxX, maxZ);
        // Pátio seco com vegetação adaptada ao deserto.
        int yardX = cx + width / 2 + 2, yardZ = cz + depth / 2;
        Column yard = t.sample(yardX, yardZ);
        if (!yard.sea && !yard.hasWater()) {
            put(out, yardX, yard.surface + 1, yardZ, "minecraft:sand", minX, minZ, maxX, maxZ);
            put(out, yardX, yard.surface + 2, yardZ, "minecraft:cactus", minX, minZ, maxX, maxZ);
            put(out, yardX + 2, yard.surface + 1, yardZ + 1, "minecraft:dead_bush", minX, minZ, maxX, maxZ);
        }

    }

    /** Mobiliário funcional e compacto das moradias dos cinco distritos. */
    private static void houseInterior(int cx, int cz, int base, int hash, int style,
                                      int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        // Cama em duas metades: o jogador pode realmente usar as casas como abrigo.
        String bed = switch (style) {
            case 0 -> "minecraft:brown_bed";
            case 1 -> "minecraft:yellow_bed";
            case 2 -> "minecraft:blue_bed";
            default -> "minecraft:orange_bed";
        };
        put(out, cx - 1, base + 1, cz - 1, bed + "[part=foot,facing=north]", minX, minZ, maxX, maxZ);
        put(out, cx - 1, base + 1, cz - 2, bed + "[part=head,facing=north]", minX, minZ, maxX, maxZ);

        // Um baú de pertences e uma pequena mesa deixam o cômodo utilizável.
        put(out, cx + 2, base + 1, cz - 1, "minecraft:chest[facing=west,type=single,waterlogged=false]",
                minX, minZ, maxX, maxZ);
        // Mesa e assento usam os modelos cúbicos próprios do mod; a banqueta
        // continua interativa e pode ser ocupada pelo jogador.
        put(out, cx + 1, base + 1, cz + 1, "verden_world:tavern_table", minX, minZ, maxX, maxZ);
        put(out, cx + 1, base + 1, cz + 2, "verden_world:tavern_stool", minX, minZ, maxX, maxZ);

        // Cada bairro sugere uma rotina doméstica distinta sem inventar cânone.
        switch (style) {
            case 0 -> {
                put(out, cx + 2, base + 1, cz + 2, "minecraft:barrel", minX, minZ, maxX, maxZ);
                if ((hash & 2) == 0)
                    put(out, cx - 2, base + 1, cz + 2, "minecraft:smoker", minX, minZ, maxX, maxZ);
                else
                    put(out, cx - 2, base + 1, cz + 2, "minecraft:crafting_table", minX, minZ, maxX, maxZ);
            }
            case 1 -> {
                put(out, cx - 2, base + 1, cz + 2, "minecraft:bookshelf", minX, minZ, maxX, maxZ);
                put(out, cx - 2, base + 1, cz + 1, "minecraft:flower_pot", minX, minZ, maxX, maxZ);
            }
            case 2 -> {
                put(out, cx - 2, base + 1, cz + 2, "minecraft:lectern", minX, minZ, maxX, maxZ);
                put(out, cx + 2, base + 2, cz + 2, "minecraft:lantern", minX, minZ, maxX, maxZ);
            }
            default -> {
                put(out, cx - 2, base + 1, cz + 2,
                        (hash & 1) == 0 ? "minecraft:loom" : "minecraft:cartography_table",
                        minX, minZ, maxX, maxZ);
                put(out, cx + 2, base + 2, cz + 2, "minecraft:lantern", minX, minZ, maxX, maxZ);
            }
        }
    }

    private static boolean dyRoofEdge(int x, int z, int x0, int x1, int z0, int z1) {
        return x == x0 || x == x1 || z == z0 || z == z1;
    }

    private static void put(Trees.Sink out, int x, int y, int z, String id, int minX, int minZ, int maxX, int maxZ) {
        if (x >= minX && x <= maxX && z >= minZ && z <= maxZ && y < VerdenTerrain.MAX_Y)
            out.set(x, y, z, id);
    }

    private static int mix(int x, int z) {
        int h = x * 0x45d9f3b + z * 0x119de1f3;
        h = (h ^ (h >>> 16)) * 0x45d9f3b;
        return h ^ (h >>> 16);
    }
}
