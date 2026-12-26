package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.FastTravelPolicy;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.network.VerdenJournalRequestPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

/** Diário: personagem e encargo, lugares (com viagem) e reputação. */
public final class JournalScreen extends Screen {
    private static final int W = 320, H = 210, ROWS = 9;
    private static final String[] TABS = {"Personagem", "Viajar", "Reputação"};
    private final NbtCompound data;
    private final List<Location> places;
    private final Set<String> discovered;
    private int tab, scroll;
    private int left, top;
    private Location selected;
    private ButtonWidget travel;

    public JournalScreen(NbtCompound data) {
        super(Text.literal("Diário"));
        this.data = data;
        String ids = data.getString("discovered");
        discovered = ids.isEmpty() ? Set.of() : Set.of(ids.split(","));
        places = VerdenWorldMod.terrain().locations.stream()
                .filter(place -> FastTravelPolicy.allowed(discovered.contains(place.id), place.isCapital(), place.pending))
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
                tab = index;
                travel.visible = tab == 1;
            }).dimensions(left + 6 + i * 104, top + 6, 100, 20).build());
        }
        travel = addDrawableChild(ButtonWidget.builder(Text.literal("Viajar"), b -> {
            if (selected == null) return;
            ClientPlayNetworking.send(new VerdenJournalRequestPayload(selected.id));
            close();
        }).dimensions(left + W - 86, top + H - 26, 80, 20).build());
        travel.visible = tab == 1;
        travel.active = selected != null;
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
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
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
        else renderReputation(context);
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
        line(context, "ENCARGO", 106, 0xFFFFDFA2);
        line(context, data.contains("errand") ? data.getString("errand")
                : "Nenhum. Pergunte aos moradores se precisam de ajuda.", 120, 0xFFD7D3C8);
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
        NbtCompound reputation = data.getCompound("reputation");
        if (reputation.isEmpty()) {
            line(context, "Ninguém ouviu falar de você ainda.", 40, 0xFFD7D3C8);
            line(context, "Ajude os moradores para ficar conhecido numa região.", 54, 0xFF9A968C);
            return;
        }
        int y = 38;
        for (String region : reputation.getKeys().stream().sorted().limit(9).toList()) {
            int value = reputation.getInt(region);
            line(context, region, y, 0xFFF0EEE8);
            context.fill(left + 180, top + y + 1, left + W - 40, top + y + 7, 0xFF101914);
            context.fill(left + 180, top + y + 1, left + 180 + value, top + y + 7, 0xFFE3C78B);
            context.drawTextWithShadow(textRenderer, Text.literal(String.valueOf(value)),
                    left + W - 32, top + y, 0xFFFFDFA2);
            y += 18;
        }
    }

    @Override public boolean shouldPause() { return false; }
}
