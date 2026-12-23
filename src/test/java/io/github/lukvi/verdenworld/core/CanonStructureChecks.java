package io.github.lukvi.verdenworld.core;

import io.github.lukvi.verdenworld.world.JordStructures;
import io.github.lukvi.verdenworld.world.MontainezzStructures;
import io.github.lukvi.verdenworld.world.VerooghStructures;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** Verifica que as primeiras composições das capitais do Norte emitam os elementos descritos nos livros. */
public final class CanonStructureChecks {
    public static void main(String[] args) throws Exception {
        if (args.length == 0) throw new IllegalArgumentException("Informe a pasta de mapas do Verden.");
        VerdenTerrain terrain = VerdenTerrain.loadFromDir(Path.of(args[0]));

        Map<String, Integer> veroogh = new HashMap<>();
        Location northCapital = terrain.byId.get("veroogh");
        VerooghStructures.render(terrain, northCapital.x - 400, northCapital.z - 350,
                northCapital.x + 400, northCapital.z + 350,
                (x, y, z, block) -> veroogh.merge(block, 1, Integer::sum));
        check(veroogh.getOrDefault("minecraft:quartz_bricks", 0) > 1000,
                "Veroogh precisa de edifícios de pedra clara");
        check(veroogh.getOrDefault("minecraft:waxed_copper_block", 0) > 20,
                "Veroogh precisa de portões de bronze");
        check(veroogh.getOrDefault("minecraft:purple_banner", 0) > 0,
                "Veroogh precisa das luzes/estandartes púrpura");
        check(veroogh.getOrDefault("minecraft:light_blue_stained_glass_pane", 0) > 0,
                "Veroogh precisa de janelas amplas");

        Map<String, Integer> jord = new HashMap<>();
        Location jordCapital = terrain.byId.get("jord");
        JordStructures.render(terrain, jordCapital.x - 390, jordCapital.z - 370,
                jordCapital.x + 390, jordCapital.z + 370,
                (x, y, z, block) -> jord.merge(block, 1, Integer::sum));
        check(jord.getOrDefault("minecraft:polished_blackstone_bricks", 0) > 1000,
                "Jord precisa do Castelo do Crepúsculo em pedra negra");
        check(jord.getOrDefault("minecraft:cobblestone", 0) > 100,
                "Jord precisa das ruas de paralelepípedos");
        check(jord.getOrDefault("minecraft:lantern", 0) > 0,
                "Jord precisa das lamparinas");
        check(jord.getOrDefault("minecraft:blast_furnace", 0) > 0,
                "Jord precisa das forjas");
        check(jord.getOrDefault("minecraft:gray_banner", 0) > 0,
                "Jord precisa dos estandartes da capital");

        Map<String, Integer> montainezz = new HashMap<>();
        Location mountainCity = terrain.byId.get("montainezz");
        MontainezzStructures.render(terrain, mountainCity.x - 360, mountainCity.z - 360,
                mountainCity.x + 360, mountainCity.z + 360,
                (x, y, z, block) -> montainezz.merge(block, 1, Integer::sum));
        check(montainezz.getOrDefault("minecraft:cherry_leaves", 0) > 100,
                "Montainezz precisa dos ipês rosas representados por cerejeiras");
        check(montainezz.getOrDefault("minecraft:white_wool", 0) > 0,
                "Montainezz precisa das tendas junto aos pequenos templos");
        check(montainezz.getOrDefault("minecraft:sea_lantern", 0) > 0,
                "Salão da Alvorada precisa da iluminação de cristal");
        System.out.println("CanonStructureChecks: OK");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
