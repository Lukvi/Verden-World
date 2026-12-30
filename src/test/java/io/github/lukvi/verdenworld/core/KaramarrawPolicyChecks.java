package io.github.lukvi.verdenworld.core;

public final class KaramarrawPolicyChecks {
    public static void main(String[] args) throws Exception {
        VerdenTerrain terrain = VerdenTerrain.loadFromDir(java.nio.file.Path.of("src/main/resources/verden_world/maps"));
        Location island = terrain.byId.get("karamarraw");
        require(KaramarrawPolicy.onIsland(island, island.x, island.z), "o centro é a ilha");
        require(KaramarrawPolicy.onIsland(island, island.x, island.z - 8545), "a praia é a ilha");
        require(!KaramarrawPolicy.onIsland(null, 0, 0), "sem ilha não há maldição");
        for (Location other : terrain.locations)
            require(other == island || !KaramarrawPolicy.onIsland(island, other.x, other.z),
                    other.id + " não pode cair na maldição");
        System.out.println("KaramarrawPolicyChecks OK");
    }

    private static void require(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}
