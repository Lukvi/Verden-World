package io.github.lukvi.verdenworld.core;

import io.github.lukvi.verdenworld.core.SkyPolicy.Sign;
import io.github.lukvi.verdenworld.core.SkyPolicy.State;

import java.util.List;
import java.util.Set;

/** A tela do céu: as constelações lado a lado, ligadas por traços de luz, e a estrela apontada embaixo. */
public final class SkyUi {
    private static final int TEXT = 0xFFF4F0E6, DIM = 0xFF9C96B4, GOLD = 0xFFFFD88A;
    private static final int[] SHIFT = {-9, 11, -3};

    private SkyUi() { }

    private static int column(int screenW) {
        return Math.min(92, (screenW - 8) / Sign.values().length);
    }

    /** {x, y} da estrela; o primeiro degrau fica embaixo. */
    public static int[] starAt(int sign, int tier, int screenW, int screenH) {
        int w = column(screenW), left = (screenW - w * Sign.values().length) / 2;
        int top = 70, bottom = screenH - 78;
        int x = left + w * sign + w / 2 + (sign % 2 == 0 ? SHIFT[tier] : -SHIFT[tier]);
        return new int[] {x, bottom - (bottom - top) * tier / 2};
    }

    /** {constelação, degrau} sob o cursor, ou null. */
    public static int[] hit(double mx, double my, int screenW, int screenH) {
        for (int s = 0; s < Sign.values().length; s++)
            for (int t = 0; t < 3; t++) {
                int[] at = starAt(s, t, screenW, screenH);
                if (Math.abs(mx - at[0]) <= 10 && Math.abs(my - at[1]) <= 10) return new int[] {s, t};
            }
        return null;
    }

    private static int alpha(int color, int a) {
        return a << 24 | color & 0xFFFFFF;
    }

    private static void line(SpellUi.Painter p, int[] a, int[] b, int argb) {
        int steps = Math.max(Math.abs(b[0] - a[0]), Math.abs(b[1] - a[1]));
        for (int i = 10; i <= steps - 10; i++) {
            int x = a[0] + (b[0] - a[0]) * i / steps, y = a[1] + (b[1] - a[1]) * i / steps;
            p.fill(x, y, x + 1, y + 1, argb);
        }
    }

    /** Uma estrela de quatro pontas; acesa, ganha brilho em volta. */
    private static void star(SpellUi.Painter p, int x, int y, int reach, int color, boolean glow) {
        if (glow) {
            SpellUi.chamfer(p, x - 9, y - 9, 19, 19, 7, alpha(color, 0x22));
            SpellUi.chamfer(p, x - 6, y - 6, 13, 13, 5, alpha(color, 0x38));
        }
        p.fill(x, y - reach, x + 1, y + reach + 1, color);
        p.fill(x - reach, y, x + reach + 1, y + 1, color);
        p.fill(x - 2, y - 1, x + 3, y + 2, color);
        p.fill(x - 1, y - 2, x + 2, y + 3, color);
        if (glow) p.fill(x - 1, y - 1, x + 2, y + 2, 0xFFFFFFFF);
    }

