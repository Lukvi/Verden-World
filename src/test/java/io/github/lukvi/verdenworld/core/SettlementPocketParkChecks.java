package io.github.lukvi.verdenworld.core;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** Garante que os pequenos espaços de descanso sejam úteis, estáveis e independentes de chunks. */
public final class SettlementPocketParkChecks {
    public static void main(String[] args) throws Exception {
        VerdenTerrain terrain = VerdenTerrain.loadFromDir(Path.of(args[0]));
        Map<String, String> whole = new HashMap<>();
        SettlementPocketParks.render(terrain, -120_000, -120_000, 120_000, 120_000,
                (x, y, z, id) -> whole.put(x + "," + y + "," + z, id));
        long benches = whole.values().stream().filter(v -> v.equals("verden_world:verden_bench")).count();
        long lamps = whole.values().stream().filter(v -> v.equals("verden_world:street_lamp")).count();
        long paths = whole.values().stream().filter(v -> v.equals("minecraft:gravel")).count();
        if (benches < 2) throw new AssertionError("bancos próprios de Verden insuficientes nos jardins: " + benches);
        if (lamps < 1) throw new AssertionError("nenhum poste próprio de Verden nos jardins");
        if (paths < 20) throw new AssertionError("caminhos de jardins insuficientes: " + paths);
        Map<String, String> repeat = new HashMap<>();
        SettlementPocketParks.render(terrain, -120_000, -120_000, 120_000, 120_000,
                (x, y, z, id) -> repeat.put(x + "," + y + "," + z, id));
        if (!whole.equals(repeat)) throw new AssertionError("jardins não determinísticos");
        Map<String, String> split = new HashMap<>();
        SettlementPocketParks.render(terrain, -120_000, -120_000, -1, 120_000,
                (x, y, z, id) -> split.put(x + "," + y + "," + z, id));
        SettlementPocketParks.render(terrain, 0, -120_000, 120_000, 120_000,
                (x, y, z, id) -> split.put(x + "," + y + "," + z, id));
        if (!whole.equals(split)) throw new AssertionError("jardins mudam nas bordas dos chunks");
        System.out.println("SettlementPocketParkChecks: " + whole.size()
                + " blocos; " + benches + " bancos, " + lamps + " lanternas; determinismo e bordas OK.");
    }
}
