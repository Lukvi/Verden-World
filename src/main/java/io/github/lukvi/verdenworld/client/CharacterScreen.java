package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.sim.CharacterProfile;
import io.github.lukvi.verdenworld.sim.Payloads;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/** Tela de criação: nome e botões que alternam cada escolha. Esc fecha; /verden personagem reabre. */
public class CharacterScreen extends Screen {
    private final int[] choices = {1, 2, 0, 1, 0, 0, 3, 1};
    private String name = "";

    public CharacterScreen() { super(Text.literal("Quem é você em Verden?")); }

    @Override
    protected void init() {
        TextFieldWidget field = new TextFieldWidget(textRenderer, width / 2 - 100, 36, 200, 20, Text.literal("Nome"));
        field.setMaxLength(24);
        field.setText(name);
        field.setPlaceholder(Text.literal("Seu nome"));
        ButtonWidget done = ButtonWidget.builder(Text.literal("Começar a viver"), b -> {
            ClientPlayNetworking.send(new Payloads.Create(CharacterProfile.create(name, choices).serialize()));
            close();
        }).dimensions(width / 2 - 100, 168, 200, 20).build();
        done.active = CharacterProfile.validName(name);
        field.setChangedListener(t -> { name = t; done.active = CharacterProfile.validName(t); });
        addDrawableChild(field);
        for (int i = 0; i < choices.length; i++) {
            final int k = i;
            addDrawableChild(ButtonWidget.builder(label(k), b -> {
                choices[k] = (choices[k] + 1) % CharacterProfile.OPTIONS[k].length;
                b.setMessage(label(k));
            }).dimensions(width / 2 - 154 + (i % 2) * 158, 64 + (i / 2) * 24, 150, 20).build());
        }
        addDrawableChild(done);
        setInitialFocus(field);
    }
    private Text label(int k) { return Text.literal(CharacterProfile.LABELS[k] + ": " + CharacterProfile.OPTIONS[k][choices[k]]); }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 16, 0xFFFFFF);
    }
}
