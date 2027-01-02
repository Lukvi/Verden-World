package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.*;
import java.util.List;

public final class VoyageRouteChecks {
    private VoyageRouteChecks() { }

    public static void main(String[] args) throws Exception {
        VoyagePath corner = new VoyagePath(List.of(new VoyagePath.Point(0, 0), new VoyagePath.Point(0, 10),
                new VoyagePath.Point(10, 10)));
        check(corner.length() == 20 && corner.at(15).x() == 5 && corner.at(15).z() == 10, "distância no trajeto");
        check(corner.at(-5).z() == 0 && corner.at(99).x() == 10, "limites do trajeto");
        for (float heading : new float[]{0, 90, 180, -90}) {
            VoyageCameraPath.Pose end = VoyageCameraPath.pose(VoyageCameraPath.DURATION_TICKS, heading);
            double ahead = -Math.sin(Math.toRadians(heading)) * end.x() + Math.cos(Math.toRadians(heading)) * end.z();
            check(ahead < 0 && end.y() > 0 && end.pitch() > 0, "a cena termina atrás e acima do veículo");
            double lx = -Math.sin(Math.toRadians(end.yaw())), lz = Math.cos(Math.toRadians(end.yaw()));
            check(lx * -end.x() + lz * -end.z() > 0, "a câmera olha para o veículo");
        }
        ShipChecks.run();
        check(TravelPassportPolicy.price(8, 0) == 8 && TravelPassportPolicy.price(8, 7) == 6
                && TravelPassportPolicy.price(2, 30) == 1 && TravelPassportPolicy.price(0, 9) == 0, "desconto");
        check(TravelPassportPolicy.reward(3) == 5 && TravelPassportPolicy.reward(4) == 0, "prêmio por marco");
        check(BalloonFlight.height(0, 1000, 70, 90) == 70 && BalloonFlight.height(1000, 1000, 70, 90) == 90,
                "balão sai e pousa no chão");
        check(BalloonFlight.height(500, 1000, 70, 90) == BalloonFlight.CRUISE, "cruza no alto");
        check(BalloonFlight.height(20, 40, 70, 70) > 70, "voo curto também sobe");
        VerdenTerrain map = VerdenTerrain.loadFromDir(java.nio.file.Path.of("src/main/resources/verden_world/maps"));
        Location home = map.byId.get("flerin");
        check(StationSpots.carriage(map, home).isPresent(), "Flerin tem estação");
        var quay = StationSpots.quay(map, home).orElseThrow();
        check(map.sample((int) quay.berth().x(), (int) quay.berth().z()).hasWater()
                && !map.sample((int) quay.shore().x(), (int) quay.shore().z()).hasWater(), "píer liga terra e água");
        check(MapData.pois(map, "flerin").stream().filter(p -> p.kind() == MapData.Kind.STATION).count() == 2,
                "postos no mapa");
        for (int roll = 0; roll < 10; roll++) {
            check(!VoyageEncounterPolicy.pick(roll, true, false).kind().equals("emboscada"), "sem luta no pacífico");
            check(!VoyageEncounterPolicy.pick(roll, false, true).kind().equals("carona"), "sem carona sem lugar");
        }
        // Água só a leste: o navio não pode ser mandado para a terra, mesmo preferindo o oeste.
        double[] out = WaterRouter.openWater((x, z) -> x >= 0 && Math.abs(z) < 4, 0, 0, -1, 0, 42);
        check(out[0] > 30 && Math.abs(out[1]) < 4, "navio segue pela água");
        VerdenTerrain terrain = VerdenTerrain.loadFromDir(java.nio.file.Path.of("src/main/resources/verden_world/maps"));
        check(RoadNetworkStructures.roadPath(terrain, "flerin", "intersecao_rios") != null, "estrada de Flerin");
        check(RoadNetworkStructures.roadPath(terrain, "flerin", "veroogh") != null, "estrada com conexão");
        WaterRouter.Water water = (x, z) -> terrain.sample(x, z).hasWater();
        Location port = terrain.byId.get("porto_jord"), jord = terrain.byId.get("jord");
        VoyagePath.Point from = WaterRouter.harbor(water, port.x, port.z);
        VoyagePath.Point to = WaterRouter.harbor(water, jord.x, jord.z);
        check(from != null && to != null, "portos de Jord");
        List<VoyagePath.Point> sea = WaterRouter.route(water, from, to);
        check(sea != null, "rota pelo mar até Jord");
        for (VoyagePath.Point p : sea) check(water.at((int) p.x(), (int) p.z()), "o barco não pode cruzar terra");
        for (Location town : terrain.locations) {
            if (!town.isSettlement()) continue;
            VoyagePath.Point harbor = WaterRouter.harbor(water, town.x, town.z);
            List<VoyagePath.Point> tour = harbor == null ? null : WaterRouter.tour(water, harbor, 600);
            if (tour != null) System.out.println("passeio " + town.id + ": " + Math.round(new VoyagePath(tour).length()));
        }
        System.out.println("VoyageRouteChecks: OK");
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
