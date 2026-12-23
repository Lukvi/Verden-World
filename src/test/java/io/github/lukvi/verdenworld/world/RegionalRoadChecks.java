package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** Impede que caminhos regionais sejam aceitos quando cruzam faixas de mar não detectadas. */
public final class RegionalRoadChecks {
    public static void main(String[] args) throws Exception {
        VerdenTerrain terrain = VerdenTerrain.loadFromDir(Path.of(args[0]));
        if (RegionalRoadStructures.connectionCount(terrain) < 3)
            throw new AssertionError("a rede regional precisa manter ligações terrestres");

        Column column = new Column();
        for (RegionalRoadStructures.Edge edge : RegionalRoadStructures.edges(terrain)) {
            int steps = Math.max(1, (int) Math.ceil(edge.distance));
            for (int i = 0; i <= steps; i++) {
                double t = i / (double) steps;
                int x = (int) Math.round(edge.ax + (edge.bx - edge.ax) * t);
                int z = (int) Math.round(edge.az + (edge.bz - edge.az) * t);
                terrain.sample(x, z, column);
                if (column.sea)
                    throw new AssertionError("ligação regional atravessa mar aberto: " + edge.a.id
                            + " -> " + edge.b.id + " em " + x + "," + z);
            }
        }

        int minX = -40_000, minZ = 70_000, maxX = -39_872, maxZ = 70_128;
        Map<String, String> first = new HashMap<>();
        Map<String, String> second = new HashMap<>();
        Trees.Sink a = (x, y, z, block) -> first.put(x + "," + y + "," + z, block);
        Trees.Sink b = (x, y, z, block) -> second.put(x + "," + y + "," + z, block);
        RegionalRoadStructures.render(terrain, minX, minZ, maxX, maxZ, a);
        RegionalRoadStructures.render(terrain, minX, minZ, maxX, maxZ, b);
        if (!first.equals(second))
            throw new AssertionError("a rede regional precisa ser determinística entre gerações");
        for (String key : first.keySet()) {
            String[] xyz = key.split(",");
            int x = Integer.parseInt(xyz[0]), z = Integer.parseInt(xyz[2]);
            if (x < minX || x > maxX || z < minZ || z > maxZ)
                throw new AssertionError("a estrada escapou dos limites do chunk: " + key);
        }
        System.out.println("RegionalRoadChecks: " + first.size()
                + " blocos estáveis; todas as ligações verificadas bloco a bloco sem cruzar mar aberto.");
    }
}
