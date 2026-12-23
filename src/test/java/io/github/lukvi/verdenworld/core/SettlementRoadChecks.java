package io.github.lukvi.verdenworld.core;

import io.github.lukvi.verdenworld.world.SettlementRoadStructures;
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
        System.out.println("SettlementRoadChecks: escala compacta e ruas locais OK (" + paths + " blocos).");
    }
}
