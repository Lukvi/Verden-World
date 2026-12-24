package io.github.lukvi.verdenworld.core;

import io.github.lukvi.verdenworld.world.SettlementRoadStructures;
import io.github.lukvi.verdenworld.world.RegionalRoadStructures;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** Garante que a escala compacta e as ruas locais sejam aplicadas de forma determinística. */
public final class SettlementRoadChecks {
    public static void main(String[] args) throws Exception {
        VerdenTerrain terrain = VerdenTerrain.loadFromDir(Path.of(args[0]));
        if (Math.abs(terrain.bpp - 300.0) > 0.001)
            throw new AssertionError("a escala do mapa deve reduzir blocks_per_px de 400 para 300");
        Location jord = terrain.byId.get("jord");
        if (jord == null || jord.x != -36600 || jord.z != 74700)
            throw new AssertionError("as coordenadas das localidades devem ser comprimidas em 25%");
        Location villaes = terrain.byId.get("villaes");
        Map<String, String> roads = new HashMap<>();
        SettlementRoadStructures.render(terrain, villaes.x - 112, villaes.z - 112,
                villaes.x + 112, villaes.z + 112,
                (x, y, z, id) -> roads.put(x + "," + y + "," + z, id));
        long paths = roads.values().stream().filter(id -> id.equals("minecraft:dirt_path")).count();
        if (paths < 100) throw new AssertionError("Villaes precisa de ruas locais conectadas, blocos encontrados: " + paths);
        long sidewalks = roads.values().stream().filter(id -> id.equals("minecraft:gravel")).count();
        if (sidewalks < 50) throw new AssertionError("as ruas locais precisam de calçadas, blocos encontrados: " + sidewalks);
        long easternStreet = roads.keySet().stream()
                .filter(key -> Integer.parseInt(key.substring(0, key.indexOf(','))) == villaes.x + 48).count();
        long westernStreet = roads.keySet().stream()
                .filter(key -> Integer.parseInt(key.substring(0, key.indexOf(','))) == villaes.x - 48).count();
        if (easternStreet < 50 || westernStreet < 50)
            throw new AssertionError("Villaes precisa de ruas transversais que formem quarteirões, leste="
                    + easternStreet + ", oeste=" + westernStreet);
        for (String key : roads.keySet()) {
            String[] coordinates = key.split(",");
            int x = Integer.parseInt(coordinates[0]), z = Integer.parseInt(coordinates[2]);
            if (Math.abs(x - villaes.x) > 76 || Math.abs(z - villaes.z) > 76)
                throw new AssertionError("a malha de uma vila pequena não pode ultrapassar seu raio compacto: " + key);
        }
        if (roads.size() > 5_000)
            throw new AssertionError("a malha de Villaes está excessivamente densa: " + roads.size() + " blocos");
        long lamps = roads.values().stream().filter(id -> id.equals("verden_world:street_lamp")).count();
        if (lamps < 1) throw new AssertionError("os cruzamentos precisam receber postes próprios de iluminação pública");
        long benches = roads.values().stream().filter(id -> id.equals("verden_world:verden_bench")).count();
        if (benches < 1) throw new AssertionError("os cruzamentos precisam receber bancos públicos próprios");
        if (SettlementRoadStructures.firstGridIndex(-1, 0, 120) != -1
                || SettlementRoadStructures.firstGridIndex(-120, 0, 120) != -1
                || SettlementRoadStructures.firstGridIndex(-121, 0, 120) != -2
                || SettlementRoadStructures.firstGridIndex(121, 0, 120) != 1)
            throw new AssertionError("a iluminação dos cruzamentos deve manter a malha em coordenadas negativas");
        if (SettlementRoadStructures.firstGridIndex(Integer.MAX_VALUE, Integer.MIN_VALUE, 1)
                != Integer.MAX_VALUE
                || SettlementRoadStructures.firstGridIndex(Integer.MIN_VALUE, Integer.MAX_VALUE, 1)
                != Integer.MIN_VALUE)
            throw new AssertionError("índice da malha deve evitar overflow nas extremidades do mapa");
        boolean rejectedSpacing = false;
        try { SettlementRoadStructures.firstGridIndex(0, 0, 0); }
        catch (IllegalArgumentException expected) { rejectedSpacing = true; }
        if (!rejectedSpacing) throw new AssertionError("espaçamento inválido deve ser rejeitado");
        int regionalLinks = RegionalRoadStructures.connectionCount(terrain);
        if (regionalLinks < 3) throw new AssertionError("as localidades precisam de ligações regionais, conexões encontradas: " + regionalLinks);
        System.out.println("SettlementRoadChecks: escala compacta, ruas locais e ligações regionais OK (" + paths + " ruas; " + regionalLinks + " ligações).");
    }
}
