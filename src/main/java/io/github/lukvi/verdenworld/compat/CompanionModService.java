package io.github.lukvi.verdenworld.compat;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.fabricmc.loader.api.FabricLoader;

import java.util.List;

/**
 * Inventaria o ecossistema instalado sem acoplar o núcleo do Verden às APIs
 * de terceiros. Detecção nunca é tratada como prova de compatibilidade.
 */
public final class CompanionModService {
    private static final List<String> FURNITURE = List.of(
            "handcrafted", "another_furniture", "immersive_furniture",
            "mcwfurnitures", "mcwdoors", "mcwbridges", "amendments"
    );
    private static final List<String> DAILY_LIFE = List.of(
            "carryon", "rightclickharvest", "supplementaries", "village_taverns",
            "beachparty", "farmersdelight", "rpg_villagers", "rpg_errands"
    );
    private static final List<String> SOCIAL_AND_QUESTS = List.of(
            "rpg_dialogue", "rpg_villagers", "rpg_errands"
    );
    private static final List<String> WILDLIFE = List.of(
            "naturalist", "moanimals"
    );
    private static final List<String> WORLDGEN_STRUCTURES = List.of(
            "t_and_t", "mvs", "roadweaver", "structory",
            "mostructures", "betterdungeons", "mr_dungeons_andtaverns"
    );
    private static final List<String> TERRAIN_AND_CLIMATE = List.of(
            "terralith", "biomesoplenty", "dynamictrees", "sereneseasons"
    );
    private static final List<String> RPG_COMBAT = List.of(
            "archers", "armory_rpgs", "arsenal", "paladins", "rogues",
            "wizards", "runes", "relics_rpgs", "skill_tree_rpgs",
            "spell_engine", "spell_power", "bettercombat", "combat_roll",
            "critical_strike", "puffish_skills"
    );
    private static final List<String> ATMOSPHERE = List.of(
            "ambientsounds", "sound_physics_remastered", "enhancedvisuals",
            "subtle_effects", "particlerain", "fallingleaves", "sounds",
            "immersive_melodies"
    );
    private static final List<String> MAP_AND_TRAVEL = List.of(
            "journeymap", "immersive_aircraft"
    );
    private static final List<String> PERFORMANCE = List.of(
            "lithium", "ferritecore", "modernfix", "sodium",
            "immediatelyfast", "entityculling", "notenoughcrashes"
    );
    private static final List<String> COMPANION_LIBRARIES = List.of(
            "architectury", "creativecore", "cristellib", "cloth-config",
            "omegaconfig", "resourcefullib", "yungsapi", "moonlight",
            "lithostitched", "fzzy_config", "puzzleslib", "forgeconfigapiport",
            "jamlib", "owo", "mru", "structure_pool_api", "armor_model_api",
            "playeranimator", "ranged_weapon_api", "shield_api", "bundleapi",
            "cardinal-components", "commonnetworking", "kyaniteportals",
            "glitchcore", "terrablender"
    );

    private CompanionModService() { }

