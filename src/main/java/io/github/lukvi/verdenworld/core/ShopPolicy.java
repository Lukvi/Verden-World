package io.github.lukvi.verdenworld.core;

import java.util.List;

/** Vida no comércio: horários, movimento, atendentes e crianças. */
public final class ShopPolicy {
    public static final int SERVE_TICKS = 100;
    /** Quanto o comércio passa do raio dos moradores: os bairros de fora das capitais também têm lojas. */
    public static final int SPREAD = 200;

    public static final int PATIENCE_TICKS = 1800;
    public static final int RETURN_TICKS = 2400;

    private static final List<String> MEN = List.of("Bento", "Damião", "Osvaldo", "Ciro", "Teodoro", "Raul",
            "Amaro", "Juvenal", "Lauro", "Nestor");
    private static final List<String> WOMEN = List.of("Berta", "Celina", "Dalva", "Nair", "Odete", "Rosaura",
            "Zélia", "Ondina", "Iolanda", "Firmina");
    private static final List<String> CHILD_LINES = List.of(
            "Você é aventureiro de verdade? Posso ver a sua espada? Só olhar!",
            "Eu vi um peixe desse tamanho! Ninguém acredita em mim.",
            "Minha mãe disse para eu não passar do muro. Você já passou?",
            "Quando eu crescer vou ter um grimório maior que o seu.",
            "Peguei! Agora é a sua vez de correr atrás de mim.",
            "Se você vir o meu gato, diz que eu não estou brava com ele.");

    private ShopPolicy() { }

    private static boolean drinking(String use) {
        return use.equals("TAVERN") || use.equals("INN");
    }

    /** Lojas abrem de dia; casas de bebida vão das 10h às 2h. */
    public static boolean open(String use, int minute) {
        return drinking(use) ? minute >= 10 * 60 || minute < 2 * 60 : minute >= 7 * 60 && minute < 19 * 60;
    }

    /** Quantos clientes esta casa atrai agora; há casas mais movimentadas que outras. */
    public static int customers(String use, int minute, int seed) {
        if (!open(use, minute)) return 0;
        int hour = minute / 60;
        int base = drinking(use)
                ? (hour >= 18 || hour < 2 ? 4 : hour >= 11 && hour < 14 ? 3 : 1)
                : (hour >= 8 && hour < 11 || hour >= 16 && hour < 18 ? 3 : 1);
        return Math.max(1, base + Math.floorMod(seed, 3) - 1);
    }

    public static String keeper(String use, int seed) {
        boolean woman = Math.floorMod(seed, 2) == 0;
        List<String> names = woman ? WOMEN : MEN;
        String name = names.get(Math.floorMod(seed >> 1, names.size()));
        String role = switch (use) {
            case "TAVERN" -> woman ? "taverneira" : "taverneiro";
            case "INN" -> woman ? "estalajadeira" : "estalajadeiro";
            case "BAKERY" -> woman ? "padeira" : "padeiro";
            default -> woman ? "vendedora" : "vendedor";
        };
        return name + ", " + role;
    }

    public static String childLine(int seed) {
        return CHILD_LINES.get(Math.floorMod(seed, CHILD_LINES.size()));
    }

    /** Quantas crianças devem brincar perto de um tanto de adultos, de dia. */
    public static int children(int adults, int minute) {
        return minute >= 7 * 60 && minute < 19 * 60 ? Math.min(3, adults / 3) : 0;
    }
}
