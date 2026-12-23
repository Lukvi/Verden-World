package io.github.lukvi.verdenworld.core;

import io.github.lukvi.verdenworld.world.FlerinStructures;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;

/** Verificações determinísticas da arquitetura e dos interiores de Flerin. */
public final class FlerinChecks {
    private static int failures;

    private static void check(boolean condition, String message) {
        if (!condition) {
            failures++;
            System.out.println("FALHOU: " + message);
        }
    }

    private static Map<String, String> render(VerdenTerrain terrain, int minX, int minZ, int maxX, int maxZ) {
        Map<String, String> blocks = new TreeMap<>();
        FlerinStructures.render(terrain, minX, minZ, maxX, maxZ,
                (x, y, z, id) -> blocks.put(x + "," + y + "," + z, id));
        return blocks;
    }

    public static void main(String[] args) throws Exception {
        VerdenTerrain terrain = VerdenTerrain.loadFromDir(Path.of(args[0]));
        Location flerin = terrain.byId.get("flerin");
        check(flerin != null, "Flerin está presente no mapa");
        if (flerin == null) System.exit(1);

        int minX = flerin.x - 360, maxX = flerin.x + 360;
        int minZ = flerin.z - 300, maxZ = flerin.z + 300;
        Map<String, String> whole = render(terrain, minX, minZ, maxX, maxZ);
        Map<String, String> split = new TreeMap<>();
        split.putAll(render(terrain, minX, minZ, flerin.x, maxZ));
        split.putAll(render(terrain, flerin.x + 1, minZ, maxX, maxZ));
        check(whole.equals(split), "Flerin gera a mesma arquitetura em janelas/chunks separados");
        check(whole.size() > 10_000, "a composição de Flerin não está vazia ou incompleta");

        long beds = whole.values().stream().filter("minecraft:red_wool"::equals).count();
        long linens = whole.values().stream().filter("minecraft:white_carpet"::equals).count();
        long windows = whole.values().stream().filter("minecraft:orange_stained_glass"::equals).count();
        long lanterns = whole.values().stream().filter("minecraft:lantern[hanging=true]"::equals).count();
        long kitchen = whole.values().stream().filter("minecraft:smoker"::equals).count();
        long readingRoom = whole.values().stream().filter("minecraft:lectern"::equals).count();
        long tables = whole.values().stream().filter("minecraft:dark_oak_pressure_plate"::equals).count();
        long churchBells = whole.values().stream().filter("minecraft:bell"::equals).count();
        long churchWindows = whole.values().stream().filter("minecraft:blue_stained_glass"::equals).count();
        long waterMirrors = whole.values().stream().filter("minecraft:water"::equals).count();
        long seaLanterns = whole.values().stream().filter("minecraft:sea_lantern"::equals).count();
        long houseBeds = whole.values().stream().filter(v -> v.matches("minecraft:(brown|yellow|blue|orange)_bed\\[part=foot,facing=north\\]")).count();
        long houseChests = whole.values().stream().filter(v -> v.startsWith("minecraft:chest[")).count();
        long chamberDoors = whole.values().stream().filter(v -> v.startsWith("minecraft:dark_oak_door[")).count();

        check(beds >= 6, "as duas hospedarias possuem camas");
        check(linens >= 6, "as camas possuem roupa de cama");
        check(windows >= 8, "as hospedarias possuem janelas âmbar");
        check(lanterns >= 6, "a iluminação das hospedarias é suspensa");
        check(kitchen >= 1, "a taverna possui cozinha");
        check(readingRoom >= 1, "a segunda hospedaria possui sala de leitura");
        check(tables >= 4, "os salões comuns possuem mesas");
        check(churchBells >= 1, "a igreja decaísta possui campanário com sino");
        check(churchWindows >= 8, "a igreja decaísta possui vitral geométrico");
        check(waterMirrors >= 20, "a Praça de Djar possui espelhos d'água");
        check(seaLanterns >= 3, "a praça e a igreja possuem iluminação embutida");
        check(houseBeds >= 20, "as casas dos distritos possuem camas utilizáveis");
        check(houseChests >= 20, "as casas dos distritos possuem baús para pertences");
        check(chamberDoors == 4, "a Câmara de Arenito possui portas duplas de madeira reforçadas");

        System.out.println(failures == 0 ? "OK: arquitetura e interiores de Flerin"
                : failures + " falha(s) na arquitetura de Flerin");
        System.exit(failures == 0 ? 0 : 1);
    }
}
