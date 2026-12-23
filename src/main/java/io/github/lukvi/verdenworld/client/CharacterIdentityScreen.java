package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.network.VerdenIdentitySubmitPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/** Identidade livre: nome escolhido pelo jogador; aparência usa a skin já selecionada no Minecraft. */
public final class CharacterIdentityScreen extends Screen {
    private TextFieldWidget nameField;
    private final String initialName;
    private boolean previousHudHidden;
    public CharacterIdentityScreen(String initialName) {
        super(Text.literal("Sua identidade em Verden"));
        this.initialName = initialName == null ? "" : initialName;
    }
    @Override protected void init() {
        super.init();
        previousHudHidden = client.options.hudHidden;
        client.options.hudHidden = true;
        int center = width / 2;
        nameField = new TextFieldWidget(textRenderer, center - 130, height / 2 - 5, 260, 22,
                Text.literal("Nome do personagem"));
        nameField.setMaxLength(32);
        nameField.setPlaceholder(Text.literal("Como deseja ser chamado?"));
        nameField.setText(initialName);
        addDrawableChild(nameField);
        addDrawableChild(ButtonWidget.builder(Text.literal("Confirmar identidade"), button -> {
            String value = nameField.getText().trim();
            if (!value.isBlank()) ClientPlayNetworking.send(new VerdenIdentitySubmitPayload(value));
        }).dimensions(center - 90, height / 2 + 32, 180, 24).build());
        setInitialFocus(nameField);
    }
    @Override public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) { }
    @Override public void removed() {
        if (client != null) client.options.hudHidden = previousHudHidden;
        super.removed();
    }
    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fillGradient(0, 0, width, height, 0xFF202B36, 0xFF090D13);
        int cx = width / 2;
        context.fill(cx - 190, height / 2 - 116, cx + 190, height / 2 + 90, 0xE91C2028);
        context.fill(cx - 190, height / 2 - 116, cx + 190, height / 2 - 113, 0xFFE3C78B);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("SUA VIDA EM VERDEN"), cx, height / 2 - 94, 0xFFFFDFA2);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Lys sorri, aguardando sua decisão."), cx, height / 2 - 67, 0xFFF0EEE8);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Escolha o nome pelo qual as pessoas conhecerão você."), cx, height / 2 - 37, 0xFFD8D0C2);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Sua aparência acompanha a skin atual do Minecraft."), cx, height / 2 + 70, 0xFFBFB39C);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Não há classe, profissão, origem ou história obrigatória."), cx, height / 2 + 83, 0xFFBFB39C);
        super.render(context, mouseX, mouseY, delta);
    }
    @Override public boolean shouldPause() { return false; }
    @Override public boolean shouldCloseOnEsc() { return false; }
}