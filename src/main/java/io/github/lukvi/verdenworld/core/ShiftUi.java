package io.github.lukvi.verdenworld.core;

import java.util.List;

/** O painel do expediente: a lista do dia, com o que já foi riscado. Java puro, para a prévia. */
public final class ShiftUi {
    private static final int GOLD = 0xFFFFD88A, TEXT = 0xFFF4F0E6, DIM = 0xFFB4ACC0, DONE = 0xFF8FC98A;

    private ShiftUi() { }

    /** @param count "2/3", ou vazio quando não há o que contar */
    public record Line(String text, String count, boolean done, boolean urgent) { }

    /**
     * @param distance em blocos até o próximo lugar; negativo quando não há um
     * @param seconds  do chamado urgente; negativo quando não há
     */
    public static int card(SpellUi.Painter p, int x, int y, String title, List<Line> lines, String foot,
                            double angle, int distance, int seconds, int accent) {
        int w = JourneyUi.PANEL_W;
        int h = 19 + lines.size() * 12 + (foot.isEmpty() ? 0 : 12) + (distance >= 0 ? 19 : 2);
        SpellUi.chamfer(p, x - 1, y - 1, w + 2, h + 2, 6, 0x90000000 | accent & 0xFFFFFF);
        SpellUi.chamfer(p, x, y, w, h, 5, 0xC8140F1F);
        p.fill(x + 6, y + 4, x + 9, y + 14, accent);
        p.text(SpellUi.trim(p, title, w - 20), x + 13, y + 5, GOLD);
        int row = y + 19;
        for (Line line : lines) {
            p.fill(x + 7, row, x + 15, row + 8, line.done() ? DONE : line.urgent() ? 0xFFE0605A : 0xFF6A6080);
            if (!line.done()) p.fill(x + 8, row + 1, x + 14, row + 7, 0xFF140F1F);
            int right = line.count().isEmpty() ? 0 : p.width(line.count()) + 4;
            p.text(SpellUi.trim(p, line.text(), w - 27 - right), x + 19, row, line.done() ? DIM : TEXT);
            if (right > 0) p.text(line.count(), x + w - 3 - right, row, line.done() ? DONE : GOLD);
            row += 12;
        }
        if (!foot.isEmpty()) {
            p.text(SpellUi.trim(p, foot, w - 14), x + 7, row, DONE);
            row += 12;
        }
        if (distance >= 0) {
            EventUi.arrow(p, x + 15, row + 8, angle, accent);
            p.text(distance + " m", x + 28, row + 4, DIM);
            if (seconds >= 0) {
                String left = "urgente " + seconds + "s";
                p.text(left, x + w - 7 - p.width(left), row + 4, 0xFFE0605A);
            }
        }
        return y + h;
    }
}
