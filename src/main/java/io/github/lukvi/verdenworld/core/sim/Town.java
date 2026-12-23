package io.github.lukvi.verdenworld.core.sim;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntBinaryOperator;

/**
 * Ruas e construções de uma localidade, calculadas uma vez e determinísticas.
 * As ruas são exatamente os trajetos dos habitantes; nenhuma construção entra nelas.
 * O traçado é provisório: o texto de referência dá materiais e aparência, não a planta.
 */
public final class Town {
    public record Block(int x, int y, int z, String state) { }
    /** Área ocupada (inclusive). */
    public record Lot(String name, int x1, int z1, int x2, int z2) {
        boolean overlaps(Lot o, int gap) { return x1 - gap <= o.x2 && x2 + gap >= o.x1 && z1 - gap <= o.z2 && z2 + gap >= o.z1; }
        public boolean contains(int x, int z) { return x >= x1 && x <= x2 && z >= z1 && z <= z2; }
    }

    private final Map<Long, Block> blocks = new LinkedHashMap<>();
    private final Map<Long, List<Block>> byChunk = new HashMap<>();
    public final List<Lot> lots = new ArrayList<>();
    public final Map<Long, Boolean> road = new HashMap<>();
    private final IntBinaryOperator surface;
    private final int ox, oz;

    public Town(String locality, int originX, int originZ, PlaceRegistry reg, IntBinaryOperator surface) {
        this.ox = originX; this.oz = originZ; this.surface = surface;
        roads(locality, reg);
        for (Place p : reg.places()) if (p.locality().equals(locality)) landmark(p);
        for (Place p : reg.places())
            if (p.locality().equals(locality) && p.id().equals("casas_khemi")) houses(p, 12, 7, 6, false);
            else if (p.locality().equals(locality) && p.id().equals("casas_loros")) houses(p, 30, 5, 5, true);
        blocks.values().forEach(b -> byChunk.computeIfAbsent(key(b.x >> 4, b.z >> 4), k -> new ArrayList<>()).add(b));
    }

    public List<Block> chunk(int cx, int cz) { return byChunk.getOrDefault(key(cx, cz), List.of()); }
    public int size() { return blocks.size(); }
    public static long key(int x, int z) { return ((long) x << 32) ^ (z & 0xffffffffL); }

