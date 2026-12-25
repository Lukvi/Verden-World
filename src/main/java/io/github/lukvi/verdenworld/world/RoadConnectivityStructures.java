package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Diagnóstico topológico da rede planeada. Não confunde ligação no grafo com
 * caminho fisicamente transitável: relevo, água e geração devem ser verificados à parte.
 */
public final class RoadConnectivityStructures {
    private RoadConnectivityStructures() { }

    public record Access(String locationId, int degree) { }
    public record Stats(int settlements, int primaryLinks, int regionalLinks,
                        int missingEndpoints, int components, int isolated, int deadEnds,
                        List<List<String>> componentMembers, List<String> isolatedIds,
                        List<Access> accessByLocation) { }

    public static Stats inspect(VerdenTerrain terrain) {
        Map<String, Location> nodes = new HashMap<>();
        for (Location location : terrain.locations) {
            if (location.isSettlement() && !location.pending) nodes.put(location.id, location);
        }
        Map<String, Set<String>> graph = new HashMap<>();
        for (String id : nodes.keySet()) graph.put(id, new HashSet<>());

        int primary = 0;
        int missing = 0;
        for (RoadNetworkStructures.Connection link : RoadNetworkStructures.connections()) {
            if (!nodes.containsKey(link.from()) || !nodes.containsKey(link.to())) {
                missing++;
                continue;
            }
            connect(graph, link.from(), link.to());
            primary++;
        }

        int regional = 0;
        for (RegionalRoadStructures.Edge edge : RegionalRoadStructures.edges(terrain)) {
            if (!nodes.containsKey(edge.a.id) || !nodes.containsKey(edge.b.id)) continue;
            connect(graph, edge.a.id, edge.b.id);
            regional++;
        }

        List<Access> access = new ArrayList<>();
        int deadEnds = 0;
        List<String> accessIds = new ArrayList<>(nodes.keySet());
        accessIds.sort(String::compareTo);
        for (String id : accessIds) {
            int degree = graph.get(id).size();
            access.add(new Access(id, degree));
            if (degree == 1) deadEnds++;
        }

        Set<String> visited = new HashSet<>();
        List<List<String>> components = new ArrayList<>();
        List<String> isolated = new ArrayList<>();
        List<String> orderedIds = new ArrayList<>(nodes.keySet());
        orderedIds.sort(String::compareTo);
        for (String start : orderedIds) {
            if (!visited.add(start)) continue;
            ArrayDeque<String> queue = new ArrayDeque<>();
            List<String> members = new ArrayList<>();
            queue.add(start);
            while (!queue.isEmpty()) {
                String current = queue.removeFirst();
                members.add(current);
                for (String next : graph.get(current)) {
                    if (visited.add(next)) queue.addLast(next);
                }
            }
            members.sort(String::compareTo);
            if (members.size() == 1 && graph.get(start).isEmpty()) isolated.add(start);
            components.add(List.copyOf(members));
        }
        components.sort(Comparator.<List<String>>comparingInt(List::size).reversed()
                .thenComparing(component -> component.get(0)));
        return new Stats(nodes.size(), primary, regional, missing, components.size(),
                isolated.size(), deadEnds, List.copyOf(components), List.copyOf(isolated), List.copyOf(access));
    }

    private static void connect(Map<String, Set<String>> graph, String a, String b) {
        graph.get(a).add(b);
        graph.get(b).add(a);
    }
}
