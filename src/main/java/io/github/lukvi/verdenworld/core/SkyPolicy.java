package io.github.lukvi.verdenworld.core;

import io.github.lukvi.verdenworld.core.PlayerProgress.Skill;

import java.util.List;
import java.util.Set;

/**
 * O Céu de Verden: cinco constelações alimentadas pelas habilidades que o jogador pratica. Cada uma tem três
 * estrelas, acesas de baixo para cima. As constelações são invenção do mod; os livros só falam delas de passagem.
 */
public final class SkyPolicy {
    private SkyPolicy() { }

    /** Nível somado que cada degrau pede da constelação. */
    public static final int[] REQUIRED = {1, 4, 8};

    public record Star(String id, String name, String effect) { }

    public enum Sign {
        GUERREIRO("O Guerreiro", "Combate e Defesa", 0xFFE8806C, List.of(Skill.COMBAT, Skill.DEFENSE), List.of(
                new Star("braco", "Braço Firme", "+2 de dano em todo golpe."),
                new Star("couraca", "Couraça", "+4 de armadura, mesmo sem vestir nada."),
                new Star("folego", "Fôlego de Batalha", "Cada monstro abatido devolve vida."))),
        ANDARILHO("O Andarilho", "Exploração e Coleta", 0xFF8FD0A0, List.of(Skill.EXPLORATION, Skill.FORAGING), List.of(
                new Star("passo", "Passo Leve", "Anda e corre 8% mais rápido."),
                new Star("gato", "Pés de Gato", "Cai 3 blocos a mais sem se machucar."),
                new Star("coruja", "Olhos de Coruja", "Enxerga no escuro durante a noite."))),
        FORJA("A Forja", "Mineração, Lenha e Ofício", 0xFFE8B45C,
                List.of(Skill.MINING, Skill.WOODCUTTING, Skill.CRAFTING), List.of(
                new Star("punho", "Punho de Ferreiro", "Quebra blocos 25% mais depressa."),
                new Star("alcance", "Braço Comprido", "Alcança um bloco mais longe."),
                new Star("veio", "Veio Rico", "Minério às vezes vem em dobro."))),
        MESA("A Mesa Posta", "Lavoura, Cozinha e Pesca", 0xFFC9D86A,
                List.of(Skill.FARMING, Skill.COOKING, Skill.FISHING), List.of(
                new Star("verde", "Mão Verde", "Colheita madura às vezes vem em dobro."),
                new Star("anzol", "Anzol de Prata", "Mais sorte na pesca e nos achados."),
                new Star("fartura", "Fartura", "+4 de vida máxima."))),
        LANTERNA("A Lanterna", "Convívio e Bichos", 0xFF9CB8F0, List.of(Skill.SOCIAL, Skill.ANIMAL_CARE), List.of(
                new Star("labia", "Boa Lábia", "Ofícios e guildas pagam 10% a mais."),
                new Star("sorte", "Estrela da Sorte", "Monstros às vezes deixam um Monter."),
                new Star("amparo", "Amparo", "Perto da morte, a vida volta. De tempos em tempos.")));

        public final String title, feeds;
        public final int color;
        public final List<Skill> skills;
        public final List<Star> stars;

        Sign(String title, String feeds, int color, List<Skill> skills, List<Star> stars) {
            this.title = title;
            this.feeds = feeds;
            this.color = color;
            this.skills = skills;
            this.stars = stars;
        }

        /** Soma dos níveis das habilidades que alimentam a constelação. */
        public int level(PlayerProgress progress) {
            return skills.stream().mapToInt(skill -> progress.skill(skill).level()).sum();
        }
    }

    public enum State { LIT, READY, NO_POINT, LOCKED }

    /** Uma de entrada e mais uma a cada dois níveis de habilidade. */
    public static int points(int totalLevels, int lit) {
        return Math.max(0, 1 + totalLevels / 2 - lit);
    }

    public static State state(Sign sign, int tier, int level, Set<String> lit, int points) {
        if (lit.contains(sign.stars.get(tier).id())) return State.LIT;
        if (level < REQUIRED[tier] || tier > 0 && !lit.contains(sign.stars.get(tier - 1).id())) return State.LOCKED;
        return points > 0 ? State.READY : State.NO_POINT;
    }
}
