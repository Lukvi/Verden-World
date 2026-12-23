package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * Planejamento de viagens físicas entre localidades cadastradas.
 * Usa as ligações da rede comercial, mas mede cada trecho pelas coordenadas
 * reais do mapa; não inventa atalhos entre assentamentos.
 */
public final class SettlementRoutePlanner {
    public record Position(int x, int z) { }
    public record Leg(String from, String to, RegionalTradeNetwork.Mode mode, double distance) { }
    public record Plan(String from, String to, List<Leg> legs, double distance, double travelCost) {
        public Plan {
            legs = List.copyOf(legs);
        }
        public boolean isReachable() { return !legs.isEmpty() || from.equals(to); }
        public String nextSettlement() { return legs.isEmpty() ? to : legs.get(0).to(); }
    }

    private record Node(String id, double cost) { }
    private record Previous(String id, RegionalTradeNetwork.Mode mode, double distance) { }

    private SettlementRoutePlanner() { }

    /**
     * Calcula a rota de menor custo ponderado. Trechos marítimos e fluviais
     * recebem velocidades de simulação próprias, sem alterar sua distância real.
     */
    public static Plan plan(String from, String to, Map<String, Position> positions) {
        if (from == null || from.isBlank() || to == null || to.isBlank() || positions == null)
            throw new IllegalArgumentException("localidades e coordenadas são obrigatórias");
        if (!positions.containsKey(from) || !positions.containsKey(to))
            throw new IllegalArgumentException("localidade sem coordenadas");
        if (from.equals(to)) return new Plan(from, to, List.of(), 0.0, 0.0);

        Map<String, Double> costs = new HashMap<>();
        Map<String, Previous> previous = new HashMap<>();
        PriorityQueue<Node> queue = new PriorityQueue<>(Comparator.comparingDouble(Node::cost));
        costs.put(from, 0.0);
        queue.add(new Node(from, 0.0));

        while (!queue.isEmpty()) {
            Node current = queue.poll();
            if (current.cost() > costs.getOrDefault(current.id(), Double.POSITIVE_INFINITY)) continue;
            if (current.id().equals(to)) break;

            for (RegionalTradeNetwork.Route route : RegionalTradeNetwork.routes()) {
                String next = route.from().equals(current.id()) ? route.to()
                        : route.to().equals(current.id()) ? route.from() : null;
                if (next == null || !positions.containsKey(next)) continue;
                Position a = positions.get(current.id()), b = positions.get(next);
                double distance = Math.hypot((double) b.x() - a.x(), (double) b.z() - a.z());
                double candidate = current.cost() + distance / speedFactor(route.mode());
                if (candidate + 1.0e-9 >= costs.getOrDefault(next, Double.POSITIVE_INFINITY)) continue;
                costs.put(next, candidate);
                previous.put(next, new Previous(current.id(), route.mode(), distance));
                queue.add(new Node(next, candidate));
            }
        }

        if (!previous.containsKey(to)) return new Plan(from, to, List.of(), 0.0, Double.POSITIVE_INFINITY);
        List<Leg> legs = new ArrayList<>();
        String cursor = to;
        double distance = 0.0;
        while (!cursor.equals(from)) {
            Previous step = previous.get(cursor);
            if (step == null) return new Plan(from, to, List.of(), 0.0, Double.POSITIVE_INFINITY);
            legs.add(new Leg(step.id(), cursor, step.mode(), step.distance()));
            distance += step.distance();
            cursor = step.id();
        }
        Collections.reverse(legs);
        return new Plan(from, to, legs, distance, costs.get(to));
    }

    private static double speedFactor(RegionalTradeNetwork.Mode mode) {
        return switch (mode) {
            case ROAD -> 1.0;
            case RIVER -> 1.2;
            case SEA -> 1.5;
        };
    }
}
