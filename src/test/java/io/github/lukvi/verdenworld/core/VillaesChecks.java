package io.github.lukvi.verdenworld.core;

import io.github.lukvi.verdenworld.world.VillaesStructures;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;

/** Verificações determinísticas dos interiores domésticos de Villaes. */
public final class VillaesChecks {
    private static int failures;

    private static void check(boolean condition, String message) {
        if (!condition) {
            failures++;
            System.out.println("FALHOU: " + message);
        }
    }

    private static Map<String, String> render(VerdenTerrain terrain, int minX, int minZ, int maxX, int maxZ) {
        Map<String, String> blocks = new TreeMap<>();
        VillaesStructures.render(terrain, minX, minZ, maxX, maxZ,
                (x, y, z, id) -> blocks.put(x + "," + y + "," + z, id));
        return blocks;
    }

    public static void main(String[] args) throws Exception {
        VerdenTerrain terrain = VerdenTerrain.loadFromDir(Path.of(args[0]));
        Location villaes = terrain.byId.get("villaes");
        check(villaes != null, "Villaes está presente no mapa");
        if (villaes == null) System.exit(1);

        Map<String, String> whole = render(terrain, villaes.x - 160, villaes.z - 160,
                villaes.x + 160, villaes.z + 160);
        for (var stall : MarketVendorCatalog.stalls()) {
            if (!"villaes".equals(stall.locationId())) continue;
            int stallX = villaes.x + stall.xOffset();
            int stallZ = villaes.z + stall.zOffset();
            int stallY = terrain.surfaceY(stallX, stallZ) + 1;
            String plazaBlock = whole.get(stallX + "," + stallY + "," + stallZ);
            check("minecraft:gravel".equals(plazaBlock) || "minecraft:cobblestone".equals(plazaBlock),
                    "cada banca de Villaes deve ocupar um piso válido da praça central: " + stall);
        }
        Map<String, String> split = new TreeMap<>();
        split.putAll(render(terrain, villaes.x - 160, villaes.z - 160, villaes.x, villaes.z + 160));
        split.putAll(render(terrain, villaes.x + 1, villaes.z - 160, villaes.x + 160, villaes.z + 160));
        check(whole.equals(split), "interiores permanecem determinísticos entre janelas/chunks");

        long beds = whole.values().stream().filter(v -> v.matches("minecraft:(light_blue|yellow|brown)_bed\\[facing=south,part=foot,occupied=false\\]")).count();
        long chests = whole.values().stream().filter(v -> v.startsWith("minecraft:chest[")).count();
        long cabinDoors = whole.values().stream().filter(v -> v.startsWith("minecraft:oak_door[")).count();
        long lanterns = whole.values().stream().filter("minecraft:lantern[hanging=true]"::equals).count();
        long smokers = whole.values().stream().filter(v -> v.startsWith("minecraft:smoker[")).count();
        long tables = whole.values().stream().filter("minecraft:crafting_table"::equals).count();
        long looms = whole.values().stream().filter("minecraft:loom"::equals).count();
        long carpets = whole.values().stream().filter(v -> v.endsWith("_carpet")).count();
        long tavernTables = whole.values().stream().filter("minecraft:oak_slab[type=top,waterlogged=false]"::equals).count();
        long tavernSeats = whole.values().stream().filter(v -> v.startsWith("minecraft:spruce_stairs[facing=")).count();
        long tavernSmokers = whole.values().stream().filter(v -> v.startsWith("minecraft:smoker[")).count();

        check(beds >= 4, "as cabanas habitáveis recebem camas utilizáveis");
        check(chests >= 4, "as cabanas recebem espaço para pertences");
        check(cabinDoors >= 12, "as seis cabanas recebem portas funcionais de dois blocos");
        check(lanterns >= 4, "os interiores recebem iluminação");
        check(smokers >= 1, "ao menos uma cabana possui área de preparo de alimentos");
        check(tables >= 2, "há bancadas de trabalho em diferentes cabanas");
        check(looms >= 1, "há variedade de mobiliário entre as cabanas");
        check(carpets >= 8, "os interiores recebem pequenos tapetes");
        check(tavernTables >= 3, "a taverna recebe uma mesa comunitária");
        check(tavernSeats >= 2, "a taverna recebe assentos");
        check(tavernSmokers >= 2, "há preparo de alimentos nas cabanas e na taverna");
        long roofTiles = whole.values().stream().filter(v ->
                v.startsWith("minecraft:spruce_stairs[facing=north") || v.startsWith("minecraft:spruce_stairs[facing=south")
                        || v.equals("minecraft:spruce_planks")).count();
        check(roofTiles >= 500, "as seis cabanas precisam de telhados completos em duas águas");
        long plaza = whole.values().stream().filter(v -> v.equals("minecraft:cobblestone") || v.equals("minecraft:gravel")).count();
        check(plaza >= 100, "Villaes precisa de uma praça central organizada");

        Map<String, String> coastalApproach = render(terrain, villaes.x - 8100, villaes.z - 8100,
                villaes.x + 8100, villaes.z + 8100);
        long beachRoad = coastalApproach.values().stream()
                .filter(v -> v.equals("minecraft:coarse_dirt") || v.equals("minecraft:sandstone")).count();
        check(beachRoad > 0, "Villaes precisa de um caminho contínuo de acesso à praia");

        System.out.println(failures == 0 ? "OK: interiores domésticos de Villaes"
                : failures + " falha(s) nos interiores de Villaes");
        System.exit(failures == 0 ? 0 : 1);
    }
}
