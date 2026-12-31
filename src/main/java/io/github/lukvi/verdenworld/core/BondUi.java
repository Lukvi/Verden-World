package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Desenho da tela de laços e dos corações. Java puro, sobre o mesmo pincel do
 * grupo, para o jogo e a prévia em imagem usarem o mesmo desenho.
 */
public final class BondUi {
    private static final int GOLD = 0xFFFFD88A, TEXT = 0xFFF0EEE8, DIM = 0xFFA79FB4, ROSE = 0xFFE8708C;
    /** Uma pessoa na tela de laços. */
    public record Tie(String name, String stage, int affinity, String status, String temperament, String role,
                      String likes, String dislikes, String gifts, String next) { }

    private BondUi() { }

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
        buttons.addAll(PartyUi.tabs(x, y));
        for (int row = 0; row < ROWS && scroll + row < count; row++)
            buttons.add(new PartyUi.Button("sel:" + (scroll + row), "", x + 8, y + 30 + row * 36, 108, 33));
        return buttons;
    }

    public static void ties(SpellUi.Painter p, int x, int y, List<Tie> ties, int selected, int scroll,
                            double mouseX, double mouseY) {
        SpellUi.panel(p, x, y, PartyUi.SCREEN_W, PartyUi.SCREEN_H);
        p.fill(x + 4, y + 4, x + PartyUi.SCREEN_W - 4, y + 24, 0xFF33284A);
        p.fill(x + 4, y + 24, x + PartyUi.SCREEN_W - 4, y + 25, 0xFFB08A4C);
        p.text("LAÇOS", x + 12, y + 10, GOLD);
        for (PartyUi.Button button : tieButtons(x, y, ties.size(), scroll)) {
            boolean hover = button.contains(mouseX, mouseY);
            if (button.id().startsWith("aba_")) {
                PartyUi.tab(p, button, button.id().equals("aba_lacos"), hover);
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
