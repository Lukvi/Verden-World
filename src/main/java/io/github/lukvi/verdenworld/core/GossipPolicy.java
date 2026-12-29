package io.github.lukvi.verdenworld.core;

import java.util.List;

/**
 * O que o povo lembra e comenta. Um feito corre primeiro na própria cidade; no dia seguinte chega às vizinhas;
 * depois de um tempo, todo mundo esquece. Falas originais de gameplay.
 */
public final class GossipPolicy {
    /** Até onde a fofoca viaja, em blocos. */
    public static final double REACH = 1500.0;
    /** Por quantos dias alguém lembra o que você fez a ele ou por ele. */
    public static final int PERSONAL_DAYS = 20;

    public enum Deed {
        ATTACK(6, 8), BRAWL(4, 5), RAID(5, 7), ROBBED(2, 3), CAUGHT_THIEF(4, 5), BRAWL_HELPED(3, 4),
        HUNT(4, 5), ERRAND(2, 4), DELIVERY(2, 3), JOB(1, 3), DICE(2, 3), GIFT(1, 3);

        public final int weight, days;

        Deed(int weight, int days) {
            this.weight = weight;
            this.days = days;
        }

        public boolean bad() {
            return this == ATTACK || this == BRAWL || this == RAID;
        }
    }

    private GossipPolicy() { }

    /** @param distance 0 na própria cidade */
    public static boolean known(Deed deed, long age, double distance) {
        if (age < 0 || age >= deed.days) return false;
        return distance <= 0 || (age >= 1 && distance <= REACH);
    }

    /** O que dá mais assunto: peso do feito, repetição e novidade. */
    public static int score(Deed deed, long age, int times) {
        return deed.weight * 10 + Math.min(times - 1, 5) * 4 - (int) age * 3;
    }

    /** Cochicho de quem passa na rua. */
    public static String mutter(Deed deed, String name, int seed) {
        List<String> lines = switch (deed) {
            case ATTACK -> List.of("Cuidado com " + name + "... bate em gente.", "Não olha agora. É " + name + ".");
            case BRAWL -> List.of("Olha lá quem quebrou a taverna.", name + " e suas cadeiradas...");
            case RAID -> List.of("Dizem que " + name + " compra por baixo da mesa.", "A guarda já conhece " + name + ".");
            case ROBBED -> List.of("Coitado, ficou sem a bolsa.", "Segura o dinheiro, viu o que houve com " + name + "?");
            case CAUGHT_THIEF -> List.of(name + " pegou o mão-leve!", "Com " + name + " por perto, ladrão não se cria.");
            case BRAWL_HELPED -> List.of(name + " segurou os valentões.", "Que braço tem " + name + "!");
            case HUNT -> List.of("É " + name + ", que limpou a estrada.", "Dormi tranquilo graças a " + name + ".");
            case ERRAND, JOB -> List.of(name + " é gente que ajuda.", "Se precisar de mão, chame " + name + ".");
            case DELIVERY -> List.of(name + " entrega tudo direitinho.", "Aquele pacote chegou. Foi " + name + ".");
            case DICE -> List.of(name + " tem sorte nos dados...", "Não jogue contra " + name + ".");
            case GIFT -> List.of(name + " vive dando presentes.", "Que pessoa gentil, " + name + ".");
        };
        return lines.get(Math.floorMod(seed, lines.size()));
    }

    /** Uma conversa de mesa sobre o feito; {@code where} é vazio quando foi ali mesmo. */
    public static List<String> talk(Deed deed, String name, String where) {
        String place = where.isEmpty() ? "" : " lá em " + where;
        return switch (deed) {
            case ATTACK -> List.of("Soube de " + name + place + "?", "O que foi agora?",
                    "Levantou a mão pra gente de bem.", "Aqui que não se atreva.");
            case BRAWL -> List.of("Teve quebra-quebra" + place + ".", "Quem começou?", name + ". Quem mais?");
            case RAID -> List.of("A guarda pegou " + name + place + ".", "Fazendo o quê?",
                    "Comprando o que não se pergunta.");
            case ROBBED -> List.of("Limparam a bolsa de " + name + place + ".", "Na taverna?",
                    "Bem debaixo do nariz.");
            case CAUGHT_THIEF -> List.of(name + " agarrou um ladrão" + place + ".", "Sozinho?",
                    "Recuperou até a última moeda.");
            case BRAWL_HELPED -> List.of("Sabe a briga" + place + "?", "Ouvi falar.",
                    name + " derrubou os dois piores.");
            case HUNT -> List.of(name + " andou caçando" + place + ".", "Já era hora.",
                    "Minha irmã voltou a usar a estrada.");
            case ERRAND, JOB -> List.of(name + " tem ajudado muita gente" + place + ".", "De graça?",
                    "Quase. Mas faz direito.");
            case DELIVERY -> List.of("Meu pacote chegou inteiro.", "Quem levou?", name + place + ".");
            case DICE -> List.of(name + " levou a banca nos dados" + place + ".", "Sorte ou dedo leve?",
                    "Não sou eu que vou perguntar.");
            case GIFT -> List.of(name + " deu um presente" + place + ".", "Pra quem?",
                    "Não digo. Mas ficou contente.");
        };
    }

    /** O que um morador diz ao cumprimentar quem ele só conhece de ouvir falar. */
    public static String greeting(Deed deed, String where) {
        String place = where.isEmpty() ? "" : " em " + where;
        return switch (deed) {
            case ATTACK -> "\"Ouvi o que você fez" + place + ". Mantenha as mãos longe.\"";
            case BRAWL -> "\"Você é quem arrumou briga" + place + ". Aqui não, por favor.\"";
            case RAID -> "\"Soube da batida" + place + ". Não quero encrenca.\"";
            case ROBBED -> "\"Fiquei sabendo da sua bolsa" + place + ". Que azar.\"";
            case CAUGHT_THIEF -> "\"Foi você que pegou o ladrão" + place + "? Bem feito!\"";
            case BRAWL_HELPED -> "\"Contaram que você apartou a briga" + place + " no braço.\"";
            case HUNT -> "\"Obrigado pela caçada" + place + ". Dá pra andar sossegado.\"";
            case ERRAND, JOB -> "\"Andam dizendo que você é de confiança" + place + ".\"";
            case DELIVERY -> "\"Dizem que suas entregas chegam inteiras.\"";
            case DICE -> "\"Então é você a sorte em pessoa nos dados?\"";
            case GIFT -> "\"Ouvi que você é generoso" + place + ".\"";
        };
    }

    /** O que diz quem viveu aquilo com você. Vazio quando não há o que lembrar. */
    public static String personal(Deed deed) {
        return switch (deed) {
            case ATTACK -> "\"Você me bateu. Eu não esqueci.\"";
            case ERRAND, HUNT -> "\"Ainda lembro da ajuda que você me deu. Obrigado.\"";
            case DELIVERY -> "\"Você trouxe aquela encomenda direitinho.\"";
            case GIFT -> "\"Guardei o presente que você me deu.\"";
            default -> "";
        };
    }
}
