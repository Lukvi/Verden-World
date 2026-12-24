package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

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
        System.out.println("DEBUG home blocks: "+homeA);
        if (homeA.values().stream().noneMatch(v -> v.equals("verden_world:tavern_table")))
            throw new AssertionError("Moradias precisam de mobiliário próprio de Verden.");
        if (homeA.values().stream().noneMatch(v -> v.equals("another_furniture:oak_chair"))
                || homeA.values().stream().noneMatch(v -> v.equals("handcrafted:oak_chair")))
            throw new AssertionError("Moradias precisam usar assentos reais dos dois mods obrigatórios.");
        if (homeA.values().stream().noneMatch(v -> v.equals("handcrafted:oak_shelf"))
                || homeA.values().stream().noneMatch(v -> v.equals("another_furniture:oak_drawer")))
            throw new AssertionError("Moradias precisam de armazenamento e prateleiras dos mods parceiros.");
        if (work.values().stream().noneMatch(v -> v.equals("handcrafted:oak_desk"))
                || work.values().stream().noneMatch(v -> v.equals("another_furniture:oak_shelf")))
            throw new AssertionError("Locais de trabalho precisam de mobiliário funcional dos mods parceiros.");
        // Verifica o resultado das plantas reais, não só o helper isolado:
        // as capitais precisam gerar centenas de peças dos mods de mobiliário.
        int modFurniture = 0;
        for (Location city : terrain.locations) {
            if (!city.isCapital() && !"cidade-montanha".equals(city.kind)) continue;
            int radius = city.isCapital() ? 340 : 310;
            Set<String> furniture = new HashSet<>();
            Trees.Sink sink = (x,y,z,id) -> {
                if (id.startsWith("handcrafted:") || id.startsWith("another_furniture:")
                        || id.startsWith("immersive_furniture:"))
                    furniture.add(x+","+y+","+z);
            };
            if ("nagdaar".equals(city.id))
                NagdaarStructures.render(terrain,city.x-radius,city.z-radius,city.x+radius,city.z+radius,sink);
            else if ("jord".equals(city.id))
                JordStructures.render(terrain,city.x-radius,city.z-radius,city.x+radius,city.z+radius,sink);
            else if ("veroogh".equals(city.id))
                VerooghStructures.render(terrain,city.x-radius,city.z-radius,city.x+radius,city.z+radius,sink);
            else if ("montainezz".equals(city.id))
                MontainezzStructures.render(terrain,city.x-radius,city.z-radius,city.x+radius,city.z+radius,sink);
            modFurniture += furniture.size();
        }
        if (modFurniture < 200)
            throw new AssertionError("Capitais precisam gerar pelo menos 200 peças reais de mobiliário dos mods; obtido: "+modFurniture);
        System.out.println("SettlementInteriorChecks: "+homeA.size()+" colocações residenciais e "+work.size()
                +" de serviço; "+modFurniture+" peças dos mods em plantas urbanas reais; determinismo confirmado.");
    }
}
