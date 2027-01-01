package io.github.lukvi.verdenworld.core;

import java.util.List;

/** O painel do acontecimento e a faixa de feito. Java puro, para a prévia usar o mesmo desenho. */
public final class EventUi {
    private static final int GOLD = 0xFFFFD88A, TEXT = 0xFFF4F0E6, DIM = 0xFFB4ACC0;
    public static final int CARD_W = 146;

    private EventUi() { }

    /**
     * @param angle    para onde fica o alvo, em radianos a partir de "em frente", horário
     * @param distance em blocos
     * @param left     quanto do tempo resta, de 1 a 0; negativo quando não há prazo
     * @param slide    0 a 1: o painel entrando pela esquerda
     */
    public static void card(SpellUi.Painter p, int y, String title, String objective, double angle, int distance,
                            float left, float slide, int accent) {
        List<String> lines = SpellUi.wrap(p, objective, CARD_W - 16, 3);
        int h = 48 + lines.size() * 10;
        int x = Math.round(6 - (1.0F - slide) * (CARD_W + 10));
        SpellUi.chamfer(p, x - 1, y - 1, CARD_W + 2, h + 2, 6, 0xC0000000 | accent & 0xFFFFFF);
        SpellUi.chamfer(p, x, y, CARD_W, h, 5, 0xD8140F1F);
        p.fill(x + 6, y + 4, x + 9, y + 14, accent);
        p.text(SpellUi.trim(p, title, CARD_W - 20), x + 13, y + 5, GOLD);
        for (int i = 0; i < lines.size(); i++) p.text(lines.get(i), x + 8, y + 19 + i * 10, TEXT);
        int foot = y + 22 + lines.size() * 10;
        arrow(p, x + 16, foot + 9, angle, accent);
        p.text(distance + " m", x + 29, foot + 5, DIM);
        if (left >= 0.0F) {
            int bar = CARD_W - 84;
            p.fill(x + 74, foot + 7, x + 74 + bar, foot + 11, 0xFF2A2338);
            p.fill(x + 74, foot + 7, x + 74 + Math.round(bar * Math.min(1.0F, left)), foot + 11,
                    left < 0.25F ? 0xFFE0605A : accent);
        }
    }

    /** Uma seta girada, desenhada ponto a ponto. */
    private static void arrow(SpellUi.Painter p, int cx, int cy, double angle, int color) {
        double sin = Math.sin(angle), cos = Math.cos(angle);
        for (int dy = -8; dy <= 8; dy++)
            for (int dx = -8; dx <= 8; dx++) {
                // Volta o ponto para a seta apontando para cima.
                double u = dx * cos + dy * sin, v = -dx * sin + dy * cos;
                boolean head = v >= -7 && v <= 0 && Math.abs(u) <= (v + 7) * 0.8;
                boolean stem = v > 0 && v <= 6 && Math.abs(u) <= 1.6;
                if (head || stem) p.fill(cx + dx, cy + dy, cx + dx + 1, cy + dy + 1, color);
            }
    }

    /** @param t 0 a 1 do tempo da faixa na tela */
    public static void banner(SpellUi.Painter p, int screenW, int y, String title, String sub, int accent,
                              float t) {
        if (t >= 1.0F) return;
        float open = Math.max(0.0F, Math.min(1.0F, Math.min(t * 8.0F, (1.0F - t) * 6.0F)));
        if (open < 0.05F) return;
        int full = Math.max(190, Math.max(p.width(title), p.width(sub)) + 70);
        int w = Math.round(full * open * open * (3 - 2 * open)), cx = screenW / 2;
        // A faixa abre do centro para os lados, com as pontas sumindo.
        for (int i = 0; i < 14; i++) {
            int half = w / 2 - i * w / 48;
            p.fill(cx - half, y, cx + half, y + 30, 0x1C120C1C);
        }
        p.fill(cx - w / 2, y, cx + w / 2, y + 1, 0xE0000000 | accent & 0xFFFFFF);
        p.fill(cx - w / 2, y + 29, cx + w / 2, y + 30, 0xE0000000 | accent & 0xFFFFFF);
        for (int side = -1; side <= 1; side += 2) diamond(p, cx + side * w / 2, y + 15, 4, accent);
        if (open < 0.8F) return;
        p.text(title, cx - p.width(title) / 2, y + 6, accent);
        p.text(sub, cx - p.width(sub) / 2, y + 18, TEXT);
    }

