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

        long beds = whole.values().stream().filter("minecraft:orange_bed[part=foot,facing=north,occupied=false]"::equals).count();
        long linens = whole.values().stream().filter("minecraft:orange_bed[part=head,facing=north,occupied=false]"::equals).count();
        long windows = whole.values().stream().filter("minecraft:orange_stained_glass"::equals).count();
        long lanterns = whole.values().stream().filter("minecraft:lantern[hanging=true]"::equals).count();
        long kitchen = whole.values().stream().filter("minecraft:smoker"::equals).count();
        long readingRoom = whole.values().stream().filter("minecraft:lectern"::equals).count();
        long tables = whole.values().stream().filter("verden_world:tavern_table"::equals).count();
        long stools = whole.values().stream().filter("verden_world:tavern_stool"::equals).count();
        long churchBells = whole.values().stream().filter("minecraft:bell"::equals).count();
        long churchWindows = whole.values().stream().filter("minecraft:blue_stained_glass"::equals).count();
        long waterMirrors = whole.values().stream().filter("minecraft:water"::equals).count();
        long seaLanterns = whole.values().stream().filter("minecraft:sea_lantern"::equals).count();
        long houseBeds = whole.values().stream().filter(v -> v.matches("minecraft:(brown|yellow|blue|orange)_bed\\[part=foot,facing=north\\]")).count();
        long houseChests = whole.values().stream().filter(v -> v.startsWith("minecraft:chest[")).count();
        long chamberDoors = whole.values().stream().filter(v -> v.startsWith("minecraft:dark_oak_door[")).count();
        long clearedInterior = whole.values().stream().filter("minecraft:air"::equals).count();

        check(beds >= 6, "as duas hospedarias possuem camas verdadeiras utilizáveis");
        check(linens >= 6, "as camas possuem as duas partes corretamente posicionadas");
        check(windows >= 8, "as hospedarias possuem janelas âmbar");
        check(lanterns >= 6, "a iluminação das hospedarias é suspensa");
        check(kitchen >= 1, "a taverna possui cozinha");
        check(readingRoom >= 1, "a segunda hospedaria possui sala de leitura");
        check(tables >= 20, "as moradias dos distritos possuem mesas com modelo próprio");
        check(stools >= 20, "as moradias dos distritos possuem banquetas interativas próprias");
        check(churchBells >= 1, "a igreja decaísta possui campanário com sino");
        check(churchWindows >= 8, "a igreja decaísta possui vitral geométrico");
        check(waterMirrors >= 20, "a Praça de Djar possui espelhos d'água");
        check(seaLanterns >= 3, "a praça e a igreja possuem iluminação embutida");
        check(houseBeds >= 20, "as casas dos distritos possuem camas utilizáveis");
        check(houseChests >= 20, "as casas dos distritos possuem baús para pertences");
        check(clearedInterior >= 1_000, "os interiores das casas limpam vegetação e terreno acima do piso");
        check(chamberDoors == 4, "a Câmara de Arenito possui portas duplas de madeira reforçadas");
        int bakeryX = flerin.x + 100, bakeryZ = flerin.z - 98;
        Column bakeryGround = terrain.sample(bakeryX, bakeryZ);
        check("minecraft:smoker[facing=west,lit=false]".equals(whole.get(
                (bakeryX - 7) + "," + (bakeryGround.surface + 2) + "," + (bakeryZ + 1))),
                "a padaria de Khemi possui defumador");
        check("minecraft:furnace[facing=west]".equals(whole.get(
                (bakeryX - 7) + "," + (bakeryGround.surface + 2) + "," + (bakeryZ + 2))),
                "a padaria de Khemi possui forno");
        int carpenterX = flerin.x - 300, carpenterZ = flerin.z - 100;
        Column carpenterGround = terrain.sample(carpenterX, carpenterZ);
        check("minecraft:crafting_table".equals(whole.get(
                carpenterX + "," + (carpenterGround.surface + 2) + "," + carpenterZ)),
                "a carpintaria de Lóros possui bancada");
        check("minecraft:barrel[facing=up,open=false]".equals(whole.get(
                (carpenterX + 2) + "," + (carpenterGround.surface + 2) + "," + carpenterZ)),
                "a carpintaria possui depósito");
        int farmX = flerin.x + 260, farmZ = flerin.z + 190;
        Column farmGround = terrain.sample(farmX, farmZ);
        check("minecraft:composter".equals(whole.get(
                (farmX - 2) + "," + (farmGround.surface + 2) + "," + farmZ)),
                "o pátio agrícola possui composteira");
        check("minecraft:smoker[facing=west,lit=false]".equals(whole.get(
                (farmX + 2) + "," + (farmGround.surface + 2) + "," + farmZ)),
                "o pátio agrícola possui defumador");
        check(whole.values().stream().anyMatch("minecraft:wheat[age=7]"::equals)
                        && whole.values().stream().anyMatch("minecraft:carrots[age=7]"::equals),
                "o pátio agrícola possui canteiros produtivos");

        System.out.println(failures == 0 ? "OK: arquitetura e interiores de Flerin"
                : failures + " falha(s) na arquitetura de Flerin");
        System.exit(failures == 0 ? 0 : 1);
    }
}
