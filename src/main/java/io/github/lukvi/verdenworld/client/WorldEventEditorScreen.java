package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.WorldEvent;
import io.github.lukvi.verdenworld.network.WorldEventCreatePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/** Formulário administrativo acessado dentro do painel central, sem comando extra. */
public final class WorldEventEditorScreen extends Screen {
    private static final int WIDTH = 330, HEIGHT = 218;
    private final Screen parent;
    private final String initialRegion;
    private final long nextWorldDay;
    private int left, top;
    private TextFieldWidget title;
    private TextFieldWidget region;
    private TextFieldWidget startDay;
    private TextFieldWidget duration;
    private WorldEvent.Category selectedCategory = WorldEvent.Category.COMMUNITY;

    public WorldEventEditorScreen(Screen parent, String initialRegion, long nextWorldDay) {
        super(Text.literal("Publicar aviso de Verden"));
        this.parent = parent;
        this.initialRegion = initialRegion == null ? "" : initialRegion;
        this.nextWorldDay = Math.max(1L, nextWorldDay);
    }

    @Override
    protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT) / 2;
        title = new TextFieldWidget(textRenderer, left + 16, top + 55, WIDTH - 32, 20, Text.literal("Título"));
        title.setMaxLength(80);
        title.setPlaceholder(Text.literal("Ex.: Aviso da comunidade"));
        region = new TextFieldWidget(textRenderer, left + 16, top + 96, 184, 20, Text.literal("Região"));
        region.setMaxLength(48);
        region.setText(initialRegion);
        startDay = new TextFieldWidget(textRenderer, left + 210, top + 96, 104, 20, Text.literal("Dia inicial"));
        startDay.setMaxLength(19);
        startDay.setText(Long.toString(nextWorldDay));
        duration = new TextFieldWidget(textRenderer, left + 16, top + 137, 90, 20, Text.literal("Duração"));
        duration.setMaxLength(4);
        duration.setText("1");
        addDrawableChild(title);
        addDrawableChild(region);
        addDrawableChild(startDay);
        addDrawableChild(duration);
        addDrawableChild(ButtonWidget.builder(categoryLabel(), button -> {
                    WorldEvent.Category[] categories = WorldEvent.Category.values();
                    selectedCategory = categories[(selectedCategory.ordinal() + 1) % categories.length];
                    button.setMessage(categoryLabel());
                }).dimensions(left + 120, top + 137, 194, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Publicar aviso"), button -> publish())
                .dimensions(left + WIDTH - 144, top + HEIGHT - 34, 128, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Voltar"), button -> client.setScreen(parent))
                .dimensions(left + 16, top + HEIGHT - 34, 84, 20).build());
        setInitialFocus(title);
    }

    private Text categoryLabel() {
        return Text.literal("Tipo: " + switch (selectedCategory) {
            case COMMUNITY -> "Comunidade";
            case TRADE -> "Comércio";
            case TRAVEL -> "Viagem";
            case DISCOVERY -> "Descoberta";
            case WEATHER -> "Clima";
            case WORLD_NOTICE -> "Aviso geral";
        } + "  ↻");
    }

    private void publish() {
        if (client == null) return;
        ClientPlayNetworking.send(new WorldEventCreatePayload(
                title.getText(), region.getText(), startDay.getText(), duration.getText(), selectedCategory.name()));
        client.setScreen(parent);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) { }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xB8000000);
        context.fill(left - 3, top - 3, left + WIDTH + 3, top + HEIGHT + 3, 0xFF171511);
        context.fill(left, top, left + WIDTH, top + HEIGHT, 0xFF302B22);
        context.fill(left + 2, top + 2, left + WIDTH - 2, top + 31, 0xFF4B3C2A);
        context.drawTextWithShadow(textRenderer, Text.literal("PUBLICAR AVISO NO MUNDO"),
                left + 14, top + 11, 0xFFFFD88A);
        context.drawTextWithShadow(textRenderer, Text.literal("Título"), left + 16, top + 43, 0xFFD8C9A8);
        context.drawTextWithShadow(textRenderer, Text.literal("Região"), left + 16, top + 84, 0xFFD8C9A8);
        context.drawTextWithShadow(textRenderer, Text.literal("Dia"), left + 210, top + 84, 0xFFD8C9A8);
        context.drawTextWithShadow(textRenderer, Text.literal("Duração (dias)"), left + 16, top + 125, 0xFFD8C9A8);
        context.drawTextWithShadow(textRenderer, Text.literal("Tipo do acontecimento"), left + 120, top + 125, 0xFFD8C9A8);
        context.drawTextWithShadow(textRenderer, Text.literal("Avisos criados aqui são adaptações de gameplay."),
                left + 16, top + 166, 0xFFBFB39C);
        context.drawTextWithShadow(textRenderer, Text.literal("Só operadores podem publicar; o servidor valida os dados."),
                left + 16, top + 179, 0xFFBFB39C);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}