    /** @param age em tiques, para o céu cintilar */
    public static void sky(SpellUi.Painter p, int screenW, int screenH, PlayerProgress progress, Set<String> lit,
                           int[] hover, int age) {
        p.fill(0, 0, screenW, screenH, 0xF0070A18);
        p.fill(0, screenH / 2, screenW, screenH, 0x30101838);
        // Estrelas de fundo, sempre nos mesmos lugares, piscando cada uma no seu tempo.
        for (int i = 0; i < 110; i++) {
            int x = Math.floorMod(i * 7919 + i * i * 31, screenW), y = Math.floorMod(i * 4241 + i * i * 17, screenH);
            int twinkle = 40 + (int) (50 * (1 + Math.sin(age * 0.08 + i * 1.7)));
            p.fill(x, y, x + 1, y + 1, alpha(0xC8D4FF, twinkle));
        }
        int points = SkyPolicy.points(progress.totalLevels(), lit.size());
        String title = "O CÉU DE VERDEN";
        p.text(title, (screenW - p.width(title)) / 2, 8, GOLD);
        String left = points == 0 ? "Pratique suas habilidades para acender mais"
                : points == 1 ? "1 estrela para acender" : points + " estrelas para acender";
        p.text(left, (screenW - p.width(left)) / 2, 20, points == 0 ? DIM : TEXT);
        Sign[] signs = Sign.values();
        int w = column(screenW);
        for (int s = 0; s < signs.length; s++) {
            Sign sign = signs[s];
            int level = sign.level(progress), cx = (screenW - w * signs.length) / 2 + w * s + w / 2;
            String name = SpellUi.trim(p, sign.title, w - 2);
            p.text(name, cx - p.width(name) / 2, 36, sign.color);
            String rank = "nível " + level;
            p.text(rank, cx - p.width(rank) / 2, 46, DIM);
            for (int t = 1; t < 3; t++)
                line(p, starAt(s, t - 1, screenW, screenH), starAt(s, t, screenW, screenH),
                        lit.contains(sign.stars.get(t).id()) ? alpha(sign.color, 0xD0) : 0x405868A0);
            for (int t = 0; t < 3; t++) {
                int[] at = starAt(s, t, screenW, screenH);
                State state = SkyPolicy.state(sign, t, level, lit, points);
                boolean over = hover != null && hover[0] == s && hover[1] == t;
                int pulse = (int) (2 * (1 + Math.sin(age * 0.2)) / 2 + 0.5);
                switch (state) {
                    case LIT -> star(p, at[0], at[1], 6, sign.color, true);
                    case READY -> star(p, at[0], at[1], 4 + pulse, alpha(sign.color, 0xE0), false);
                    case NO_POINT -> star(p, at[0], at[1], 4, alpha(sign.color, 0x80), false);
                    case LOCKED -> star(p, at[0], at[1], 3, 0xFF4A527A, false);
                }
                if (over) {
                    p.fill(at[0] - 9, at[1] + 9, at[0] + 10, at[1] + 10, GOLD);
                }
            }
        }
        footer(p, screenW, screenH, progress, lit, hover, points);
    }

    private static void footer(SpellUi.Painter p, int screenW, int screenH, PlayerProgress progress,
                               Set<String> lit, int[] hover, int points) {
        int w = Math.min(340, screenW - 12), x = (screenW - w) / 2, y = screenH - 58;
        int accent = hover == null ? 0xFF6870A8 : Sign.values()[hover[0]].color;
        SpellUi.chamfer(p, x - 1, y - 1, w + 2, 54, 7, alpha(accent, 0xB0));
        SpellUi.chamfer(p, x, y, w, 52, 6, 0xF00E1226);
        if (hover == null) {
            String hint = "Aponte uma estrela para ver o que ela dá";
            p.text(hint, (screenW - p.width(hint)) / 2, y + 22, DIM);
            return;
        }
        Sign sign = Sign.values()[hover[0]];
        var star = sign.stars.get(hover[1]);
        p.text(star.name(), x + 10, y + 7, GOLD);
        String feeds = SpellUi.trim(p, sign.feeds, w - 30 - p.width(star.name()));
        p.text(feeds, x + w - 10 - p.width(feeds), y + 7, DIM);
        List<String> lines = SpellUi.wrap(p, star.effect(), w - 20, 2);
        for (int i = 0; i < lines.size(); i++) p.text(lines.get(i), x + 10, y + 19 + i * 10, TEXT);
        int level = sign.level(progress);
        String foot = switch (SkyPolicy.state(sign, hover[1], level, lit, points)) {
            case LIT -> "Acesa";
            case READY -> "Clique para acender";
            case NO_POINT -> "Falta uma estrela para gastar";
            case LOCKED -> level < SkyPolicy.REQUIRED[hover[1]]
                    ? "Pede nível " + SkyPolicy.REQUIRED[hover[1]] + " (você tem " + level + ")"
                    : "Acenda a de baixo primeiro";
        };
        p.text(foot, x + 10, y + 40, accent);
    }
}
