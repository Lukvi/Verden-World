package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** Confere se casas e locais de trabalho recebem interiores determinísticos e acessíveis. */
public final class SettlementInteriorChecks {
    private SettlementInteriorChecks() { }
    public static void main(String[] args) throws Exception {
        VerdenTerrain terrain = VerdenTerrain.loadFromDir(Path.of("src/main/resources/verden_world/maps"));
        Location flerin = terrain.byId.get("flerin");
        if (flerin == null) throw new AssertionError("Flerin ausente no atlas.");
        Map<String,String> homeA = new HashMap<>(), homeB = new HashMap<>(), work = new HashMap<>();
        Trees.Sink a = (x,y,z,id) -> homeA.put(x+","+y+","+z,id);
        Trees.Sink b = (x,y,z,id) -> homeB.put(x+","+y+","+z,id);
        Trees.Sink w = (x,y,z,id) -> work.put(x+","+y+","+z,id);
        SettlementInteriorStructures.furnishHome(terrain,flerin.x+300,flerin.z+300,11,9,7,
                flerin.x+290,flerin.z+290,flerin.x+310,flerin.z+310,a);
        SettlementInteriorStructures.furnishHome(terrain,flerin.x+300,flerin.z+300,11,9,7,
                flerin.x+290,flerin.z+290,flerin.x+310,flerin.z+310,b);
        SettlementInteriorStructures.furnishWorkplace(terrain,flerin.x+300,flerin.z+300,15,11,4,
                flerin.x+290,flerin.z+290,flerin.x+310,flerin.z+310,w);
        if (homeA.size() < 9 || work.size() < 8) throw new AssertionError("Interiores insuficientemente mobiliados.");
        if (!homeA.equals(homeB)) throw new AssertionError("Mobiliário residencial não é determinístico.");
        if (homeA.values().stream().noneMatch(v -> v.contains("_bed[")))
            throw new AssertionError("Moradias precisam de camas com estados completos.");
        if (homeA.values().stream().noneMatch(v -> v.equals("verden_world:tavern_table")))
            throw new AssertionError("Moradias precisam de mobiliário próprio de Verden.");
        System.out.println("SettlementInteriorChecks: "+homeA.size()+" colocações residenciais e "+work.size()+" de serviço; determinismo confirmado.");
    }
}
