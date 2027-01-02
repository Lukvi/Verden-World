package io.github.lukvi.verdenworld.core;

import io.github.lukvi.verdenworld.core.CareerPolicy.Kind;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * As guildas: quatro capítulos cada, um dilema no terceiro e um chefe no fim. Personagens e
 * histórias são criação do jogo, não cânone dos livros.
 */
public final class GuildPolicy {
    private GuildPolicy() { }

    /** Alvo especial de caça: o chefe do último capítulo. */
    public static final String BOSS = "chefe";
    public static final int CHAPTERS = 4, DILEMMA = 2, CLOSED_AT = -2;

    public enum Guild {
        CACADORES("Caçadores de Recompensa", "Ysolde Brenn", "Mestra de caça", 0xFF9CC98A,
                "Cada cabeça tem um preço. Aqui ninguém pergunta de onde você veio, só o que você traz.",
                "Quando você derruba um monstro, às vezes sobra um Monter."),
        MERCADORES("Liga dos Mercadores", "Baltazar Queiroga", "Contador da Liga", 0xFFE8B45C,
                "Um reino anda sobre rodas e balanças. Quem cuida das duas nunca passa fome.",
                "Seus ofícios passam a pagar 20% a mais."),
        VIGIAS("Vigias da Estrada", "Rurik Avelar", "Capitão dos Vigias", 0xFFB9B4E8,
                "Não temos brasão nem castelo. Temos a estrada, e gente que precisa atravessá-la.",
                "Derrubar um monstro devolve um coração.");

        public final String title, master, role, creed, perk;
        public final int color;

        Guild(String title, String master, String role, int color, String creed, String perk) {
            this.title = title;
            this.master = master;
            this.role = role;
            this.color = color;
            this.creed = creed;
            this.perk = perk;
        }
    }

    public static Guild guild(String name) {
        for (Guild guild : Guild.values()) if (guild.name().equals(name)) return guild;
        return null;
    }

    /** @param target item, presa ou {@link #BOSS}; vazio para visitas, que o jogo distribui pela cidade */
    public record Goal(Kind kind, String target, int amount) { }

    /**
     * @param label  o botão que aceita este caminho
     * @param favor  guilda que passa a gostar mais do jogador, ou null
     * @param grudge guilda que passa a gostar menos, ou null
     */
    public record Path(String label, List<Goal> goals, int reward, Guild favor, Guild grudge, String outro) { }

    /** Um capítulo tem um caminho só; o do dilema tem dois. */
    public record Chapter(String title, String intro, List<Path> paths) { }

    private static Goal visit(int amount) {
        return new Goal(Kind.VISIT, "", amount);
    }

    private static Goal bring(String item, int amount) {
        return new Goal(Kind.BRING, item, amount);
    }

    private static Goal hunt(String prey, int amount) {
        return new Goal(Kind.HUNT, prey, amount);
    }

    private static Chapter one(String title, String intro, int reward, String outro, Goal... goals) {
        return new Chapter(title, intro, List.of(new Path("Aceito", List.of(goals), reward, null, null, outro)));
    }

