package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** Confere que os lugares novos são construídos e que os bairros são determinísticos e sem sobreposição. */
public final class KingdomStructuresChecks {
    public static void main(String[] args) throws Exception {
        VerdenTerrain t = VerdenTerrain.loadFromDir(Path.of(args[0]));
        for (String id : KingdomStructures.IDS) {
            if (VillageLayouts.ALL.containsKey(id)) continue; // conferidos em VillageChecks
            Location at = t.byId.get(id);
            check(at != null, "localidade ausente: " + id);
            int[] blocks = {0};
            KingdomStructures.render(t, at.x - 80, at.z - 80, at.x + 80, at.z + 80, (x, y, z, b) -> blocks[0]++);
            check(blocks[0] > 100, "sem construção em " + id);
        }
        for (Location at : t.locations) {
            if (!at.isSettlement() || at.id.equals("flerin")) continue;
            Map<String, Integer> seen = new HashMap<>();
            for (StreetLife.Piece p : StreetLife.plan(t, at))
                check(seen.put(p.x() + " " + p.z(), 1) == null, "peças sobrepostas em " + at.id);
            check(StreetLife.plan(t, at).equals(StreetLife.plan(t, at)), "plano instável em " + at.id);
        }
        Location jord = t.byId.get("jord");
        long homes = StreetLife.plan(t, jord).stream().filter(p -> p.kind() == StreetLife.Kind.HOUSE).count();
        // Após a união das frentes, Jord já tem mais prédios e ruas: sobra menos terreno livre.
        check(homes >= 15, "bairros de Jord incompletos: " + homes);
        System.out.println("KingdomStructuresChecks: ok");
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
