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

        RegionalRoadStructures.Edge sampleEdge = RegionalRoadStructures.edges(terrain).get(0);
        double midpointX = (sampleEdge.ax + sampleEdge.bx) * 0.5D;
        double midpointZ = (sampleEdge.az + sampleEdge.bz) * 0.5D;
        double onRoadDistance = RegionalRoadStructures.distanceToRoad(terrain, midpointX, midpointZ);
        if (onRoadDistance > 0.01D)
            throw new AssertionError("o eixo de uma estrada deve ter distância zero: " + onRoadDistance);
        double remoteDistance = RegionalRoadStructures.distanceToRoad(
                terrain, midpointX + 100_000.0D, midpointZ + 100_000.0D);
        if (remoteDistance < 100.0D)
            throw new AssertionError("ponto remoto não pode ser classificado como acostamento: " + remoteDistance);

        Column column = new Column();
        for (RegionalRoadStructures.Edge edge : RegionalRoadStructures.edges(terrain)) {
            int riverRun = 0;
            int steps = Math.max(1, (int) Math.ceil(edge.distance));
            for (int i = 0; i <= steps; i++) {
                double t = i / (double) steps;
                int x = (int) Math.round(edge.ax + (edge.bx - edge.ax) * t);
                int z = (int) Math.round(edge.az + (edge.bz - edge.az) * t);
                terrain.sample(x, z, column);
                if (column.sea || column.lake)
                    throw new AssertionError("ligação regional atravessa mar/lago: " + edge.a.id
                            + " -> " + edge.b.id + " em " + x + "," + z);
                if (column.river && column.hasWater()) {
                    riverRun++;
                    if (riverRun > RegionalRoadStructures.MAX_RIVER_BRIDGE_SPAN)
                        throw new AssertionError("ponte regional excede o limite de água contínua: "
                                + edge.a.id + " -> " + edge.b.id + " (" + riverRun + " blocos)");
                } else {
                    if (column.hasWater())
                        throw new AssertionError("ligação regional atravessa água sem rio identificado: "
                                + edge.a.id + " -> " + edge.b.id + " em " + x + "," + z);
                    riverRun = 0;
                }
            }
        }

        int minX = (int)Math.floor(midpointX) - 64, minZ = (int)Math.floor(midpointZ) - 64;
        int maxX = minX + 127, maxZ = minZ + 127;
        Map<String, String> first = new HashMap<>();
        Map<String, String> second = new HashMap<>();
        Trees.Sink a = (x, y, z, block) -> first.put(x + "," + y + "," + z, block);
        Trees.Sink b = (x, y, z, block) -> second.put(x + "," + y + "," + z, block);
        RegionalRoadStructures.render(terrain, minX, minZ, maxX, maxZ, a);
        RegionalRoadStructures.render(terrain, minX, minZ, maxX, maxZ, b);
        if (!first.equals(second))
            throw new AssertionError("a rede regional precisa ser determinística entre gerações");
        int roadBlocks = 0;
        for (Map.Entry<String, String> entry : first.entrySet()) {
            String[] xyz = entry.getKey().split(",");
            int x = Integer.parseInt(xyz[0]), y = Integer.parseInt(xyz[1]), z = Integer.parseInt(xyz[2]);
            if (x < minX || x > maxX || z < minZ || z > maxZ)
                throw new AssertionError("a estrada escapou dos limites do chunk: " + entry.getKey());
            String block = entry.getValue();
            if ("minecraft:coarse_dirt".equals(block) || "minecraft:gravel".equals(block)
                    || "minecraft:oak_planks".equals(block)) {
                roadBlocks++;
                Column ground = terrain.sample(x, z);
                if (!"minecraft:oak_planks".equals(block) && y != ground.surface)
                    throw new AssertionError("estrada regional precisa ficar nivelada com o terreno em " + entry.getKey());
            }
        }
        if (roadBlocks == 0)
            throw new AssertionError("o trecho de estrada escolhido precisa produzir blocos reais, não só uma ligação abstrata");
        System.out.println("RegionalRoadChecks: " + roadBlocks
                + " blocos de estrada reais; determinismo, gabarito e ligações terrestres OK.");
    }
}
