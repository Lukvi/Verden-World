package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Desenho da conversa em estilo de jogo: tarjas de cinema, legenda com o nome de quem fala,
 * respostas numeradas à direita e o cartão do laço no alto. Java puro, sobre o mesmo pincel
 * das outras telas, para a prévia em imagem usar o mesmo desenho.
 */
public final class TalkUi {
    private static final int GOLD = 0xFFFFD88A, TEXT = 0xFFF4F0E6, DIM = 0xFFB4ACC0, ROSE = 0xFFE8708C;
    public static final int PAGE_LINES = 3;

    /** O cartão de quem está falando. {@code status} é o nome de {@link BondPolicy.Status}. */
    public record Card(String name, String role, String stage, int affinity, String status, String temperament,
                       int chatsLeft) {
        boolean romance() { return !status.equals("NONE"); }
    }

    /** Medidas da tela: onde vai a legenda e onde ficam as respostas. */
    public record Layout(int screenW, int screenH, int textX, int textW, List<PartyUi.Button> options) { }

    private TalkUi() { }

    public static Layout layout(int screenW, int screenH, List<String[]> options) {
        int optionW = Math.max(112, Math.min(176, screenW * 34 / 100));
        int count = Math.max(1, options.size());
        int row = Math.max(11, Math.min(18, (screenH - 76) / count));
        int top = screenH - 14 - count * row;
        List<PartyUi.Button> buttons = new ArrayList<>();
        for (int i = 0; i < options.size(); i++)
            buttons.add(new PartyUi.Button(options.get(i)[0], options.get(i)[1], screenW - optionW - 10,
                    top + i * row, optionW, row - 2));
        return new Layout(screenW, screenH, 16, screenW - optionW - 42, buttons);
    }

    /** Quebra cada fala em páginas curtas, como legenda: ninguém lê um parágrafo de uma vez. */
    public static List<List<String>> pages(SpellUi.Painter p, List<String> speech, int width) {
        List<List<String>> pages = new ArrayList<>();
        for (String text : speech) {
            if (text.isBlank()) continue;
            List<String> lines = SpellUi.wrap(p, text, width, 40);
            for (int i = 0; i < lines.size(); i += PAGE_LINES)
                pages.add(lines.subList(i, Math.min(lines.size(), i + PAGE_LINES)));
        }
        if (pages.isEmpty()) pages.add(List.of("…"));
        return pages;
    }

    public static int length(List<String> page) {
        int length = 0;
        for (String line : page) length += line.length();
        return length;
    }

    /**
     * @param open    0 a 1: as tarjas entrando
     * @param typed   quantas letras da página já apareceram
     * @param choices 0 a 1: as respostas deslizando para dentro; 0 enquanto a fala não terminou
     */
    public static void draw(SpellUi.Painter p, Layout at, Card card, List<String> page, int typed, float open,
                            boolean more, float choices, int selected, float age, boolean you) {
        int w = at.screenW(), h = at.screenH();
        int bar = Math.round(h / 11.0F * open);
        p.fill(0, 0, w, bar, 0xFF050308);
        p.fill(0, bar, w, bar + 1, 0x90B08A4C);
        // Sombra que sobe do rodapé, em degraus, para a legenda ler sobre qualquer cenário.
        int fade = 96;
        for (int i = 0; i < fade; i += 4) {
            int alpha = (int) (225.0F * open * (i + 4) / fade);
            p.fill(0, h - fade + i, w, h - fade + i + 4, alpha << 24 | 0x07050C);
        }
        p.fill(0, h - 8, w, h, 0xFF050308);
        if (open < 0.6F) return;

        card(p, card, bar);
        subtitle(p, at, card, page, typed, more, age, you);
        if (choices > 0.0F) options(p, at, choices, selected, age);
    }

    private static void card(SpellUi.Painter p, Card card, int bar) {
        boolean romance = card.romance();
        int x = 10, y = bar + 8;
        int w = Math.max(134, p.width(card.name()) + p.width(card.stage()) + 34);
        SpellUi.chamfer(p, x - 1, y - 1, w + 2, 40, 5, romance ? 0xC0E8708C : 0xA0B08A4C);
        SpellUi.chamfer(p, x, y, w, 38, 4, 0xD0140F1F);
        p.text(card.name(), x + 8, y + 5, GOLD);
        int badge = p.width(card.stage()) + 8;
        SpellUi.chamfer(p, x + w - badge - 5, y + 3, badge, 12, 3, romance ? 0xFF7A3B55 : 0xFF3F3360);
        p.text(card.stage(), x + w - badge - 1, y + 5, TEXT);
        BondUi.hearts(p, x + 8, y + 17, card.affinity(), romance);
        p.text(card.temperament(), x + 8, y + 26, DIM);
        for (int i = 0; i < BondPolicy.CHATS_PER_DAY && card.chatsLeft() >= 0; i++)
            diamond(p, x + w - 10 - i * 9, y + 30, 3, i < card.chatsLeft() ? GOLD : 0xFF4A3F5E);
    }

