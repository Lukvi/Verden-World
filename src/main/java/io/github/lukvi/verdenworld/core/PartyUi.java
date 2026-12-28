package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Desenho do painel do grupo (canto da tela) e da tela do grupo. Java puro, sobre o mesmo
 * pincel das telas de magia, para o jogo e a prévia em imagem usarem o mesmo desenho.
 */
public final class PartyUi {
    public static final int SCREEN_W = 316, SCREEN_H = 214;
    private static final int CARD_W = 118, CARD_H = 30, LIST_W = 96;
    private static final int GOLD = 0xFFFFD88A, TEXT = 0xFFF0EEE8, DIM = 0xFFA79FB4;

    /**
     * @param kind   figura do emblema (tipo da principal habilidade)
     * @param school cor do emblema
     * @param status "Seguindo", "Esperando", "Lutando", "Caído", "Longe"
     * @param recent habilidade usada há pouco; vazio se nenhuma
     * @param hired  companheiro contratado: não luta e não tem postura
     */
    public record Member(String id, String name, String race, String characterClass, String subclass, int level,
                         String temperament, String friendship, float health, float maxHealth, String status,
                         String stance, String kind, String school, List<String> abilities, String recent,
                         boolean waiting, boolean hired) {
        public float ratio() { return maxHealth <= 0 ? 0.0F : Math.max(0.0F, Math.min(1.0F, health / maxHealth)); }

        String effect() { return "art:" + kind + ":" + school + ":-"; }

        boolean down() { return status.equals("Caído"); }
    }

    public record Button(String id, String label, int x, int y, int w, int h) {
        public boolean contains(double mouseX, double mouseY) {
            return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
        }
    }

    private PartyUi() { }

    /** Painel permanente no canto esquerdo. */
    public static void hud(SpellUi.Painter p, int x, int y, List<Member> members) {
        for (int i = 0; i < members.size(); i++) {
            Member member = members.get(i);
            int top = y + i * (CARD_H + 4);
            int color = 0xFF000000 | ArcaneArts.color(member.school());
            SpellUi.chamfer(p, x, top, CARD_W, CARD_H, 4, 0xC00B0810);
            SpellUi.chamfer(p, x + 1, top + 1, CARD_W - 2, CARD_H - 2, 3, 0xD01C1628);
            p.fill(x + 1, top + 5, x + 3, top + CARD_H - 5, color);
            SpellUi.medallion(p, x + 5, top + 4, 22, member.effect(), !member.down());
            String level = member.hired() || member.level() <= 0 ? "" : "Nv " + member.level();
            int inner = CARD_W - 37;
            p.text(SpellUi.trim(p, member.name(), inner - p.width(level) - 4), x + 31, top + 4, TEXT);
            p.text(level, x + CARD_W - 5 - p.width(level), top + 4, GOLD);
            bar(p, x + 31, top + 14, inner, 4, member.ratio(), member.down());
            boolean flash = !member.recent().isEmpty();
            p.text(SpellUi.trim(p, flash ? "✦ " + member.recent() : member.status(), inner), x + 31, top + 20,
                    flash ? color : statusColor(member.status()));
        }
    }

    /** As três abas no alto da tela. */
    public static List<Button> tabs(int x, int y) {
        return List.of(new Button("aba_grupo", "Grupo", x + SCREEN_W - 184, y + 6, 56, 16),
                new Button("aba_jogadores", "Jogadores", x + SCREEN_W - 124, y + 6, 56, 16),
                new Button("aba_lacos", "Laços", x + SCREEN_W - 64, y + 6, 56, 16));
    }

    public static void tab(SpellUi.Painter p, Button button, boolean current, boolean hover) {
        if (!current) {
            button(p, button, hover, false);
            return;
        }
        SpellUi.chamfer(p, button.x(), button.y(), button.w(), button.h(), 3, GOLD);
        SpellUi.chamfer(p, button.x() + 1, button.y() + 1, button.w() - 2, button.h() - 2, 2, 0xFF6B5A82);
        p.text(button.label(), button.x() + (button.w() - p.width(button.label())) / 2,
                button.y() + (button.h() - 7) / 2, GOLD);
    }

