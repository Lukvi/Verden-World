package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Desenho da caixa de conversa e da tela de laços. Java puro, sobre o mesmo pincel do
 * grupo, para o jogo e a prévia em imagem usarem o mesmo desenho.
 */
public final class BondUi {
    private static final int GOLD = 0xFFFFD88A, TEXT = 0xFFF0EEE8, DIM = 0xFFA79FB4, ROSE = 0xFFE8708C;
    public static final int PORTRAIT_W = 62, PORTRAIT_H = 78;

    /** O cartão de quem está falando. {@code status} é o nome de {@link BondPolicy.Status}. */
    public record Card(String name, String role, String stage, int affinity, String status, String temperament,
                       int chatsLeft) {
        boolean romance() { return !status.equals("NONE"); }
    }

    /** Uma pessoa na tela de laços. */
    public record Tie(String name, String stage, int affinity, String status, String temperament, String role,
                      String likes, String dislikes, String gifts, String next) { }

    /** Posição da caixa, do retrato e das respostas. */
    public record Layout(int x, int y, int w, int h, List<String> lines, List<PartyUi.Button> buttons) {
        public int portraitX() { return x + 8; }

        public int portraitY() { return y + 8; }
    }

    private BondUi() { }

    public static Layout dialogue(SpellUi.Painter p, int screenW, int screenH, List<String> text,
                                  List<String[]> options) {
        int w = Math.min(388, screenW - 12);
        int x = (screenW - w) / 2;
        int textWidth = w - PORTRAIT_W - 30;
        List<String> lines = new ArrayList<>();
        for (String line : text) lines.addAll(SpellUi.wrap(p, line, textWidth, 5));
        int rows = (options.size() + 2) / 3;
        int top = Math.max(PORTRAIT_H + 16, 44 + Math.min(lines.size(), 7) * 11);
        int h = top + rows * 19 + 6;
        int y = Math.max(4, screenH - h - 34);
        int buttonW = (w - 16 - 8) / 3;
        List<PartyUi.Button> buttons = new ArrayList<>();
        for (int i = 0; i < options.size(); i++)
            buttons.add(new PartyUi.Button(options.get(i)[0], options.get(i)[1], x + 8 + (i % 3) * (buttonW + 4),
                    y + top + (i / 3) * 19, buttonW, 16));
        return new Layout(x, y, w, h, lines.size() > 7 ? lines.subList(0, 7) : lines, buttons);
    }

    public static void dialogue(SpellUi.Painter p, Layout at, Card card, double mouseX, double mouseY) {
        SpellUi.panel(p, at.x(), at.y(), at.w(), at.h());
        int px = at.portraitX(), py = at.portraitY();
        SpellUi.chamfer(p, px - 1, py - 1, PORTRAIT_W + 2, PORTRAIT_H + 2, 4, card.romance() ? ROSE : 0xFFB08A4C);
        SpellUi.chamfer(p, px, py, PORTRAIT_W, PORTRAIT_H, 4, 0xFF2A2140);
        p.fill(px + 2, py + PORTRAIT_H - 14, px + PORTRAIT_W - 2, py + PORTRAIT_H - 2, 0xFF1C1628);

        int left = px + PORTRAIT_W + 10, right = at.x() + at.w() - 10;
        int badge = p.width(card.stage()) + 10;
        p.text(SpellUi.trim(p, card.name(), right - left - badge - 4), left, at.y() + 9, GOLD);
        SpellUi.chamfer(p, right - badge, at.y() + 6, badge, 13, 3, card.romance() ? 0xFF7A3B55 : 0xFF3F3360);
        p.text(card.stage(), right - badge + 5, at.y() + 9, TEXT);
        p.text(SpellUi.trim(p, card.role(), right - left), left, at.y() + 20, DIM);
        hearts(p, left, at.y() + 31, card.affinity(), card.romance());
        String temper = card.temperament();
        p.text(temper, right - p.width(temper), at.y() + 31, DIM);
        for (int i = 0; i < BondPolicy.CHATS_PER_DAY && card.chatsLeft() >= 0; i++)
            p.fill(right - p.width(temper) - 8 - i * 7, at.y() + 33, right - p.width(temper) - 4 - i * 7,
                    at.y() + 37, i < card.chatsLeft() ? GOLD : 0xFF4A3F5E);
        p.fill(left, at.y() + 41, right, at.y() + 42, 0x50B08A4C);
        for (int i = 0; i < at.lines().size(); i++) p.text(at.lines().get(i), left, at.y() + 46 + i * 11, TEXT);

        for (PartyUi.Button button : at.buttons()) button(p, button, button.contains(mouseX, mouseY));
    }

    private static void button(SpellUi.Painter p, PartyUi.Button button, boolean hover) {
        int edge = switch (button.id()) {
            case "flerte", "namorar", "noivar", "casar", "morar", "vinculo" -> 0xFF9A4A68;
            case "terminar", "terminar_sim" -> 0xFF7A3B44;
            case "adeus", "voltar" -> 0xFF4A3F5E;
            default -> 0xFF7C6238;
        };
        SpellUi.chamfer(p, button.x(), button.y(), button.w(), button.h(), 3, hover ? GOLD : edge);
        SpellUi.chamfer(p, button.x() + 1, button.y() + 1, button.w() - 2, button.h() - 2, 2,
                hover ? 0xFF4A3A68 : 0xFF2A2140);
        String label = SpellUi.trim(p, button.label(), button.w() - 4);
        p.text(label, button.x() + (button.w() - p.width(label)) / 2, button.y() + 4, hover ? GOLD : TEXT);
    }

