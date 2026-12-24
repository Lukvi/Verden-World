package io.github.lukvi.verdenworld.compat;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

import java.util.List;
import java.util.Optional;

/**
 * Registro central das integrações externas conhecidas pelo Verden.
 *
 * Presença de um mod nunca implica compatibilidade automática: cada entrada
 * declara o nível real de integração implementado no código do Verden.
 */
public final class IntegrationRegistry {
    public enum Level {
        ADAPTER("adaptador dedicado"),
        COORDINATION("coordenação/configuração"),
        DETECTION_ONLY("somente detecção"),
        LIBRARY("biblioteca/dependência");

        private final String label;
        Level(String label) { this.label = label; }
    }

    private record Entry(String modId, String domain, Level level, String detail) { }

    private static final List<Entry> ENTRIES = List.of(
            new Entry("handcrafted", "Mobiliário e vida social", Level.ADAPTER,
                    "assentos usados pela rotina dos residentes"),
            new Entry("another_furniture", "Mobiliário e vida social", Level.ADAPTER,
                    "assentos usados pela rotina dos residentes"),
            new Entry("immersive_furniture", "Mobiliário e vida social", Level.ADAPTER,
                    "assentos e offsets de móveis usados pela rotina dos residentes"),
            new Entry("mcw-furniture", "Mobiliário e construção", Level.DETECTION_ONLY,
                    "mobiliário disponível; sem adaptador de interação próprio"),
            new Entry("mcw-doors", "Mobiliário e construção", Level.DETECTION_ONLY,
                    "portas disponíveis; sem regras próprias de integração"),
            new Entry("mcw-bridges", "Construção e transporte", Level.DETECTION_ONLY,
                    "pontes disponíveis; sem roteamento automático"),
            new Entry("countryroads", "Estradas e worldgen", Level.COORDINATION,
                    "perfil recomendado para estradas de assentamentos externos"),
            new Entry("roadweaver", "Estradas e worldgen", Level.COORDINATION,
                    "desativar geração automática no perfil conjunto com Country Roads"),
            new Entry("terralith", "Terreno e biomas", Level.DETECTION_ONLY,
                    "não substitui nem amplia automaticamente o BiomeSource de Verden"),
            new Entry("biomesoplenty", "Terreno e biomas", Level.DETECTION_ONLY,
                    "requer GlitchCore e TerraBlender; perfil de biomas ainda não conectado"),
            new Entry("terrablender", "Terreno e biomas", Level.DETECTION_ONLY,
                    "biblioteca presente não significa integração regional implementada"),
            new Entry("dynamictrees", "Vegetação", Level.DETECTION_ONLY,
                    "espécies e substratos ainda precisam de mapeamento regional"),
            new Entry("sereneseasons", "Clima e calendário", Level.DETECTION_ONLY,
                    "sem sincronização com o calendário de Verden"),
            new Entry("naturalist", "Fauna", Level.DETECTION_ONLY,
                    "sem distribuição regional e limite populacional compartilhado"),
            new Entry("moanimals", "Fauna", Level.DETECTION_ONLY,
                    "sem distribuição regional e limite populacional compartilhado"),
            new Entry("rpg-dialogue", "NPCs e tarefas", Level.DETECTION_ONLY,
                    "sem ponte de diálogos; preservar interações dos residentes"),
            new Entry("rpg-villagers", "NPCs e tarefas", Level.DETECTION_ONLY,
                    "sem ponte de NPCs; não aplicar bindings genéricos a aldeões"),
            new Entry("rpg-errands", "NPCs e tarefas", Level.DETECTION_ONLY,
                    "sem ponte de tarefas para residentes canônicos"),
            new Entry("spell-engine", "Combate e magia", Level.DETECTION_ONLY,
                    "sistema externo detectável; sem balanceamento conjunto"),
            new Entry("spell-power", "Combate e magia", Level.DETECTION_ONLY,
                    "sistema externo detectável; sem balanceamento conjunto"),
            new Entry("bettercombat", "Combate e animação", Level.DETECTION_ONLY,
                    "sem perfil de animações e atributos coordenado"),
            new Entry("journeymap", "Mapa e exploração", Level.DETECTION_ONLY,
                    "compatível como ferramenta externa; sem camada de dados própria"),
            new Entry("glitchcore", "Bibliotecas", Level.LIBRARY,
                    "dependência exigida por Biomes O' Plenty e Serene Seasons"),
            new Entry("kyaniteportals", "Bibliotecas", Level.LIBRARY,
                    "dependência exigida por Deeper and Darker"),
            new Entry("geckolib", "Bibliotecas", Level.LIBRARY,
                    "dependência do ator cinematográfico do Verden")
    );

    private IntegrationRegistry() { }

    public static void report() {
        int active = 0;
        int adapted = 0;
        int coordinated = 0;
        int detectionOnly = 0;
        int libraries = 0;

        VerdenWorldMod.LOG.info("=== Registro de integrações do Verden-World ===");
        for (Entry entry : ENTRIES) {
            Optional<ModContainer> container = FabricLoader.getInstance().getModContainer(entry.modId());
            if (container.isEmpty()) continue;

            active++;
            switch (entry.level()) {
                case ADAPTER -> adapted++;
                case COORDINATION -> coordinated++;
                case DETECTION_ONLY -> detectionOnly++;
                case LIBRARY -> libraries++;
            }
            String version = container.get().getMetadata().getVersion().getFriendlyString();
            VerdenWorldMod.LOG.info("[{}] {} {} v{} — {}",
                    entry.level().label, entry.domain(), entry.modId(), version, entry.detail());
        }

        VerdenWorldMod.LOG.info(
                "Resumo das integrações: {} mods reconhecidos; {} com adaptador; "
                        + "{} coordenados por perfil; {} apenas detectados; {} bibliotecas.",
                active, adapted, coordinated, detectionOnly, libraries);
        VerdenWorldMod.LOG.info(
                "Importante: adaptador registrado indica código de ponte existente, não validação "
                        + "in-game da API ou do comportamento do mod parceiro.");
    }
}
