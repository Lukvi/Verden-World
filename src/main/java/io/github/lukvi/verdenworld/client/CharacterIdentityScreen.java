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
        context.fillGradient(0, 0, width, height, 0xFF26343A, 0xFF080D12);
        int cx = width / 2;
        int cy = height / 2;
        context.fill(cx - 196, cy - 122, cx + 196, cy + 96, 0x99000000);
        context.fill(cx - 192, cy - 119, cx + 192, cy + 93, 0xFF101914);
        context.fill(cx - 190, cy - 116, cx + 190, cy + 90, 0xE91C2824);
        context.fill(cx - 190, cy - 116, cx + 190, cy - 113, 0xFFE3C78B);
        context.fill(cx - 190, cy - 113, cx - 188, cy + 88, 0xFF80613B);
        context.fill(cx + 188, cy - 113, cx + 190, cy + 88, 0xFF536451);
        context.fill(cx - 178, cy - 104, cx - 166, cy - 103, 0xFFB8955D);
        context.fill(cx - 178, cy - 104, cx - 177, cy - 92, 0xFFB8955D);
        context.fill(cx + 166, cy - 104, cx + 178, cy - 103, 0xFFB8955D);
        context.fill(cx + 177, cy - 104, cx + 178, cy - 92, 0xFFB8955D);
        context.fill(cx - 8, cy - 91, cx + 8, cy - 89, 0xFFE3C78B);
        context.fill(cx - 5, cy - 94, cx + 5, cy - 86, 0xFFB8955D);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("SUA VIDA EM VERDEN"), cx, cy - 94, 0xFFFFDFA2);
        context.fill(cx - 120, cy - 77, cx + 120, cy - 76, 0x665E705F);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Lys sorri, aguardando sua decisão."), cx, cy - 67, 0xFFF0EEE8);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Escolha o nome pelo qual as pessoas conhecerão você."), cx, cy - 37, 0xFFE0D9C9);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Sua aparência acompanha a skin atual do Minecraft."), cx, cy + 70, 0xFFC9C8BB);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Não há classe, profissão, origem ou história obrigatória."), cx, cy + 83, 0xFFC9C8BB);
        super.render(context, mouseX, mouseY, delta);
    }
    @Override public boolean shouldPause() { return false; }
    @Override public boolean shouldCloseOnEsc() { return false; }
}