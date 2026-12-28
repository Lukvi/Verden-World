package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.network.VerdenDialogueChoicePayload;
import io.github.lukvi.verdenworld.network.VerdenDialoguePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Caixa de diálogo na parte de baixo da tela, com o mundo visível atrás. */
public final class ResidentDialogueScreen extends Screen {
    private static final Map<String, String> LABELS = Map.ofEntries(
            Map.entry("lugar", "Fale sobre este lugar"),
            Map.entry("novidades", "Alguma novidade?"),
            Map.entry("pessoa", "E você?"),
            Map.entry("ajuda", "Precisa de ajuda?"),
            Map.entry("aceitar", "Eu ajudo"),
            Map.entry("entregar", "Concluir o encargo"),
            Map.entry("entregar_carta", "Tenho uma entrega"),
            Map.entry("abandonar", "Desistir do encargo"),
            Map.entry("presentear", "Dar um presente"),
            Map.entry("adeus", "Até logo"),
            Map.entry("convidar", "Venha comigo"),
            Map.entry("grupo", "Sobre o grupo"));

    private final VerdenDialoguePayload page;
    private final List<OrderedText> wrapped = new ArrayList<>();
    private int left, top, panelWidth;

    public ResidentDialogueScreen(VerdenDialoguePayload page) {
        super(page.speaker());
        this.page = page;
    }

    @Override
    protected void init() {
        panelWidth = Math.min(380, width - 16);
        left = (width - panelWidth) / 2;
        wrapped.clear();
        for (Text line : page.lines()) wrapped.addAll(textRenderer.wrapLines(line, panelWidth - 24));
        int rows = (page.options().size() + 1) / 2;
        int panelHeight = 34 + wrapped.size() * 11 + rows * 22;
        top = Math.max(4, height - panelHeight - 36);
        int buttonWidth = (panelWidth - 30) / 2;
        int buttonsTop = top + 28 + wrapped.size() * 11;
        for (int i = 0; i < page.options().size(); i++) {
            String option = page.options().get(i);
            addDrawableChild(ButtonWidget.builder(Text.literal(LABELS.getOrDefault(option, option)),
                            button -> choose(option))
                    .dimensions(left + 12 + (i % 2) * (buttonWidth + 6), buttonsTop + (i / 2) * 22,
                            buttonWidth, 20)
                    .build());
        }
    }

    private void choose(String option) {
        if ("adeus".equals(option)) close();
        else ClientPlayNetworking.send(new VerdenDialogueChoicePayload(page.entityId(), option));
    }

    /** Substitui o desfoque padrão: só o painel escurece. */
    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        int bottom = top + 34 + wrapped.size() * 11 + (page.options().size() + 1) / 2 * 22;
        context.fill(left, top, left + panelWidth, bottom, 0xE0151720);
        context.fill(left, top, left + panelWidth, top + 2, 0xFFE3C78B);
        context.drawTextWithShadow(textRenderer, page.speaker(), left + 12, top + 9, 0xFFFFDFA2);
        for (int i = 0; i < wrapped.size(); i++) {
            context.drawTextWithShadow(textRenderer, wrapped.get(i), left + 12, top + 24 + i * 11, 0xFFF0EEE8);
        }
    }

    @Override
    public boolean shouldPause() { return false; }
}
