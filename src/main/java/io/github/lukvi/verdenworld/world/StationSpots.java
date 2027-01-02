package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import io.github.lukvi.verdenworld.core.VoyagePath;
import io.github.lukvi.verdenworld.core.WaterRouter;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Onde ficam a estação de carruagens e o cais de cada cidade. O mapa e o jogo usam os mesmos pontos. */
public final class StationSpots {
    /** Barco atracado e o ponto de terra de onde sai o píer. */
    public record Quay(VoyagePath.Point berth, VoyagePath.Point shore) { }

    private record Key(VerdenTerrain terrain, String town) { }

    private static final Map<Key, Optional<VoyagePath.Point>> ROAD = new ConcurrentHashMap<>();
    private static final Map<Key, Optional<Quay>> WATER = new ConcurrentHashMap<>();

    private StationSpots() { }

    /** Começo da estrada que sai da cidade. */
    public static Optional<VoyagePath.Point> carriage(VerdenTerrain terrain, Location town) {
        return ROAD.computeIfAbsent(new Key(terrain, town.id), key -> {
            for (Location to : terrain.locations) {
                if (to == town || !to.isSettlement()) continue;
                var road = RoadNetworkStructures.roadPath(terrain, town.id, to.id);
                if (road != null) return Optional.of(road.get(0));
            }
            return Optional.empty();
        });
    }

    public static Optional<Quay> quay(VerdenTerrain terrain, Location town) {
        return WATER.computeIfAbsent(new Key(terrain, town.id), key -> {
            WaterRouter.Water water = (x, z) -> terrain.sample(x, z).hasWater();
            VoyagePath.Point berth = WaterRouter.harbor(water, town.x, town.z);
            if (berth == null) return Optional.empty();
            // A terra mais próxima do barco é onde o píer começa.
            for (int r = 3; r <= 96; r += 3)
                for (int k = 0; k < 24; k++) {
                    double a = k * Math.PI / 12;
                    int x = (int) Math.round(berth.x() + r * Math.cos(a));
                    int z = (int) Math.round(berth.z() + r * Math.sin(a));
                    if (!water.at(x, z)) return Optional.of(new Quay(berth, new VoyagePath.Point(x, z)));
                }
            return Optional.of(new Quay(berth, berth));
        });
    }
}
