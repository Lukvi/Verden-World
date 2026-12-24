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
    private static final List<String> PERFORMANCE = List.of(
            "lithium", "ferritecore", "modernfix", "sodium",
            "immediatelyfast", "entityculling"
    );
    private static final List<String> WORLDGEN = List.of(
            "t_and_t", "mvs", "roadweaver", "countryroads", "structory"
    );
    private static final List<String> WORLDGEN_LIBRARIES = List.of(
            "cristellib", "cloth-config"
    );

    private CompanionModService() { }

    public static void reportEnvironment() {
        report("Móveis obrigatórios", FURNITURE);
        report("Jogabilidade complementar", GAMEPLAY);
        report("Agricultura e culinária", AGRICULTURE_AND_COOKING);
        report("Otimização complementar", PERFORMANCE);
        report("Bibliotecas opcionais", List.of("architectury", "creativecore"));
        report("Mods complementares de geração", WORLDGEN);
        report("Bibliotecas de geração", WORLDGEN_LIBRARIES);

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
