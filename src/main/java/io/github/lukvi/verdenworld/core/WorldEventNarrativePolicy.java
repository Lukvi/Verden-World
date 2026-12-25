package io.github.lukvi.verdenworld.core;

import java.util.List;
import java.util.Objects;

/**
 * Pequenos relatos de acontecimentos cotidianos usados pelo gerador regional.
 * São texto de ambientação de gameplay, não afirmações sobre o cânone nem
 * garantias de que uma atividade física foi simulada no mundo.
 */
public final class WorldEventNarrativePolicy {
    public record Narrative(String title, String description) {
        public Narrative {
            if (title == null || title.isBlank()) throw new IllegalArgumentException("Título obrigatório");
            if (description == null || description.isBlank()) throw new IllegalArgumentException("Descrição obrigatória");
        }
    }

    private WorldEventNarrativePolicy() { }

    public static Narrative variant(WorldEvent.Category category, int variant) {
        Objects.requireNonNull(category, "category");
        if (variant < 0 || variant >= 3) throw new IllegalArgumentException("Variação fora do intervalo: " + variant);
        List<Narrative> choices = switch (category) {
            case COMMUNITY -> List.of(
                    new Narrative("Mutirão entre moradores", "Moradores combinaram de reparar cercas, caminhos e espaços compartilhados."),
                    new Narrative("Preparativos para uma celebração", "Famílias e artesãos organizam pequenos preparativos para um encontro comunitário."),
                    new Narrative("Pedido de ajuda local", "Um grupo de moradores procura voluntários para concluir uma tarefa coletiva."));
            case TRADE -> List.of(
                    new Narrative("Caravana de abastecimento", "Mercadores chegaram com provisões e procuram compradores para parte da carga."),
                    new Narrative("Feira de produtores", "Pequenos produtores reuniram mercadorias para negociar e trocar excedentes."),
                    new Narrative("Estoque em reorganização", "Lojistas estão revendo seus estoques depois de mudanças no movimento comercial."));
            case TRAVEL -> List.of(
                    new Narrative("Pouso de viajantes", "Viajantes descansam na região antes de retomar a estrada."),
                    new Narrative("Carroças na estrada", "Carroças carregadas cruzam a região e movimentam as hospedarias locais."),
                    new Narrative("Procura por guias", "Visitantes procuram moradores que conheçam bem os caminhos da região."));
            case DISCOVERY -> List.of(
                    new Narrative("Relato de trilha pouco conhecida", "Exploradores comentam sobre um caminho secundário que merece ser observado."),
                    new Narrative("Curiosidade encontrada na região", "Um achado cotidiano despertou a curiosidade de moradores e viajantes."),
                    new Narrative("Rumores sobre um marco antigo", "Circulam relatos não confirmados sobre um marco antigo nas redondezas."));
            case WORLD_NOTICE -> List.of(
                    new Narrative("Aviso comunitário", "Um aviso local está sendo compartilhado entre moradores."),
                    new Narrative("Comunicado regional", "Uma informação de interesse local chegou aos pontos de encontro da região."),
                    new Narrative("Nota dos moradores", "Moradores estão repassando uma nota sobre assuntos da comunidade."));
            case WEATHER -> throw new IllegalArgumentException("Eventos climáticos exigem dados próprios e não são gerados por esta política");
        };
        return choices.get(variant);
    }
}