    private static void subtitle(SpellUi.Painter p, Layout at, Card card, List<String> page, int typed,
                                 boolean more, float age, boolean you) {
        int bottom = at.screenH() - 18;
        int top = bottom - PAGE_LINES * 12;
        int x = at.textX();
        String name = you ? "Você" : card.name();
        int tone = you ? 0xFF8FC4F0 : card.romance() ? ROSE : GOLD;
        diamond(p, x + 3, top - 9, 3, tone);
        p.text(name, x + 11, top - 13, tone);
        int after = x + 11 + p.width(name) + 8;
        if (!you) p.text(SpellUi.trim(p, card.role(), Math.max(0, x + at.textW() - after)), after, top - 13, DIM);
        // Filete que se apaga para a direita.
        for (int i = 0; i < 8; i++)
            p.fill(x + at.textW() * i / 8, top - 3, x + at.textW() * (i + 1) / 8, top - 2,
                    (0xB0 - i * 0x14) << 24 | 0xB08A4C);
        int left = typed;
        for (int i = 0; i < page.size() && left > 0; i++) {
            String line = page.get(i);
            p.text(line.substring(0, Math.min(left, line.length())), x, top + 2 + i * 12, TEXT);
            left -= line.length();
        }
        if (more && typed >= length(page)) {
            int bob = (int) (Math.sin(age * 0.3F) * 2.0F);
            int cx = x + at.textW() - 6, cy = bottom - 8 + bob;
            for (int i = 0; i < 4; i++) p.fill(cx - 3 + i, cy + i, cx + 4 - i, cy + i + 1, GOLD);
        }
    }

    private static void options(SpellUi.Painter p, Layout at, float choices, int selected, float age) {
        for (int i = 0; i < at.options().size(); i++) {
            PartyUi.Button option = at.options().get(i);
            // Uma depois da outra, vindo da direita.
            float in = Math.max(0.0F, Math.min(1.0F, choices * (1.0F + at.options().size() * 0.12F) - i * 0.12F));
            if (in <= 0.0F) continue;
            boolean chosen = i == selected;
            int x = option.x() + Math.round((1.0F - in) * (1.0F - in) * (option.w() + 16)) - (chosen ? 6 : 0);
            int w = option.w() + (chosen ? 6 : 0);
            int accent = accent(option.id());
            SpellUi.chamfer(p, x - 1, option.y() - 1, w + 2, option.h() + 2, 4,
                    chosen ? GOLD : 0x70000000 | accent & 0xFFFFFF);
            SpellUi.chamfer(p, x, option.y(), w, option.h(), 3, chosen ? 0xF03A2C58 : 0xD0150F21);
            p.fill(x + 3, option.y() + 2, x + 5, option.y() + option.h() - 2, accent);
            int middle = option.y() + (option.h() - 8) / 2;
            if (i < 9) p.text(Integer.toString(i + 1), x + 9, middle, chosen ? GOLD : 0xFF8A8296);
            p.text(SpellUi.trim(p, option.label(), w - 32), x + 19, middle, chosen ? 0xFFFFFFFF : TEXT);
            if (chosen) diamond(p, x - 7 + (int) (Math.sin(age * 0.3F) * 1.5F), option.y() + option.h() / 2, 3, GOLD);
        }
    }

    public static int accent(String id) {
        return switch (id) {
            case "flerte", "namorar", "noivar", "casar", "morar", "vinculo" -> ROSE;
            case "ajuda", "aceitar", "entregar", "entregar_carta" -> 0xFFE8B84C;
            case "presentear", "convidar", "grupo" -> 0xFF6FBF8A;
            case "terminar", "terminar_sim", "abandonar" -> 0xFFC05A5A;
            case "adeus", "voltar" -> 0xFF6E6684;
            default -> 0xFF6FA0D8;
        };
    }

    /** A faixa que desce avisando como a pessoa recebeu o que você disse. */
    public static void reaction(SpellUi.Painter p, String name, String mood, float t, int screenW, int screenH) {
        if (mood.isEmpty() || t >= 1.0F) return;
        String text = switch (mood) {
            case "love" -> "♥  " + name + " adorou isso";
            case "like" -> "✦  " + name + " gostou";
            case "dislike" -> "✖  " + name + " não gostou";
            default -> "";
        };
        if (text.isEmpty()) return;
        int color = mood.equals("love") ? ROSE : mood.equals("like") ? 0xFF8FD6A0 : 0xFFD07A6A;
        float slide = Math.min(1.0F, Math.min(t * 7.0F, (1.0F - t) * 7.0F));
        // No canto oposto ao cartão, para um não cobrir o outro.
        int w = p.width(text) + 28, x = screenW - w - 10;
        int y = Math.round(screenH / 11.0F + 6 - (1.0F - slide) * (screenH / 11.0F + 30));
        SpellUi.chamfer(p, x - 1, y - 1, w + 2, 20, 7, color);
        SpellUi.chamfer(p, x, y, w, 18, 6, 0xF0171020);
        p.text(text, x + 14, y + 5, color);
    }

    /** O ganho de amizade que sobe e some ao lado do cartão. */
    public static void gain(SpellUi.Painter p, int hearts, float t, int screenH) {
        if (t >= 1.0F) return;
        int alpha = (int) (255 * Math.min(1.0F, (1.0F - t) * 2.0F));
        if (alpha < 24) return;
        int y = screenH / 11 + 62 - (int) (t * 18);
        p.text("♥ +" + hearts, 16, y, alpha << 24 | 0xE8708C);
    }

    private static void diamond(SpellUi.Painter p, int cx, int cy, int r, int color) {
        for (int dy = -r; dy <= r; dy++) {
            int half = r - Math.abs(dy);
            p.fill(cx - half, cy + dy, cx + half + 1, cy + dy + 1, color);
        }
    }
}
