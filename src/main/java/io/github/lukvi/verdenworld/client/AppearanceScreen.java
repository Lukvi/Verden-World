package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.Appearance;
import io.github.lukvi.verdenworld.network.VerdenAppearanceSubmitPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Criador de aparência: opções à esquerda, o personagem à direita acompanha o mouse. */
public final class AppearanceScreen extends Screen {
    private Appearance original;
    private Appearance current;
    private boolean saved;

    public AppearanceScreen() {
        super(Text.literal("Aparência"));
    }

    @Override protected void init() {
        if (current == null) {
            original = AppearanceFeature.look(client.player.getUuid());
            current = original;
            AppearanceFeature.preview(client.player.getUuid(), current);
        }
        int left = width / 2 - 170, top = height / 2 - 104;
        for (int i = 0; i < Appearance.FIELDS.length; i++) {
            final int field = i;
            int y = top + 24 + i * 22;
            addDrawableChild(ButtonWidget.builder(Text.literal("<"), b -> change(current.step(field, -1)))
                    .dimensions(left + 8, y, 20, 20).build());
            addDrawableChild(ButtonWidget.builder(Text.literal(">"), b -> change(current.step(field, 1)))
                    .dimensions(left + 192, y, 20, 20).build());
        }
        addDrawableChild(ButtonWidget.builder(skinLabel(), b -> {
            change(current.toggleHidden());
            b.setMessage(skinLabel());
        }).dimensions(left + 8, top + 156, 204, 20).build());
        int y = top + 180;
        addDrawableChild(ButtonWidget.builder(Text.literal("Aleatório"), b -> {
            Appearance next = current;
            for (int i = 0; i < Appearance.FIELDS.length; i++)
                next = next.step(i, client.world.random.nextInt(Appearance.count(i)));
            change(next);
        }).dimensions(left + 8, y, 66, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Limpar"), b -> change(current.hidden() ? Appearance.NONE.toggleHidden() : Appearance.NONE))
                .dimensions(left + 78, y, 56, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Salvar"), b -> {
            saved = true;
            ClientPlayNetworking.send(new VerdenAppearanceSubmitPayload(current.pack()));
            close();
        }).dimensions(left + 138, y, 74, 20).build());
    }

    private Text skinLabel() {
        return Text.literal(current.hidden() ? "Usando: só a minha skin" : "Usando: skin + personalização");
    }

    private void change(Appearance next) {
        current = next;
        AppearanceFeature.preview(client.player.getUuid(), current);
    }

    @Override public void removed() {
        if (client != null && client.player != null && original != null)
            AppearanceFeature.finishPreview(client.player.getUuid(), saved ? current : original);
        super.removed();
    }

    @Override public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0x66000000);
        int left = width / 2 - 170, top = height / 2 - 104;
        context.fill(left - 4, top - 4, left + 344, top + 206, 0xE91C2824);
        context.fill(left - 4, top - 4, left + 344, top - 1, 0xFFE3C78B);
        context.fill(left - 4, top + 203, left + 344, top + 206, 0xFF80613B);
        context.fill(left + 222, top + 8, left + 336, top + 200, 0xFF101914);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("QUEM É VOCÊ EM VERDEN?"),
                left + 110, top + 8, 0xFFFFDFA2);
        for (int i = 0; i < Appearance.FIELDS.length; i++) {
            context.drawCenteredTextWithShadow(textRenderer,
                    Appearance.FIELDS[i] + ": " + current.name(i), left + 110, top + 30 + i * 22, 0xFFF0EEE8);
        }
        InventoryScreen.drawEntity(context, left + 224, top + 10, left + 334, top + 198, 76, 0.0625F,
                mouseX, mouseY, client.player);
    }

    @Override public boolean shouldPause() { return false; }
}
