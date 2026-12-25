package io.github.lukvi.verdenworld.core;

import io.github.lukvi.verdenworld.world.JordStructures;
import io.github.lukvi.verdenworld.world.HjamStructures;
import io.github.lukvi.verdenworld.world.HyjnottirStructures;
import io.github.lukvi.verdenworld.world.FlerinStructures;
import io.github.lukvi.verdenworld.world.RodiStructures;
import io.github.lukvi.verdenworld.world.VillaesStructures;
import io.github.lukvi.verdenworld.world.MontainezzStructures;
import io.github.lukvi.verdenworld.world.VerooghStructures;
import io.github.lukvi.verdenworld.world.NagdaarStructures;
import io.github.lukvi.verdenworld.world.PortoJordStructures;
import io.github.lukvi.verdenworld.world.NoticeBoardStructures;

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
        check(veroogh.getOrDefault("minecraft:barrel", 0) > 0,
                "Veroogh precisa de balcões e mercadorias nas bancas");
        check(veroogh.getOrDefault("minecraft:amethyst_block", 0) > 0,
                "Veroogh precisa representar o comércio de curiosidades mágicas");
        check(veroogh.getOrDefault("minecraft:oak_door[facing=south,half=lower,hinge=left,open=false,powered=false]", 0) >= 70,
                "Veroogh precisa de um tecido urbano denso, não apenas do palácio e de poucas casas");
        check(veroogh.getOrDefault("minecraft:oak_stairs[facing=east]", 0) > 0,
                "As casas de Veroogh precisam de assentos internos");
        check(veroogh.getOrDefault("minecraft:lantern[hanging=true]", 0) > 0,
                "As casas de Veroogh precisam de iluminação interna");
        check(veroogh.getOrDefault("minecraft:chest", 0) > 0
                        && veroogh.getOrDefault("minecraft:bookshelf", 0) > 0,
                "As casas de Veroogh precisam de armazenamento e mobiliário interno");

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
        check(jord.getOrDefault("minecraft:barrel", 0) > 0,
                "O mercado e o quartel de Jord precisam de armazenamento funcional");
        check(jord.getOrDefault("minecraft:smoker", 0) > 0,
                "Uma banca de Jord precisa de equipamento para preparo de alimentos");
        check(jord.getOrDefault("minecraft:cartography_table", 0) > 0,
                "O mercado de Jord precisa de uma banca de cartografia");
        check(jord.getOrDefault("minecraft:fletching_table", 0) > 0,
                "O mercado de Jord precisa de uma banca de artigos de arqueiro");
        check(jord.getOrDefault("verden_world:wooden_crate", 0) > 0,
                "O mercado de Jord deve usar caixotes decorativos");

        Map<String, Integer> montainezz = new HashMap<>();
        Location mountainCity = terrain.byId.get("montainezz");
        MontainezzStructures.render(terrain, mountainCity.x - 360, mountainCity.z - 360,
                mountainCity.x + 360, mountainCity.z + 360,
                (x, y, z, block) -> montainezz.merge(block, 1, Integer::sum));
        // As cerejeiras são as árvores normais do Minecraft, plantadas pelo gerador nestes pontos.
        check(MontainezzStructures.cherrySpots(mountainCity.x, mountainCity.z).size() >= 30,
                "Montainezz precisa dos ipês rosas representados por cerejeiras");
        check(montainezz.getOrDefault("minecraft:white_wool", 0) > 0,
                "Montainezz precisa das tendas junto aos pequenos templos");
        check(montainezz.getOrDefault("minecraft:sea_lantern", 0) > 0,
                "Salão da Alvorada precisa da iluminação de cristal");
        check(montainezz.getOrDefault("minecraft:stone_brick_slab", 0) > 100,
                "Montainezz precisa de telhados em níveis e beirais de pedra");

        Map<String, Integer> nagdaar = new HashMap<>();
        Location walledCapital = terrain.byId.get("nagdaar");
        NagdaarStructures.render(terrain, walledCapital.x - 310, walledCapital.z - 250,
                walledCapital.x + 310, walledCapital.z + 250,
                (x, y, z, block) -> nagdaar.merge(block, 1, Integer::sum));
        check(nagdaar.getOrDefault("minecraft:stone_bricks", 0) > 1000,
                "Nagdaar precisa manter a muralha medieval monumental");
        check(nagdaar.getOrDefault("minecraft:deepslate_tiles", 0) > 100,
                "Nagdaar precisa dos telhados escuros da cidade baixa");
        check(nagdaar.getOrDefault("minecraft:polished_deepslate", 0) > 0,
                "Nagdaar precisa distinguir o distrito abastado");
        Map<String, Integer> flerin = new HashMap<>();
        Location flerinCapital = terrain.byId.get("flerin");
        FlerinStructures.render(terrain, flerinCapital.x - 360, flerinCapital.z - 300,
                flerinCapital.x + 360, flerinCapital.z + 300,
                (x, y, z, block) -> flerin.merge(block, 1, Integer::sum));
        check(flerin.getOrDefault("minecraft:sandstone_stairs", 0) > 0,
                "A Câmara de Flerin precisa conservar a composição arquitetônica do salão");
        check(flerin.getOrDefault("minecraft:chiseled_sandstone", 0) > 0,
                "A Câmara de Flerin precisa de colunas e relevos esculpidos");
        check(flerin.getOrDefault("minecraft:cobblestone", 0) > 100,
                "Lóros precisa manter vielas estreitas de paralelepípedos");
        check(flerin.getOrDefault("minecraft:mossy_cobblestone", 0) > 20,
                "Lóros precisa da praça antiga com fonte e pedra envelhecida");
        check(flerin.getOrDefault("verden_world:wooden_crate", 0) > 0,
                "As bancas de Flerin devem usar caixotes decorativos");

        Map<String, Integer> rodi = new HashMap<>();
        Location canalCity = terrain.byId.get("rodi");
        boolean[] rodiWaterInsideCanalGrid = {true};
        int[] rodiCanalWaterBlocks = {0};
        RodiStructures.render(terrain, canalCity.x - 190, canalCity.z - 190,
                canalCity.x + 190, canalCity.z + 190,
                (x, y, z, block) -> {
                    rodi.merge(block, 1, Integer::sum);
                    if ("minecraft:water".equals(block)) {
                        rodiCanalWaterBlocks[0]++;
                        boolean vertical = (Math.abs(x - (canalCity.x - 58)) <= 2
                                || Math.abs(x - (canalCity.x + 58)) <= 2)
                                && Math.abs(z - canalCity.z) <= 150;
                        boolean horizontal = (Math.abs(z - (canalCity.z - 58)) <= 2
                                || Math.abs(z - (canalCity.z + 58)) <= 2)
                                && Math.abs(x - canalCity.x) <= 150;
                        rodiWaterInsideCanalGrid[0] &= vertical || horizontal;
                    }
                });
        check(rodi.getOrDefault("minecraft:water", 0) > 0,
                "Rodi precisa de canais urbanos contínuos");
        check(rodiCanalWaterBlocks[0] > 0 && rodiWaterInsideCanalGrid[0],
                "A água de Rodi deve permanecer dentro da malha planejada de canais, sem espalhar-se pelo terreno");
        check(rodi.getOrDefault("minecraft:stone_brick_wall", 0) > 0,
                "Rodi precisa de pontes de pedra atravessando os canais");
        check(rodi.getOrDefault("minecraft:oak_fence", 0) > 0,
                "Rodi precisa de pontes de madeira com proteção lateral");
        check(rodi.getOrDefault("minecraft:potted_poppy", 0) > 0,
                "Rodi precisa de sacadas floridas");
        check(rodi.getOrDefault("minecraft:terracotta", 0)
                        + rodi.getOrDefault("minecraft:orange_terracotta", 0)
                        + rodi.getOrDefault("minecraft:yellow_terracotta", 0) > 0,
                "Rodi precisa de fachadas coloridas");

        Map<String, Integer> portoJord = new HashMap<>();
        Location harbor = terrain.byId.get("porto_jord");
        PortoJordStructures.render(terrain, harbor.x - 190, harbor.z - 190,
                harbor.x + 190, harbor.z + 190,
                (x, y, z, block) -> portoJord.merge(block, 1, Integer::sum));
        check(portoJord.getOrDefault("verden_world:wooden_crate", 0) > 0,
                "O pátio logístico do Porto de Jord deve usar caixotes decorativos");

        Map<String, Integer> noticeBoards = new HashMap<>();
        boolean[] boardOnGround = {true};
        NoticeBoardStructures.render(terrain, -300000, -250000, 300000, 250000,
                (x, y, z, block) -> {
                    noticeBoards.merge(block, 1, Integer::sum);
                    if ("verden_world:notice_board".equals(block))
                        boardOnGround[0] &= y == terrain.sample(x, z).surface + 1;
                });
        check(noticeBoards.getOrDefault("verden_world:notice_board", 0) >= 15,
                "Quadros comunitários devem alcançar pelo menos quinze localidades");
        check(noticeBoards.getOrDefault("verden_world:wooden_crate", 0) >= 15,
                "Quadros comunitários devem receber um caixote de suprimentos");
        check(boardOnGround[0], "quadros comunitários devem ficar apoiados no solo");

        Map<String, Integer> villaes = new HashMap<>();
        Location coastalVillage = terrain.byId.get("villaes");
        VillaesStructures.render(terrain, coastalVillage.x - 160, coastalVillage.z - 160,
                coastalVillage.x + 160, coastalVillage.z + 160,
                (x, y, z, block) -> villaes.merge(block, 1, Integer::sum));
        check(villaes.getOrDefault("minecraft:oak_planks", 0) > 100,
                "Villaes precisa das cabanas e estruturas costeiras");
        Map<String, Integer> hjam = new HashMap<>();
        Location desertVillage = terrain.byId.get("hjam");
        HjamStructures.render(terrain, desertVillage.x - 155, desertVillage.z - 155,
                desertVillage.x + 155, desertVillage.z + 155,
                (x, y, z, block) -> hjam.merge(block, 1, Integer::sum));
        check(hjam.getOrDefault("minecraft:sandstone", 0) > 0,
                "Hjam precisa manter construções simples de tonalidade desértica");
        check(hjam.getOrDefault("minecraft:yellow_wool", 0)
                        + hjam.getOrDefault("minecraft:orange_wool", 0) > 0,
                "Hjam precisa representar o comércio temporário das caravanas");

        Map<String, Integer> hyjnottir = new HashMap<>();
        Location oppressedVillage = terrain.byId.get("hyjnottir");
        HyjnottirStructures.render(terrain, oppressedVillage.x - 145, oppressedVillage.z - 145,
                oppressedVillage.x + 145, oppressedVillage.z + 145,
                (x, y, z, block) -> hyjnottir.merge(block, 1, Integer::sum));
        check(hyjnottir.getOrDefault("minecraft:cobblestone", 0) > 0,
                "Hyjnottir precisa de pedra desgastada nas vias");
        check(hyjnottir.getOrDefault("minecraft:campfire", 0) > 0,
                "Hyjnottir precisa representar a fumaça do ambiente");

        System.out.println("CanonStructureChecks: OK");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