    /** Dez corações; metade cheia não existe, para ler de relance. */
    public static void hearts(SpellUi.Painter p, int x, int y, int affinity, boolean romance) {
        int full = BondPolicy.hearts(affinity);
        String[] shape = {".##.##.", "#######", "#######", ".#####.", "..###..", "...#..."};
        for (int i = 0; i < BondPolicy.HEARTS; i++) {
            int color = i >= full ? 0xFF4A3F5E : romance ? ROSE : 0xFFD9555F;
            for (int row = 0; row < shape.length; row++)
                for (int col = 0; col < shape[row].length(); col++)
                    if (shape[row].charAt(col) == '#')
                        p.fill(x + i * 9 + col, y + row, x + i * 9 + col + 1, y + row + 1, color);
            if (i < full) p.fill(x + i * 9 + 1, y + 1, x + i * 9 + 3, y + 2, 0x90FFFFFF);
        }
    }

    public static final int ROWS = 5;

    /** Lista de laços à esquerda (botões "sel:N") e abas no topo. */
    public static List<PartyUi.Button> tieButtons(int x, int y, int count, int scroll) {
        List<PartyUi.Button> buttons = new ArrayList<>();
        buttons.add(new PartyUi.Button("aba_grupo", "Grupo", x + PartyUi.SCREEN_W - 124, y + 6, 56, 16));
        for (int row = 0; row < ROWS && scroll + row < count; row++)
            buttons.add(new PartyUi.Button("sel:" + (scroll + row), "", x + 8, y + 30 + row * 36, 108, 33));
        return buttons;
    }

    public static void ties(SpellUi.Painter p, int x, int y, List<Tie> ties, int selected, int scroll,
                            double mouseX, double mouseY) {
        SpellUi.panel(p, x, y, PartyUi.SCREEN_W, PartyUi.SCREEN_H);
        p.fill(x + 4, y + 4, x + PartyUi.SCREEN_W - 4, y + 24, 0xFF33284A);
        p.fill(x + 4, y + 24, x + PartyUi.SCREEN_W - 4, y + 25, 0xFFB08A4C);
        p.text("SEUS LAÇOS", x + 12, y + 10, GOLD);
        for (PartyUi.Button button : tieButtons(x, y, ties.size(), scroll)) {
            boolean hover = button.contains(mouseX, mouseY);
            if (button.id().equals("aba_grupo")) {
                button(p, button, hover);
                continue;
            }
            int index = Integer.parseInt(button.id().substring(4));
            Tie tie = ties.get(index);
            boolean chosen = index == selected, romance = !tie.status().equals("NONE");
            SpellUi.chamfer(p, button.x(), button.y(), button.w(), button.h(), 4,
                    chosen ? (romance ? ROSE : 0xFFB08A4C) : hover ? 0xFF6B5A82 : 0xFF0B0810);
            SpellUi.chamfer(p, button.x() + 1, button.y() + 1, button.w() - 2, button.h() - 2, 3,
                    chosen ? 0xFF3A2E52 : 0xFF241D33);
            p.text(SpellUi.trim(p, tie.name(), button.w() - 12), button.x() + 6, button.y() + 5,
                    chosen ? GOLD : TEXT);
            hearts(p, button.x() + 6, button.y() + 20, tie.affinity(), romance);
        }
        SpellUi.chamfer(p, x + PartyUi.SCREEN_W - 64, y + 6, 56, 16, 3, GOLD);
        p.text("Laços", x + PartyUi.SCREEN_W - 36 - p.width("Laços") / 2, y + 10, 0xFF241D33);

        int left = x + 126, width = PartyUi.SCREEN_W - 134;
        SpellUi.chamfer(p, left - 4, y + 29, width + 8, PartyUi.SCREEN_H - 33, 4, 0xFF15101F);
        if (selected < 0 || selected >= ties.size()) {
            int line = y + 80;
            for (String text : SpellUi.wrap(p, "Você ainda não conhece ninguém. Vá a um povoado e puxe conversa.",
                    width - 8, 4)) {
                p.text(text, left + 4, line, DIM);
                line += 11;
            }
            return;
        }
        Tie tie = ties.get(selected);
        boolean romance = !tie.status().equals("NONE");
        p.text(SpellUi.trim(p, tie.name(), width), left, y + 35, GOLD);
        p.text(SpellUi.trim(p, tie.stage() + " · " + tie.temperament(), width), left, y + 47, romance ? ROSE : TEXT);
        p.text(SpellUi.trim(p, tie.role(), width), left, y + 59, DIM);
        hearts(p, left, y + 72, tie.affinity(), romance);
        String points = tie.affinity() + "";
        p.text(points, left + width - p.width(points), y + 72, DIM);
        int line = y + 86;
        line = field(p, "Gosta de", tie.likes(), left, line, width);
        line = field(p, "Não curte", tie.dislikes(), left, line, width);
        line = field(p, "Presentes", tie.gifts(), left, line, width);
        p.fill(left, line + 1, left + width, line + 2, 0x50B08A4C);
        line += 6;
        p.text("Próximo passo", left, line, GOLD);
        for (String text : SpellUi.wrap(p, tie.next(), width, 3)) {
            line += 11;
            p.text(text, left, line, TEXT);
        }
    }

    private static int field(SpellUi.Painter p, String label, String value, int x, int y, int width) {
        p.text(label, x, y, GOLD);
        for (String text : SpellUi.wrap(p, value.isEmpty() ? "ainda não descobriu" : value, width, 2)) {
            y += 10;
            p.text(text, x, y, value.isEmpty() ? DIM : TEXT);
        }
        return y + 13;
    }
}
