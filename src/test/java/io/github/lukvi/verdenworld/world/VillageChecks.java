package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.CityRelief;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.MarketVendorCatalog;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Vilas e portos: comércios no lugar, pontos do jogo livres, praia com água e desenho igual entre chunks. */
public final class VillageChecks {
    public static void main(String[] args) throws Exception {
        VerdenTerrain t = VerdenTerrain.loadFromDir(Path.of(args[0]));
        for (VillageLayouts.Layout layout : VillageLayouts.ALL.values()) {
            String id = layout.spec.id();
            Location at = t.byId.get(id);
            check(at != null, "localidade ausente: " + id);
            var plan = CityStructures.plan(t, id);
            check(plan.buildings.size() >= 80, id + " tem poucas construções: " + plan.buildings.size());
            for (VillageLayouts.Stamp s : layout.stamps)
                check(plan.buildings.stream().anyMatch(b -> b.use() == s.use() && Objects.equals(b.sign(), s.sign())
                        && Math.abs(b.x0() - s.x()) <= 8 && Math.abs(b.z0() - s.z()) <= 8), id + " sem " + s.use() + " " + s.sign());
            for (CityStructures.Building b : plan.buildings)
                check(reachesStreet(plan, b), id + ": porta sem caminho até a rua em " + b.x0() + "," + b.z0());
            Map<String, String> whole = render(t, at.x - 210, at.z - 210, at.x + 210, at.z + 210);
            for (String block : whole.values()) {
                int extra = block.indexOf('#');
                SealedHomeChecks.checkFurniture(extra < 0 ? block : block.substring(0, extra));
            }
            // Quem atende e quem espera na fila cabem de pé, sobre chão.
            var shops = ShopSpots.of(t, id);
            check(!shops.isEmpty(), id + " sem loja ou taverna com balcão");
            for (var shop : shops) {
                if (Math.abs(shop.attendant().x() - at.x) > 190 || Math.abs(shop.attendant().z() - at.z) > 190) continue;
                var spots = new java.util.ArrayList<>(shop.queue().subList(0, shop.queue().size() - 2));
                spots.add(shop.attendant());
                for (var p : spots)
                    for (int y = p.y(); y <= p.y() + 1; y++) {
                        String block = whole.getOrDefault(p.x() + "," + y + "," + p.z(), "minecraft:air");
                        check(block.equals("minecraft:air") || block.contains("_door"),
                                id + " " + shop.sign() + ": lugar ocupado por " + block);
                    }
            }
            // Pontos de quadros, moradores e bancas continuam desimpedidos.
            for (int[] k : layout.keep) {
                int x = at.x + k[0], z = at.z + k[1];
                for (int y = t.surfaceY(x, z) + 1; y <= t.surfaceY(x, z) + 2; y++) {
                    String block = whole.getOrDefault(x + "," + y + "," + z, "minecraft:air");
                    check(block.equals("minecraft:air"), id + " ocupa o ponto " + k[0] + "," + k[1] + " com " + block);
                }
            }
            if (id.equals("okse") || id.equals("villaes")) {
                int d = CityRelief.SHORE + 80;
                int x = at.x + (id.equals("okse") ? 0 : -(int) (d * 0.7071));
                int z = at.z + (id.equals("okse") ? -d : (int) (d * 0.7071));
                check(t.sample(x, z).hasWater(), id + " precisa de água diante da praia");
            }
        }
        for (var stall : MarketVendorCatalog.stalls())
            if (stall.locationId().equals("villaes"))
                check(VillageLayouts.ALL.get("villaes").keep.stream().anyMatch(k -> k[0] == stall.xOffset() && k[1] == stall.zOffset()),
                        "banca de Villaes sem espaço reservado: " + stall);
        Location rodi = t.byId.get("rodi");
        Map<String, String> whole = render(t, rodi.x - 60, rodi.z - 60, rodi.x + 60, rodi.z + 60);
        Map<String, String> split = new HashMap<>(render(t, rodi.x - 60, rodi.z - 60, rodi.x, rodi.z + 60));
        split.putAll(render(t, rodi.x + 1, rodi.z - 60, rodi.x + 60, rodi.z + 60));
        check(whole.equals(split), "vilas devem ser iguais entre janelas/chunks");
        // Em toda cidade e vila, ninguém atende de dentro de um móvel ou de uma parede.
        for (String town : CityStructures.specs().stream().map(CityStructures.Spec::id).filter(t.byId::containsKey).toList())
            for (var shop : ShopSpots.of(t, town)) {
                var p = shop.attendant();
                Location home = t.byId.get(town);
                int hiring = io.github.lukvi.verdenworld.core.PopulationPolicy.extent(home.isCapital(), home.kind)
                        + io.github.lukvi.verdenworld.core.ShopPolicy.SPREAD;
                check(Math.abs(p.x() - home.x) <= hiring && Math.abs(p.z() - home.z) <= hiring,
                        town + " " + shop.sign() + ": balcão fora do raio de contratação em " + p);
                CityStructures.render(t, p.x(), p.z(), p.x(), p.z(), (x, y, z, block) -> {
                    if (x == p.x() && z == p.z() && (y == p.y() || y == p.y() + 1))
                        check(block.equals("minecraft:air") || block.contains("_door"),
                                town + " " + shop.sign() + ": atendente tapado por " + block + " em " + p);
                });
            }
        System.out.println("VillageChecks: ok, " + VillageLayouts.ALL.size() + " povoados");
    }

    /** Da soleira, andando por chão livre, chega-se a uma rua ou praça. */
    private static boolean reachesStreet(CityStructures.Plan plan, CityStructures.Building b) {
        int width = b.x1() - b.x0() + 1, depth = b.z1() - b.z0() + 1;
        int x = switch (b.face()) { case WEST -> b.x0() - 1; case EAST -> b.x1() + 1; default -> b.x0() + width / 2; };
        int z = switch (b.face()) { case NORTH -> b.z0() - 1; case SOUTH -> b.z1() + 1; default -> b.z0() + depth / 2; };
        var queue = new ArrayDeque<int[]>(List.of(new int[]{x, z, 0}));
        var seen = new HashSet<String>();
        while (!queue.isEmpty()) {
            int[] p = queue.poll();
            byte cell = CityStructures.cell(plan, p[0], p[1]);
            if (cell == CityStructures.BUILDING || cell == CityStructures.WALL || cell == CityStructures.BLOCKED) continue;
            if (cell == CityStructures.STREET || cell == CityStructures.PLAZA || cell == CityStructures.ALLEY) return true;
            if (p[2] >= 30) continue;
            for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}})
                if (seen.add((p[0] + d[0]) + " " + (p[1] + d[1]))) queue.add(new int[]{p[0] + d[0], p[1] + d[1], p[2] + 1});
        }
        return false;
    }

    private static Map<String, String> render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ) {
        Map<String, String> blocks = new HashMap<>();
        CityStructures.render(t, minX, minZ, maxX, maxZ, (x, y, z, b) -> blocks.put(x + "," + y + "," + z, b));
        return blocks;
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
