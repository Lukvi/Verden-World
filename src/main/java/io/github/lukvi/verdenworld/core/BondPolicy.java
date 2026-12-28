package io.github.lukvi.verdenworld.core;

/**
 * Como um laço com um morador cresce: assuntos de conversa, gostos de cada temperamento,
 * namoro, noivado e casamento. Tudo é regra de gameplay.
 */
public final class BondPolicy {
    public static final int CHATS_PER_DAY = 3;
    public static final int HEARTS = 10;
    public static final int FULL_AFFINITY = 60;
    public static final int FLIRT_AFFINITY = 10;
    public static final int FRIEND_AFFINITY = 10;
    public static final int DATE_AFFINITY = 30, DATE_FLIRTS = 3;
    public static final int ENGAGE_AFFINITY = 45, ENGAGE_DAYS = 3;
    public static final int WED_AFFINITY = 55, WED_DAYS = 1;

    public enum Status { NONE, DATING, ENGAGED, MARRIED }

    public enum Topic {
        STORY("historia", "Contar uma história"), JOKE("piada", "Fazer uma piada"),
        PRAISE("elogio", "Elogiar"), LIFE("vida", "Perguntar da vida"),
        ADVICE("conselho", "Pedir conselho"), FLIRT("flerte", "Flertar");

        public final String id, label;

        Topic(String id, String label) {
            this.id = id;
            this.label = label;
        }

        public static Topic byId(String id) {
            for (Topic topic : values()) if (topic.id.equals(id)) return topic;
            return null;
        }
    }

    public enum Reaction {
        LOVE(3), LIKE(2), NEUTRAL(1), DISLIKE(0);

        public final int gain;

        Reaction(int gain) { this.gain = gain; }
    }

    private BondPolicy() { }

    public static String stage(int affinity, Status status) {
        return switch (status) {
            case DATING -> "Namorando";
            case ENGAGED -> "Noivos";
            case MARRIED -> "Casados";
            case NONE -> NpcSheet.friendship(affinity);
        };
    }

    /** Corações cheios, de 0 a {@link #HEARTS}. */
    public static int hearts(int affinity) {
        return Math.max(0, Math.min(HEARTS, affinity * HEARTS / FULL_AFFINITY));
    }

    public static Reaction react(NpcSheet.Temperament temperament, Topic topic, int affinity) {
        if (topic == Topic.FLIRT && affinity < FLIRT_AFFINITY) return Reaction.DISLIKE;
        // Na ordem de Topic: história, piada, elogio, vida, conselho, flerte.
        String table = switch (temperament) {
            case BRAVE -> "AOLOBL";
            case CAUTIOUS -> "LOOLAO";
            case KIND -> "LLBAOL";
            case GRUMPY -> "ODDOAO";
            case CURIOUS -> "ALOBOL";
            case CHEERFUL -> "LABODA";
        };
        return switch (table.charAt(topic.ordinal())) {
            case 'A' -> Reaction.LOVE;
            case 'B', 'L' -> Reaction.LIKE;
            case 'D' -> Reaction.DISLIKE;
            default -> Reaction.NEUTRAL;
        };
    }

    /** A resposta do morador; cada temperamento tem a sua para cada assunto. */
    public static String line(NpcSheet.Temperament temperament, Topic topic) {
        String[] lines = switch (temperament) {
            case BRAVE -> new String[] {
                    "Isso sim é história! Teve luta no fim? Conta de novo essa parte.",
                    "Ha. Boa. Mas já ouvi melhores na vigia.",
                    "Gentileza sua. Gosto de quem fala o que vê.",
                    "Treino, como, durmo. Se aparece monstro, o dia melhora.",
                    "Não recue antes de medir o inimigo. E coma antes de sair.",
                    "Direto assim? Gostei. Tem coragem."};
            case CAUTIOUS -> new String[] {
                    "E você saiu inteiro disso? Ainda bem. Gosto de saber dos perigos.",
                    "Desculpe, eu estava de olho na porta. Qual era a graça?",
                    "Não sei bem o que dizer... obrigado, eu acho.",
                    "Vou levando. É bom quando alguém pergunta sem pressa.",
                    "Pergunte sempre duas vezes o caminho. Fico feliz que perguntou a mim.",
                    "Calma... devagar. Mas não precisa parar."};
            case KIND -> new String[] {
                    "Que bonito você dividir isso comigo.",
                    "Você me fez rir. Fazia falta hoje.",
                    "Ah, pare. Mas pode continuar mais um pouquinho.",
                    "Que bom que perguntou. Pouca gente pergunta, e eu gosto de contar.",
                    "Cuide de quem anda com você, e durma quando der.",
                    "Assim meu chá até esfria de vergonha."};
            case GRUMPY -> new String[] {
                    "Hm. Comprida, essa sua história.",
                    "Isso era para ser engraçado?",
                    "Guarde os elogios. Quer alguma coisa?",
                    "Minha vida é minha. Mas... as costas doem, já que quer saber.",
                    "Finalmente uma pergunta útil. Sente e escute.",
                    "Tsc. Você é insistente. Não disse que era ruim."};
            case CURIOUS -> new String[] {
                    "E depois? Onde fica esse lugar? Me desenhe num papel!",
                    "Essa eu vou anotar para repetir.",
                    "Sério? Nunca tinha reparado nisso em mim.",
                    "Hoje descobri três coisas. Quer ouvir todas?",
                    "Não sei se sirvo para conselhos, mas tenho perguntas que ajudam.",
                    "Interessante... continue, estou estudando o fenômeno."};
            case CHEERFUL -> new String[] {
                    "Boa! Eu teria feito barulho de dragão nessa parte.",
                    "HA! Essa foi ótima. Agora ouça a minha.",
                    "Eu sei, eu sei. Mas é bom ouvir de você.",
                    "Vida? Corrida, barulhenta e com pouco doce.",
                    "Conselho? Nunca empreste botas. Falo por experiência.",
                    "Olha só quem acordou galante. Gostei!"};
        };
        return lines[topic.ordinal()];
    }

