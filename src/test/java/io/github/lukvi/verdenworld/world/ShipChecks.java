package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.VoyageShipPlan;
import io.github.lukvi.verdenworld.core.VoyageShipPlan.Pos;

/** O navio precisa ser estanque e ter os lugares que o serviço usa. */
final class ShipChecks {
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
        System.out.println("ShipChecks: navio estanque, " + ship.size() + " blocos.");
    }
}
