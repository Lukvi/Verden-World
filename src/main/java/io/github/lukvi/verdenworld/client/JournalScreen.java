package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.FamePolicy;
import io.github.lukvi.verdenworld.core.FastTravelPolicy;
import io.github.lukvi.verdenworld.core.Location;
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
import java.util.List;
import java.util.Set;

/** Diário: personagem e encargo, lugares (com viagem) e reputação. */
public final class JournalScreen extends Screen {
    private static final int W = 340, H = 210, ROWS = 9;
    private static final String[] TABS = {"Personagem", "Viajar", "Reputação", "Encargos", "Imóveis"};
    /** A aba continua aberta quando o servidor manda o diário de novo. */
    private static int lastTab;
    private final NbtCompound data;
    private final List<Location> places;
    private final Set<String> discovered;
    private final Set<String> targets;
    private final NbtList errands;
    private final ButtonWidget[] abandon = new ButtonWidget[QuestPolicy.MAX_ACTIVE];
    private final NbtList estate;
    private int tab = lastTab, scroll, estateScroll, estateRow = -1;
    private int left, top;
    private Location selected;
    private ButtonWidget travel, titleButton, estateButton;

    public JournalScreen(NbtCompound data) {
        super(Text.literal("Diário"));
        this.data = data;
        String ids = data.getString("discovered");
        discovered = ids.isEmpty() ? Set.of() : Set.of(ids.split(","));
        String wanted = data.getString("targets");
        targets = wanted.isEmpty() ? Set.of() : Set.of(wanted.split(","));
        errands = data.getList("errands", NbtElement.COMPOUND_TYPE);
        estate = data.getList("estate", NbtElement.COMPOUND_TYPE);
        places = VerdenWorldMod.terrain().locations.stream()
                .filter(place -> FastTravelPolicy.allowed(discovered.contains(place.id) || targets.contains(place.id),
                        place.isCapital(), place.pending))
                .sorted(Comparator.comparingDouble(this::distance))
                .toList();
    }

    private double distance(Location place) {
        var player = net.minecraft.client.MinecraftClient.getInstance().player;
        return player == null ? 0 : Math.hypot(place.x - player.getX(), place.z - player.getZ());
    }