    public static String refuseFlirt(NpcSheet.Temperament temperament) {
        return temperament == NpcSheet.Temperament.GRUMPY ? "Mal sei seu nome e já vem com essa?"
                : "Ei... a gente mal se conhece.";
    }

    public static String partnerGreeting(NpcSheet.Temperament temperament, Status status) {
        boolean married = status == Status.MARRIED;
        return switch (temperament) {
            case BRAVE -> married ? "Voltou inteiro para casa. É o que importa." : "Estava esperando você aparecer.";
            case CAUTIOUS -> married ? "Fiquei de olho na estrada até você chegar." : "Que bom ver que está bem.";
            case KIND -> married ? "Meu bem, sente. Você parece cansado." : "Meu dia melhorou agora.";
            case GRUMPY -> married ? "Demorou. A comida esfriou. ...Senti falta." : "Ah, é você. Ótimo. Quer dizer, tudo bem.";
            case CURIOUS -> married ? "Amor, me conta o que viu hoje!" : "Pensei em você e em umas quarenta perguntas.";
            case CHEERFUL -> married ? "Olha quem chegou: minha melhor piada interna!" : "Apareceu! Guardei um biscoito. Quase inteiro.";
        };
    }

    public static String gifts(NpcSheet.Temperament temperament) {
        return switch (temperament) {
            case BRAVE -> "ferro, espada, flechas e escudo";
            case CAUTIOUS -> "tochas, pão, lanterna e couro";
            case KIND -> "flores e mel";
            case GRUMPY -> "carne assada e carvão";
            case CURIOUS -> "livros, mapas, bússola e ametista";
            case CHEERFUL -> "doces, bolo, maçã e frutas";
        };
    }

    /** O que falta para o próximo passo, para mostrar ao jogador. */
    public static String next(int affinity, Status status, int flirts, long days) {
        return switch (status) {
            case NONE -> affinity >= DATE_AFFINITY && flirts >= DATE_FLIRTS ? "Já pode pedir em namoro."
                    : affinity < FRIEND_AFFINITY ? "Converse e dê presentes para virarem amigos."
                    : "Namoro: " + need(affinity, DATE_AFFINITY, "amizade") + " · flertes "
                            + Math.min(flirts, DATE_FLIRTS) + "/" + DATE_FLIRTS;
            case DATING -> canEngage(affinity, days) ? "Já pode pedir em casamento, com uma aliança na mão."
                    : "Noivado: " + need(affinity, ENGAGE_AFFINITY, "amizade") + " · "
                            + need((int) Math.min(days, ENGAGE_DAYS), ENGAGE_DAYS, "dias juntos");
            case ENGAGED -> canWed(affinity, days) ? "Já podem celebrar o casamento."
                    : "Casamento: " + need(affinity, WED_AFFINITY, "amizade") + " · "
                            + need((int) Math.min(days, WED_DAYS), WED_DAYS, "dia de noivado");
            case MARRIED -> "Vocês dividem a vida. Volte todo dia para receber um mimo.";
        };
    }

    private static String need(int have, int goal, String what) {
        return what + " " + Math.min(have, goal) + "/" + goal;
    }

    public static boolean canDate(int affinity, Status status, int flirts) {
        return status == Status.NONE && affinity >= DATE_AFFINITY && flirts >= DATE_FLIRTS;
    }

    public static boolean canEngage(int affinity, long days) {
        return affinity >= ENGAGE_AFFINITY && days >= ENGAGE_DAYS;
    }

    public static boolean canWed(int affinity, long days) {
        return affinity >= WED_AFFINITY && days >= WED_DAYS;
    }
}
