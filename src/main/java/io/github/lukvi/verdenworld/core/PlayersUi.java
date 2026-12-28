package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.List;

/** Aba "Jogadores" da tela do grupo. Java puro, como as outras telas. */
public final class PlayersUi {
    private static final int GOLD = 0xFFFFD88A, TEXT = 0xFFF0EEE8, DIM = 0xFFA79FB4, ROSE = 0xFFE8708C;
    public static final int ROWS = 6;

    /**
     * @param ask    pedido que este jogador fez a você, já escrito; vazio se nenhum
     * @param status nome de {@link BondPolicy.Status}
     */
    public record Other(String id, String name, String about, String stage, String status, boolean friend,
                        boolean together, String ask, List<SocialPolicy.Action> actions) { }

    private PlayersUi() { }

    public static List<PartyUi.Button> buttons(int x, int y, List<Other> others, int selected, int scroll) {
        List<PartyUi.Button> buttons = new ArrayList<>(PartyUi.tabs(x, y));
        for (int row = 0; row < ROWS && scroll + row < others.size(); row++)
            buttons.add(new PartyUi.Button("sel:" + (scroll + row), "", x + 8, y + 30 + row * 30, 108, 27));
        if (selected < 0 || selected >= others.size()) return buttons;
        Other other = others.get(selected);
        int left = x + 126, width = PartyUi.SCREEN_W - 134, half = (width - 6) / 2;
        if (!other.ask().isEmpty()) {
            buttons.add(new PartyUi.Button("aceitar", "Aceitar", left, y + 97, half, 17));
            buttons.add(new PartyUi.Button("recusar", "Recusar", left + half + 6, y + 97, half, 17));
        }
        for (int i = 0; i < other.actions().size(); i++) {
            var action = other.actions().get(i);
            int rows = (other.actions().size() + 1) / 2;
            buttons.add(new PartyUi.Button(action.id(), action.label(), left + (i % 2) * (half + 6),
                    y + PartyUi.SCREEN_H - 6 - (rows - i / 2) * 20, half, 17));
        }
        return buttons;
    }

    public static void screen(SpellUi.Painter p, int x, int y, List<Other> others, int selected, int scroll,
                              double mouseX, double mouseY) {
        SpellUi.panel(p, x, y, PartyUi.SCREEN_W, PartyUi.SCREEN_H);
        p.fill(x + 4, y + 4, x + PartyUi.SCREEN_W - 4, y + 24, 0xFF33284A);
        p.fill(x + 4, y + 24, x + PartyUi.SCREEN_W - 4, y + 25, 0xFFB08A4C);
        p.text("JOGADORES", x + 12, y + 10, GOLD);
        List<PartyUi.Button> buttons = buttons(x, y, others, selected, scroll);
        for (PartyUi.Button button : buttons) {
            boolean hover = button.contains(mouseX, mouseY);
            if (button.id().startsWith("aba_")) {
                PartyUi.tab(p, button, button.id().equals("aba_jogadores"), hover);
            } else if (button.id().startsWith("sel:")) {
                int index = Integer.parseInt(button.id().substring(4));
                Other other = others.get(index);
                boolean chosen = index == selected, romance = !other.status().equals("NONE");
                SpellUi.chamfer(p, button.x(), button.y(), button.w(), button.h(), 4,
                        chosen ? (romance ? ROSE : 0xFFB08A4C) : hover ? 0xFF6B5A82 : 0xFF0B0810);
                SpellUi.chamfer(p, button.x() + 1, button.y() + 1, button.w() - 2, button.h() - 2, 3,
                        chosen ? 0xFF3A2E52 : 0xFF241D33);
                p.text(SpellUi.trim(p, other.name(), button.w() - 20), button.x() + 6, button.y() + 4,
                        chosen ? GOLD : TEXT);
                p.text(SpellUi.trim(p, other.stage(), button.w() - 12), button.x() + 6, button.y() + 15,
                        romance ? ROSE : DIM);
                // Aviso de pedido esperando resposta.
                if (!other.ask().isEmpty()) p.fill(button.x() + button.w() - 10, button.y() + 5,
                        button.x() + button.w() - 5, button.y() + 10, GOLD);
            }
        }

        int left = x + 126, width = PartyUi.SCREEN_W - 134;
        SpellUi.chamfer(p, left - 4, y + 29, width + 8, PartyUi.SCREEN_H - 33, 4, 0xFF15101F);
        if (selected < 0 || selected >= others.size()) {
            int line = y + 80;
            for (String text : SpellUi.wrap(p, "Nenhum outro jogador no mundo agora. Quando alguém entrar, "
                    + "aparece aqui.", width - 8, 4)) {
                p.text(text, left + 4, line, DIM);
                line += 11;
            }
            return;
        }
        Other other = others.get(selected);
        boolean romance = !other.status().equals("NONE");
        p.text(SpellUi.trim(p, other.name(), width), left, y + 35, GOLD);
        p.text(SpellUi.trim(p, other.about(), width), left, y + 47, DIM);
        p.text(SpellUi.trim(p, other.stage() + (other.together() ? " · no seu grupo" : ""), width), left, y + 59,
                romance ? ROSE : TEXT);
        p.fill(left, y + 71, left + width, y + 72, 0x50B08A4C);
        if (!other.ask().isEmpty()) {
            int line = y + 75;
            for (String text : SpellUi.wrap(p, other.name() + " " + other.ask() + ".", width, 2)) {
                p.text(text, left, line, GOLD);
                line += 9;
            }
        }
        for (PartyUi.Button button : buttons) {
            if (button.id().startsWith("sel:") || button.id().startsWith("aba_")) continue;
            boolean hover = button.contains(mouseX, mouseY);
            boolean leave = button.id().equals("terminar") || button.id().equals("bloquear")
                    || button.id().equals("desfazer") || button.id().equals("recusar");
            PartyUi.button(p, button, hover, leave);
        }
    }
}