    private static final Map<Guild, List<Chapter>> STORIES = Map.of(
            Guild.CACADORES, List.of(
                    one("Prova de sangue",
                            "Histórias qualquer um conta. Saia pelos campos e volte depois de derrubar quatro bichos.",
                            15, "Voltou inteiro. Já é mais do que metade dos que saem por aquela porta.",
                            hunt(CareerPolicy.MONSTER, 4)),
                    one("O rastro",
                            "Alguma coisa grande anda rondando. Pergunte pelos balcões quem viu, e me traga ossos do que ela deixou.",
                            20, "Esses ossos foram roídos. Não é bando: é uma ninhada, e há uma mãe.",
                            visit(2), bring("minecraft:bone", 3)),
                    new Chapter("O preço da pele",
                            "Um couro raro apareceu no rastro. A Liga paga caro por ele. Os Vigias querem vê-lo para avisar as vilas. Você escolhe.",
                            List.of(new Path("Vender à Liga", List.of(bring("minecraft:leather", 2), visit(1)), 45,
                                            Guild.MERCADORES, Guild.VIGIAS,
                                            "Bom preço. Os Vigias vão saber que você preferiu a bolsa."),
                                    new Path("Avisar os Vigias", List.of(visit(3)), 20, Guild.VIGIAS,
                                            Guild.MERCADORES, "As vilas trancaram as portas a tempo. A Liga não gostou."))),
                    one("A fera-mãe",
                            "Achamos o ninho, fora dos muros. Vá armado. Se ela viver, o resto volta.",
                            60, "Acabou. A partir de hoje, quando falarem de caça, vão falar de você.",
                            hunt(BOSS, 1))),
            Guild.MERCADORES, List.of(
                    one("Peso justo",
                            "Começamos pequeno. Três pães, frescos, para a caravana que sai amanhã.",
                            18, "Peso certo e no prazo. Você tem futuro em contas.",
                            bring("minecraft:bread", 3)),
                    one("Rota segura",
                            "Antes de mandar carga, quero saber quem ainda está de portas abertas. Visite três balcões.",
                            22, "Três casas de pé. A rota está viva, e agora é sua também.",
                            visit(3)),
                    new Chapter("Carga sem nota",
                            "Chegou um caixote sem selo e com muito dinheiro em cima. Posso fingir que não vi. Ou você leva aos Vigias.",
                            List.of(new Path("Entregar calado", List.of(visit(1)), 50, Guild.CACADORES, Guild.VIGIAS,
                                            "Ninguém viu nada. Nem eu, nem você."),
                                    new Path("Denunciar", List.of(visit(1)), 20, Guild.VIGIAS, Guild.CACADORES,
                                            "Honesto. Perdemos dinheiro, ganhamos nome."))),
                    one("O salteador",
                            "O dono do caixote não ficou contente. Está esperando nossa carga na saída da cidade. Resolva.",
                            60, "A estrada é nossa de novo. A Liga não esquece quem paga dívida dela.",
                            hunt(BOSS, 1))),
            Guild.VIGIAS, List.of(
                    one("Primeira ronda",
                            "Ande a cidade. Três portas. Quero que conheçam sua cara antes de precisarem dela.",
                            15, "Já perguntaram quem é o novato. Isso é bom.",
                            visit(3)),
                    one("Noite adentro",
                            "Os bichos chegam perto quando escurece. Fora dos muros, derrube cinco.",
                            24, "Cinco a menos na estrada. Alguém chegou em casa por sua causa.",
                            hunt(CareerPolicy.MONSTER, 5)),
                    new Chapter("O rapaz do pão",
                            "Pegamos um rapaz roubando comida para os irmãos. A lei manda entregar. O que você faria?",
                            List.of(new Path("Soltar e ajudar", List.of(bring("minecraft:bread", 3)), 15,
                                            Guild.CACADORES, Guild.MERCADORES,
                                            "Os pequenos comeram. O padeiro vai reclamar; que reclame."),
                                    new Path("Entregar à justiça", List.of(visit(1)), 35, Guild.MERCADORES,
                                            Guild.CACADORES, "Foi feito como manda. Durma com isso, se conseguir."))),
                    one("O cerco",
                            "Um carniceiro juntou coragem e está fechando a saída. É agora que se vê quem é Vigia.",
                            60, "A estrada abriu. De hoje em diante, você não é novato de ninguém.",
                            hunt(BOSS, 1))));

    public static Chapter chapter(Guild guild, int index) {
        return STORIES.get(guild).get(index);
    }

    public static String bossName(Guild guild) {
        return switch (guild) {
            case CACADORES -> "A Fera-Mãe";
            case MERCADORES -> "O Salteador";
            case VIGIAS -> "O Carniceiro";
        };
    }

    /** Como a guilda recebe quem chega. */
    public static String greeting(int reputation) {
        if (reputation >= 1) return "Falaram bem de você por aqui. ";
        if (reputation <= -1) return "Ouvi coisas sobre você que não me agradaram. ";
        return "";
    }

    /** Dá para pegar capítulo desta guilda: sem guilda, ou já nela e entre um capítulo e outro. */
    public static boolean free(String current, boolean busy, Guild guild) {
        return current.isEmpty() || current.equals(guild.name()) && !busy;
    }

    public static String rankName(int chaptersDone) {
        return chaptersDone >= CHAPTERS ? "Mestre" : chaptersDone >= DILEMMA ? "Veterano" : "Iniciado";
    }

    /** Todos os textos, para conferir que cabem na tela. */
    public static List<String> speeches() {
        List<String> all = new ArrayList<>();
        for (Guild guild : Guild.values()) {
            all.add(guild.creed);
            for (Chapter chapter : STORIES.get(guild)) {
                all.add(chapter.intro());
                chapter.paths().forEach(path -> all.add(path.outro()));
            }
        }
        return all;
    }
}