    /** Botões da tela, já na posição; a lista de membros também são botões ("sel:N"). */
    public static List<Button> buttons(int x, int y, List<Member> members, int selected) {
        List<Button> buttons = new ArrayList<>();
        buttons.addAll(tabs(x, y));
        for (int i = 0; i < members.size(); i++)
            buttons.add(new Button("sel:" + i, "", x + 8, y + 32 + i * 43, LIST_W, 39));
        if (selected < 0 || selected >= members.size()) return buttons;
        Member member = members.get(selected);
        int left = x + LIST_W + 16, width = SCREEN_W - LIST_W - 24, half = (width - 6) / 2;
        int row1 = y + SCREEN_H - 44, row2 = y + SCREEN_H - 24;
        buttons.add(new Button(member.waiting() ? "seguir" : "esperar", member.waiting() ? "Siga-me" : "Espere aqui",
                left, row1, half, 17));
        if (!member.hired())
            buttons.add(new Button("postura", "Postura: " + member.stance(), left + half + 6, row1, half, 17));
        buttons.add(new Button("chamar", "Chamar", left, row2, half, 17));
        buttons.add(new Button("dispensar", "Dispensar", left + half + 6, row2, half, 17));
        return buttons;
    }

    public static void screen(SpellUi.Painter p, int x, int y, List<Member> members, int selected,
                              double mouseX, double mouseY) {
        SpellUi.panel(p, x, y, SCREEN_W, SCREEN_H);
        p.fill(x + 4, y + 4, x + SCREEN_W - 4, y + 24, 0xFF33284A);
        p.fill(x + 4, y + 24, x + SCREEN_W - 4, y + 25, 0xFFB08A4C);
        p.text("GRUPO", x + 12, y + 10, GOLD);
        long friends = members.stream().filter(member -> !member.hired()).count();
        String count = friends + "/" + PartyPolicy.MAX_MEMBERS;
        p.text(count, x + 52, y + 10, DIM);

        List<Button> buttons = buttons(x, y, members, selected);
        for (Button button : buttons)
            if (button.id().startsWith("aba_"))
                tab(p, button, button.id().equals("aba_grupo"), button.contains(mouseX, mouseY));
        for (int i = 0; i < 4; i++) {
            int top = y + 32 + i * 43;
            if (i >= members.size()) {
                if (i < PartyPolicy.MAX_MEMBERS) vacancy(p, x + 8, top);
                continue;
            }
            Member member = members.get(i);
            boolean chosen = i == selected;
            boolean hover = buttons.get(i + 3).contains(mouseX, mouseY);
            SpellUi.chamfer(p, x + 8, top, LIST_W, 39, 4, chosen ? 0xFFB08A4C : hover ? 0xFF6B5A82 : 0xFF0B0810);
            SpellUi.chamfer(p, x + 9, top + 1, LIST_W - 2, 37, 3, chosen ? 0xFF3A2E52 : 0xFF241D33);
            SpellUi.medallion(p, x + 12, top + 6, 24, member.effect(), !member.down());
            p.text(SpellUi.trim(p, member.name(), LIST_W - 36), x + 40, top + 7, chosen ? GOLD : TEXT);
            p.text(member.hired() ? "Contratado" : "Nv " + member.level(), x + 40, top + 18, DIM);
            bar(p, x + 40, top + 30, LIST_W - 38, 3, member.ratio(), member.down());
        }

        int left = x + LIST_W + 16, width = SCREEN_W - LIST_W - 24;
        SpellUi.chamfer(p, left - 4, y + 30, width + 8, SCREEN_H - 34, 4, 0xFF15101F);
        if (selected < 0 || selected >= members.size()) {
            int line = y + 80;
            for (String text : SpellUi.wrap(p, "Ninguém no grupo ainda. Converse, faça favores e dê presentes: "
                    + "um morador que confie em você aceita o convite.", width - 8, 6)) {
                p.text(text, left + 4, line, DIM);
                line += 11;
            }
            return;
        }
        Member member = members.get(selected);
        int color = 0xFF000000 | ArcaneArts.color(member.school());
        SpellUi.medallion(p, left + 2, y + 34, 38, member.effect(), !member.down());
        p.text(SpellUi.trim(p, member.name(), width - 48), left + 46, y + 36, GOLD);
        p.text(SpellUi.trim(p, member.race() + " · " + member.characterClass(), width - 48), left + 46, y + 48, TEXT);
        p.text(SpellUi.trim(p, member.hired() ? member.subclass() : member.subclass() + " · nível " + member.level(), width - 48), left + 46, y + 60, color);

        bar(p, left, y + 76, width, 9, member.ratio(), member.down());
        String hp = Math.round(member.health()) + " / " + Math.round(member.maxHealth());
        p.text(hp, left + (width - p.width(hp)) / 2, y + 77, TEXT);

        p.text(SpellUi.trim(p, member.temperament() + " · " + member.friendship(), width - 60), left, y + 91, DIM);
        p.text(member.status(), left + width - p.width(member.status()), y + 91, statusColor(member.status()));

        p.fill(left, y + 103, left + width, y + 104, 0x50B08A4C);
        p.text(member.hired() ? "Contratado" : "Habilidades", left, y + 108, GOLD);
        if (member.abilities().isEmpty()) {
            int line = y + 120;
            for (String text : SpellUi.wrap(p, member.hired() ? "Acompanha e conversa, mas não entra em lutas."
                    : "Luta só com a arma.", width, 3)) {
                p.text(text, left, line, DIM);
                line += 11;
            }
        }
        for (int i = 0; i < member.abilities().size() && i < 3; i++) {
            int top = y + 119 + i * 15;
            String name = member.abilities().get(i);
            boolean used = name.equals(member.recent());
            SpellUi.chamfer(p, left, top, width, 13, 3, used ? 0xFF000000 | SpellUi.shade(color & 0xFFFFFF, 0.45F) : 0xFF2A2140);
            p.fill(left + 4, top + 4, left + 9, top + 9, color);
            p.text(SpellUi.trim(p, name, width - 20), left + 14, top + 3, used ? 0xFFFFFFFF : TEXT);
        }

        for (Button button : buttons) {
            if (button.id().startsWith("sel:") || button.id().startsWith("aba_")) continue;
            button(p, button, button.contains(mouseX, mouseY), button.id().equals("dispensar"));
        }
    }