    // ---------------- ruas
    private void roads(String locality, PlaceRegistry reg) {
        for (Resident r : reg.residents()) {
            if (!r.locality().equals(locality)) continue;
            for (int k = 0; k < r.routine().size(); k++) {
                Place a = reg.get(r.routine().get(k).placeId()), b = reg.get(r.routine().get((k + 1) % r.routine().size()).placeId());
                street(a.dx(), a.dz(), b.dx(), b.dz());
            }
        }
        Place gate = reg.get("portao_deserto"), loros = reg.get("loros");
        if (gate != null && loros != null) street(gate.dx(), gate.dz(), loros.dx(), loros.dz());
        Place square = reg.get("praca_de_djar"), real = reg.get("camara_de_arenito");
        if (square != null && real != null) street(square.dx(), square.dz(), real.dx(), real.dz());
    }
    /** Rua de 9 blocos (os habitantes andam até 3 blocos ao lado da linha). */
    private void street(int ax, int az, int bx, int bz) {
        int n = (int) Math.ceil(Math.hypot(bx - ax, bz - az)) * 2;
        for (int i = 0; i <= n; i++) {
            double t = n == 0 ? 0 : (double) i / n;
            int cx = ox + (int) Math.round(ax + (bx - ax) * t), cz = oz + (int) Math.round(az + (bz - az) * t);
            for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) pave(cx + dx, cz + dz);
        }
    }
    private void pave(int x, int z) {
        if (road.put(key(x, z), true) != null) return;
        int y = surface.applyAsInt(x, z);
        set(x, y, z, x - ox < -6000 ? "cobblestone" : "smooth_sandstone");
        for (int h = 1; h <= 4; h++) set(x, y + h, z, "air");
    }

    // ---------------- utilidades
    private void set(int x, int y, int z, String state) {
        long k = ((long) (x & 0x3ffffff) << 38) | ((long) (z & 0x3ffffff) << 12) | (y & 0xfff);
        blocks.put(k, new Block(x, y, z, "minecraft:" + state));
    }
    private void box(int x1, int y1, int z1, int x2, int y2, int z2, String s) {
        for (int x = x1; x <= x2; x++) for (int y = y1; y <= y2; y++) for (int z = z1; z <= z2; z++) set(x, y, z, s);
    }
    private boolean free(Lot lot) {
        for (Lot o : lots) if (lot.overlaps(o, 2)) return false;
        for (int x = lot.x1; x <= lot.x2; x++) for (int z = lot.z1; z <= lot.z2; z++) if (road.containsKey(key(x, z))) return false;
        return true;
    }
    /** Lote livre mais próximo de (x,z), procurando em anéis. */
    private Lot find(String name, int x, int z, int w, int d) {
        for (int r = 0; r <= 90; r++)
            for (int dz = -r; dz <= r; dz++) for (int dx = -r; dx <= r; dx++) {
                if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                Lot lot = new Lot(name, x + dx - w / 2, z + dz - d / 2, x + dx - w / 2 + w - 1, z + dz - d / 2 + d - 1);
                if (free(lot)) { lots.add(lot); return lot; }
            }
        return null;
    }
    /** Piso, paredes ocas e teto plano; devolve a altura do piso. */
    private int shell(Lot l, int height, String wall, String floor, String roof) {
        int y = surface.applyAsInt((l.x1 + l.x2) / 2, (l.z1 + l.z2) / 2);
        box(l.x1, y - 3, l.z1, l.x2, y, l.z2, floor);
        box(l.x1, y + 1, l.z1, l.x2, y + height, l.z2, wall);
        box(l.x1 + 1, y + 1, l.z1 + 1, l.x2 - 1, y + height, l.z2 - 1, "air");
        box(l.x1, y + height + 1, l.z1, l.x2, y + height + 1, l.z2, roof);
        box(l.x1, y + height + 2, l.z1, l.x2, y + height + 4, l.z2, "air");
        return y;
    }
    /** Porta na parede sul, com lanterna pendurada ao lado. */
    private void door(Lot l, int y, String wood) {
        int x = (l.x1 + l.x2) / 2;
        set(x, y + 1, l.z2, wood + "_door[facing=north,half=lower]");
        set(x, y + 2, l.z2, wood + "_door[facing=north,half=upper]");
        set(x, y, l.z2 + 1, "smooth_sandstone");
        set(x + 1, y + 3, l.z2 + 1, "sandstone_slab[type=top]");
        set(x + 1, y + 2, l.z2 + 1, "lantern[hanging=true]");
    }

    // ---------------- casas
    private void houses(Place p, int count, int w, int d, boolean poor) {
        for (int i = 0; i < count; i++) {
            Lot l = find(p.name(), ox + p.dx(), oz + p.dz(), w, d);
            if (l == null) return;
            boolean stacked = poor && i % 3 == 0;
            int y = house(l, poor, i);
            if (stacked) {   // Lóros: moradias sobrepostas
                box(l.x1, y + 5, l.z1, l.x2, y + 7, l.z2, "packed_mud");
                box(l.x1 + 1, y + 5, l.z1 + 1, l.x2 - 1, y + 7, l.z2 - 1, "air");
                box(l.x1, y + 8, l.z1, l.x2, y + 8, l.z2, "mud_bricks");
                set((l.x1 + l.x2) / 2, y + 6, l.z2, "iron_bars[east=true,west=true]");
            }
        }
    }
    private int house(Lot l, boolean poor, int i) {
        String wall = poor ? (i % 2 == 0 ? "packed_mud" : "mud_bricks") : (i % 2 == 0 ? "mud_bricks" : "cut_sandstone");
        int y = shell(l, 3, wall, poor ? "packed_mud" : "sandstone", "mud_bricks");
        door(l, y, "acacia");
        int cz = (l.z1 + l.z2) / 2;
        for (int x : new int[]{l.x1, l.x2}) {
            String window = poor ? "iron_bars[north=true,south=true]" : "orange_stained_glass_pane[north=true,south=true]";
            set(x, y + 2, cz, window);
            if (!poor) set(x, y + 3, cz, "cyan_terracotta"); // pequeno detalhe de mosaico na fachada de Khemi
        }
        set(l.x1 + 1, y + 1, l.z1 + 1, "red_bed[facing=west,part=head]");
        set(l.x1 + 2, y + 1, l.z1 + 1, "red_bed[facing=west,part=foot]");
        set(l.x2 - 1, y + 1, l.z1 + 1, "furnace[facing=south]");
        set(l.x2 - 1, y + 1, l.z1 + 2, "crafting_table");
        set(l.x2 - 1, y + 3, l.z2 - 1, "lantern[hanging=true]");
        if (!poor) {
            set(l.x1, y, l.z2 + 1, "sandstone");
            set(l.x1, y + 1, l.z2 + 1, "water_cauldron[level=3]");   // vaso de água da chuva
            set(l.x2, y, l.z2 + 1, "sandstone");
            set(l.x2, y + 1, l.z2 + 1, "potted_cactus");
        }
        return y;
    }

    // ---------------- marcos
    private void landmark(Place p) {
        int x = ox + p.dx(), z = oz + p.dz();
        switch (p.id()) {
            case "cervo_de_bronze" -> tavern(find(p.name(), x, z - 14, 15, 11));
            case "feira_khemi" -> { for (int i = 0; i < 6; i++) stall(find(p.name(), x + (i % 3) * 8 - 8, z + (i / 3) * 16 - 8, 5, 4), i); }
            case "camara_de_arenito" -> chamber(find(p.name(), x, z - 20, 21, 15));
            case "zigurate_mubarak" -> ziggurat(find(p.name(), x, z - 45, 45, 45));
            case "templo_horus" -> temple(find(p.name(), x, z - 20, 21, 17));
            default -> { }
        }
    }
    private void tavern(Lot l) {
        if (l == null) return;
        int y = shell(l, 9, "cut_sandstone", "spruce_planks", "smooth_sandstone");
        box(l.x1 + 1, y + 5, l.z1 + 1, l.x2 - 1, y + 5, l.z2 - 1, "spruce_planks");     // segundo andar
        box(l.x1 + 4, y + 5, l.z1 + 3, l.x2 - 4, y + 5, l.z2 - 3, "air");                // vão do salão
        for (int y2 : new int[]{y + 2, y + 7})
            for (int x = l.x1 + 2; x <= l.x2 - 2; x += 3) {
                if (Math.abs(x - (l.x1 + l.x2) / 2) < 2 && y2 == y + 2) continue;
                set(x, y2, l.z2, "orange_stained_glass_pane[east=true,west=true]");
                set(x, y2 + 1, l.z2, "cyan_stained_glass_pane[east=true,west=true]");
            }
        box(l.x1, y + 5, l.z2 + 1, l.x2, y + 5, l.z2 + 1, "spruce_slab[type=top]");     // varanda
        box(l.x1, y + 6, l.z2 + 1, l.x2, y + 6, l.z2 + 1, "spruce_fence[east=true,west=true]");
        door(l, y, "spruce");
        for (int x = l.x1 + 2; x <= l.x2 - 2; x += 4) {
            set(x, y + 1, l.z1 + 4, "spruce_fence");
            set(x, y + 2, l.z1 + 4, "spruce_pressure_plate");
            set(x, y + 4, l.z1 + 1, "lantern[hanging=true]");
        }
        for (int x = l.x1 + 1; x <= l.x1 + 4; x++) set(x, y + 1, l.z1 + 1, "barrel[facing=up]");
        set(l.x2 - 1, y + 1, l.z1 + 1, "smoker[facing=south]");
        for (int i = 0; i < 5; i++) {                                                    // escada
            set(l.x2 - 1, y + 1 + i, l.z2 - 2 - i, "spruce_stairs[facing=north]");
            box(l.x2 - 1, y + 2 + i, l.z2 - 2 - i, l.x2 - 1, y + 4 + i, l.z2 - 2 - i, "air");
        }
    }
    private void stall(Lot l, int i) {
        if (l == null) return;
        String[] cloth = {"red", "yellow", "blue", "orange", "white", "green"};
        int y = surface.applyAsInt(l.x1, l.z1);
        box(l.x1, y, l.z1, l.x2, y, l.z2, "smooth_sandstone");
        box(l.x1, y + 1, l.z1, l.x2, y + 4, l.z2, "air");
        for (int x : new int[]{l.x1, l.x2}) for (int z : new int[]{l.z1, l.z2}) box(x, y + 1, z, x, y + 2, z, "acacia_fence");
        box(l.x1, y + 3, l.z1, l.x2, y + 3, l.z2, cloth[i % 6] + "_wool");
        set(l.x1 + 1, y + 1, l.z2, "barrel[facing=up]");
        set(l.x1 + 2, y + 1, l.z2, "composter");
        set(l.x1 + 3, y + 1, l.z2, "barrel[facing=up]");
    }
    private void chamber(Lot l) {
        if (l == null) return;
        int y = shell(l, 7, "smooth_sandstone", "cut_sandstone", "cut_sandstone");
        for (int x = l.x1; x <= l.x2; x += 4) box(x, y + 1, l.z2 + 1, x, y + 7, l.z2 + 1, "quartz_pillar[axis=y]");
        box(l.x1, y + 8, l.z2 + 1, l.x2, y + 8, l.z2 + 1, "chiseled_sandstone");
        int x = (l.x1 + l.x2) / 2;
        door(l, y, "dark_oak");
        set(x - 1, y + 1, l.z2, "dark_oak_door[facing=north,half=lower,hinge=right]");
        set(x - 1, y + 2, l.z2, "dark_oak_door[facing=north,half=upper,hinge=right]");
        for (int lx = l.x1 + 3; lx < l.x2; lx += 5) set(lx, y + 7, l.z1 + 7, "lantern[hanging=true]");
    }
    /** Terraços em espiral, paredes douradas, praça-oásis à frente. */
    private void ziggurat(Lot l) {
        if (l == null) return;
        int cx = (l.x1 + l.x2) / 2, cz = (l.z1 + l.z2) / 2, radius = (l.x2 - l.x1) / 2;
        int y = surface.applyAsInt(cx, cz);
        for (int x = l.x1; x <= l.x2; x++) for (int z = l.z1; z <= l.z2; z++) {
            double r = Math.hypot(x - cx, z - cz), turn = (Math.atan2(z - cz, x - cx) + Math.PI) / (2 * Math.PI);
            if (r > radius) continue;
            int level = (int) Math.floor((radius - r) / 6 + turn);
            int top = y + 1 + level * 6 + (int) (turn * 0);
            top = y + 5 + level * 6;
            box(x, y - 2, z, x, y, z, "smooth_sandstone");
            box(x, y + 1, z, x, top - 1, z, "cut_sandstone");
            set(x, top, z, ((radius - r) / 6 + turn) - level < 0.18 ? "gold_block" : "smooth_sandstone");
        }
        Lot oasis = find("Praça-oásis", cx + 10, l.z2 + 10, 15, 11);
        if (oasis == null) return;
        box(oasis.x1, y - 2, oasis.z1, oasis.x2, y, oasis.z2, "smooth_sandstone");
        box(oasis.x1 + 5, y, oasis.z1 + 3, oasis.x2 - 5, y, oasis.z2 - 3, "water");
        for (int x : new int[]{oasis.x1 + 1, oasis.x2 - 1}) for (int z : new int[]{oasis.z1 + 1, oasis.z2 - 1}) {
            box(x, y + 1, z, x, y + 6, z, "cut_sandstone");
            set(x, y + 7, z, "gold_block");
        }
        // Palmeiras ornamentais em torno da água: detalhe de paisagismo, não uma espécie canônica.
        for (int px : new int[]{oasis.x1 + 2, oasis.x2 - 2}) for (int pz : new int[]{oasis.z1 + 2, oasis.z2 - 2}) {
            for (int h = 1; h <= 4; h++) set(px, y + h, pz, "acacia_log[axis=y]");
            for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++)
                if (Math.abs(dx) + Math.abs(dz) <= 3) set(px + dx, y + 4, pz + dz, "acacia_leaves[persistent=true]");
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++)
                if (Math.abs(dx) + Math.abs(dz) <= 2) set(px + dx, y + 5, pz + dz, "acacia_leaves[persistent=true]");
        }
        // Bancos baixos de pedra voltados para a fonte.
        for (int x = oasis.x1 + 5; x <= oasis.x2 - 5; x += 2) {
            set(x, y + 1, oasis.z1 + 1, "smooth_sandstone_slab[type=bottom]");
            set(x, y + 1, oasis.z2 - 1, "smooth_sandstone_slab[type=bottom]");
        }
    }
    /** Templo de Hórus-Rei: escadaria ao sul e torre alta, referência para chegar a Khemi. */
    private void temple(Lot l) {
        if (l == null) return;
        int y = surface.applyAsInt((l.x1 + l.x2) / 2, (l.z1 + l.z2) / 2), mx = (l.x1 + l.x2) / 2;
        for (int step = 0; step < 4; step++)
            box(l.x1, y + 1 + step, l.z1, l.x2, y + 1 + step, l.z2 - step, "smooth_sandstone");
        box(l.x1 + 2, y + 5, l.z1 + 1, l.x2 - 2, y + 12, l.z2 - 6, "cut_sandstone");
        box(l.x1 + 3, y + 5, l.z1 + 2, l.x2 - 3, y + 11, l.z2 - 7, "air");
        box(mx - 1, y + 5, l.z2 - 6, mx + 1, y + 8, l.z2 - 6, "air");
        box(l.x1, y + 5, l.z1, l.x1 + 5, y + 42, l.z1 + 5, "cut_sandstone");
        box(l.x1 + 1, y + 43, l.z1 + 1, l.x1 + 4, y + 45, l.z1 + 4, "gold_block");
    }

    /** Coluna já usada por rua ou construção desta camada. */
    public boolean occupied(int x, int z) {
        if (road.containsKey(key(x, z))) return true;
        for (Lot l : lots) if (x >= l.x1 - 1 && x <= l.x2 + 1 && z >= l.z1 - 1 && z <= l.z2 + 1) return true;
        return false;
    }
}
