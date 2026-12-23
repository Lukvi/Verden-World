package io.github.lukvi.verdenworld.core.sim;

import java.util.function.IntBinaryOperator;

/**
 * Malha urbana de Flerin (20 × 20 km), muralhas, estrada e porto. Nada é pré-calculado:
 * cada chunk é desenhado quando é gerado. Coordenadas relativas ao centro (Khemi).
 * Decisões provisórias: tamanho do Plano Piloto, planta em grade, posição de Akhen.
 */
public final class City {
    public interface Sink { void set(int x, int y, int z, String state); }
    public interface Water { boolean at(int x, int z); }
    public static final int HALF = 10_000;
    public enum District { DJAR, KHEMI, REAL, LOROS, AKHEN }
    private static final int[][] SEEDS = {{0, -1400}, {0, 0}, {0, 1400}, {-6000, 0}, {4000, 0}};

    private final int ox, oz, coast;
    private final IntBinaryOperator surface;
    private final Water water;
    private final Town town;

    /** coast = distância (blocos, para leste) do centro até o mar. */
    public City(int ox, int oz, int coast, IntBinaryOperator surface, Water water, Town town) {
        this.ox = ox; this.oz = oz; this.coast = coast; this.surface = surface; this.water = water; this.town = town;
    }

    public static District districtAt(int x, int z) {
        District best = District.KHEMI;
        long bd = Long.MAX_VALUE;
        for (District d : District.values()) {
            long dx = x - SEEDS[d.ordinal()][0], dz = z - SEEDS[d.ordinal()][1], dist = dx * dx + dz * dz;
            if (dist < bd) { bd = dist; best = d; }
        }
        return best;
    }

    public void chunk(int cx, int cz, Sink sink) {
        int x1 = (cx << 4) - ox, z1 = (cz << 4) - oz, x2 = x1 + 15, z2 = z1 + 15;
        Sink clip = (x, y, z, s) -> { if (x >= x1 && x <= x2 && z >= z1 && z <= z2) sink.set(x + ox, y, z + oz, "minecraft:" + s); };
        if (x2 < -HALF - 16 || z2 < -HALF - 16 || z1 > HALF + 16) return;
        if (x1 > HALF + 16) { road(x1, z1, clip); port(x1, z1, clip); return; }
        for (int x = x1; x <= x2; x++) for (int z = z1; z <= z2; z++) {
            if (Math.abs(x) > HALF || Math.abs(z) > HALF) { wall(x, z, clip); continue; }
            if (town.occupied(x + ox, z + oz) || water.at(x + ox, z + oz)) continue;
            if (street(x, z, pitch(districtAt(x, z)))) pave(x, z, districtAt(x, z) == District.LOROS ? "cobblestone" : "smooth_sandstone", clip);
        }
        // lotes que tocam o chunk (o distrito do lote é o do seu centro)
        for (District each : District.values()) {
            int p = pitch(each);
            for (int i = Math.floorDiv(x1, p); i <= Math.floorDiv(x2, p); i++)
                for (int k = Math.floorDiv(z1, p); k <= Math.floorDiv(z2, p); k++)
                    if (districtAt(i * p + p / 2, k * p + p / 2) == each) lot(each, i * p, k * p, p, clip);
        }
    }

    public static int pitch(District d) {
        return switch (d) { case LOROS -> 8; case KHEMI -> 14; case DJAR -> 16; case AKHEN -> 18; case REAL -> 28; };
    }
    private static int streetWidth(int pitch) { return pitch <= 8 ? 2 : pitch >= 28 ? 7 : 4; }
    private static boolean street(int x, int z, int pitch) {
        int w = streetWidth(pitch);
        return Math.floorMod(x, pitch) < w || Math.floorMod(z, pitch) < w || Math.abs(x) <= 4 || Math.abs(z) <= 4;
    }
    private void pave(int x, int z, String s, Sink out) {
        int y = surface.applyAsInt(x + ox, z + oz);
        out.set(x, y, z, s);
        for (int h = 1; h <= 4; h++) out.set(x, y + h, z, "air");
    }