    public static void button(SpellUi.Painter p, Button button, boolean hover, boolean leave) {
        SpellUi.chamfer(p, button.x(), button.y(), button.w(), button.h(), 3,
                hover ? 0xFFFFD88A : leave ? 0xFF7A3B44 : 0xFF7C6238);
        SpellUi.chamfer(p, button.x() + 1, button.y() + 1, button.w() - 2, button.h() - 2, 2,
                hover ? 0xFF4A3A68 : 0xFF2A2140);
        String label = SpellUi.trim(p, button.label(), button.w() - 4);
        p.text(label, button.x() + (button.w() - p.width(label)) / 2, button.y() + (button.h() - 7) / 2,
                hover ? GOLD : TEXT);
    }

    private static void vacancy(SpellUi.Painter p, int x, int y) {
        for (int dash = 0; dash < LIST_W; dash += 8) {
            p.fill(x + dash, y, x + Math.min(LIST_W, dash + 4), y + 1, 0xFF4A3F5E);
            p.fill(x + dash, y + 38, x + Math.min(LIST_W, dash + 4), y + 39, 0xFF4A3F5E);
        }
        p.text("Vaga livre", x + (LIST_W - p.width("Vaga livre")) / 2, y + 16, 0xFF6E6480);
    }

    private static void bar(SpellUi.Painter p, int x, int y, int w, int h, float ratio, boolean down) {
        p.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF0B0810);
        p.fill(x, y, x + w, y + h, 0xFF2E2438);
        int filled = Math.round(w * ratio);
        if (filled <= 0) return;
        int color = down ? 0x6E6480 : ratio > 0.6F ? 0x57B85A : ratio > 0.3F ? 0xD9A93C : 0xC7434B;
        p.fill(x, y, x + filled, y + h, 0xFF000000 | color);
        p.fill(x, y, x + filled, y + Math.max(1, h / 3), 0xFF000000 | SpellUi.shade(color, 1.3F));
    }

    private static int statusColor(String status) {
        return switch (status) {
            case "Lutando" -> 0xFFFF9A7A;
            case "Caído" -> 0xFFC7434B;
            case "Longe", "Esperando" -> 0xFFA79FB4;
            default -> 0xFFB9D99A;
        };
    }
}
