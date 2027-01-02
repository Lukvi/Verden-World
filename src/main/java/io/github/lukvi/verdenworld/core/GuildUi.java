package io.github.lukvi.verdenworld.core;

import java.util.List;

/** A conversa de guilda: tarjas de cinema, o nome de quem fala, o texto surgindo e as respostas. */
public final class GuildUi {
    private static final int TEXT = 0xFFF4F0E6, DIM = 0xFFB4ACC0, GOLD = 0xFFFFD88A;
    private static final int PANEL_H = 70, CHOICE_H = 18;

    private GuildUi() { }

    public static int panelWidth(int screenW) {
        return Math.min(360, screenW - 16);
    }

    /** {x, y, w, h} da resposta {@code i}; elas se empilham logo acima da fala. */
    public static int[] choiceAt(int i, int count, int screenW, int screenH) {
        int w = Math.min(200, panelWidth(screenW));
        int x = (screenW + panelWidth(screenW)) / 2 - w;
        int top = screenH - PANEL_H - 14 - count * (CHOICE_H + 3);
        return new int[] {x, top + i * (CHOICE_H + 3), w, CHOICE_H};
    }

    public static int hit(double mx, double my, int count, int screenW, int screenH) {
        for (int i = 0; i < count; i++) {
            int[] r = choiceAt(i, count, screenW, screenH);
            if (mx >= r[0] && mx < r[0] + r[2] && my >= r[1] && my < r[1] + r[3]) return i;
        }
        return -1;
    }

    /** @param shown quantas letras da fala já apareceram; as respostas só vêm depois do fim */
    public static void story(SpellUi.Painter p, int screenW, int screenH, String speaker, String role,
                             String heading, String text, int shown, List<String> choices, int hover, int accent) {
        p.fill(0, 0, screenW, 20, 0xE6000000);
        p.fill(0, screenH - 8, screenW, screenH, 0xE6000000);
        p.text(heading, (screenW - p.width(heading)) / 2, 6, GOLD);
        int w = panelWidth(screenW), x = (screenW - w) / 2, y = screenH - PANEL_H - 10;
        SpellUi.chamfer(p, x - 1, y - 1, w + 2, PANEL_H + 2, 7, 0xC0000000 | accent & 0xFFFFFF);
        SpellUi.chamfer(p, x, y, w, PANEL_H, 6, 0xEA140F1F);
        // Placa com o nome, montada sobre a borda da fala.
        int plate = Math.max(p.width(speaker), p.width(role)) + 20;
        SpellUi.chamfer(p, x + 10, y - 16, plate, 24, 5, 0xC0000000 | accent & 0xFFFFFF);
        SpellUi.chamfer(p, x + 11, y - 15, plate - 2, 22, 4, 0xF8241C36);
        p.text(speaker, x + 20, y - 12, GOLD);
        p.text(role, x + 20, y - 2, DIM);
        List<String> lines = SpellUi.wrap(p, text, w - 28, 5);
        int left = shown;
        for (int i = 0; i < lines.size() && left > 0; i++) {
            String line = lines.get(i);
            p.text(line.substring(0, Math.min(left, line.length())), x + 14, y + 14 + i * 11, TEXT);
            left -= line.length() + 1;
        }
        if (shown < text.length()) return;
        for (int i = 0; i < choices.size(); i++) {
            int[] r = choiceAt(i, choices.size(), screenW, screenH);
            SpellUi.chamfer(p, r[0] - 1, r[1] - 1, r[2] + 2, r[3] + 2, 5,
                    i == hover ? accent : 0x70000000 | accent & 0xFFFFFF);
            SpellUi.chamfer(p, r[0], r[1], r[2], r[3], 4, i == hover ? 0xF8302548 : 0xE8140F1F);
            p.text((i + 1) + ".", r[0] + 8, r[1] + 5, accent);
            p.text(SpellUi.trim(p, choices.get(i), r[2] - 28), r[0] + 22, r[1] + 5, i == hover ? GOLD : TEXT);
        }
    }
}