    private void lot(District d, int gx, int gz, int pitch, Sink out) {
        int sw = streetWidth(pitch), x1 = gx + sw + 1, z1 = gz + sw, x2 = gx + pitch - 2, z2 = gz + pitch - 2;
        if (x1 < -HALF + 8 || z1 < -HALF + 8 || x2 > HALF - 8 || z2 > HALF - 8) return;
        if ((x1 <= 5 && x2 >= -5) || (z1 <= 5 && z2 >= -5)) return;   // avenidas centrais
        for (int x = x1 - 1; x <= x2 + 1; x++) for (int z = z1 - 1; z <= z2 + 1; z++)
            if (town.occupied(x + ox, z + oz) || water.at(x + ox, z + oz)) return;
        long h = Math.floorMod((gx * 73856093L) ^ (gz * 19349663L), 1_000_003L);
        int y = surface.applyAsInt((x1 + x2) / 2 + ox, (z1 + z2) / 2 + oz);
        if (d == District.AKHEN) {
            if (h % 7 == 0) square(x1, z1, x2, z2, y, out);
            else bazaar(x1, z1, x2, z2, y, h, out);
            return;
        }
        int floors = d == District.LOROS ? 1 + (int) (h % 3) : d == District.REAL ? 2 : d == District.DJAR && h % 3 == 0 ? 2 : h % 5 == 0 ? 2 : 1;
        String wall = switch (d) {
            case LOROS -> h % 3 == 0 ? "packed_mud" : "mud_bricks";
            case DJAR -> h % 3 == 0 ? "smooth_sandstone" : "cut_sandstone";
            case REAL -> "cut_sandstone";
            default -> h % 4 == 0 ? "cut_sandstone" : "mud_bricks";
        };
        int top = y + floors * 4;
        for (int x = x1; x <= x2; x++) for (int z = z1; z <= z2; z++) {
            boolean edge = x == x1 || x == x2 || z == z1 || z == z2;
            for (int yy = y - 3; yy <= y; yy++) out.set(x, yy, z, "sandstone");
            for (int yy = y + 1; yy < top; yy++) out.set(x, yy, z, edge ? wall : (yy - y) % 4 == 0 ? "spruce_planks" : "air");
            out.set(x, top, z, edge && d == District.REAL && (x == x1 || x == x2) && (z == z1 || z == z2) ? "gold_block" : d == District.DJAR ? "cut_sandstone" : "mud_bricks");
            for (int yy = top + 1; yy <= top + 3; yy++) out.set(x, yy, z, "air");
        }
        int mx = (x1 + x2) / 2, mz = (z1 + z2) / 2;
        for (int f = 0; f < floors; f++) {
            int wy = y + 2 + f * 4;
            if (d == District.LOROS) {
                out.set(mx, wy, z1, "iron_bars[east=true,west=true]");
            } else if (d == District.DJAR) {
                out.set(mx, wy, z1, "blue_stained_glass_pane[east=true,west=true]");
                out.set(mx - 1, wy, z1, "chiseled_sandstone");
                out.set(mx + 1, wy, z1, "chiseled_sandstone");
                out.set(mx, wy + 1, z1, "cut_sandstone");
            } else {
                String glass = (h + f) % 2 == 0 ? "orange_stained_glass_pane[east=true,west=true]" : "cyan_stained_glass_pane[east=true,west=true]";
                out.set(mx, wy, z1, glass);
                out.set(mx - 1, wy, z1, "orange_terracotta");
                out.set(mx + 1, wy, z1, "cyan_terracotta");
                out.set(mx, wy + 1, z1, "yellow_terracotta");
            }
            out.set(x1, wy, mz, "iron_bars[north=true,south=true]");
            out.set(x2, wy, mz, "iron_bars[north=true,south=true]");
        }
        out.set(mx, y + 1, z2, "acacia_door[facing=north,half=lower]");
        out.set(mx, y + 2, z2, "acacia_door[facing=north,half=upper]");
        out.set(mx + 1, y + 3, z2 + 1, "sandstone_slab[type=top]");
        out.set(mx + 1, y + 2, z2 + 1, "lantern[hanging=true]");
        out.set(x2 - 1, y + 3, z1 + 1, "lantern[hanging=true]");
    }
    /** Praça de Akhen: piso em mosaico, fonte baixa e quatro tendas de comércio. */
    private void square(int x1, int z1, int x2, int z2, int y, Sink out) {
        String[] tiles = {"smooth_sandstone", "orange_terracotta", "yellow_terracotta", "cyan_terracotta"};
        int cx = (x1 + x2) / 2, cz = (z1 + z2) / 2;
        for (int x = x1; x <= x2; x++) for (int z = z1; z <= z2; z++) {
            out.set(x, y, z, tiles[Math.floorMod((x - x1) / 3 + (z - z1) / 3, tiles.length)]);
            for (int h = 1; h <= 5; h++) out.set(x, y + h, z, "air");
        }
        for (int x = cx - 1; x <= cx + 1; x++) for (int z = cz - 1; z <= cz + 1; z++) {
            out.set(x, y + 1, z, x == cx && z == cz ? "water" : "cut_sandstone");
            if (x == cx || z == cz) out.set(x, y + 2, z, "smooth_sandstone_slab[type=top]");
        }
        String[] cloth = {"orange", "yellow", "red", "cyan"};
        int[][] stalls = {{x1 + 1, z1 + 1}, {x2 - 3, z1 + 1}, {x1 + 1, z2 - 3}, {x2 - 3, z2 - 3}};
        for (int i = 0; i < stalls.length; i++) {
            int sx = stalls[i][0], sz = stalls[i][1];
            for (int dx : new int[]{0, 3}) for (int dz : new int[]{0, 3}) {
                out.set(sx + dx, y + 1, sz + dz, "acacia_fence");
                out.set(sx + dx, y + 2, sz + dz, "acacia_fence");
            }
            for (int dx = 0; dx <= 3; dx++) for (int dz = 0; dz <= 3; dz++) out.set(sx + dx, y + 3, sz + dz, cloth[i] + "_wool");
            out.set(sx + 1, y + 1, sz + 2, "barrel[facing=up]");
            out.set(sx + 2, y + 1, sz + 2, "composter");
            out.set(sx + 1, y + 4, sz + 1, "lantern[hanging=true]");
        }
    }

