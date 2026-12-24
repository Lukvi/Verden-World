package io.github.lukvi.verdenworld.core;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

/**
 * Magias do Grimório de Ednar Peer (distintas das habilidades de classe).
 * Nomes e efeitos vêm do verden-mod e da loja do grimório do site; custos de Aura,
 * recargas e preços reduzidos para a economia do Minecraft são adaptações.
 */
public final class GrimoireSpells {
    public static final String BOOK = "Grimório de Ednar Peer";

    public record Spell(String key, String name, String category, String description,
                        int price, int auraCost, int cooldownTicks) {
        public String id() {
            return slug(BOOK) + "." + slug(category) + "." + slug(name);
        }
    }

    public static final List<Spell> ALL = List.of(
            new Spell("pirocinese", "Pirocinese", "Iniciais", "Controle do fogo. Dano: 1d12.", 6, 18, 40),
            new Spell("vento", "Vento", "Iniciais", "Rajada de vento que empurra os inimigos ao redor.", 6, 15, 40),
            new Spell("telecinese", "Telecinese", "Iniciais", "Ergue o alvo no ar.", 6, 15, 40),
            new Spell("gelo", "Gelo", "Iniciais", "Raio de gelo que congela e desacelera.", 6, 18, 50),
            new Spell("hidrocinese", "Hidrocinese", "Iniciais", "Onda de água que empurra, apaga o fogo e permite respirar submerso.", 6, 15, 60),
            new Spell("teletransporte", "Teletransporte", "Iniciais", "Teleporta 3x por hora, até onde a vista alcança.", 10, 25, 24000),
            new Spell("geocinese", "Geocinese", "Médios", "Ergue uma muralha de pedra por 30 segundos.", 8, 22, 100),
            new Spell("defesa", "Defesa Nível 1", "Médios", "Barreira azul. Resiste a 10 golpes.", 8, 30, 600),
            new Spell("areia", "Controlador da Areia", "Médios", "Tempestade de areia que cega e fere quem está perto.", 10, 25, 100),
            new Spell("nevoa", "Névoa Carmesim", "Médios", "Esconde o conjurador e enfraquece os inimigos próximos.", 12, 28, 200),
            new Spell("hipnose", "Hipnose", "Médios", "Controla o alvo por 5 turnos (30 segundos): ele não consegue atacar.", 14, 30, 700),
            new Spell("invisibilidade", "Invisibilidade", "Médios", "Fica invisível por até 5 minutos, usos ilimitados.", 16, 30, 20),
            new Spell("luz", "Magia da Luz", "Avançados", "Cega e revela os inimigos e cura um pouco o conjurador.", 16, 30, 120),
            new Spell("metamorfose", "Metamorfose Felina", "Avançados", "À noite: forma felina, veloz, enxerga no escuro e cai sem se ferir.", 18, 30, 600),
            new Spell("aura_explosiva", "Aura Explosiva", "Avançados", "O alvo vira uma bomba viva; o conjurador sofre um pouco.", 20, 40, 160),
            new Spell("pragas", "Senhor das Pragas", "Avançados", "Peste que envenena e enfraquece os inimigos ao redor.", 20, 35, 200),
            new Spell("crono", "Cronocinese da Matéria", "Avançados", "O tempo praticamente para ao redor do conjurador.", 24, 50, 400),
            new Spell("cura", "Cura", "Avançados", "Cura HP e doenças não terminais.", 24, 45, 600),
            new Spell("magia_negra", "Magia Negra", "Proibidas", "Exige o Amuleto da Triquetra. Grande poder ao custo de vida.", 24, 40, 200),
            new Spell("thuum", "Thu'um", "Avançados", "Fogo do Fôlego dos Dragões. Requer um coração de dragão.", 0, 60, 300));

    private GrimoireSpells() { }

    public static Spell byId(String id) {
        for (Spell spell : ALL) if (spell.id().equals(id)) return spell;
        return null;
    }

    private static String slug(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_|_$", "");
    }
}
