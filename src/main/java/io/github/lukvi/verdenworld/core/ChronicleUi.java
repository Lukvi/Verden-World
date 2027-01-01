package io.github.lukvi.verdenworld.core;

import java.util.List;

/** A Crônica: o livro aberto sobre o que você fez nas ruas. Java puro, para a prévia usar o mesmo desenho. */
public final class ChronicleUi {
    public static final int W = 400, H = 220;
    private static final int GOLD = 0xFFF0C25C, TEXT = 0xFFF2E8D5, DIM = 0xFFA8987C, LINE = 0xFF6A5436;

    /** @param role "Rival", "Ladrão" ou "Amigo" */
    public record Person(String name, String role, int won, int lost) { }

    public record Feat(String label, int count) { }

    public record Data(String name, String title, List<Feat> feats, List<Person> people, List<String> entries) { }

    private ChronicleUi() { }

    public static void book(SpellUi.Painter p, int x, int y, Data data) {
        // Capa de couro com cantoneiras, e as duas páginas com a sombra da lombada.
        SpellUi.chamfer(p, x - 2, y - 2, W + 4, H + 4, 9, 0xFF1A0F0A);
        SpellUi.chamfer(p, x, y, W, H, 8, 0xFF54301E);
        SpellUi.chamfer(p, x + 6, y + 6, W - 12, H - 12, 5, 0xFF2B2118);
        int half = x + W / 2;
        for (int i = 0; i < 7; i++) p.fill(half - 7 + i, y + 6, half + 7 - i, y + H - 6, 0x18000000);
        p.fill(half, y + 6, half + 1, y + H - 6, 0xFF120C08);
        for (int cx : new int[]{x + 3, x + W - 11})
            for (int cy : new int[]{y + 3, y + H - 11}) SpellUi.chamfer(p, cx, cy, 8, 8, 3, GOLD);

        int left = x + 16, right = half + 12, column = W / 2 - 28;
        heading(p, left, y + 14, column, "A Crônica de " + data.name());
        int row = y + 32;
        String title = data.title().isEmpty() ? "ainda sem título" : "“" + data.title() + "”";
        p.text(SpellUi.trim(p, title, column), left, row, data.title().isEmpty() ? DIM : GOLD);
        row += 15;
        for (Feat feat : data.feats()) {
            p.text(feat.label(), left, row, feat.count() > 0 ? TEXT : DIM);
            String count = String.valueOf(feat.count());
            int from = left + p.width(feat.label()) + 4, to = left + column - p.width(count) - 4;
            for (int dot = from; dot < to; dot += 4) p.fill(dot, row + 6, dot + 1, row + 7, LINE);
            p.text(count, left + column - p.width(count), row, feat.count() > 0 ? GOLD : DIM);
            row += 10;
        }

        heading(p, left, row + 5, column, "Gente que não esquece");
        row += 21;
        if (data.people().isEmpty()) p.text("Ninguém... por enquanto.", left, row, DIM);
        for (Person person : data.people()) {
            if (row > y + H - 22) break;
            boolean friend = person.role().equals("Amigo");
            int color = friend ? 0xFF7FD09A : person.role().equals("Ladrão") ? 0xFFE8705C : 0xFFF0C25C;
            p.fill(left, row + 1, left + 3, row + 8, color);
            String score = friend ? "amigo" : person.won() + " × " + person.lost();
            p.text(SpellUi.trim(p, person.name(), column - p.width(score) - 14), left + 7, row, TEXT);
            p.text(score, left + column - p.width(score), row, color);
            row += 11;
        }

        heading(p, right, y + 14, column, "O que se conta");
        int line = y + 32, bottom = y + H - 14;
        if (data.entries().isEmpty())
            for (String text : SpellUi.wrap(p, "As páginas esperam. Ande pelas ruas: alguém sempre precisa de "
                    + "ajuda, ou de uma briga.", column, 6)) {
                p.text(text, right, line, DIM);
                line += 10;
            }
        for (int i = 0; i < data.entries().size(); i++) {
            List<String> lines = SpellUi.wrap(p, data.entries().get(i), column - 8, 3);
            if (line + lines.size() * 10 > bottom) break;
            p.fill(right + 1, line + 3, right + 4, line + 6, i == 0 ? GOLD : LINE);
            for (String text : lines) {
                p.text(text, right + 8, line, i == 0 ? TEXT : 0xFFCDBFA4);
                line += 10;
            }
            line += 4;
        }
    }

    private static void heading(SpellUi.Painter p, int x, int y, int width, String text) {
        p.text(SpellUi.trim(p, text, width), x, y, GOLD);
        p.fill(x, y + 11, x + width, y + 12, LINE);
        p.fill(x, y + 11, x + 24, y + 12, GOLD);
    }
}
