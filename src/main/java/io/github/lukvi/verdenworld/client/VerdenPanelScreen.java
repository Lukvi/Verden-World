package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.PlayerProgress;
import io.github.lukvi.verdenworld.core.RpgCanon;
import io.github.lukvi.verdenworld.core.SkillProgress;
import io.github.lukvi.verdenworld.network.VerdenRequestPayload;
import io.github.lukvi.verdenworld.network.VerdenCharacterSheetOpenPayload;
import java.util.Locale;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class VerdenPanelScreen extends Screen {
    private enum Tab { HOME, LIFE, WORLD, PERSON, REQUESTS, KITCHEN, RPG }

    private static final int PANEL_W = 428;
    private static final int PANEL_H = 250;
    private static final String[] TAB_NAMES = {"Início", "Vida", "Mundo", "Pessoa", "Pedidos", "Cozinha", "RPG"};
    private static final int TAB_W = 58;
    private static final int TAB_STEP = 60;
    private static final String[] REQUEST_IDS = {
            "bakery_bread", "flerin_harvest", "village_firewood",
            "smoked_fish_stock", "mushroom_supper", "foragers_basket",
            "healers_supplies", "toolmakers_repairs", "roadside_camps",
            "anglers_bait", "pumpkin_supper", "carpenter_stock",
            "stone_path", "stable_leather", "flower_gathering",
            "cheese_toast_supply", "honey_carrots", "cloth_for_sewing", "lamp_oil_stock", "apple_basket",
            "tea_service", "fish_chowder", "berry_porridge", "rope_stock", "trail_markers",
            "map_case_stock", "herbal_compress_stock", "field_repair_stock", "bait_box_stock", "hunter_knives"
    };
    private static final String[] REQUEST_TITLES = {
            "Pães para a estalagem", "Colheita para Flerin", "Lenha para as casas",
            "Peixe para a despensa", "Jantar de cogumelos", "Cesta de frutas secas",
            "Suprimentos para curandeiros", "Ferramentas bem cuidadas", "Apoio aos viajantes",
            "Iscas para os pescadores", "Sopa para a noite", "Madeira para a oficina",
            "Reparos nos caminhos", "Material para os arreios", "Flores para a praça",
            "Lanche para os trabalhadores", "Colheita adocicada", "Tecido para costura",
            "Óleo para as lamparinas", "Maçãs recém-colhidas",
            "Chá para a sala comum", "Refeição dos pescadores", "Desjejum de frutas",
            "Cordas para as trilhas", "Sinalização de caminhos", "Estojos para mapas",
            "Compressas de ervas", "Reparos de campo", "Caixas de iscas", "Lâminas para patrulha"
    };
    private static final String[] REQUEST_DETAILS = {
            "8 pães · 6 esmeraldas + 35 XP culinária",
            "16 trigos · 5 esmeraldas + 30 XP agricultura",
            "12 toras · 5 esmeraldas + 30 XP silvicultura",
            "4 trutas defumadas · 5 esmeraldas + 30 XP pesca",
            "4 ensopados · 6 esmeraldas + 35 XP culinária",
            "8 frutas secas · 4 esmeraldas + 25 XP coleta",
            "3 ataduras · 7 esmeraldas + 40 XP artesanato",
            "2 kits de reparo · 8 esmeraldas + 45 XP artesanato",
            "2 kits de acampamento · 6 esmeraldas + 35 XP exploração",
            "12 iscas · 4 esmeraldas + 25 XP pesca",
            "4 sopas · 6 esmeraldas + 35 XP culinária",
            "32 tábuas · 5 esmeraldas + 30 XP artesanato",
            "48 pedregulhos · 5 esmeraldas + 30 XP mineração",
            "12 couros · 6 esmeraldas + 30 XP cuidado animal",
            "12 papoulas · 4 esmeraldas + 25 XP coleta",
            "4 pães com queijo · 5 esmeraldas + 30 XP culinária",
            "4 porções · 5 esmeraldas + 30 XP agricultura",
            "8 tecidos · 6 esmeraldas + 35 XP artesanato",
            "6 óleos · 5 esmeraldas + 30 XP artesanato",
            "12 maçãs · 4 esmeraldas + 25 XP coleta",
            "4 chás · 5 esmeraldas + 30 XP culinária",
            "4 caldos · 6 esmeraldas + 35 XP culinária",
            "4 mingaus · 5 esmeraldas + 30 XP culinária",
            "8 cordas · 6 esmeraldas + 35 XP artesanato",
            "12 marcadores · 5 esmeraldas + 35 XP exploração",
            "2 estojos · 7 esmeraldas + 40 XP artesanato",
            "3 compressas · 8 esmeraldas + 45 XP artesanato",
            "2 kits reforçados · 9 esmeraldas + 45 XP artesanato",
            "4 caixas · 5 esmeraldas + 30 XP pesca",
            "1 faca · 8 esmeraldas + 45 XP artesanato"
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
    private final RpgCanon rpgCanon = RpgCanon.load();
    private int selectedRpgClass;
    private String selectedRpgSubclass;
    private int selectedRpgAbilityOffset;
    private Tab activeTab = Tab.HOME;
    private int left;
    private int top;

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
    }

    public int currentTabIndex() { return activeTab.ordinal(); }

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
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xA8000000);
        context.fill(left - 3, top - 3, left + PANEL_W + 3, top + PANEL_H + 3, 0xFF171511);
        context.fill(left, top, left + PANEL_W, top + PANEL_H, 0xFF302B22);
        context.fill(left + 2, top + 2, left + PANEL_W - 2, top + 29, 0xFF4B3C2A);
        context.drawTextWithShadow(textRenderer, Text.literal("VERDEN"), left + 12, top + 8, 0xFFFFD88A);
        context.drawTextWithShadow(textRenderer, Text.literal("Caderno de jornada"), left + 75, top + 8, 0xFFD8C9A8);
        context.drawTextWithShadow(textRenderer, Text.literal("×"), left + PANEL_W - 16, top + 7, 0xFFFFE8C2);

        for (int i = 0; i < TAB_NAMES.length; i++) {
            int x = left + 6 + i * TAB_STEP;
            int y = top + 35;
            boolean selected = activeTab.ordinal() == i;
            context.fill(x, y, x + TAB_W, y + 19, selected ? 0xFF80633D : 0xFF39352D);
            context.drawCenteredTextWithShadow(textRenderer, Text.literal(TAB_NAMES[i]),
                    x + TAB_W / 2, y + 6, selected ? 0xFFFFE4AD : 0xFFD2C9B8);
        }
        context.fill(left + 9, top + 59, left + PANEL_W - 9, top + PANEL_H - 10, 0xFF25231E);

        switch (activeTab) {
            case HOME -> renderHome(context);
            case LIFE -> renderLife(context);
            case WORLD -> renderWorld(context, mouseX, mouseY);
            case PERSON -> renderPerson(context);
            case REQUESTS -> renderRequests(context, mouseX, mouseY);
            case KITCHEN -> renderKitchen(context);
            case RPG -> renderRpg(context, mouseX, mouseY);
        }
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("ESC  ·  Fechar painel"), width / 2, top + PANEL_H - 7, 0xFFB6AA94);
    }

    private void heading(DrawContext context, String title, String subtitle) {
        context.drawTextWithShadow(textRenderer, Text.literal(title), left + 20, top + 70, 0xFFFFD98E);
        context.drawTextWithShadow(textRenderer, Text.literal(subtitle), left + 20, top + 84, 0xFFC9C0AE);
    }

    private void renderHome(DrawContext context) {
        heading(context, "Bem-vindo de volta, " + playerName, "Sua história em Verden continua no seu próprio ritmo.");
        context.drawTextWithShadow(textRenderer, Text.literal("Hoje"), left + 22, top + 116, 0xFFBFB39C);
        context.drawTextWithShadow(textRenderer, Text.literal("Mês " + month + "  ·  Dia " + day + "  ·  " + time),
                left + 22, top + 130, 0xFFF0E5CE);
        context.drawTextWithShadow(textRenderer, Text.literal("Você está em " + nearestName + " — " + nearestRegion),
                left + 22, top + 158, 0xFFF0E5CE);
        context.drawTextWithShadow(textRenderer,
                Text.literal(exploredAreas + " áreas descobertas   ·   " + knownVillagers + " moradores conhecidos"),
                left + 22, top + 176, 0xFFBFB39C);
    }

    private void renderLife(DrawContext context) {
        heading(context, "Vida e habilidades", "Maestria nos níveis 3, 6 e 9: +1 XP por atividade em cada marco.");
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
    }

    private void renderWorld(DrawContext context, int mouseX, int mouseY) {
        heading(context, "Mundo", "Informações da sua jornada pelo continente.");
        context.drawTextWithShadow(textRenderer, Text.literal("Região mais próxima"), left + 22, top + 112, 0xFFBFB39C);
        context.drawTextWithShadow(textRenderer, Text.literal(nearestName + "  ·  " + nearestRegion),
                left + 22, top + 126, 0xFFF0E5CE);
        context.drawTextWithShadow(textRenderer,
                Text.literal(String.format(Locale.ROOT, "Distância aproximada: %.1f km", nearestDistance)),
                left + 22, top + 145, 0xFFD0C5B1);
        drawAction(context, left + 22, top + 170, 112, 20, "Abrir atlas", mouseX, mouseY);
        context.drawTextWithShadow(textRenderer, Text.literal("Áreas descobertas: " + exploredAreas),
                left + 150, top + 176, 0xFFD0C5B1);
    }

    private void renderPerson(DrawContext context) {
        heading(context, "Pessoa", "Seu personagem e os vínculos que construiu.");
        context.drawTextWithShadow(textRenderer, Text.literal("Nome: " + playerName), left + 22, top + 108, 0xFFF0E5CE);
        context.drawTextWithShadow(textRenderer, Text.literal("Posição: X " + playerX + "  ·  Z " + playerZ),
                left + 22, top + 125, 0xFFD0C5B1);
        context.drawTextWithShadow(textRenderer, Text.literal("Moradores conhecidos: " + knownVillagers),
                left + 22, top + 142, 0xFFD0C5B1);
        drawAction(context, left + 22, top + 151, 132, 18, "Editar ficha RPG", -1, -1);
        context.drawTextWithShadow(textRenderer, Text.literal("Laços da comunidade"), left + 164, top + 163, 0xFFFFD98E);
        if (relationships.length == 0) {
            context.drawTextWithShadow(textRenderer, Text.literal("Ainda não conhece nenhum morador de perto."),
                    left + 22, top + 180, 0xFFBFB39C);
            return;
        }
        for (int i = 0; i < Math.min(relationships.length, 4); i++) {
            String[] parts = relationships[i].split("~", 2);
            String name = parts.length > 0 ? parts[0] : "Morador";
            int affinity = 1;
            if (parts.length > 1) {
                try { affinity = Math.max(1, Integer.parseInt(parts[1])); }
                catch (NumberFormatException ignored) { affinity = 1; }
            }
            context.drawTextWithShadow(textRenderer,
                    Text.literal(name + "  ·  " + relationshipTier(affinity) + " (" + affinity + ")"),
                    left + 22, top + 178 + i * 14, 0xFFD0C5B1);
        }
    }

    private static String relationshipTier(int affinity) {
        if (affinity >= 14) return "Confidente";
        if (affinity >= 7) return "Próximo";
        if (affinity >= 3) return "Amigo";
        return "Conhecido";
    }

    private void renderRequests(DrawContext context, int mouseX, int mouseY) {
        heading(context, "Pedidos da comunidade", "Ajude no seu ritmo. Nenhum pedido tem prazo ou penalidade.");
        int pageCount = (REQUEST_IDS.length + 2) / 3;
        requestPage = Math.floorMod(requestPage, pageCount);
        for (int row = 0; row < 3; row++) {
            int i = requestPage * 3 + row;
            if (i >= REQUEST_IDS.length) continue;
            int y = top + 108 + row * 39;
            boolean complete = (completedRequests & (1 << i)) != 0;
            context.fill(left + 15, y - 5, left + PANEL_W - 15, y + 31, 0xFF373229);
            context.drawTextWithShadow(textRenderer, Text.literal(REQUEST_TITLES[i]),
                    left + 23, y, complete ? 0xFF9CB78A : 0xFFFFE4AD);
            context.drawTextWithShadow(textRenderer, Text.literal(textRenderer.trimToWidth(
                    REQUEST_DETAILS[i], PANEL_W - 148)), left + 23, y + 13, 0xFFD0C5B1);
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
            int y = top + 163 + index * 25;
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
        context.drawTextWithShadow(textRenderer,
                Text.literal("As regras e os limites de cada habilidade seguem o Tomo original."),
                left + 20, top + 238, 0xFFBFB39C);
    }

    private void renderKitchen(DrawContext context) {
        heading(context, "Caderno de cozinha", "Receitas e descobertas culinárias.");
        context.drawTextWithShadow(textRenderer, Text.literal("Ainda não há receitas registradas neste caderno."),
                left + 22, top + 116, 0xFFF0E5CE);
        context.drawTextWithShadow(textRenderer, Text.literal("Ao cozinhar e descobrir pratos, eles aparecerão aqui."),
                left + 22, top + 136, 0xFFBFB39C);
    }

    private void drawAction(DrawContext context, int x, int y, int w, int h,
                            String label, int mouseX, int mouseY) {
        drawAction(context, x, y, w, h, label, mouseX, mouseY, false);
    }

    private void drawAction(DrawContext context, int x, int y, int w, int h,
                            String label, int mouseX, int mouseY, boolean disabled) {
        boolean hovered = !disabled && mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
        context.fill(x, y, x + w, y + h, disabled ? 0xFF4A5742 : hovered ? 0xFF9A7547 : 0xFF6E5638);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal(label), x + w / 2, y + 6,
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
        if (activeTab == Tab.PERSON && mouseX >= left + 22 && mouseX <= left + 154
                && mouseY >= top + 151 && mouseY <= top + 170) {
            ClientPlayNetworking.send(new VerdenCharacterSheetOpenPayload());
            return true;
        }
        if (activeTab == Tab.WORLD && mouseX >= left + 22 && mouseX <= left + 134
                && mouseY >= top + 170 && mouseY <= top + 190) {
            if (client != null) client.setScreen(new VerdenMapScreen(this));
            return true;
        }

        if (activeTab == Tab.RPG) {
            var classes = new java.util.ArrayList<>(rpgCanon.classes().values());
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
                    int y = top + 163 + index * 25;
                    if (index < 3 && mouseX >= left + 16 && mouseX <= left + PANEL_W - 16
                            && mouseY >= y - 2 && mouseY <= y + 21) {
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
            int pageCount = (REQUEST_IDS.length + 2) / 3;
            if (mouseY >= top + 226 && mouseY <= top + 242) {
                if (mouseX >= left + 18 && mouseX <= left + 46 && requestPage > 0) {
                    requestPage--;
                    return true;
                }
                if (mouseX >= left + PANEL_W - 46 && mouseX <= left + PANEL_W - 18
                        && requestPage < pageCount - 1) {
                    requestPage++;
                    return true;
                }
            }
            for (int row = 0; row < 3; row++) {
                int i = requestPage * 3 + row;
                if (i >= REQUEST_IDS.length) continue;
                int y = top + 108 + row * 39;
                if ((completedRequests & (1 << i)) == 0
                        && mouseX >= left + PANEL_W - 105 && mouseX <= left + PANEL_W - 23
                        && mouseY >= y + 3 && mouseY <= y + 23) {
                    ClientPlayNetworking.send(new VerdenRequestPayload(REQUEST_IDS[i]));
                    return true;
                }
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
