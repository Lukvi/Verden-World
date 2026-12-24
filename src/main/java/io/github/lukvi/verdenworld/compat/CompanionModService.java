package io.github.lukvi.verdenworld.compat;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.fabricmc.loader.api.FabricLoader;

import java.util.List;

/**
 * Detecta mods complementares sem acoplar o núcleo do Verden às APIs deles.
 * A presença de um mod não significa que a integração de gameplay esteja concluída.
 */
public final class CompanionModService {
    private static final List<String> FURNITURE = List.of(
            "handcrafted", "another_furniture", "immersive_furniture"
    );
    private static final List<String> GAMEPLAY = List.of(
            "sitoneverything", "farm_and_charm", "comforts", "ambientsounds"
    );
    private static final List<String> AGRICULTURE_AND_COOKING = List.of(
            "farmersdelight"
    );
    private static final List<String> SOCIAL_AND_QUESTS = List.of(
            "rpg_dialogue", "rpg_villagers", "rpg_errands"
    );
    private static final List<String> WILDLIFE = List.of(
            "naturalist", "moanimals"
    );
    private static final List<String> PERFORMANCE = List.of(
            "lithium", "ferritecore", "modernfix", "sodium",
            "immediatelyfast", "entityculling"
    );
    private static final List<String> WORLDGEN = List.of(
            "t_and_t", "mvs", "roadweaver", "countryroads", "structory",
            "mostructures", "betterdungeons"
    );
    private static final List<String> COMPANION_LIBRARIES = List.of(
            "architectury", "creativecore", "cristellib", "cloth-config",
            "omegaconfig", "resourcefullib", "yungsapi"
    );

    private CompanionModService() { }

    public static void reportEnvironment() {
        report("Móveis obrigatórios", FURNITURE);
        report("Jogabilidade complementar", GAMEPLAY);
        report("Agricultura e culinária", AGRICULTURE_AND_COOKING);
        report("NPCs, diálogos e tarefas", SOCIAL_AND_QUESTS);
        report("Fauna complementar", WILDLIFE);
        report("Otimização complementar", PERFORMANCE);
        report("Mods complementares de geração", WORLDGEN);
        report("Bibliotecas complementares", COMPANION_LIBRARIES);

        if (isLoaded("rpg_dialogue") || isLoaded("rpg_villagers") || isLoaded("rpg_errands")) {
            VerdenWorldMod.LOG.warn(
                    "Ecossistema RPG Dialogue/Villagers/Errands detectado. Os residentes de Verden "
                    + "herdam a entidade VillagerEntity e já tratam hospedagem, ajuda e conversas "
                    + "próprias no clique direito. Um binding genérico para minecraft:villager pode "
                    + "capturar interações vanilla e de Verden; não registre esse binding. A ponte "
                    + "com residentes exige binding específico e preservação da ordem das interações."
            );
        }
        if (isLoaded("naturalist") || isLoaded("moanimals")) {
            VerdenWorldMod.LOG.warn(
                    "Mod de fauna complementar detectado junto à população de vida selvagem de Verden. "
                    + "Ajuste biomas, pesos e limites de spawn em mundo descartável para evitar "
                    + "superpopulação e competição por entidades."
            );
        }
        if (isLoaded("t_and_t")) {
            VerdenWorldMod.LOG.warn(
                    "Towns and Towers detectado. Suas estruturas são mantidas pelo mod original; "
                    + "a compatibilidade de posicionamento com localidades canônicas de Verden "
                    + "ainda não foi validada. Use um mundo descartável para testes."
            );
        }
        if (isLoaded("mvs")) {
            VerdenWorldMod.LOG.warn(
                    "Moog's Voyager Structures detectado. A geração adicional pode ocupar áreas "
                    + "planejadas de Verden; mantenha-o apenas em perfil/mundo de teste até validar."
            );
        }
        if (isLoaded("structory")) {
            VerdenWorldMod.LOG.warn(
                    "Structory detectado. Suas estruturas permanecem sob controle do mod original; "
                    + "o posicionamento em relação às localidades de Verden ainda precisa ser validado "
                    + "em um mundo descartável."
            );
        }
        if (isLoaded("mostructures") || isLoaded("betterdungeons")) {
            VerdenWorldMod.LOG.warn(
                    "Expansão de estruturas/masmorras detectada. Verifique densidade, sobreposição "
                    + "com MVS, Structory, Towns and Towers e estruturas próprias de Verden; "
                    + "aprove somente após testes em mundos descartáveis."
            );
        }
        if (isLoaded("roadweaver") || isLoaded("countryroads")) {
            VerdenWorldMod.LOG.warn(
                    "Gerador externo de estradas detectado junto à malha viária própria de Verden. "
                    + "A integração precisa de um perfil que desative a rede própria antes de ativar "
                    + "as estradas externas; não combine as duas gerações no mundo principal."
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