    @Override protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        for (int i = 0; i < TABS.length; i++) {
            final int index = i;
            addDrawableChild(ButtonWidget.builder(Text.literal(TABS[i]), b -> {
                tab = lastTab = index;
                updateButtons();
            }).dimensions(left + 6 + i * 66, top + 6, 64, 20).build());
        }
        for (int i = 0; i < abandon.length; i++) {
            final int index = i;
            abandon[i] = addDrawableChild(ButtonWidget.builder(Text.literal("Desistir"), b -> {
                if (index < errands.size()) ClientPlayNetworking.send(new VerdenJournalRequestPayload(
                        JournalService.ABANDON + errands.getCompound(index).getString("giver")));
            }).dimensions(left + W - 76, top + 50 + i * 44, 66, 18).build());
        }
        travel = addDrawableChild(ButtonWidget.builder(Text.literal("Viajar"), b -> {
            if (selected == null) return;
            ClientPlayNetworking.send(new VerdenJournalRequestPayload(selected.id));
            close();
        }).dimensions(left + W - 86, top + H - 26, 80, 20).build());
        travel.active = selected != null;
        titleButton = addDrawableChild(ButtonWidget.builder(Text.literal("Trocar título"), b ->
                ClientPlayNetworking.send(new VerdenJournalRequestPayload(JournalService.NEXT_TITLE)))
                .dimensions(left + W - 96, top + H - 26, 90, 20).build());
        titleButton.active = !data.getString("titles").isEmpty();
        estateButton = addDrawableChild(ButtonWidget.builder(Text.literal("Comprar"), b -> {
            if (estateRow < 0 || estateRow >= estate.size()) return;
            NbtCompound row = estate.getCompound(estateRow);
            ClientPlayNetworking.send(new VerdenJournalRequestPayload(row.getString("request")));
            if (row.getBoolean("owned")) close();
        }).dimensions(left + W - 86, top + H - 26, 80, 20).build());
        estateButton.active = false;
        updateButtons();
    }

    private void updateButtons() {
        estateButton.visible = tab == 4;
        travel.visible = tab == 1;
        titleButton.visible = tab == 2;
        for (int i = 0; i < abandon.length; i++) abandon[i].visible = tab == 3 && i < errands.size();
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (tab == 1 && button == 0 && mouseX >= left + 8 && mouseX < left + W - 8) {
            int row = (int) Math.floor((mouseY - (top + 34)) / 16);
            if (row >= 0 && row < ROWS && scroll + row < places.size()) {
                selected = places.get(scroll + row);
                travel.active = true;
                return true;
            }
        }
        if (tab == 4 && button == 0 && mouseX >= left + 8 && mouseX < left + W - 8) {
            int row = (int) Math.floor((mouseY - (top + 48)) / 16);
            if (row >= 0 && row < ROWS - 1 && estateScroll + row < estate.size()) {
                estateRow = estateScroll + row;
                estateButton.setMessage(Text.literal(estate.getCompound(estateRow).getBoolean("owned") ? "Ir" : "Comprar"));
                estateButton.active = true;
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        if (tab == 4) {
            estateScroll = Math.max(0, Math.min(Math.max(0, estate.size() - (ROWS - 1)),
                    estateScroll - (int) Math.signum(vertical) * 2));
            return true;
        }
        if (tab != 1) return false;
        scroll = Math.max(0, Math.min(Math.max(0, places.size() - ROWS), scroll - (int) Math.signum(vertical) * 2));
        return true;
    }

    @Override public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0x77000000);
        context.fill(left - 2, top - 2, left + W + 2, top + H + 2, 0xFF80613B);
        context.fill(left, top, left + W, top + H, 0xF21C2824);
        context.fill(left + 4, top + 28, left + W - 4, top + 29, 0xFFE3C78B);
        if (tab == 0) renderCharacter(context);
        else if (tab == 1) renderPlaces(context, mouseX, mouseY);
        else if (tab == 2) renderReputation(context);
        else if (tab == 3) renderErrands(context);
        else renderEstate(context, mouseX, mouseY);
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
        line(context, errands.isEmpty() ? "Pergunte aos moradores se precisam de ajuda."
                : "Veja os detalhes na aba Encargos.", 120, 0xFFD7D3C8);
        long capitals = places.stream().filter(Location::isCapital).count();
        line(context, "Lugares descobertos: " + discovered.size() + "   ·   Capitais conhecidas: " + capitals,
                146, 0xFFD7D3C8);
    }

    private void renderPlaces(DrawContext context, int mouseX, int mouseY) {
        for (int row = 0; row < ROWS && scroll + row < places.size(); row++) {
            Location place = places.get(scroll + row);
            int y = 34 + row * 16;
            boolean hover = mouseX >= left + 8 && mouseX < left + W - 8 && mouseY >= top + y && mouseY < top + y + 16;
            if (place == selected || hover)
                context.fill(left + 8, top + y, left + W - 8, top + y + 15, place == selected ? 0xFF5B6848 : 0xFF394A3E);
            double metres = distance(place);
            int price = FastTravelPolicy.price(metres, client.player.isCreative());
            line(context, (place.isCapital() ? "★ " : "• ") + place.name, y + 4,
                    discovered.contains(place.id) ? 0xFFB9D99A : 0xFFE4E0D2);
            String info = (metres < 1000 ? Math.round(metres) + " m" : Math.round(metres / 1000) + " km")
                    + " · " + (price == 0 ? "grátis" : price + " Mønters");
            context.drawTextWithShadow(textRenderer, Text.literal(info),
                    left + W - 12 - textRenderer.getWidth(info), top + y + 4, 0xFFBFD9E5);
        }
        line(context, "Role para ver mais. Não dá para viajar com perigo perto.", H - 20, 0xFF9A968C);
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
            line(context, "Nenhum encargo. Converse com os moradores.", 40, 0xFFD7D3C8);
            return;
        }
        for (int i = 0; i < errands.size() && i < abandon.length; i++) {
            var wrapped = textRenderer.wrapLines(Text.literal(errands.getCompound(i).getString("text")), W - 100);
            for (int l = 0; l < wrapped.size() && l < 3; l++)
                context.drawTextWithShadow(textRenderer, wrapped.get(l), left + 12, top + 46 + i * 44 + l * 11,
                        0xFFF0EEE8);
        }
    }

    private void renderEstate(DrawContext context, int mouseX, int mouseY) {
        String place = data.getString("estate_place");
        line(context, place.isEmpty() ? "Vá até uma cidade ou vila para ver o que está à venda."
                : "À venda em " + place + " (e o que já é seu)", 34, 0xFFFFDFA2);
        for (int row = 0; row < ROWS - 1 && estateScroll + row < estate.size(); row++) {
            int index = estateScroll + row, y = 48 + row * 16;
            NbtCompound entry = estate.getCompound(index);
            boolean hover = mouseX >= left + 8 && mouseX < left + W - 8 && mouseY >= top + y && mouseY < top + y + 16;
            if (index == estateRow || hover)
                context.fill(left + 8, top + y, left + W - 8, top + y + 15, index == estateRow ? 0xFF5B6848 : 0xFF394A3E);
            String info = entry.getString("info");
            context.drawTextWithShadow(textRenderer,
                    Text.literal(textRenderer.trimToWidth(entry.getString("text"), W - 36 - textRenderer.getWidth(info))),
                    left + 12, top + y + 4, entry.getBoolean("owned") ? 0xFFB9D99A : 0xFFE4E0D2);
            context.drawTextWithShadow(textRenderer, Text.literal(info),
                    left + W - 12 - textRenderer.getWidth(info), top + y + 4, 0xFFBFD9E5);
        }
        line(context, "Role para ver mais.", H - 20, 0xFF9A968C);
    }

    @Override public boolean shouldPause() { return false; }
}
