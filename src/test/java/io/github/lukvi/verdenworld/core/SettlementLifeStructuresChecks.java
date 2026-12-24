package io.github.lukvi.verdenworld.core;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** Regressão dos pontos utilitários de bairro: distribuição, terreno e chunks. */
public final class SettlementLifeStructuresChecks {
    public static void main(String[] args) throws Exception {
        VerdenTerrain terrain = VerdenTerrain.loadFromDir(Path.of(args[0]));
        int candidates = SettlementLifeStructures.candidateCount(terrain);
        if (candidates < 2) throw new AssertionError("nenhum assentamento elegível para detalhes: " + candidates);
        Map<String, String> all = new HashMap<>();
        SettlementLifeStructures.render(terrain, -280_000, -210_000, 280_000, 210_000,
                (x,y,z,id) -> all.put(x+","+y+","+z,id));
        if (all.isEmpty()) throw new AssertionError("nenhum detalhe de bairro foi colocado");
        Map<String, String> repeat = new HashMap<>();
        SettlementLifeStructures.render(terrain, -280_000, -210_000, 280_000, 210_000,
                (x,y,z,id) -> repeat.put(x+","+y+","+z,id));
        if (!all.equals(repeat)) throw new AssertionError("detalhes não determinísticos");
        Location villaes = terrain.byId.get("villaes");
        if (villaes == null) throw new AssertionError("Villaes ausente");
        int minX = Math.floorDiv(villaes.x - 100, 16) * 16;
        int maxX = Math.floorDiv(villaes.x + 100, 16) * 16;
        int minZ = Math.floorDiv(villaes.z - 100, 16) * 16;
        int maxZ = Math.floorDiv(villaes.z + 100, 16) * 16;
        long writes = 0;
        for (int cx=minX; cx<=maxX; cx+=16) for (int cz=minZ; cz<=maxZ; cz+=16) {
            final int fx=cx, fz=cz;
            SettlementLifeStructures.render(terrain, cx, cz, cx+15, cz+15, (x,y,z,id) -> {
                if (x<fx || x>fx+15 || z<fz || z>fz+15)
                    throw new AssertionError("detalhe vazou do chunk: "+x+","+z);
            });
            writes++;
        }
        if (writes == 0) throw new AssertionError("nenhuma janela de chunk verificada");
        System.out.println("SettlementLifeStructuresChecks: "+candidates+" candidatos, "+all.size()+" detalhes; OK");
    }
}