    /** Lojas de Akhen: fachadas abertas, balcões, toldos e depósitos no piso superior. */
    private void bazaar(int x1, int z1, int x2, int z2, int y, long seed, Sink out) {
        int mid = (x1 + x2) / 2, top = y + 8;
        for (int x = x1; x <= x2; x++) for (int z = z1; z <= z2; z++) {
            for (int yy = y - 2; yy <= y; yy++) out.set(x, yy, z, "sandstone");
            for (int yy = y + 1; yy <= top; yy++) {
                boolean edge = x == x1 || x == x2 || z == z1 || z == z2;
                boolean opening = z == z2 && yy <= y + 3 && ((x > x1 + 1 && x < mid - 1) || (x > mid + 1 && x < x2 - 1));
                out.set(x, yy, z, edge && !opening ? (yy <= y + 3 ? "cut_sandstone" : "mud_bricks") : "air");
            }
            out.set(x, top + 1, z, "mud_bricks");
        }
        for (int x : new int[]{x1, mid, x2}) for (int yy = y + 1; yy <= y + 4; yy++) out.set(x, yy, z2, "cut_sandstone");
        String[] awning = seed % 2 == 0 ? new String[]{"orange_wool", "yellow_wool"} : new String[]{"red_wool", "white_wool"};
        for (int x = x1 + 1; x < x2; x++) for (int z = z2 + 1; z <= z2 + 3; z++) out.set(x, y + 4, z, awning[Math.floorMod(x - x1, awning.length)]);
        for (int x : new int[]{x1 + 1, x2 - 1}) {
            for (int yy = y + 1; yy <= y + 3; yy++) out.set(x, yy, z2 + 2, "acacia_fence");
            out.set(x, y + 5, z2 + 2, "lantern[hanging=true]");
            out.set(x, y + 1, z2 - 1, "barrel[facing=up]");
            out.set(x, y + 1, z2 - 2, "composter");
        }
        for (int x : new int[]{x1 + 2, mid - 1, mid + 1, x2 - 2}) {
            out.set(x, y + 6, z1, "orange_stained_glass_pane[east=true,west=true]");
            out.set(x, y + 6, z1 - 1, "cyan_terracotta");
        }
        out.set(mid, y + 1, z2, "acacia_door[facing=north,half=lower]");
        out.set(mid, y + 2, z2, "acacia_door[facing=north,half=upper]");
        out.set(x1 + 1, top + 2, z1 + 1, "lantern[hanging=true]");
    }
    /** Muralha de 6 blocos de espessura em volta da cidade; portões ao norte, oeste e leste. */
    private void wall(int x, int z, Sink out) {
        int ax = Math.abs(x), az = Math.abs(z), m = Math.max(ax, az);
        if (m > HALF + 6 || water.at(x + ox, z + oz)) return;
        boolean gate = (az >= ax ? ax : az) <= 5 && !(z > HALF);
        int y = surface.applyAsInt(x + ox, z + oz), height = (m == HALF + 6 && (x + z) % 2 == 0) ? 17 : 16;
        for (int yy = y - 2; yy <= y; yy++) out.set(x, yy, z, "cut_sandstone");
        for (int yy = y + 1; yy <= y + height; yy++) out.set(x, yy, z, gate && yy <= y + 8 ? "air" : "cut_sandstone");
    }
    private void road(int x1, int z1, Sink out) {
        for (int x = x1; x <= x1 + 15 && x <= coast; x++) for (int z = z1; z <= z1 + 15; z++) {
            if (Math.abs(z) > 4) continue;
            if (water.at(x + ox, z + oz)) out.set(x, 65, z, "spruce_planks");            // ponte
            else pave(x, z, "smooth_sandstone", out);
        }
    }
    /** Porto na costa leste: cais, píeres e armazéns. */
    private void port(int x1, int z1, Sink out) {
        if (x1 + 15 < coast - 200 || x1 > coast + 60) return;
        for (int x = x1; x <= x1 + 15; x++) for (int z = z1; z <= z1 + 15; z++) {
            if (Math.abs(z) > 300) continue;
            boolean sea = water.at(x + ox, z + oz);
            if (sea && x <= coast + 60 && Math.floorMod(z, 40) < 4) {
                out.set(x, 64, z, "spruce_planks");
                if (Math.floorMod(x, 8) == 0 && (Math.floorMod(z, 40) == 0 || Math.floorMod(z, 40) == 3)) out.set(x, 63, z, "spruce_log[axis=y]");
            } else if (!sea && x >= coast - 40) pave(x, z, "cobblestone", out);
        }
        for (int gx = coast - 200; gx < coast - 50; gx += 24)
            for (int gz = -288; gz < 288; gz += 24)
                if (gx + 16 >= x1 && gx <= x1 + 15 && gz + 16 >= z1 && gz <= z1 + 15 && (gz > 5 || gz + 16 < -5)) warehouse(gx, gz, out);
    }
    private void warehouse(int x1, int z1, Sink out) {
        if (water.at(x1 + ox, z1 + oz) || water.at(x1 + 16 + ox, z1 + 16 + oz)) return;
        int y = surface.applyAsInt(x1 + 8 + ox, z1 + 8 + oz);
        for (int x = x1; x <= x1 + 16; x++) for (int z = z1; z <= z1 + 16; z++) {
            boolean edge = x == x1 || x == x1 + 16 || z == z1 || z == z1 + 16;
            for (int yy = y - 3; yy <= y; yy++) out.set(x, yy, z, "sandstone");
            for (int yy = y + 1; yy <= y + 5; yy++) out.set(x, yy, z, edge && !(x == x1 + 16 && Math.abs(z - z1 - 8) <= 1 && yy <= y + 3) ? "cut_sandstone" : "air");
            out.set(x, y + 6, z, "mud_bricks");
            if ((x == x1 + 2 || x == x1 + 3) && !edge) out.set(x, y + 1, z, "barrel[facing=up]");
        }
    }
}
