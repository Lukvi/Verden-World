package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.VoyageShipPlan;
import io.github.lukvi.verdenworld.core.VoyageShipPlan.Pos;

/** O navio precisa ser estanque e ter os lugares que o serviço usa. */
final class ShipChecks {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    static void run() {
        var ship = VoyageShipPlan.blocks();
        for (var entry : ship.entrySet()) {
            Pos p = entry.getKey();
            boolean open = entry.getValue().contains("air") || entry.getValue().contains("ladder");
            if (p.y() >= 0 || p.y() < -3 || !open) continue;
            for (int[] d : new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}, {0, -1, 0}})
                if (!ship.containsKey(new Pos(p.x() + d[0], p.y() + d[1], p.z() + d[2])))
                    throw new AssertionError("o porão tem um furo em " + p);
        }
        for (Pos spot : new Pos[]{VoyageShipPlan.HELM, VoyageShipPlan.CHART, VoyageShipPlan.BELL,
                VoyageShipPlan.GALLEY, VoyageShipPlan.HAMMOCK, VoyageShipPlan.SAIL_WINCH,
                VoyageShipPlan.PUMP, VoyageShipPlan.CARGO})
            if (!ship.containsKey(spot) || ship.get(spot).contains("air"))
                throw new AssertionError("falta o bloco do lugar " + spot);
        if (!ship.get(VoyageShipPlan.SPAWN).contains("air")) throw new AssertionError("embarque obstruído");
        var s = io.github.lukvi.verdenworld.core.VoyageScenery.class;
        check(io.github.lukvi.verdenworld.core.VoyageScenery.departure(0)[2] == 0
                && io.github.lukvi.verdenworld.core.VoyageScenery.departure(600)[2] > 100, "o porto fica para trás");
        check(io.github.lukvi.verdenworld.core.VoyageScenery.arrival(600)[2] < -100
                && io.github.lukvi.verdenworld.core.VoyageScenery.arrival(0)[2] == 0, "o destino se aproxima");
        check(io.github.lukvi.verdenworld.core.VoyageScenery.arrival(601) == null, "destino ainda fora de vista");
        for (float heading : new float[]{0, 90, 180}) {
            double fx = -Math.sin(Math.toRadians(heading)), fz = Math.cos(Math.toRadians(heading));
            double[] out = io.github.lukvi.verdenworld.core.VoyageCameraPath.anchor(heading, false);
            double[] in = io.github.lukvi.verdenworld.core.VoyageCameraPath.anchor(heading, true);
            check(out[0] * fx + out[2] * fz < 0 && in[0] * fx + in[2] * fz > 40, "câmera vê sair e chegar");
        }
        System.out.println("ShipChecks: navio estanque, " + ship.size() + " blocos.");
    }
}
