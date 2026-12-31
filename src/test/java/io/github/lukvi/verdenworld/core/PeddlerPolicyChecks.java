package io.github.lukvi.verdenworld.core;

public final class PeddlerPolicyChecks {
    public static void main(String[] args) throws Exception {
        for (PeddlerPolicy.Ware ware : PeddlerPolicy.WARES)
            require(ShopCatalog.trades().contains(ware.trade()), "ofício sem mercadoria: " + ware.trade());
        VerdenTerrain terrain = VerdenTerrain.loadFromDir(java.nio.file.Path.of("src/main/resources/verden_world/maps"));
        int towns = 0;
        for (Location town : terrain.locations) {
            if (!PeddlerPolicy.visits(town)) continue;
            towns++;
            var wares = PeddlerPolicy.wares(town);
            require(wares.stream().distinct().count() == wares.size(), "mercadoria repetida em " + town.id);
        }
        require(towns > 0, "há povoados sem banca");
        require(!PeddlerPolicy.visits(terrain.byId.get("flerin")), "Flerin já tem bancas");
        System.out.println("PeddlerPolicyChecks OK: " + towns + " povoados com mascate");
    }

    private static void require(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}
