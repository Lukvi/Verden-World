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
    private static final List<String> PERFORMANCE = List.of(
            "lithium", "ferritecore", "modernfix", "sodium",
            "immediatelyfast", "entityculling"
    );

    private CompanionModService() { }

    public static void reportEnvironment() {
        report("Móveis obrigatórios", FURNITURE);
        report("Jogabilidade complementar", GAMEPLAY);
        report("Otimização complementar", PERFORMANCE);
        report("Bibliotecas opcionais", List.of("architectury", "creativecore"));
    }

    private static void report(String category, List<String> modIds) {
        List<String> loaded = modIds.stream()
                .filter(FabricLoader.getInstance()::isModLoaded)
                .toList();
        List<String> missing = modIds.stream()
                .filter(id -> !FabricLoader.getInstance().isModLoaded(id))
                .toList();

        VerdenWorldMod.LOG.info("{} carregados: {}", category,
                loaded.isEmpty() ? "nenhum" : String.join(", ", loaded));
        if (!missing.isEmpty()) {
            VerdenWorldMod.LOG.info("{} não instalados: {}", category, String.join(", ", missing));
        }
    }
}
