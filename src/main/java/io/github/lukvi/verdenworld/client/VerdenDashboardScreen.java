package io.github.lukvi.verdenworld.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

/** Hub de acesso às funções do mundo: vida cotidiana, informações regionais e personagem. */
public final class VerdenDashboardScreen extends Screen {
    private final JsonObject data;
    private int tab;

    public VerdenDashboardScreen(String serialized) {
        super(Text.literal("Verden"));
        JsonObject parsed;
        try { parsed = JsonParser.parseString(serialized).getAsJsonObject(); }
        catch (RuntimeException exception) { parsed = new JsonObject(); }
        this.data = parsed;
    }

    @Override
    protected void init() {
        int left = width / 2 - 150;
        addDrawableChild(ButtonWidget.builder(Text.literal("Minha vida"), button -> tab = 0)
                .dimensions(left, 48, 96, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("O mundo"), button -> tab = 1)
                .dimensions(left + 102, 48, 96, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Personagem"), button -> tab = 2)
                .dimensions(left + 204, 48, 96, 20).build());

        if (!data.has("hasCharacter") || !data.get("hasCharacter").getAsBoolean()) {
            addDrawableChild(ButtonWidget.builder(Text.literal("Criar personagem"), button -> {
                if (client != null) client.setScreen(new CharacterScreen());
            }).dimensions(width / 2 - 100, height - 54, 200, 20).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Fechar"), button -> close())
                .dimensions(width / 2 - 100, height - 28, 200, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int left = width / 2 - 160, top = 22, right = width / 2 + 160, bottom = height - 18;
        context.fill(left, top, right, bottom, 0xEE171B19);
        context.fill(left, top, right, top + 2, 0xFFC3A66B);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 30, 0xF2E8D4);
        super.render(context, mouseX, mouseY, delta);

        int x = left + 18, y = 82, maxWidth = 284;
        if (tab == 0) renderLife(context, x, y, maxWidth);
        else if (tab == 1) renderWorld(context, x, y, maxWidth);
        else renderCharacter(context, x, y, maxWidth);
    }

    private void renderLife(DrawContext context, int x, int y, int maxWidth) {
        context.drawTextWithShadow(textRenderer, Text.literal("Suas atividades"), x, y, 0xE7D9B8);
        JsonArray skills = data.has("skills") && data.get("skills").isJsonArray() ? data.getAsJsonArray("skills") : new JsonArray();
        int line = y + 22;
        for (int i = 0; i < skills.size(); i++) {
            JsonObject skill = skills.get(i).getAsJsonObject();
            String name = skill.has("name") ? skill.get("name").getAsString() : "Atividade";
            int level = skill.has("level") ? skill.get("level").getAsInt() : 0;
            long xp = skill.has("xp") ? skill.get("xp").getAsLong() : 0;
            long next = skill.has("next") ? skill.get("next").getAsLong() : 20;
            context.drawTextWithShadow(textRenderer, Text.literal(name + "  ·  nível " + level), x, line, 0xFFFFFF);
            context.drawTextWithShadow(textRenderer, Text.literal(xp + " XP  ·  faltam " + next + " XP"), x + 10, line + 12, 0xAEB8AE);
            line += 38;
        }
        if (skills.isEmpty()) context.drawTextWithShadow(textRenderer, Text.literal("As atividades aparecerão aqui conforme você viver em Verden."), x, line, 0xAEB8AE);
    }

    private void renderWorld(DrawContext context, int x, int y, int maxWidth) {
        context.drawTextWithShadow(textRenderer, Text.literal("Onde você está"), x, y, 0xE7D9B8);
        drawWrapped(context, "Região próxima: " + value("place", "Desconhecida") + " — " + value("region", "Verden"), x, y + 24, maxWidth, 0xFFFFFF);
        context.drawTextWithShadow(textRenderer, Text.literal("Data: " + value("date", "indisponível")), x, y + 62, 0xFFFFFF);
        context.drawTextWithShadow(textRenderer, Text.literal("Coordenadas: " + value("x", "?") + ", " + value("y", "?") + ", " + value("z", "?")), x, y + 84, 0xAEB8AE);
        drawWrapped(context, "Este painel será o ponto de acesso ao mapa, aos moradores, aos lugares e às opções de viagem.", x, y + 118, maxWidth, 0xAEB8AE);
    }

    private void renderCharacter(DrawContext context, int x, int y, int maxWidth) {
        context.drawTextWithShadow(textRenderer, Text.literal("Sua ficha"), x, y, 0xE7D9B8);
        drawWrapped(context, value("character", "Personagem ainda não criado."), x, y + 24, maxWidth, 0xFFFFFF);
        drawWrapped(context, "Você começa sem dinheiro, profissão ou propriedade. O restante da sua história será construído em Verden.", x, y + 100, maxWidth, 0xAEB8AE);
    }

    private void drawWrapped(DrawContext context, String value, int x, int y, int maxWidth, int color) {
        int line = y;
        for (OrderedText text : textRenderer.wrapLines(Text.literal(value), maxWidth)) {
            context.drawTextWithShadow(textRenderer, text, x, line, color);
            line += 12;
        }
    }

    private String value(String key, String fallback) {
        return data.has(key) && !data.get(key).isJsonNull() ? data.get(key).getAsString() : fallback;
    }
}
