package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import java.nio.file.Path;

/** Verifica cobertura mínima da infraestrutura que dá escala habitável ao continente. */
public final class RoadNetworkChecks {
    private RoadNetworkChecks() { }

    public static void main(String[] args) throws Exception {
        VerdenTerrain terrainForStats = VerdenTerrain.loadFromDir(Path.of("src/main/resources/verden_world/maps"));
        RoadNetworkStructures.RouteStats routeStats = RoadNetworkStructures.routeStats(terrainForStats);
        if (routeStats.defined() != 15 || routeStats.sampledPoints() <= 0 || routeStats.maxWaterRun() < 0
                || routeStats.waterSamples() > routeStats.sampledPoints() || routeStats.crossingRiver() > routeStats.defined()
                || routeStats.routes().size() != routeStats.defined()
                || routeStats.routes().stream().mapToLong(RoadNetworkStructures.RouteWaterStats::sampledPoints).sum() != routeStats.sampledPoints()
                || routeStats.routes().stream().mapToLong(RoadNetworkStructures.RouteWaterStats::waterSamples).sum() != routeStats.waterSamples()
                || routeStats.routes().stream().anyMatch(r -> r.meanAbsoluteGrade() < 0.0
                    || r.maxAbsoluteGrade() < r.meanAbsoluteGrade() || r.steepSamples() < 0
                    || r.steepSamples() > r.sampledPoints()))
            throw new AssertionError("As métricas de travessia precisam ser completas e coerentes.");

        RoadConnectivityStructures.Stats connectivity = RoadConnectivityStructures.inspect(terrainForStats);
        if (connectivity.settlements() < 10 || connectivity.primaryLinks() + connectivity.missingEndpoints() != 15
                || connectivity.components() < 1 || connectivity.components() > connectivity.settlements()
                || connectivity.isolated() > connectivity.settlements()
                || connectivity.deadEnds() > connectivity.settlements()
                || connectivity.accessByLocation().size() != connectivity.settlements()
                || connectivity.accessByLocation().stream().anyMatch(a -> a.degree() < 0)
                || connectivity.componentMembers().stream().mapToInt(java.util.List::size).sum() != connectivity.settlements())
            throw new AssertionError("o diagnóstico topológico precisa contabilizar todas as localidades e componentes.");
        if (connectivity.regionalLinks() != RegionalRoadStructures.connectionCount(terrainForStats))
            throw new AssertionError("o diagnóstico deve refletir apenas as ligações regionais efetivamente aceitas.");

        if (RoadNetworkStructures.routeCount() != 15)
            throw new AssertionError("A rede principal/regional deve manter as 15 ligações cartografadas.");
        if (!RoadNetworkStructures.isCuratedConnection("flerin", "intersecao_rios")
                || !RoadNetworkStructures.isCuratedConnection("intersecao_rios", "flerin"))
            throw new AssertionError("A ligação Flerin–Interseção precisa ser reconhecida nos dois sentidos.");
        if (RoadNetworkStructures.isCuratedConnection("flerin", "okse"))
            throw new AssertionError("Uma ligação indireta não pode ser classificada como estrada curada.");
        if (RuralRoadsideStructures.routeCount() != 4 || RuralRoadsideStructures.plotCount() != 8)
            throw new AssertionError("As quatro rotas principais devem prever oito propriedades rurais.");

        VerdenTerrain terrain = VerdenTerrain.loadFromDir(Path.of("src/main/resources/verden_world/maps"));
        Location from = terrain.byId.get("flerin");
        Location to = terrain.byId.get("verfaeg");
        if (from == null || to == null) throw new AssertionError("Localidades da rota principal ausentes.");
        // A rota é longa e atravessa relevo variável. Um único chunk no ponto médio
        // pode cair sobre água; procurar um trecho terrestre real em amostras distribuídas.
        double dx = to.x - from.x, dz = to.z - from.z;
        double length = Math.hypot(dx, dz);
        double bend = length * 0.025; // Flerin–Verfaeg, conforme a tabela de rotas.
        double controlX = (from.x + to.x) * 0.5 - dz / length * bend;
        double controlZ = (from.z + to.z) * 0.5 + dx / length * bend;
        int bestPlacements = 0;
        for (int sample = 1; sample <= 9; sample++) {
            double q = sample / 10.0;
            double u = 1.0 - q;
            int cx = (int)Math.round(u * u * from.x + 2 * u * q * controlX + q * q * to.x);
            int cz = (int)Math.round(u * u * from.z + 2 * u * q * controlZ + q * q * to.z);
            int[] placements = {0};
            RoadNetworkStructures.render(terrain, cx - 1024, cz - 1024, cx + 1023, cz + 1023,
                    (x, y, z, block) -> placements[0]++);
            bestPlacements = Math.max(bestPlacements, placements[0]);
        }
        if (bestPlacements < 400)
            throw new AssertionError("A rota Flerin–Verfaeg não emitiu 400 colocações em nenhum dos nove trechos terrestres amostrados: " + bestPlacements);
        Location crossing = terrain.byId.get("intersecao_rios");
        double px = crossing.x - from.x, pz = crossing.z - from.z, bendP = Math.hypot(px, pz) * -0.040;
        double kx = (from.x + crossing.x) * 0.5 - pz / Math.hypot(px, pz) * bendP;
        double kz = (from.z + crossing.z) * 0.5 + px / Math.hypot(px, pz) * bendP;
        java.util.Map<String, Integer> paved = new java.util.HashMap<>();
        int mx = (int)Math.round(0.25 * from.x + 0.5 * kx + 0.25 * crossing.x);
        int mz = (int)Math.round(0.25 * from.z + 0.5 * kz + 0.25 * crossing.z);
        RoadNetworkStructures.render(terrain, mx - 128, mz - 128, mx + 127, mz + 127,
                (x, y, z, block) -> paved.merge(block, 1, Integer::sum));
        if (paved.getOrDefault("verden_world:estrada_pavimento", 0) < 100
                || paved.getOrDefault("verden_world:estrada_sulco", 0) < 50)
            throw new AssertionError("A estrada Flerin–Interseção precisa sair pavimentada: " + paved);
        System.out.println("Estrada pavimentada (amostra): " + paved);
        System.out.println("RoadNetworkChecks: 15 rotas, 8 propriedades rurais previstas e "
                + bestPlacements + " colocações verificadas no trecho Flerin–Verfaeg.");
    }
}
