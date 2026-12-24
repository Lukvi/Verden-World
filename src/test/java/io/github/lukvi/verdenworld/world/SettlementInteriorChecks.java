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
        Map<String,String> homeA = new HashMap<>(), homeB = new HashMap<>(), work = new HashMap<>(), shipyard = new HashMap<>();
        Trees.Sink a = (x,y,z,id) -> homeA.put(x+","+y+","+z,id);
        Trees.Sink b = (x,y,z,id) -> homeB.put(x+","+y+","+z,id);
        Trees.Sink w = (x,y,z,id) -> work.put(x+","+y+","+z,id);
        Trees.Sink s = (x,y,z,id) -> shipyard.put(x+","+y+","+z,id);
        SettlementInteriorStructures.furnishHome(terrain,flerin.x+300,flerin.z+300,11,9,7,
                flerin.x+290,flerin.z+290,flerin.x+310,flerin.z+310,a);
        SettlementInteriorStructures.furnishHome(terrain,flerin.x+300,flerin.z+300,11,9,7,
                flerin.x+290,flerin.z+290,flerin.x+310,flerin.z+310,b);
        SettlementInteriorStructures.furnishWorkplace(terrain,flerin.x+300,flerin.z+300,15,11,4,
                flerin.x+290,flerin.z+290,flerin.x+310,flerin.z+310,w);
        SettlementInteriorStructures.furnishWorkplace(terrain,flerin.x+300,flerin.z+300,15,11,6,
                flerin.x+290,flerin.z+290,flerin.x+310,flerin.z+310,s);
        if (homeA.size() < 9 || work.size() < 8) throw new AssertionError("Interiores insuficientemente mobiliados.");
        if (!homeA.equals(homeB)) throw new AssertionError("Mobiliário residencial não é determinístico.");
        if (homeA.values().stream().noneMatch(v -> v.contains("_bed[")))
            throw new AssertionError("Moradias precisam de camas com estados completos.");
        if (homeA.values().stream().noneMatch(v -> v.equals("verden_world:tavern_table")))
            throw new AssertionError("Moradias precisam de mobiliário próprio de Verden.");
        if (homeA.values().stream().noneMatch(v -> v.equals("another_furniture:oak_chair"))
                || homeA.values().stream().noneMatch(v -> v.equals("handcrafted:oak_chair")))
            throw new AssertionError("Moradias precisam usar assentos reais dos dois mods obrigatórios.");
        int corridorY = terrain.sample(flerin.x+300,flerin.z+300).surface+2;
        for (int z = flerin.z+299; z <= flerin.z+301; z++) {
            String corridor = (flerin.x+300)+","+corridorY+","+z;
            if (homeA.containsKey(corridor))
                throw new AssertionError("O corredor central da moradia foi bloqueado por mobiliário: "+corridor);
        }
        if (homeA.values().stream().noneMatch(v -> v.equals("handcrafted:oak_shelf"))
                || homeA.values().stream().noneMatch(v -> v.equals("another_furniture:oak_drawer")))
            throw new AssertionError("Moradias precisam de armazenamento e prateleiras dos mods parceiros.");
        if (shipyard.values().stream().noneMatch(v -> v.equals("minecraft:stonecutter"))
                || shipyard.values().stream().noneMatch(v -> v.equals("minecraft:crafting_table")))
            throw new AssertionError("Oficinas navais precisam de estações de corte e montagem de madeira.");
        if (work.values().stream().noneMatch(v -> v.equals("handcrafted:oak_desk"))
                || work.values().stream().noneMatch(v -> v.equals("another_furniture:oak_shelf")))
            throw new AssertionError("Locais de trabalho precisam de mobiliário funcional dos mods parceiros.");
        System.out.println("SettlementInteriorChecks: "+homeA.size()+" colocações residenciais, "+work.size()+" de serviço e "+shipyard.size()+" de carpintaria naval; determinismo confirmado.");
    }
}