    /**
     * A tela de confronto: os dois nomes entram dos lados, em faixas inclinadas, com o placar no meio.
     * @param t 0 a 1 do tempo na tela
     */
    public static void versus(SpellUi.Painter p, int screenW, int y, String player, String rival, String rank,
                              int won, int lost, float t) {
        // Placar negativo: sem placar (o torneio mostra a chave ali).
        if (t >= 1.0F) return;
        float in = Math.min(1.0F, t * 6.0F), out = Math.max(0.0F, (t - 0.85F) / 0.15F);
        float away = (1 - in) * (1 - in) + out * out;
        int cx = screenW / 2, h = 46;
        int shift = Math.round(away * (cx + 40));
        for (int row = 0; row < h; row++) {
            int lean = (h / 2 - row) / 2;
            p.fill(-shift, y + row, cx - 3 + lean - shift, y + row + 1, 0xE0203A5E);
            p.fill(cx + 3 + lean + shift, y + row, screenW + shift, y + row + 1, 0xE05E2028);
        }
        p.fill(-shift, y - 2, cx + 8 - shift, y, 0xFF7FB4F0);
        p.fill(cx - 8 + shift, y + h, screenW + shift, y + h + 2, 0xFFF08A7F);
        p.text(player, cx - 34 - p.width(player) - shift, y + 19, TEXT);
        p.text(rival, cx + 34 + shift, y + 12, TEXT);
        p.text(rank, cx + 34 + shift, y + 26, GOLD);
        if (away > 0.05F) return;
        diamond(p, cx, y + h / 2, 20, GOLD);
        diamond(p, cx, y + h / 2, 17, 0xFF140F1F);
        p.text("VS", cx - p.width("VS") / 2, y + h / 2 - 4, GOLD);
        if (won < 0) return;
        String score = won + "  ×  " + lost;
        SpellUi.chamfer(p, cx - 28, y + h + 6, 56, 16, 4, 0xE0140F1F);
        p.text(score, cx - p.width(score) / 2, y + h + 10, TEXT);
    }

    /** A chave do torneio, no lugar do placar: as etapas vencidas, a de agora e as que faltam. */
    public static void ladder(SpellUi.Painter p, int screenW, int y, String[] rounds, int current) {
        int cell = 72, gap = 14, x = screenW / 2 - (rounds.length * cell + (rounds.length - 1) * gap) / 2;
        for (int i = 0; i < rounds.length; i++) {
            int left = x + i * (cell + gap), accent = i < current ? 0xFF7FD09A : i == current ? GOLD : 0xFF5A5068;
            SpellUi.chamfer(p, left - 1, y - 1, cell + 2, 18, 5, accent);
            SpellUi.chamfer(p, left, y, cell, 16, 4, 0xF0140F1F);
            p.text(rounds[i], left + cell / 2 - p.width(rounds[i]) / 2, y + 4, i == current ? TEXT : accent);
            if (i > 0) p.fill(left - gap + 1, y + 7, left - 1, y + 9, i <= current ? 0xFF7FD09A : 0xFF5A5068);
        }
    }

    private static void diamond(SpellUi.Painter p, int cx, int cy, int r, int color) {
        for (int dy = -r; dy <= r; dy++) {
            int half = r - Math.abs(dy);
            p.fill(cx - half, cy + dy, cx + half + 1, cy + dy + 1, color);
        }
    }
}