    public static void reportEnvironment() {
        IntegrationRegistry.report();
        report("Mobiliário e construção", FURNITURE);
        report("Vida cotidiana e atividades", DAILY_LIFE);
        report("NPCs, diálogos e tarefas", SOCIAL_AND_QUESTS);
        report("Fauna complementar", WILDLIFE);
        report("Estruturas e estradas externas", WORLDGEN_STRUCTURES);
        report("Terreno, árvores e clima", TERRAIN_AND_CLIMATE);
        report("Combate, magia e progressão opcional", RPG_COMBAT);
        report("Atmosfera, áudio e efeitos", ATMOSPHERE);
        report("Mapa e transporte", MAP_AND_TRAVEL);
        report("Otimização e diagnóstico", PERFORMANCE);
        report("Bibliotecas complementares", COMPANION_LIBRARIES);

        if (isLoaded("rpg_dialogue") || isLoaded("rpg_villagers") || isLoaded("rpg_errands")) {
            VerdenWorldMod.LOG.warn(
                    "RPG Dialogue/Villagers/Errands detectado. Residentes canônicos de Verden "
                    + "herdam VillagerEntity e possuem interações próprias. Não registre binding "
                    + "genérico para minecraft:villager; uma ponte futura deve selecionar entidades "
                    + "explicitamente e preservar a precedência das interações existentes."
            );
        }
        if (isLoaded("naturalist") || isLoaded("moanimals")) {
            VerdenWorldMod.LOG.warn(
                    "Fauna complementar detectada. As espécies externas devem ser distribuídas "
                    + "por bioma e região com limites compartilhados; a presença do mod não valida "
                    + "densidade, competição por spawn ou coerência ecológica."
            );
        }
        if (isLoaded("terrablender")) {
            VerdenWorldMod.LOG.warn(
                    "TerraBlender detectado como biblioteca de integração de biomas. O BiomeSource "
                    + "autoral de Verden ainda não possui uma ponte regional TerraBlender; a presença "
                    + "da biblioteca não significa que biomas externos serão inseridos no continente."
            );
        }
        if (isLoaded("terralith") && isLoaded("biomesoplenty")) {
            VerdenWorldMod.LOG.warn(
                    "Terralith e Biomes O' Plenty estão ativos juntos. Ambos alteram a composição "
                    + "de biomas; validar fonte de biomas, clima, tags e distribuição em mundo novo "
                    + "descartável antes de escolher um perfil combinado."
            );
        }
        if (isLoaded("dynamictrees") && (isLoaded("terralith") || isLoaded("biomesoplenty"))) {
            VerdenWorldMod.LOG.warn(
                    "Dynamic Trees junto a biomas externos requer validação das espécies e dos "
                    + "substratos por região. Não substituir automaticamente a vegetação autoral "
                    + "de Verden sem conferir a identidade de cada paisagem."
            );
        }
        if (isLoaded("sereneseasons")) {
            VerdenWorldMod.LOG.warn(
                    "Serene Seasons detectado. A sazonalidade deve complementar o calendário e "
                    + "o clima de Verden; sincronização de estações e efeitos regionais ainda não "
                    + "estão implementados."
            );
        }
        if (isLoaded("t_and_t") || isLoaded("mvs") || isLoaded("structory")
                || isLoaded("mostructures") || isLoaded("betterdungeons")
                || isLoaded("mr_dungeons_andtaverns")) {
            VerdenWorldMod.LOG.warn(
                    "Geradores externos de estruturas detectados. Preservar os JARs originais; "
                    + "densidade, biomas elegíveis, distância entre estruturas e exclusão das "
                    + "58 localidades de Verden precisam de validação em mundos descartáveis."
            );
        }
        if (isLoaded("countryroads")) {
            VerdenWorldMod.LOG.warn(
                    "Country Roads não faz parte do perfil do Verden: gera estradas aleatórias que "
                    + "atravessam construções do mapa. Remova o JAR antes de criar um mundo."
            );
        }
        if (isLoaded("roadweaver")) {
            VerdenWorldMod.LOG.warn(
                    "RoadWeaver detectado. Use config/roadweaver/roadweaver.json, que desliga a previsão "
                    + "automática; a malha entre cidades é a do próprio Verden."
            );
        }
        if (isLoaded("archers") || isLoaded("armory_rpgs") || isLoaded("arsenal")
                || isLoaded("paladins") || isLoaded("rogues") || isLoaded("wizards")) {
            VerdenWorldMod.LOG.info(
                    "Classes e equipamentos RPG externos detectados. Tratá-los como opções de "
                    + "jogabilidade do jogador, não como prova de ordens, povos, religiões ou "
                    + "tradições canônicas de Verden."
            );
        }
    }

    private static boolean isLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    private static void report(String category, List<String> modIds) {
        List<String> loaded = modIds.stream().filter(CompanionModService::isLoaded).toList();
        List<String> missing = modIds.stream().filter(id -> !isLoaded(id)).toList();

        VerdenWorldMod.LOG.info("{} carregados: {}", category,
                loaded.isEmpty() ? "nenhum" : String.join(", ", loaded));
        if (!missing.isEmpty()) {
            VerdenWorldMod.LOG.info("{} não instalados: {}", category, String.join(", ", missing));
        }
    }
}
