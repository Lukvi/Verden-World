package io.github.lukvi.verdenworld.core;

import java.util.List;
import java.util.UUID;

/**
 * A ficha pessoal de um morador: nome, temperamento, nível e a amizade com o jogador.
 * São criação de gameplay; os nomes não vêm dos livros.
 */
public final class NpcSheet {
    public enum Temperament {
        BRAVE("Corajoso", "Se vier encrenca, eu não corro.",
                List.of("iron_ingot", "iron_sword", "arrow", "shield")),
        CAUTIOUS("Cauteloso", "Devagar também se chega.", List.of("torch", "bread", "lantern", "leather")),
        KIND("Gentil", "Sente-se, o mundo pode esperar um pouco.",
                List.of("poppy", "dandelion", "cornflower", "oxeye_daisy", "allium", "honey_bottle")),
        GRUMPY("Ranzinza", "Fale logo, que o dia não estica.",
                List.of("cooked_beef", "cooked_porkchop", "cooked_mutton", "coal")),
        CURIOUS("Curioso", "De onde você vem? Me conte tudo.",
                List.of("book", "paper", "map", "compass", "amethyst_shard")),
        CHEERFUL("Brincalhão", "Sorria, hoje ainda ninguém tropeçou.",
                List.of("cookie", "cake", "apple", "pumpkin_pie", "sweet_berries"));

        public final String title, line;
        /** Itens (caminho no registro do Minecraft) que este temperamento adora ganhar. */
        public final List<String> likes;

        Temperament(String title, String line, List<String> likes) {
            this.title = title;
            this.line = line;
            this.likes = likes;
        }
    }

    public static final int MAX_LEVEL = 20;

    private NpcSheet() { }

    private static long mix(UUID id, long salt) {
        long value = id.getMostSignificantBits() ^ Long.rotateLeft(id.getLeastSignificantBits(), 29);
        value += salt * 0x9E3779B97F4A7C15L;
        value = (value ^ (value >>> 30)) * 0xBF58476D1CE4E5B9L;
        value = (value ^ (value >>> 27)) * 0x94D049BB133111EBL;
        return value ^ (value >>> 31);
    }

    private static <T> T pick(List<T> options, long roll) {
        return options.get((int) Math.floorMod(roll, (long) options.size()));
    }

    public static String name(UUID id, String race) {
        String people = race == null ? "" : race;
        List<String> first, last;
        if (people.startsWith("Anão")) {
            first = List.of("Brom", "Dagna", "Thrain", "Hilda", "Durik", "Ysolde", "Korg", "Marta");
            last = List.of("Pedraforte", "Barbarruiva", "Fundamina", "Martelo");
        } else if (people.startsWith("Tauren")) {
            first = List.of("Akan", "Muha", "Tokala", "Sika", "Oruk", "Ahana", "Nokoni", "Wira");
            last = List.of("Casco-Largo", "Chifre Branco", "Passo Pesado", "Vento Alto");
        } else if (people.startsWith("Pandar")) {
            first = List.of("Lian", "Bao", "Mei", "Shun", "Tao", "Ying", "Ren", "Hua");
            last = List.of("do Bambu", "da Névoa", "do Ipê", "da Montanha");
        } else {
            first = List.of("Aldo", "Berta", "Caio", "Dara", "Elmo", "Freya", "Gael", "Helga", "Iago", "Jorun",
                    "Liss", "Marek", "Nadia", "Orin", "Petra", "Rurik", "Selma", "Teodor", "Ulla", "Vidar");
            last = List.of("Ferreira", "do Vale", "Corvo", "Albar", "Moreno", "da Ponte", "Lenhador", "Sarmento",
                    "Vasko", "Pires");
        }
        return pick(first, mix(id, 1)) + " " + pick(last, mix(id, 2));
    }

    public static Temperament temperament(UUID id) {
        return pick(List.of(Temperament.values()), mix(id, 3));
    }

    /** De 1 a 12 para a gente comum; quem vive de lutar começa mais alto. */
    public static int level(UUID id, boolean fighter) {
        return Math.min(MAX_LEVEL, 1 + (int) Math.floorMod(mix(id, 4), 12L) + (fighter ? 6 : 0));
    }

    /** Os degraus coincidem com os marcos de afinidade já anunciados. */
    public static String friendship(int affinity) {
        if (affinity >= 25) return "Amigo de confiança";
        if (affinity >= 10) return "Amigo";
        if (affinity >= 5) return "Colega";
        return affinity > 0 ? "Conhecido" : "Desconhecido";
    }

    /** Quanto a amizade cresce com um presente; 0 significa que ele é recusado. */
    public static int giftValue(Temperament temperament, String item, boolean food) {
        if (temperament.likes.contains(item)) return 3;
        return food ? 1 : 0;
    }
}
