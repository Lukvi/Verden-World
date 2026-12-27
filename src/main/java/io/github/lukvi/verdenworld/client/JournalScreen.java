package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.FamePolicy;
import io.github.lukvi.verdenworld.core.QuestPolicy;
import io.github.lukvi.verdenworld.event.JournalService;
import io.github.lukvi.verdenworld.network.VerdenJournalRequestPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.text.Text;

import java.util.Comparator;
import java.util.Set;

/** Diário: só anotações pessoais. Contratos, casas e viagens ficam nos quadros e postos das cidades. */
public final class JournalScreen extends Screen {
    private static final int W = 320, H = 210;
    private static final String[] TABS = {"Personagem", "Reputação", "Encargos"};
    /** A aba continua aberta quando o servidor manda o diário de novo. */
    private static int lastTab;
    private final NbtCompound data;
    private final Set<String> discovered;
    private final NbtList errands;
    private final ButtonWidget[] abandon = new ButtonWidget[QuestPolicy.MAX_ACTIVE];
    private int tab = Math.min(lastTab, TABS.length - 1);
    private int left, top;
    private ButtonWidget titleButton;

    public JournalScreen(NbtCompound data) {
        super(Text.literal("Diário"));
        this.data = data;
        String ids = data.getString("discovered");
        discovered = ids.isEmpty() ? Set.of() : Set.of(ids.split(","));
        errands = data.getList("errands", NbtElement.COMPOUND_TYPE);
    }

    @Override protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        for (int i = 0; i < TABS.length; i++) {
            final int index = i;
            addDrawableChild(ButtonWidget.builder(Text.literal(TABS[i]), b -> {
                tab = lastTab = index;
                updateButtons();
            }).dimensions(left + 8 + i * 102, top + 6, 98, 20).build());
        }
        for (int i = 0; i < abandon.length; i++) {
            final int index = i;
            abandon[i] = addDrawableChild(ButtonWidget.builder(Text.literal("Desistir"), b -> {
                if (index < errands.size()) ClientPlayNetworking.send(new VerdenJournalRequestPayload(
                        JournalService.ABANDON + errands.getCompound(index).getString("giver")));
            }).dimensions(left + W - 76, top + 50 + i * 44, 66, 18).build());
        }
        titleButton = addDrawableChild(ButtonWidget.builder(Text.literal("Trocar título"), b ->
                ClientPlayNetworking.send(new VerdenJournalRequestPayload(JournalService.NEXT_TITLE)))
                .dimensions(left + W - 96, top + H - 26, 90, 20).build());
        titleButton.active = !data.getString("titles").isEmpty();
        updateButtons();
    }

    private void updateButtons() {
        titleButton.visible = tab == 1;
        for (int i = 0; i < abandon.length; i++) abandon[i].visible = tab == 2 && i < errands.size();
    }

    @Override public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0x77000000);
        context.fill(left - 2, top - 2, left + W + 2, top + H + 2, 0xFF80613B);
        context.fill(left, top, left + W, top + H, 0xF21C2824);
        context.fill(left + 4, top + 28, left + W - 4, top + 29, 0xFFE3C78B);
        if (tab == 0) renderCharacter(context);
        else if (tab == 1) renderReputation(context);
        else renderErrands(context);
    }

    private void line(DrawContext context, String text, int y, int color) {
        context.drawTextWithShadow(textRenderer, Text.literal(textRenderer.trimToWidth(text, W - 24)),
                left + 12, top + y, color);
    }

    private void renderCharacter(DrawContext context) {
        String race = data.getString("race");
        line(context, race.isEmpty() ? "Você ainda não preencheu sua ficha." :
                race + " · " + data.getString("class") + " · " + data.getString("subclass"), 40, 0xFFF0EEE8);
        line(context, "Nível " + data.getString("level") + "   (" + data.getString("xp") + " XP)", 58, 0xFFFFDFA2);
        context.fill(left + 12, top + 70, left + W - 12, top + 76, 0xFF101914);
        context.fill(left + 12, top + 70, left + 12 + (int) ((W - 24) * data.getDouble("xp_ratio")), top + 76,
                0xFF8FBF6A);
        if (!"0".equals(data.getString("points")))
            line(context, "Pontos de atributo para gastar: " + data.getString("points"), 82, 0xFFB9D99A);
        line(context, "ENCARGOS ATIVOS: " + errands.size() + " de " + QuestPolicy.MAX_ACTIVE, 106, 0xFFFFDFA2);
        line(context, errands.isEmpty() ? "Procure os quadros das praças e tavernas, ou os moradores."
                : "Veja os detalhes na aba Encargos.", 120, 0xFFD7D3C8);
        line(context, "Lugares descobertos: " + discovered.size(), 140, 0xFFD7D3C8);
        NbtList homes = data.getList("homes", NbtElement.STRING_TYPE);
        for (int i = 0; i < homes.size() && i < 3; i++) line(context, "⌂ " + homes.getString(i), 158 + i * 12, 0xFFB9D99A);
    }

    private void renderReputation(DrawContext context) {
        String title = data.getString("title");
        line(context, "Título: " + (title.isEmpty() ? "nenhum" : title), 36, 0xFFFFDFA2);
        String titles = data.getString("titles");
        Set<String> earned = titles.isEmpty() ? Set.of() : Set.of(titles.split(","));
        int y = 50;
        for (String name : FamePolicy.TITLES) {
            line(context, (earned.contains(name) ? "✔ " : "· ") + name
                            + (earned.contains(name) ? "" : " — " + FamePolicy.howToEarn(name)),
                    y, earned.contains(name) ? 0xFFB9D99A : 0xFF9A968C);
            y += 11;
        }
        NbtCompound reputation = data.getCompound("reputation");
        y += 6;
        if (reputation.isEmpty()) {
            line(context, "Ninguém ouviu falar de você ainda.", y, 0xFFD7D3C8);
            return;
        }
        for (String region : reputation.getKeys().stream().sorted()
                .sorted(Comparator.comparingInt((String key) -> -reputation.getInt(key))).limit(4).toList()) {
            int value = reputation.getInt(region);
            line(context, region + ": " + FamePolicy.rank(value) + " (" + value + ")", y, 0xFFF0EEE8);
            y += 11;
        }
    }

    private void renderErrands(DrawContext context) {
        if (errands.isEmpty()) {
            line(context, "Nenhum encargo. Veja os quadros das cidades.", 40, 0xFFD7D3C8);
            return;
        }
        for (int i = 0; i < errands.size() && i < abandon.length; i++) {
            var wrapped = textRenderer.wrapLines(Text.literal(errands.getCompound(i).getString("text")), W - 100);
            for (int l = 0; l < wrapped.size() && l < 3; l++)
                context.drawTextWithShadow(textRenderer, wrapped.get(l), left + 12, top + 46 + i * 44 + l * 11,
                        0xFFF0EEE8);
        }
    }

    @Override public boolean shouldPause() { return false; }
}
