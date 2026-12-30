package io.github.lukvi.verdenworld.core;

import java.util.List;

/** A voz de prisão: o que se fez, quanto custa e o que dá para fazer. Java puro, como as outras telas. */
public final class CrimeUi {
    private static final int GOLD = 0xFFFFD88A, TEXT = 0xFFF0EEE8, DIM = 0xFFA79FB4, RED = 0xFFFF8A8A;

    public record Arrest(String town, int points, List<String> crimes, int money) { }

    private CrimeUi() { }

    public static List<PartyUi.Button> buttons(int x, int y, int points) {
        int w = 94, top = y + PartyUi.SCREEN_H - 30, left = x + (PartyUi.SCREEN_W - 3 * w - 12) / 2;
        return List.of(new PartyUi.Button("pagar",
                        CrimePolicy.needsBail(points) ? "Pagar fiança" : "Pagar a multa", left, top, w, 20),
                new PartyUi.Button("preso", "Ir preso", left + w + 6, top, w, 20),
                new PartyUi.Button("resistir", "Resistir", left + 2 * (w + 6), top, w, 20));
    }

    public static void screen(SpellUi.Painter p, int x, int y, Arrest arrest, double mouseX, double mouseY) {
        SpellUi.panel(p, x, y, PartyUi.SCREEN_W, PartyUi.SCREEN_H);
        p.fill(x + 4, y + 4, x + PartyUi.SCREEN_W - 4, y + 34, 0xFF43202C);
        p.fill(x + 4, y + 34, x + PartyUi.SCREEN_W - 4, y + 35, 0xFF8E3A45);
        p.text("ALTO, EM NOME DA LEI!", x + 12, y + 9, GOLD);
        String stars = CrimePolicy.starsText(arrest.points());
        p.text(stars, x + PartyUi.SCREEN_W - 12 - p.width(stars), y + 9, RED);
        p.text(SpellUi.trim(p, "A guarda de " + arrest.town() + " cercou você.", PartyUi.SCREEN_W - 24),
                x + 12, y + 22, TEXT);

        p.text("Acusações", x + 14, y + 44, DIM);
        int row = y + 58;
        List<String> crimes = arrest.crimes();
        for (int i = Math.max(0, crimes.size() - 5); i < crimes.size(); i++, row += 13) {
            p.fill(x + 14, row + 2, x + 18, row + 6, 0xFF8E3A45);
            p.text(SpellUi.trim(p, crimes.get(i), PartyUi.SCREEN_W - 44), x + 24, row, TEXT);
        }

        int box = y + PartyUi.SCREEN_H - 86;
        SpellUi.chamfer(p, x + 10, box, PartyUi.SCREEN_W - 20, 48, 4, 0xFF2A2140);
        int payment = CrimePolicy.payment(arrest.points());
        p.text((CrimePolicy.needsBail(arrest.points()) ? "Fiança: " : "Multa: ") + payment + " Monters", x + 18,
                box + 7, arrest.money() >= payment ? GOLD : RED);
        String purse = "Você tem " + arrest.money();
        p.text(purse, x + PartyUi.SCREEN_W - 18 - p.width(purse), box + 7, DIM);
        p.text("Cela: uma noite e " + CrimePolicy.confiscated(arrest.points(), arrest.money())
                + " Monters confiscados.", x + 18, box + 20, TEXT);
        p.text("Resistindo, a guarda bate até prender.", x + 18, box + 33, DIM);

        for (PartyUi.Button button : buttons(x, y, arrest.points()))
            PartyUi.button(p, button, button.contains(mouseX, mouseY), button.id().equals("resistir"));
    }
}
