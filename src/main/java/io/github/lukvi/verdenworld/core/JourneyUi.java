package io.github.lukvi.verdenworld.core;

import java.util.List;

/** A escolha de onde nascer e o painel dos primeiros objetivos. Java puro, para a prévia. */
public final class JourneyUi {
    private static final int GOLD = 0xFFFFD88A, TEXT = 0xFFF4F0E6, DIM = 0xFFB4ACC0;
    public static final int CARD_W = 118, CARD_H = 62, GAP = 8, PANEL_W = 150;

    private JourneyUi() { }

    public static int columns(int screenW) {
        return screenW >= 3 * CARD_W + 4 * GAP ? 3 : 2;
    }

    /** {x, y} do canto do cartão de índice {@code i}, com a grade centrada na tela. */
    public static int[] cardAt(int i, int screenW, int screenH) {
        int cols = columns(screenW), rows = (JourneyPolicy.BIRTHPLACES.size() + cols - 1) / cols;
        int left = (screenW - cols * CARD_W - (cols - 1) * GAP) / 2;
        int top = Math.max(34, (screenH - rows * CARD_H - (rows - 1) * GAP) / 2 + 8);
        return new int[] {left + i % cols * (CARD_W + GAP), top + i / cols * (CARD_H + GAP)};
    }

    /** Índice do cartão sob o ponteiro, ou -1. */
    public static int hit(double x, double y, int screenW, int screenH) {
        for (int i = 0; i < JourneyPolicy.BIRTHPLACES.size(); i++) {
            int[] at = cardAt(i, screenW, screenH);
            if (x >= at[0] && x < at[0] + CARD_W && y >= at[1] && y < at[1] + CARD_H) return i;
        }
        return -1;
    }

    public static void birthplaces(SpellUi.Painter p, int screenW, int screenH, int hover) {
        p.fill(0, 0, screenW, screenH, 0xB4100C18);
        String title = "Onde sua história começa?";
        int top = cardAt(0, screenW, screenH)[1];
        p.text(title, (screenW - p.width(title)) / 2, top - 22, GOLD);
        for (int i = 0; i < JourneyPolicy.BIRTHPLACES.size(); i++) {
            JourneyPolicy.Birthplace place = JourneyPolicy.BIRTHPLACES.get(i);
            int[] at = cardAt(i, screenW, screenH);
            int x = at[0], y = at[1] - (i == hover ? 2 : 0);
            SpellUi.chamfer(p, x - 1, y - 1, CARD_W + 2, CARD_H + 2, 6,
                    i == hover ? place.color() : 0x90000000 | place.color() & 0xFFFFFF);
            SpellUi.chamfer(p, x, y, CARD_W, CARD_H, 5, i == hover ? 0xFF241C36 : 0xF0140F1F);
            p.fill(x + 7, y + 6, x + CARD_W - 7, y + 8, place.color());
            p.text(place.name(), x + 8, y + 12, TEXT);
            p.text(SpellUi.trim(p, place.region(), CARD_W - 14), x + 8, y + 23, place.color());
            List<String> lines = SpellUi.wrap(p, place.line(), CARD_W - 14, 2);
            for (int n = 0; n < lines.size(); n++) p.text(lines.get(n), x + 8, y + 38 + n * 10, DIM);
        }
    }

    /**
     * @param angle    para onde fica o lugar, em radianos a partir de "em frente"
     * @param distance em blocos; negativo quando não há um lugar a indicar
     * @param flash    1 a 0: brilho de quem acabou de cumprir o passo anterior
     */
    public static int tracker(SpellUi.Painter p, int x, int y, int step, double angle, int distance,
                               float flash) {
        JourneyPolicy.Step data = JourneyPolicy.STEPS.get(step);
        List<String> hint = SpellUi.wrap(p, data.hint(), PANEL_W - 14, 4);
        int h = 36 + hint.size() * 10 + (distance >= 0 ? 20 : 0);
        SpellUi.chamfer(p, x - 1, y - 1, PANEL_W + 2, h + 2, 6, flash > 0.0F ? GOLD : 0x80FFD88A);
        SpellUi.chamfer(p, x, y, PANEL_W, h, 5, 0xC8140F1F);
        for (int i = 0; i < JourneyPolicy.STEPS.size(); i++)
            p.fill(x + 7 + i * 10, y + 5, x + 15 + i * 10, y + 8,
                    i < step ? GOLD : i == step ? TEXT : 0xFF4A4060);
        p.text("+" + data.reward(), x + PANEL_W - 8 - p.width("+" + data.reward()), y + 3, GOLD);
        p.text(SpellUi.trim(p, data.title(), PANEL_W - 14), x + 7, y + 14, GOLD);
        for (int i = 0; i < hint.size(); i++) p.text(hint.get(i), x + 7, y + 27 + i * 10, TEXT);
        if (distance >= 0) {
            int foot = y + 30 + hint.size() * 10;
            EventUi.arrow(p, x + 15, foot + 8, angle, GOLD);
            p.text(distance + " m", x + 28, foot + 4, DIM);
        }
        return y + h;
    }
}
