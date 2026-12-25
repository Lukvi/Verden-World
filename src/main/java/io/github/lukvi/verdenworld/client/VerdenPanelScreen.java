package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.PlayerProgress;
import io.github.lukvi.verdenworld.core.RpgCanon;
import io.github.lukvi.verdenworld.core.SkillProgress;
import io.github.lukvi.verdenworld.network.VerdenRequestPayload;
import io.github.lukvi.verdenworld.network.MarketTradePayload;
import io.github.lukvi.verdenworld.network.VerdenCharacterSheetOpenPayload;
import io.github.lukvi.verdenworld.network.VerdenCharacterProgressActionPayload;
import java.util.Locale;
import java.util.Set;
import java.util.HashSet;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class VerdenPanelScreen extends Screen {
    private enum Tab { HOME, LIFE, WORLD, PERSON, REQUESTS, KITCHEN, RPG, JOURNEY }

    private static final int PANEL_W = 428;
    private static final int PANEL_H = 250;
    private static final String[] TAB_NAMES = {"Início", "Vida", "Mundo", "Pessoa", "Pedidos", "Cozinha", "RPG", "Viagem"};
    private static final int TAB_W = 50;
    private static final int TAB_STEP = 52;
    private static final String[] REQUEST_IDS = {"bakery_bread", "flerin_harvest", "village_firewood"};
    private static final String[] REQUEST_TITLES = {"Pães para a estalagem", "Colheita para Flerin", "Lenha para as casas"};
    private static final String[] REQUEST_DETAILS = {
            "8 pães  ·  6 Mønters + 35 XP culinária",
            "16 trigos  ·  5 Mønters + 30 XP agricultura",
            "12 toras  ·  5 Mønters + 30 XP silvicultura"
    };
    private final String playerName;
    private final long month;
    private final int day;
    private final String time;
    private final int exploredAreas;
    private final int knownVillagers;
    private final String nearestName;
    private final String nearestRegion;
    private final double nearestDistance;
    private final int playerX;
    private final int playerZ;
    private final long[] experience = new long[PlayerProgress.Skill.values().length];
    private int completedRequests;
    private int requestPage;
    private final String[] relationships;
    private final String[] localEvents;
    private final long worldDay;
    private final boolean canManageEvents;
    private final String[] marketQuotes;
    private final String[] regionalRequest;
    private final int regionalReputation;
    private final int discoveredLocations;
    private final String latestDiscovery;
    private final String[] journeyEntries;
    private final Set<String> discoveredLocationIds;
    private final String characterRace;
    private final String characterClass;
    private final String characterSubclass;
    private final String characterSkills;
    private final int characterBaseHealth;
    private final RpgCanon rpgCanon = RpgCanon.load();
    private int selectedRpgClass;
    private String selectedRpgSubclass;
    private int selectedRpgAbilityOffset;
    private Tab activeTab = Tab.HOME;
    private int left;
    private int top;
    private int marketPage;
    private int relationshipPage;

    public VerdenPanelScreen(String data) {
        this(data, 0);
    }

    public VerdenPanelScreen(String data, int initialTab) {
        super(Text.literal("Verden"));
        if (initialTab >= 0 && initialTab < Tab.values().length) activeTab = Tab.values()[initialTab];
        String[] fields = data.split(";", -1);
        playerName = field(fields, 0, "Aventureiro");
        month = number(fields, 1, 1L);
        day = (int) number(fields, 2, 1L);
        time = field(fields, 3, "06:00");
        exploredAreas = (int) number(fields, 4, 0L);
        knownVillagers = (int) number(fields, 5, 0L);
        nearestName = field(fields, 6, "Terras desconhecidas");
        nearestRegion = field(fields, 7, "Verden");
        nearestDistance = decimal(fields, 8, 0.0);
        playerX = (int) number(fields, 9, 0L);
        playerZ = (int) number(fields, 10, 0L);
        String[] xp = field(fields, 11, "").split(",");
        for (int i = 0; i < experience.length && i < xp.length; i++) {
            try { experience[i] = Math.max(0L, Long.parseLong(xp[i])); }
            catch (NumberFormatException ignored) { experience[i] = 0L; }
        }
        completedRequests = (int) number(fields, 12, 0L);
        relationships = field(fields, 13, "").isBlank() ? new String[0] : fields[13].split("\\|");
        localEvents = field(fields, 14, "").isBlank() ? new String[0] : fields[14].split("\\|");
        worldDay = number(fields, 15, 1L);
        canManageEvents = Boolean.parseBoolean(field(fields, 16, "false"));
        marketQuotes = field(fields, 17, "").isBlank() ? new String[0] : fields[17].split("\\|");
        regionalRequest = field(fields, 18, "").isBlank() ? new String[0] : fields[18].split("~", -1);
        regionalReputation = (int) number(fields, 19, 0L);
        discoveredLocations = (int) number(fields, 20, 0L);
        latestDiscovery = field(fields, 21, "");
        journeyEntries = field(fields, 22, "").isBlank()
                ? new String[0] : fields[22].split("\\|", -1);
        discoveredLocationIds = new HashSet<>();
        String discoveredField = field(fields, 23, "");
        if (!discoveredField.isBlank()) {
            for (String id : discoveredField.split(",")) {
                if (id.matches("[a-z0-9_]{1,64}")) discoveredLocationIds.add(id);
            }
        }
        characterRace = field(fields, 24, "");
        characterClass = field(fields, 25, "");
        characterSubclass = field(fields, 26, "");
        characterSkills = field(fields, 27, "");
        characterBaseHealth = (int) number(fields, 28, -1L);
    }

    public int currentTabIndex() { return activeTab.ordinal(); }

    private static String itemIdForQuote(String label) {
        return switch (label) {
            case "Trigo" -> "minecraft:wheat";
            case "Pão" -> "minecraft:bread";
            case "Madeira" -> "minecraft:oak_log";
            case "Peixe" -> "minecraft:cod";
            case "Ensopado de viagem" -> "verden_world:travel_stew";
            case "Cenoura" -> "minecraft:carrot";
            case "Frango assado" -> "minecraft:cooked_chicken";
            case "Couro" -> "minecraft:leather";
            case "Caixote" -> "verden_world:wooden_crate";
            case "Banqueta" -> "verden_world:tavern_stool";
            case "Mesa de taverna" -> "verden_world:tavern_table";
            case "Farinha de osso" -> "minecraft:bone_meal";
            case "Tábuas" -> "minecraft:oak_planks";
            case "Batata assada" -> "minecraft:baked_potato";
            case "Tocha" -> "minecraft:torch";
            default -> "";
        };
    }

    private static String field(String[] fields, int index, String fallback) {
        return index < fields.length && !fields[index].isBlank() ? fields[index] : fallback;
    }

    private static long number(String[] fields, int index, long fallback) {
        try { return Long.parseLong(field(fields, index, Long.toString(fallback))); }
        catch (NumberFormatException ignored) { return fallback; }
    }

    private static double decimal(String[] fields, int index, double fallback) {
        try { return Double.parseDouble(field(fields, index, Double.toString(fallback))); }
        catch (NumberFormatException ignored) { return fallback; }
    }

    @Override
    protected void init() {
        left = (width - PANEL_W) / 2;
        top = (height - PANEL_H) / 2;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) { }

    private static final int COLOR_INK = 0xFFE8E0CF;
    private static final int COLOR_MUTED = 0xFFB9B7A7;
    private static final int COLOR_GOLD = 0xFFE3BC78;
    private static final int COLOR_GOLD_DARK = 0xFF80613B;
    private static final int COLOR_FOREST = 0xFF30463B;
    private static final int COLOR_FOREST_LIGHT = 0xFF405A49;
    private static final int COLOR_SURFACE = 0xFF202A25;
    private static final int COLOR_SURFACE_RAISED = 0xFF29362F;

    private void drawPixelSun(DrawContext context, int x, int y) {
        int gold = COLOR_GOLD;
        context.fill(x + 4, y, x + 8, y + 2, gold);
        context.fill(x + 2, y + 2, x + 10, y + 4, gold);
        context.fill(x, y + 4, x + 12, y + 8, gold);
        context.fill(x + 2, y + 8, x + 10, y + 10, gold);
        context.fill(x + 4, y + 10, x + 8, y + 12, gold);
        context.fill(x + 4, y + 4, x + 8, y + 8, 0xFFFFE9B8);
    }

    /** Cartão em camadas: sombra, superfície, filete superior e marca lateral dourada. */
    private void drawCard(DrawContext context, int x, int y, int w, int h) {
        context.fill(x + 2, y + 2, x + w + 2, y + h + 2, 0x88000000);
        context.fill(x, y, x + w, y + h, 0xFF18221D);
        context.fill(x + 1, y + 1, x + w - 1, y + h - 1, COLOR_SURFACE_RAISED);
        context.fill(x + 1, y + 1, x + w - 1, y + 2, 0xFF536451);
        context.fill(x + 1, y + 1, x + 3, y + h - 1, COLOR_GOLD_DARK);
        context.fill(x + 5, y + h - 2, x + w - 2, y + h - 1, 0xFF35443A);
    }

    /** Pequenos entalhes nos cantos dão à moldura a aparência de um diário artesanal. */
    private void drawFrameCorners(DrawContext context) {
        int gold = 0xFFB18A55;
        int pale = 0xFF6F795F;
        int x1 = left + 5, x2 = left + PANEL_W - 5;
        int y1 = top + 5, y2 = top + PANEL_H - 5;
        context.fill(x1, y1, x1 + 12, y1 + 1, gold);
        context.fill(x1, y1, x1 + 1, y1 + 12, gold);
        context.fill(x2 - 12, y1, x2, y1 + 1, gold);
        context.fill(x2 - 1, y1, x2, y1 + 12, gold);
        context.fill(x1, y2 - 1, x1 + 12, y2, pale);
        context.fill(x1, y2 - 12, x1 + 1, y2, pale);
        context.fill(x2 - 12, y2 - 1, x2, y2, pale);
        context.fill(x2 - 1, y2 - 12, x2, y2, pale);
    }

    /** Textura discreta de pontos, desenhada deterministicamente para não piscar entre frames. */
    private void drawHeaderEtching(DrawContext context) {
        for (int i = 0; i < 18; i++) {
            int x = left + PANEL_W - 126 + i * 5;
            int y = top + 8 + (i % 3) * 5;
            context.fill(x, y, x + 1, y + 1, i % 2 == 0 ? 0x557F9A70 : 0x44E3BC78);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xB8000000);
        context.fill(left - 7, top - 7, left + PANEL_W + 7, top + PANEL_H + 7, 0xCC000000);
        context.fill(left - 5, top - 5, left + PANEL_W + 5, top + PANEL_H + 5, 0xFF0B120E);
        context.fill(left - 3, top - 3, left + PANEL_W + 3, top + PANEL_H + 3, 0xFF9A7A4C);
        context.fill(left - 1, top - 1, left + PANEL_W + 1, top + PANEL_H + 1, 0xFF17221C);
        context.fill(left, top, left + PANEL_W, top + PANEL_H, COLOR_SURFACE);
        context.fill(left + 2, top + 2, left + PANEL_W - 2, top + 29, 0xFF26392F);
        context.fill(left + 2, top + 2, left + PANEL_W - 2, top + 3, 0xFF65745A);
        context.fill(left + 2, top + 27, left + PANEL_W - 2, top + 29, COLOR_GOLD_DARK);
        drawPixelSun(context, left + 10, top + 8);
        context.drawTextWithShadow(textRenderer, Text.literal("VERDEN"), left + 29, top + 6, COLOR_GOLD);
        context.drawTextWithShadow(textRenderer, Text.literal("DIÁRIO DE JORNADA"), left + 91, top + 9, 0xFFE3E0D1);
        context.fill(left + 88, top + 8, left + 89, top + 21, 0x887F9A70);
        drawHeaderEtching(context);
        context.drawTextWithShadow(textRenderer,
                Text.literal(textRenderer.trimToWidth("← → abas · Tab percorre · Esc fecha", 150)),
                left + 244, top + 10, 0xFFBFCBBE);
        context.fill(left + PANEL_W - 27, top + 5, left + PANEL_W - 5, top + 25, 0xFF26382E);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("×"),
                left + PANEL_W - 16, top + 10, 0xFFFFE8C2);

        for (int i = 0; i < TAB_NAMES.length; i++) {
            int x = left + 6 + i * TAB_STEP;
            int y = top + 35;
            boolean selected = activeTab.ordinal() == i;
            boolean hovered = mouseX >= x && mouseX < x + TAB_W && mouseY >= y && mouseY < y + 19;
            int fill = selected ? COLOR_FOREST_LIGHT : hovered ? 0xFF394A3F : 0xFF29332D;
            context.fill(x, y, x + TAB_W, y + 19, fill);
            context.fill(x, y, x + TAB_W, y + 1, selected ? COLOR_GOLD : 0xFF4A594D);
            if (selected) context.fill(x, y + 17, x + TAB_W, y + 19, COLOR_GOLD_DARK);
            context.drawCenteredTextWithShadow(textRenderer, Text.literal(TAB_NAMES[i]),
                    x + TAB_W / 2, y + 6, selected ? 0xFFFFE7B7 : 0xFFC7D0C5);
        }
        context.fill(left + 7, top + 58, left + PANEL_W - 7, top + PANEL_H - 8, 0xFF111B16);
        context.fill(left + 8, top + 59, left + PANEL_W - 8, top + PANEL_H - 9, 0xFF354438);
        context.fill(left + 9, top + 60, left + PANEL_W - 9, top + PANEL_H - 10, COLOR_SURFACE);
        context.fill(left + 14, top + 65, left + 15, top + PANEL_H - 15, 0xFF536451);
        context.fill(left + PANEL_W - 15, top + 65, left + PANEL_W - 14, top + PANEL_H - 15, 0xFF536451);
        drawFrameCorners(context);

        switch (activeTab) {
            case HOME -> renderHome(context);
            case LIFE -> renderLife(context);
            case WORLD -> renderWorld(context, mouseX, mouseY);
            case PERSON -> renderPerson(context, mouseX, mouseY);
            case REQUESTS -> renderRequests(context, mouseX, mouseY);
            case KITCHEN -> renderKitchen(context);
            case RPG -> renderRpg(context, mouseX, mouseY);
            case JOURNEY -> renderJourney(context);
        }
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("ESC  ·  Fechar painel"), width / 2, top + PANEL_H - 7, 0xFFB6AA94);
    }

    private void heading(DrawContext context, String title, String subtitle) {
        context.fill(left + 19, top + 68, left + 22, top + 88, COLOR_GOLD);
        context.drawTextWithShadow(textRenderer, Text.literal(title), left + 28, top + 68, COLOR_GOLD);
        context.drawTextWithShadow(textRenderer,
                Text.literal(textRenderer.trimToWidth(subtitle, PANEL_W - 58)),
                left + 28, top + 83, COLOR_MUTED);
        context.fill(left + 28, top + 99, left + PANEL_W - 20, top + 100, 0xFF46564A);
    }

    private void renderHome(DrawContext context) {
        heading(context, "Bem-vindo de volta, " + playerName, "Sua história em Verden continua no seu próprio ritmo.");
        drawCard(context, left + 17, top + 107, PANEL_W - 34, 39);
        drawCard(context, left + 17, top + 150, PANEL_W - 34, 43);
        drawCard(context, left + 17, top + 197, PANEL_W - 34, 42);
        context.drawTextWithShadow(textRenderer, Text.literal("HOJE"), left + 25, top + 115, 0xFFD5C39F);
        context.drawTextWithShadow(textRenderer, Text.literal("Mês " + month + "  ·  Dia " + day + "  ·  " + time),
                left + 22, top + 130, 0xFFF0E5CE);
        context.drawTextWithShadow(textRenderer, Text.literal("Você está em " + nearestName + " — " + nearestRegion),
                left + 22, top + 158, 0xFFF0E5CE);
        String journeySummary = exploredAreas + " áreas exploradas   ·   " + discoveredLocations
                + " localidades descobertas   ·   " + knownVillagers + " moradores conhecidos";
        context.drawTextWithShadow(textRenderer,
                Text.literal(textRenderer.trimToWidth(journeySummary, PANEL_W - 48)),
                left + 22, top + 176, 0xFFBFB39C);

        String discoveryLine = "Última descoberta: ainda não há localidades registradas.";
        if (!latestDiscovery.isBlank()) {
            String[] discovery = latestDiscovery.split("~", -1);
            String discoveryName = discovery[0];
            long discoveryDay = 0L;
            try { if (discovery.length > 1) discoveryDay = Long.parseLong(discovery[1]); }
            catch (NumberFormatException ignored) { }
            discoveryLine = "Última descoberta: " + discoveryName
                    + (discoveryDay > 0L ? " · Dia " + discoveryDay : "");
        }
        context.drawTextWithShadow(textRenderer,
                Text.literal(textRenderer.trimToWidth(discoveryLine, PANEL_W - 48)),
                left + 22, top + 188, 0xFFBFB39C);

        context.drawTextWithShadow(textRenderer, Text.literal("AGENDA LOCAL"), left + 25, top + 204, 0xFFFFD98E);
        if (canManageEvents) drawAction(context, left + PANEL_W - 124, top + 198, 102, 19,
                "Novo aviso", -1, -1);
        if (localEvents.length == 0) {
            context.drawTextWithShadow(textRenderer, Text.literal("Nenhum aviso anunciado nesta região."),
                    left + 22, top + 219, 0xFFBFB39C);
        } else {
            for (int i = 0; i < Math.min(localEvents.length, 2); i++) {
                String[] parts = localEvents[i].split("~", -1);
                String title = parts.length > 0 ? parts[0] : "Acontecimento";
                long startDay = 1L;
                boolean active = false;
                try { if (parts.length > 1) startDay = Long.parseLong(parts[1]); }
                catch (NumberFormatException ignored) { }
                if (parts.length > 3) active = parts[3].equals("A");
                String prefix = active ? "Em andamento · " : "Dia " + startDay + " · ";
                String carrier = parts.length > 4 && !parts[4].isBlank() ? " · via " + parts[4] : "";
                String line = textRenderer.trimToWidth(prefix + title + carrier, PANEL_W - 48);
                context.drawTextWithShadow(textRenderer, Text.literal(line),
                        left + 22, top + 219 + i * 12, active ? 0xFFB7D69D : 0xFFD0C5B1);
            }
        }
    }

    /** Diário compacto alimentado pelo histórico persistente de primeiras visitas. */
    private void renderJourney(DrawContext context) {
        heading(context, "Diário de viagem", "Localidades que você já descobriu em Verden.");
        String journalSummary = discoveredLocations + " localidades registradas";
        if (journeyEntries.length > 8) journalSummary += " · 8 mais recentes";
        context.drawTextWithShadow(textRenderer,
                Text.literal(journalSummary),
                left + 22, top + 108, 0xFFD0C5B1);
        if (journeyEntries.length == 0) {
            context.drawTextWithShadow(textRenderer,
                    Text.literal("Ainda não há localidades no diário."),
                    left + 22, top + 132, 0xFFBFB39C);
            context.drawTextWithShadow(textRenderer,
                    Text.literal("Explore os arredores para registrar novos lugares."),
                    left + 22, top + 146, 0xFFBFB39C);
            return;
        }
        int visible = Math.min(8, journeyEntries.length);
        for (int i = 0; i < visible; i++) {
            String[] parts = journeyEntries[i].split("~", -1);
            String name = parts.length > 0 ? parts[0] : "Localidade desconhecida";
            long firstDay = 0L;
            try { if (parts.length > 1) firstDay = Long.parseLong(parts[1]); }
            catch (NumberFormatException ignored) { }
            String date = firstDay > 0L ? "Dia " + firstDay : "Data anterior ao diário";
            int y = top + 126 + i * 14;
            context.fill(left + 18, y - 2, left + PANEL_W - 18, y + 11,
                    (i & 1) == 0 ? 0xFF302D26 : 0xFF292720);
            context.drawTextWithShadow(textRenderer,
                    Text.literal(textRenderer.trimToWidth(name, 250)),
                    left + 24, y, 0xFFF0E5CE);
            String dateLabel = textRenderer.trimToWidth(date, 112);
            context.drawTextWithShadow(textRenderer, Text.literal(dateLabel),
                    left + PANEL_W - 24 - textRenderer.getWidth(dateLabel), y, 0xFFBFB39C);
        }
    }

    private void renderLife(DrawContext context) {
        heading(context, "Vida e habilidades", "Atividades diárias e convivência desenvolvem habilidades.");
        PlayerProgress.Skill[] skills = PlayerProgress.Skill.values();
        for (int i = 0; i < skills.length; i++) {
            SkillProgress progress = new SkillProgress(experience[i]);
            int col = i / 5;
            int row = i % 5;
            int x = left + 20 + col * 164;
            int y = top + 106 + row * 20;
            context.drawTextWithShadow(textRenderer, Text.literal(skillName(skills[i])),
                    x, y, 0xFFE5DDCC);
            context.drawTextWithShadow(textRenderer, Text.literal("Nv. " + progress.level() + "  +" + progress.masteryBonus() + " XP"),
                    x + 82, y, 0xFFFFD98E);
            int barY = y + 11;
            context.fill(x, barY, x + 146, barY + 4, 0xFF514A3D);
            int fill = (int) Math.round(146 * progress.progressToNextLevel());
            context.fill(x, barY, x + fill, barY + 4, 0xFFC69A55);
        }
        String workshops = "Ofícios de Flerin: Amália · pão | Tomás · colheita | Ivo · tábuas, mesas, banquetas e caixotes.";
        context.drawTextWithShadow(textRenderer,
                Text.literal(textRenderer.trimToWidth(workshops, PANEL_W - 44)),
                left + 22, top + 218, 0xFFBFB39C);
    }

    private void renderWorld(DrawContext context, int mouseX, int mouseY) {
        heading(context, "Mundo", "Bancas: comprar/vender · Depósito: baú/barril «Consignação».");
        context.drawTextWithShadow(textRenderer, Text.literal("Região mais próxima"), left + 22, top + 108, 0xFFBFB39C);
        context.drawTextWithShadow(textRenderer, Text.literal(nearestName + "  ·  " + nearestRegion),
                left + 22, top + 121, 0xFFF0E5CE);
        context.drawTextWithShadow(textRenderer,
                Text.literal(String.format(Locale.ROOT, "Distância aproximada: %.1f km", nearestDistance)),
                left + 22, top + 137, 0xFFD0C5B1);
        drawAction(context, left + 22, top + 151, 112, 18, "Abrir atlas", mouseX, mouseY);
        context.drawTextWithShadow(textRenderer, Text.literal("Áreas: " + exploredAreas + "  ·  Prestígio local: " + regionalReputation + "/100"),
                left + 150, top + 156, 0xFFD0C5B1);
        context.drawTextWithShadow(textRenderer, Text.literal("Mercado regional · negocie junto às bancas"),
                left + 22, top + 174, 0xFFFFD98E);
        int pageCount = Math.max(1, (marketQuotes.length + 4) / 5);
        marketPage = Math.floorMod(marketPage, pageCount);
        context.drawTextWithShadow(textRenderer, Text.literal((marketPage + 1) + "/" + pageCount),
                left + 338, top + 174, 0xFFD0C5B1);
        drawAction(context, left + 368, top + 171, 22, 13, "<<", mouseX, mouseY, marketPage == 0);
        drawAction(context, left + 392, top + 171, 22, 13, ">>", mouseX, mouseY, marketPage >= pageCount - 1);
        int start = marketPage * 5;
        int end = Math.min(start + 5, marketQuotes.length);
        for (int index = start; index < end; index++) {
            int i = index;
            String[] quote = marketQuotes[i].split("~", -1);
            if (quote.length < 3) continue;
            int row = i - start;
            int y = top + 188 + row * 10;
            String line = quote[0] + " · " + quote[1] + " un. · " + quote[2] + " Mønters";
            context.drawTextWithShadow(textRenderer, Text.literal(textRenderer.trimToWidth(line, 205)),
                    left + 22, y + 3, 0xFFD0C5B1);
            drawAction(context, left + 250, y, 58, 10, "Comprar", mouseX, mouseY);
            drawAction(context, left + 312, y, 54, 10, "Vender", mouseX, mouseY);
        }
    }

    private void renderPerson(DrawContext context, int mouseX, int mouseY) {
        heading(context, "Pessoa", "Seu personagem e os vínculos que construiu.");
        context.drawTextWithShadow(textRenderer, Text.literal("Nome: " + playerName), left + 22, top + 108, 0xFFF0E5CE);
        context.drawTextWithShadow(textRenderer, Text.literal("Posição: X " + playerX + "  ·  Z " + playerZ),
                left + 22, top + 125, 0xFFD0C5B1);
        context.drawTextWithShadow(textRenderer, Text.literal("Moradores conhecidos: " + knownVillagers),
                left + 22, top + 142, 0xFFD0C5B1);
        drawAction(context, left + 22, top + 151, 132, 18, "Editar ficha RPG", -1, -1);
        drawAction(context, left + 162, top + 151, 132, 18, "Desenvolver personagem", -1, -1);

        String sheetLine = characterRace.isBlank() || characterClass.isBlank()
                ? "Ficha RPG ainda não criada."
                : "Raça: " + characterRace + "  ·  Classe: " + characterClass + " / " + characterSubclass;
        if (characterBaseHealth >= 0) sheetLine += "  ·  HP base: " + characterBaseHealth;
        else if (!characterRace.isBlank()) sheetLine += "  ·  CVR não definido";
        context.drawTextWithShadow(textRenderer,
                Text.literal(textRenderer.trimToWidth(sheetLine, PANEL_W - 44)),
                left + 22, top + 176, 0xFFFFE4AD);
        String skillLine = characterSkills.isBlank()
                ? "Perícias profissionais: nenhuma selecionada."
                : "Perícias: " + characterSkills;
        context.drawTextWithShadow(textRenderer,
                Text.literal(textRenderer.trimToWidth(skillLine, PANEL_W - 44)),
                left + 22, top + 189, 0xFFD0C5B1);

        context.drawTextWithShadow(textRenderer, Text.literal("Laços da comunidade"),
                left + 22, top + 207, 0xFFFFD98E);
        if (relationships.length == 0) {
            context.drawTextWithShadow(textRenderer, Text.literal("Ainda não conhece nenhum morador de perto."),
                    left + 22, top + 222, 0xFFBFB39C);
            relationshipPage = 0;
            return;
        }
        int pageCount = Math.max(1, (relationships.length + 1) / 2);
        relationshipPage = Math.max(0, Math.min(relationshipPage, pageCount - 1));
        if (pageCount > 1) {
            drawAction(context, left + PANEL_W - 66, top + 201, 20, 15, "‹",
                    mouseX, mouseY, relationshipPage == 0);
            drawAction(context, left + PANEL_W - 43, top + 201, 20, 15, "›",
                    mouseX, mouseY, relationshipPage >= pageCount - 1);
            context.drawTextWithShadow(textRenderer,
                    Text.literal((relationshipPage + 1) + "/" + pageCount),
                    left + PANEL_W - 91, top + 205, 0xFFBFB39C);
        }
        int firstRelationship = relationshipPage * 2;
        int visibleRelationships = Math.min(2, relationships.length - firstRelationship);
        for (int i = 0; i < visibleRelationships; i++) {
            String[] parts = relationships[firstRelationship + i].split("~", 2);
            String name = parts.length > 0 ? parts[0] : "Morador";
            int affinity = 1;
            if (parts.length > 1) {
                try { affinity = Math.max(1, Integer.parseInt(parts[1])); }
                catch (NumberFormatException ignored) { affinity = 1; }
            }
            context.drawTextWithShadow(textRenderer,
                    Text.literal(name + "  ·  " + relationshipTier(affinity) + " (" + affinity + ")"),
                    left + 22, top + 220 + i * 13, 0xFFD0C5B1);
        }
    }

    private static String relationshipTier(int affinity) {
        if (affinity >= 14) return "Confidente";
        if (affinity >= 7) return "Próximo";
        if (affinity >= 3) return "Amigo";
        return "Conhecido";
    }

    private void renderRequests(DrawContext context, int mouseX, int mouseY) {
        heading(context, "Pedidos da comunidade", "Ajude no seu ritmo. Pedidos locais acompanham os acontecimentos.");
        for (int i = 0; i < REQUEST_IDS.length; i++) {
            int y = top + 105 + i * 32;
            boolean complete = (completedRequests & (1 << i)) != 0;
            drawCard(context, left + 15, y - 4, PANEL_W - 30, 31);
            context.drawTextWithShadow(textRenderer, Text.literal(REQUEST_TITLES[i]),
                    left + 23, y, complete ? 0xFF9CB78A : 0xFFFFE4AD);
            context.drawTextWithShadow(textRenderer, Text.literal(REQUEST_DETAILS[i]),
                    left + 23, y + 12, 0xFFD0C5B1);
            drawAction(context, left + PANEL_W - 105, y + 3, 82, 20,
                    complete ? "Concluído" : "Entregar", mouseX, mouseY, complete);
        }
        if (regionalRequest.length >= 4) {
            int y = top + 205;
            boolean complete = Boolean.parseBoolean(regionalRequest[3]);
            drawCard(context, left + 15, y - 4, PANEL_W - 30, 31);
            context.drawTextWithShadow(textRenderer, Text.literal("Necessidade local · " + regionalRequest[1]),
                    left + 23, y, complete ? 0xFF9CB78A : 0xFFFFD98E);
            context.drawTextWithShadow(textRenderer, Text.literal(regionalRequest[2]),
                    left + 23, y + 12, 0xFFD0C5B1);
            drawAction(context, left + PANEL_W - 105, y + 3, 82, 20,
                    complete ? "Concluído" : "Entregar", mouseX, mouseY, complete);
        }
        drawAction(context, left + 18, top + 226, 28, 16, "‹", mouseX, mouseY, requestPage == 0);
        drawAction(context, left + PANEL_W - 46, top + 226, 28, 16, "›", mouseX, mouseY,
                requestPage >= pageCount - 1);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("Página " + (requestPage + 1) + " de " + pageCount
                        + "  ·  " + REQUEST_IDS.length + " pedidos"),
                left + PANEL_W / 2, top + 230, 0xFFBFB39C);
    }


    private void renderRpg(DrawContext context, int mouseX, int mouseY) {
        var classes = new java.util.ArrayList<>(rpgCanon.classes().values());
        if (classes.isEmpty()) {
            heading(context, "Códice de Verden", "O catálogo de classes está vazio.");
            return;
        }
        selectedRpgClass = Math.floorMod(selectedRpgClass, classes.size());
        var characterClass = classes.get(selectedRpgClass);
        heading(context, "Códice de classes", rpgCanon.classes().size() + " classes · "
                + rpgCanon.subclassCount() + " subclasses · Tomo de Verden");
        if (selectedRpgSubclass != null) {
            var subclass = characterClass.subclasses().get(selectedRpgSubclass);
            if (subclass == null) {
                selectedRpgSubclass = null;
            } else {
                drawAction(context, left + 18, top + 101, 58, 18, "Voltar", mouseX, mouseY);
                context.drawTextWithShadow(textRenderer, Text.literal(subclass.name()),
                        left + 84, top + 105, 0xFFFFE4AD);
                context.drawTextWithShadow(textRenderer,
                        Text.literal(textRenderer.trimToWidth("Classe: " + characterClass.name()
                                + " · CAC " + characterClass.cac(), PANEL_W - 42)),
                        left + 20, top + 126, 0xFFD0C5B1);
                context.drawTextWithShadow(textRenderer,
                        Text.literal(textRenderer.trimToWidth("Armas: " + subclass.weapons(), PANEL_W - 42)),
                        left + 20, top + 141, 0xFFD0C5B1);
                context.drawTextWithShadow(textRenderer,
                        Text.literal(textRenderer.trimToWidth("Proteção: " + subclass.armor(), PANEL_W - 42)),
                        left + 20, top + 154, 0xFFD0C5B1);
                context.drawTextWithShadow(textRenderer,
                        Text.literal(textRenderer.trimToWidth(subclass.description(), PANEL_W - 42)),
                        left + 20, top + 168, 0xFFE5DDCC);
                int totalAbilities = subclass.abilities().size();
                selectedRpgAbilityOffset = totalAbilities == 0 ? 0
                        : Math.floorMod(selectedRpgAbilityOffset, ((totalAbilities - 1) / 4 + 1) * 4);
                int shown = Math.min(4, Math.max(0, totalAbilities - selectedRpgAbilityOffset));
                for (int i = 0; i < shown; i++) {
                    var ability = subclass.abilities().get(selectedRpgAbilityOffset + i);
                    String line = ability.name() + " — " + ability.description();
                    context.drawTextWithShadow(textRenderer,
                            Text.literal(textRenderer.trimToWidth(line, PANEL_W - 42)),
                            left + 20, top + 185 + i * 12, 0xFFFFD98E);
                }
                if (totalAbilities > 4) {
                    drawAction(context, left + 20, top + 232, 24, 14, "‹", mouseX, mouseY);
                    drawAction(context, left + PANEL_W - 44, top + 232, 24, 14, "›", mouseX, mouseY);
                    int first = selectedRpgAbilityOffset + 1;
                    int last = Math.min(totalAbilities, selectedRpgAbilityOffset + shown);
                    context.drawCenteredTextWithShadow(textRenderer,
                            Text.literal("Habilidades " + first + "–" + last + " de " + totalAbilities),
                            left + PANEL_W / 2, top + 235, 0xFFBFB39C);
                }
                return;
            }
        }

        drawAction(context, left + 18, top + 103, 24, 18, "‹", mouseX, mouseY);
        drawAction(context, left + PANEL_W - 42, top + 103, 24, 18, "›", mouseX, mouseY);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal(characterClass.name() + "  ·  CAC " + characterClass.cac()),
                left + PANEL_W / 2, top + 108, 0xFFFFE4AD);
        context.drawTextWithShadow(textRenderer,
                Text.literal(textRenderer.trimToWidth(characterClass.summary(), PANEL_W - 42)),
                left + 20, top + 129, 0xFFD0C5B1);
        context.drawTextWithShadow(textRenderer, Text.literal("Subclasses — selecione para consultar habilidades:"),
                left + 20, top + 146, 0xFFFFD98E);
        int index = 0;
        for (var subclass : characterClass.subclasses().values()) {
            if (index >= 3) break;
            int y = top + 160 + index * 22;
            boolean hovered = mouseX >= left + 16 && mouseX <= left + PANEL_W - 16
                    && mouseY >= y - 2 && mouseY <= y + 20;
            context.fill(left + 16, y - 2, left + PANEL_W - 16, y + 21,
                    hovered ? 0xFF514431 : 0xFF373229);
            context.drawTextWithShadow(textRenderer, Text.literal(subclass.name()),
                    left + 23, y, 0xFFFFE4AD);
            String equipment = "Armas: " + subclass.weapons() + " · Proteção: " + subclass.armor();
            context.drawTextWithShadow(textRenderer,
                    Text.literal(textRenderer.trimToWidth(equipment, PANEL_W - 54)),
                    left + 23, y + 10, 0xFFBFB39C);
            index++;
        }
        drawAction(context, left + 20, top + 226, 132, 16,
                Text.translatable("screen.verden_world.grimoire.open").getString(), mouseX, mouseY);
    }

    private void renderKitchen(DrawContext context) {
        heading(context, "Caderno de cozinha", "Receitas e descobertas culinárias.");
        context.drawTextWithShadow(textRenderer, Text.literal("Ensopado de viagem"),
                left + 22, top + 112, 0xFFFFE4AD);
        context.drawTextWithShadow(textRenderer, Text.literal(textRenderer.trimToWidth("Base: tigela + ingrediente principal + cenoura + batata.", PANEL_W - 44)),
                left + 22, top + 130, 0xFFF0E5CE);
        context.drawTextWithShadow(textRenderer, Text.literal(textRenderer.trimToWidth("Carnes e peixes: boi, frango, coelho, porco, carneiro, bacalhau, salmão e peixe tropical.", PANEL_W - 44)),
                left + 22, top + 148, 0xFFF0E5CE);
        context.drawTextWithShadow(textRenderer, Text.literal(textRenderer.trimToWidth("Opções vegetais: beterraba, cenoura e batata; ou batata assada, beterraba e cenoura.", PANEL_W - 44)),
                left + 22, top + 166, 0xFFF0E5CE);
        context.drawTextWithShadow(textRenderer, Text.literal(textRenderer.trimToWidth("Receitas de gameplay · preparo na bancada de trabalho.", PANEL_W - 44)),
                left + 22, top + 184, 0xFFBFB39C);
        context.drawTextWithShadow(textRenderer,
                Text.literal(textRenderer.trimToWidth("Lina: agache e interaja para pedir ensopado (4 Mønters).", PANEL_W - 44)),
                left + 22, top + 202, 0xFFFFD28A);
        context.drawTextWithShadow(textRenderer,
                Text.literal(textRenderer.trimToWidth("Insumos da taverna: tigela, carne assada, cenoura e batata. O ensopado segue ao mercado regional.",
                        PANEL_W - 44)),
                left + 22, top + 220, 0xFFBFB39C);
    }

    private void drawAction(DrawContext context, int x, int y, int w, int h,
                            String label, int mouseX, int mouseY) {
        drawAction(context, x, y, w, h, label, mouseX, mouseY, false);
    }

    private void drawAction(DrawContext context, int x, int y, int w, int h,
                            String label, int mouseX, int mouseY, boolean disabled) {
        boolean hovered = !disabled && mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
        int base = disabled ? 0xFF344238 : hovered ? 0xFF9A7547 : 0xFF5B745F;
        context.fill(x, y, x + w, y + h, 0xFF101713);
        context.fill(x + 1, y + 1, x + w - 1, y + h - 1, base);
        context.fill(x + 1, y + 1, x + w - 1, y + 2, disabled ? 0xFF667765 : COLOR_GOLD);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal(label), x + w / 2, y + Math.max(2, (h - 9) / 2),
                disabled ? 0xFFB8C7AE : 0xFFFFE8C2);
    }

    private static String skillName(PlayerProgress.Skill skill) {
        return switch (skill) {
            case FARMING -> "Agricultura";
            case FORAGING -> "Coleta";
            case FISHING -> "Pesca";
            case COOKING -> "Culinária";
            case CRAFTING -> "Artesanato";
            case MINING -> "Mineração";
            case WOODCUTTING -> "Silvicultura";
            case ANIMAL_CARE -> "Cuidado animal";
            case EXPLORATION -> "Exploração";
            case SOCIAL -> "Socialização";
            case COMBAT -> "Combate";
            case DEFENSE -> "Defesa";
        };
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
        if (keyCode == GLFW.GLFW_KEY_LEFT || keyCode == GLFW.GLFW_KEY_RIGHT
                || keyCode == GLFW.GLFW_KEY_TAB
                || keyCode == GLFW.GLFW_KEY_HOME || keyCode == GLFW.GLFW_KEY_END) {
            int direction = (keyCode == GLFW.GLFW_KEY_LEFT
                    || (keyCode == GLFW.GLFW_KEY_TAB && (modifiers & GLFW.GLFW_MOD_SHIFT) != 0)) ? -1 : 1;
            if (keyCode == GLFW.GLFW_KEY_HOME) activeTab = Tab.values()[0];
            else if (keyCode == GLFW.GLFW_KEY_END) activeTab = Tab.values()[Tab.values().length - 1];
            else activeTab = Tab.values()[Math.floorMod(activeTab.ordinal() + direction, Tab.values().length)];
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        if (mouseX >= left + PANEL_W - 22 && mouseX <= left + PANEL_W - 5
                && mouseY >= top + 3 && mouseY <= top + 25) {
            close();
            return true;
        }
        if (mouseY >= top + 35 && mouseY <= top + 54) {
            int index = (int) ((mouseX - left - 6) / TAB_STEP);
            if (index >= 0 && index < TAB_NAMES.length && mouseX < left + 6 + index * TAB_STEP + TAB_W) {
                activeTab = Tab.values()[index];
                return true;
            }
        }
        if (activeTab == Tab.HOME && canManageEvents
                && mouseX >= left + PANEL_W - 124 && mouseX <= left + PANEL_W - 22
                && mouseY >= top + 190 && mouseY <= top + 209) {
            if (client != null) client.setScreen(new WorldEventEditorScreen(this, nearestRegion, worldDay + 1));
            return true;
        }
        if (activeTab == Tab.PERSON && relationships.length > 2
                && mouseY >= top + 201 && mouseY <= top + 216) {
            int pageCount = Math.max(1, (relationships.length + 1) / 2);
            if (mouseX >= left + PANEL_W - 66 && mouseX <= left + PANEL_W - 46
                    && relationshipPage > 0) {
                relationshipPage--;
                return true;
            }
            if (mouseX >= left + PANEL_W - 43 && mouseX <= left + PANEL_W - 23
                    && relationshipPage < pageCount - 1) {
                relationshipPage++;
                return true;
            }
        }
        if (activeTab == Tab.PERSON && mouseY >= top + 151 && mouseY <= top + 170) {
            if (mouseX >= left + 22 && mouseX <= left + 154) {
                ClientPlayNetworking.send(new VerdenCharacterSheetOpenPayload()); return true;
            }
            if (mouseX >= left + 162 && mouseX <= left + 294) {
                ClientPlayNetworking.send(new VerdenCharacterProgressActionPayload("open", "")); return true;
            }
        }
        if (activeTab == Tab.WORLD && mouseX >= left + 22 && mouseX <= left + 134
                && mouseY >= top + 151 && mouseY <= top + 169) {
            if (client != null) client.setScreen(new VerdenMapScreen(this, discoveredLocationIds));
            return true;
        }
        if (activeTab == Tab.WORLD && mouseY >= top + 171 && mouseY <= top + 184) {
            int pageCount = Math.max(1, (marketQuotes.length + 4) / 5);
            if (mouseX >= left + 368 && mouseX <= left + 390 && marketPage > 0) {
                marketPage--;
                return true;
            }
            if (mouseX >= left + 392 && mouseX <= left + 414 && marketPage < pageCount - 1) {
                marketPage++;
                return true;
            }
        }
        if (activeTab == Tab.WORLD && mouseY >= top + 188 && mouseY <= top + 240) {
            int index = marketPage * 5 + (int) ((mouseY - top - 188) / 10);
            if (index >= 0 && index < marketQuotes.length && index < marketPage * 5 + 5) {
                String[] quote = marketQuotes[index].split("~", -1);
                if (quote.length >= 3) {
                    if (mouseX >= left + 250 && mouseX <= left + 308) {
                        ClientPlayNetworking.send(new MarketTradePayload("buy", itemIdForQuote(quote[0])));
                        return true;
                    }
                    if (mouseX >= left + 312 && mouseX <= left + 366) {
                        ClientPlayNetworking.send(new MarketTradePayload("sell", itemIdForQuote(quote[0])));
                        return true;
                    }
                }
            }
        }

        if (activeTab == Tab.RPG) {
            if (mouseX >= left + 20 && mouseX <= left + 152
                    && mouseY >= top + 226 && mouseY <= top + 242) {
                if (client != null) client.setScreen(new GrimoireScreen());
                return true;
            }
            var classes = new java.util.ArrayList<>(rpgCanon.classes().values());
            if (classes.isEmpty()) return true;
            if (selectedRpgSubclass != null) {
                var selectedClass = classes.get(Math.floorMod(selectedRpgClass, classes.size()));
                var selectedSubclass = selectedClass.subclasses().get(selectedRpgSubclass);
                int abilityCount = selectedSubclass == null ? 0 : selectedSubclass.abilities().size();
                if (mouseX >= left + 18 && mouseX <= left + 76
                        && mouseY >= top + 101 && mouseY <= top + 119) {
                    selectedRpgSubclass = null;
                    selectedRpgAbilityOffset = 0;
                    return true;
                }
                if (abilityCount > 4 && mouseY >= top + 232 && mouseY <= top + 246) {
                    int lastPage = ((abilityCount - 1) / 4) * 4;
                    if (mouseX >= left + 20 && mouseX <= left + 44) {
                        selectedRpgAbilityOffset = selectedRpgAbilityOffset <= 0 ? lastPage
                                : Math.max(0, selectedRpgAbilityOffset - 4);
                        return true;
                    }
                    if (mouseX >= left + PANEL_W - 44 && mouseX <= left + PANEL_W - 20) {
                        selectedRpgAbilityOffset = selectedRpgAbilityOffset >= lastPage ? 0
                                : selectedRpgAbilityOffset + 4;
                        return true;
                    }
                }
            } else {
                if (mouseY >= top + 103 && mouseY <= top + 121
                        && mouseX >= left + 18 && mouseX <= left + 42) {
                    selectedRpgClass = Math.floorMod(selectedRpgClass - 1, classes.size());
                    return true;
                }
                if (mouseY >= top + 103 && mouseY <= top + 121
                        && mouseX >= left + PANEL_W - 42 && mouseX <= left + PANEL_W - 18) {
                    selectedRpgClass = (selectedRpgClass + 1) % classes.size();
                    return true;
                }
                var characterClass = classes.get(Math.floorMod(selectedRpgClass, classes.size()));
                int index = 0;
                for (var subclass : characterClass.subclasses().values()) {
                    int y = top + 160 + index * 22;
                    if (index < 3 && mouseX >= left + 16 && mouseX <= left + PANEL_W - 16
                            && mouseY >= y - 2 && mouseY <= y + 19) {
                        selectedRpgSubclass = subclass.name();
                        selectedRpgAbilityOffset = 0;
                        return true;
                    }
                    index++;
                }
            }
            return true;
        }
        if (activeTab == Tab.REQUESTS) {
            for (int i = 0; i < REQUEST_IDS.length; i++) {
                int y = top + 105 + i * 32;
                if ((completedRequests & (1 << i)) == 0
                        && mouseX >= left + PANEL_W - 105 && mouseX <= left + PANEL_W - 23
                        && mouseY >= y + 3 && mouseY <= y + 23) {
                    ClientPlayNetworking.send(new VerdenRequestPayload(REQUEST_IDS[i]));
                    return true;
                }
            }
            if (regionalRequest.length >= 4 && !Boolean.parseBoolean(regionalRequest[3])) {
                int y = top + 205;
                if (mouseX >= left + PANEL_W - 105 && mouseX <= left + PANEL_W - 23
                        && mouseY >= y + 3 && mouseY <= y + 23) {
                    ClientPlayNetworking.send(new VerdenRequestPayload(regionalRequest[0]));
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
