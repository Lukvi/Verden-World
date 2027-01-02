package io.github.lukvi.verdenworld.client.gps;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.AtlasNavigationPolicy;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import io.github.lukvi.verdenworld.network.VerdenGpsTeleportPayload;
import io.github.lukvi.verdenworld.world.MapData;
import io.github.lukvi.verdenworld.world.MapRoads;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.world.World;
import org.lwjgl.glfw.GLFW;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Mapa GPS de Verden: arraste para andar, role para aproximar, clique para escolher um ponto ou
 * estabelecimento, teleporte-se ou marque para rastrear. Usa o mesmo terreno do mundo.
 */
public final class GpsScreen extends Screen {
    private static final int PANEL = 192, BAR = 62, ROW = 21, EDGE = 8;
    private static final double MIN_ZOOM = 0.25, MAX_ZOOM = 1024, POI_ZOOM = 5;
    /** Vista lembrada entre uma abertura e outra. */
    private static double viewX, viewZ, zoom = 2;
    private static boolean remembered;
    private static final EnumSet<MapData.Kind> HIDDEN = EnumSet.noneOf(MapData.Kind.class);

    private record Entry(String name, int x, int z, MapData.Kind kind, String note, int entity, GpsConfig.Mark mark) {
        Entry(String name, int x, int z, MapData.Kind kind, String note) {
            this(name, x, z, kind, note, -1, null);
        }
    }

    private static final String[] TABS = {"Lugares", "Gente", "Marcas", "Missões"};
    private static int tab;

    private final Screen parent;
    private final VerdenTerrain terrain = VerdenWorldMod.terrain();
    private TextFieldWidget search;
    private ButtonWidget teleport, track, mark, rename;
    /** A marca cujo nome está sendo digitado na caixa de busca. */
    private GpsConfig.Mark renaming;
    private Entry selected;
    private List<Entry> results = List.of();
    private double targetZoom = zoom, dragged;
    private int scroll, refresh;

    public GpsScreen(Screen parent) {
        super(Text.literal("Mapa de Verden"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        if (client.player != null && (!remembered
                || Math.hypot(client.player.getX() - viewX, client.player.getZ() - viewZ) > 2000)) centreOnPlayer();
        remembered = true;
        search = new TextFieldWidget(textRenderer, width - PANEL + 14, 15, PANEL - 28, 12, Text.literal("Buscar"));
        search.setDrawsBackground(false);
        search.setPlaceholder(Text.literal("Buscar lugar ou loja"));
        search.setChangedListener(text -> {
            scroll = 0;
            collect();
        });
        addDrawableChild(search);
        int y = height - BAR + 17, w = (mapWidth() - EDGE - 16) / 3;
        teleport = addDrawableChild(GpsUi.button(EDGE + 6, y, w, "Teleportar", b -> teleport()));
        track = addDrawableChild(GpsUi.button(EDGE + 8 + w, y, w, "Rastrear", b -> toggleTrack()));
        mark = addDrawableChild(GpsUi.button(EDGE + 10 + 2 * w, y, w, "Marcar", b -> toggleMark()));
        addDrawableChild(GpsUi.button(EDGE + 6, y + 20, w, "Onde estou", b -> centreOnPlayer()));
        addDrawableChild(GpsUi.button(EDGE + 8 + w, y + 20, w, "Missão", b -> showMission()));
        addDrawableChild(GpsUi.button(EDGE + 10 + 2 * w, y + 20, w, "Opções",
                b -> client.setScreen(new GpsOptionsScreen(this))));
        rename = addDrawableChild(GpsUi.button(mapWidth() - 108, mapHeight() - 26, 76, "Renomear", b -> startRename()));
        addDrawableChild(GpsUi.button(mapWidth() - 26, mapHeight() - 46, 20, "+", b -> zoomBy(0.5)));
        addDrawableChild(GpsUi.button(mapWidth() - 26, mapHeight() - 26, 20, "−", b -> zoomBy(2)));
        // As plantas das cidades são calculadas em segundo plano, para a busca achar tudo.
        CompletableFuture.runAsync(() -> MapData.towns(terrain).forEach(town -> MapData.pois(terrain, town)));
        CompletableFuture.runAsync(() -> MapRoads.lines(terrain));
        collect();
    }

    private void zoomBy(double factor) {
        targetZoom = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, targetZoom * factor));
    }

    private boolean inOverworld() {
        return client.player != null && client.world != null && client.world.getRegistryKey() == World.OVERWORLD;
    }

    private void centreOnPlayer() {
        if (client.player == null) return;
        viewX = client.player.getX();
        viewZ = client.player.getZ();
        targetZoom = zoom = Math.min(zoom, 2);
    }

    private void showMission() {
        if (client.player == null) return;
        GpsState.Target mission = GpsState.mission(client.player.getX(), client.player.getZ());
        if (mission == null) return;
        select(new Entry(mission.name(), mission.x(), mission.z(), null, "Objetivo atual"), true);
        GpsState.track(mission);
    }

    private void select(Entry entry, boolean centre) {
        selected = entry;
        if (!centre) return;
        viewX = entry.x();
        viewZ = entry.z();
        targetZoom = zoom = Math.min(zoom, 1.5);
    }

    private void teleport() {
        if (selected == null || !inOverworld()) return;
        ClientPlayNetworking.send(new VerdenGpsTeleportPayload(selected.x(), selected.z()));
        close();
    }

    private void toggleMark() {
        if (selected != null && selected.mark() != null) {
            GpsConfig.marks().remove(selected.mark());
            selected = null;
        } else if (selected != null) {
            String name = selected.name().startsWith("Ponto")
                    ? "Marca " + (GpsConfig.marks().size() + 1) : selected.name();
            GpsConfig.Mark saved = new GpsConfig.Mark(name, GpsConfig.dimension(), selected.x(), selected.z(), false);
            GpsConfig.marks().add(saved);
            selected = entry(saved);
            tab = 2;
        }
        GpsConfig.save();
        collect();
    }

    private void startRename() {
        if (selected == null || selected.mark() == null) return;
        renaming = selected.mark();
        search.setText(renaming.name);
        setFocused(search);
    }

    private void finishRename(boolean keep) {
        if (keep && !search.getText().isBlank()) {
            renaming.name = search.getText().trim();
            GpsConfig.save();
            selected = entry(renaming);
        }
        renaming = null;
        search.setText("");
        setFocused(null);
        collect();
    }

    private static Entry entry(GpsConfig.Mark mark) {
        return new Entry(mark.name, mark.x, mark.z, null, mark.death ? "Última morte" : "Marca salva", -1, mark);
    }

    private static Entry entry(GpsRadar.Blip blip) {
        return new Entry(blip.name(), blip.entity().getBlockX(), blip.entity().getBlockZ(), null, blip.type().label,
                blip.entity().getId(), null);
    }

    private void toggleTrack() {
        GpsState.Target now = GpsState.target();
        if (now != null && (selected == null || now.x() == selected.x() && now.z() == selected.z())) GpsState.stop();
        else if (selected != null)
            GpsState.track(new GpsState.Target(selected.name(), selected.x(), selected.z(),
                    selected.note().startsWith("Objetivo"), selected.entity()));
    }

    private static String plain(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(java.util.Locale.ROOT);
    }

    /** Lugares e estabelecimentos que passam no filtro, os mais próximos do centro da vista primeiro. */
    private void collect() {
        String query = search == null ? "" : plain(search.getText().trim());
        if (renaming != null) return;
        List<Entry> found = new ArrayList<>();
        if (tab == 1) {
            for (GpsRadar.Blip blip : GpsRadar.scan())
                if (query.isEmpty() || plain(blip.name() + " " + blip.type().label).contains(query))
                    found.add(entry(blip));
        } else if (tab == 2) {
            for (GpsConfig.Mark saved : GpsConfig.marksHere())
                if (query.isEmpty() || plain(saved.name).contains(query)) found.add(entry(saved));
        }
        if (tab == 3) for (var goal : io.github.lukvi.verdenworld.client.CompassHud.missions())
            if (query.isEmpty() || plain(goal.name()).contains(query))
                found.add(new Entry(goal.name(), goal.x(), goal.z(), null, "Objetivo"));
        if (tab == 0) for (Location place : terrain.locations) {
            if (!query.isEmpty() && !plain(place.name + " " + place.region).contains(query)) continue;
            if (query.isEmpty() && !place.isSettlement()) continue;
            found.add(new Entry(place.name, place.x, place.z, null, place.region));
        }
        if (tab == 0) for (String town : MapData.towns(terrain)) {
            Location at = terrain.byId.get(town);
            // Sem busca, só a cidade sob a vista entra na lista.
            if (query.isEmpty() && Math.hypot(at.x - viewX, at.z - viewZ) > 1500) continue;
            for (MapData.Poi poi : MapData.ready(terrain, town)) {
                if (HIDDEN.contains(poi.kind())) continue;
                if (!query.isEmpty() && !plain(poi.name() + " " + poi.kind().label + " " + at.name).contains(query))
                    continue;
                found.add(new Entry(poi.name(), poi.x(), poi.z(), poi.kind(), at.name));
            }
        }
        found.sort(Comparator.comparingDouble(e -> Math.hypot(e.x() - viewX, e.z() - viewZ)));
        results = found;
    }

    /** Bordas direita e de baixo da área do mapa. */
    private int mapWidth() { return width - PANEL - EDGE; }

    private int mapHeight() { return height - BAR - EDGE; }

    private double screenX(double x) { return EDGE + (mapWidth() - EDGE) / 2.0 + (x - viewX) / zoom; }

    private double screenZ(double z) { return EDGE + (mapHeight() - EDGE) / 2.0 + (z - viewZ) / zoom; }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) { }

    @Override
    public void tick() {
        // As plantas vão ficando prontas aos poucos.
        if (++refresh % 20 == 0) collect();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        zoom += (targetZoom - zoom) * Math.min(1, delta * 0.6);
        context.fillGradient(0, 0, width, height, 0xFF1C2629, 0xFF0E1316);
        int w = mapWidth() - EDGE, h = mapHeight() - EDGE;
        GpsTiles.draw(context, EDGE, EDGE, w, h, viewX, viewZ, zoom);
        if (GpsConfig.get().explored) GpsExplored.draw(context, EDGE, EDGE, w, h, viewX, viewZ, zoom);
        context.enableScissor(EDGE, EDGE, EDGE + w, EDGE + h);
        // Sombra suave nas bordas, para o mapa parecer encaixado na moldura.
        context.fillGradient(EDGE, EDGE, EDGE + w, EDGE + 18, 0x88000000, 0);
        context.fillGradient(EDGE, EDGE + h - 18, EDGE + w, EDGE + h, 0, 0x88000000);
        drawMarkers(context, mouseX, mouseY);
        context.disableScissor();
        GpsUi.frame(context, EDGE, EDGE, w, h);
        drawTitle(context);
        drawScale(context);
        drawPanel(context, mouseX, mouseY);
        drawBar(context);
        super.render(context, mouseX, mouseY, delta);
    }

    private void drawTitle(DrawContext context) {
        String title = "MAPA DE VERDEN";
        context.getMatrices().push();
        context.getMatrices().translate(0, 0, 310);
        GpsUi.panel(context, EDGE + 6, EDGE + 6, textRenderer.getWidth(title) + 28, 18);
        context.drawTextWithShadow(textRenderer, title, EDGE + 20, EDGE + 11, GpsUi.GOLD_LIGHT);
        context.getMatrices().pop();
    }

    /** Régua de distância e o norte. */
    private void drawScale(DrawContext context) {
        int[] steps = {10, 25, 50, 100, 250, 500, 1000, 2000, 5000, 10000, 25000, 50000};
        int blocks = steps[0];
        for (int step : steps) if (step / zoom <= 70) blocks = step;
        int w = (int) (blocks / zoom), x = EDGE + 8, y = mapHeight() - 14;
        context.getMatrices().push();
        context.getMatrices().translate(0, 0, 310);
        context.fill(x - 1, y - 1, x + w + 1, y + 4, GpsUi.INK);
        context.fill(x, y, x + w / 2, y + 3, GpsUi.GOLD_LIGHT);
        context.fill(x + w / 2, y, x + w, y + 3, GpsUi.TEXT);
        context.drawTextWithShadow(textRenderer, blocks < 1000 ? blocks + " m" : blocks / 1000 + " km",
                x, y - 11, GpsUi.TEXT);
        int nx = mapWidth() - 18, ny = EDGE + 18;
        GpsUi.panel(context, nx - 10, ny - 11, 20, 24);
        context.drawCenteredTextWithShadow(textRenderer, "▲", nx, ny - 8, 0xFFFF8A68);
        context.drawCenteredTextWithShadow(textRenderer, "N", nx, ny + 2, GpsUi.TEXT);
        context.getMatrices().pop();
    }

    private void drawMarkers(DrawContext context, int mouseX, int mouseY) {
        if (zoom <= 300) for (List<int[]> road : MapRoads.ready(terrain))
            GpsHud.polyline(context, road, screenX(0), screenZ(0), zoom, 0xB0402E18, 0xE0D9BE85, 2);
        if (GpsState.target() != null)
            GpsHud.line(context, GpsState.route(), screenX(0), screenZ(0), zoom);
        String hover = null;
        for (Location place : terrain.locations) {
            int x = (int) screenX(place.x), y = (int) screenZ(place.z);
            if (x < -60 || y < -20 || x > mapWidth() + 60 || y > mapHeight() + 20) continue;
            if (!place.isSettlement() && zoom > 200) continue;
            GpsUi.icon(context, place.isCapital() ? "capital" : "town", x, y,
                    place.isCapital() ? 16 : zoom > 60 ? 8 : 12);
            if (zoom < 8 ? place.isSettlement() : place.isCapital() || zoom < 120 && place.isSettlement())
                context.drawCenteredTextWithShadow(textRenderer, place.name, x, y - 13, 0xFFFFF3D0);
            if (Math.abs(mouseX - x) < 6 && Math.abs(mouseY - y) < 6) hover = place.name;
        }
        if (zoom <= POI_ZOOM) for (String town : MapData.towns(terrain)) {
            Location at = terrain.byId.get(town);
            if (Math.abs(at.x - viewX) > mapWidth() * zoom / 2 + MapData.EXT
                    || Math.abs(at.z - viewZ) > mapHeight() * zoom / 2 + MapData.EXT) continue;
            for (MapData.Poi poi : MapData.ready(terrain, town)) {
                int x = (int) screenX(poi.x()), y = (int) screenZ(poi.z());
                if (HIDDEN.contains(poi.kind()) || x < -8 || y < -8 || x > mapWidth() + 8 || y > mapHeight() + 8) continue;
                // De longe, um ponto colorido; de perto, o medalhão, que cresce sob o cursor.
                if (zoom > 2.5) {
                    context.fill(x - 3, y - 3, x + 4, y + 4, GpsUi.INK);
                    context.fill(x - 2, y - 2, x + 3, y + 3, MapData.color(poi.kind()));
                } else {
                    boolean over = Math.abs(mouseX - x) < 7 && Math.abs(mouseY - y) < 7;
                    GpsUi.icon(context, GpsUi.iconName(poi.kind()), x, y, over ? 20 : 14);
                }
                if (Math.abs(mouseX - x) < 7 && Math.abs(mouseY - y) < 7) hover = poi.name();
            }
        }
        context.getMatrices().push();
        context.getMatrices().translate(0, 0, 300);
        if (zoom <= 4 && inOverworld()) for (GpsRadar.Blip blip : GpsRadar.scan()) {
            int x = (int) screenX(blip.entity().getX()), y = (int) screenZ(blip.entity().getZ());
            GpsRadar.dot(context, x, y, blip.type(), 0);
            if (Math.abs(mouseX - x) < 5 && Math.abs(mouseY - y) < 5) hover = blip.name() + " · " + blip.type().label;
        }
        for (GpsConfig.Mark saved : GpsConfig.marksHere()) {
            int x = (int) screenX(saved.x), y = (int) screenZ(saved.z);
            GpsUi.icon(context, saved.death ? "death" : "flag", x, y, 14);
            if (zoom < 60) context.drawCenteredTextWithShadow(textRenderer, saved.name, x, y + 8, GpsUi.GOLD_LIGHT);
            if (Math.abs(mouseX - x) < 7 && Math.abs(mouseY - y) < 7) hover = saved.name;
        }
        for (var mission : io.github.lukvi.verdenworld.client.CompassHud.missions()) {
            int x = (int) screenX(mission.x()), y = (int) screenZ(mission.z()) - 22;
            // O objetivo pulsa para chamar o olho.
            GpsUi.icon(context, "mission", x, y, 16 + (int) (Math.sin(System.currentTimeMillis() / 180.0) * 2));
            if (Math.abs(mouseX - x) < 9 && Math.abs(mouseY - y) < 9) hover = mission.name();
        }
        if (selected != null) {
            int x = (int) screenX(selected.x()), y = (int) screenZ(selected.z());
            int r = 11 + (int) (System.currentTimeMillis() / 250 % 2);
            context.drawBorder(x - r, y - r, 2 * r + 1, 2 * r + 1, GpsUi.GOLD_LIGHT);
        }
        if (GpsState.target() != null)
            GpsUi.pin(context, (int) screenX(GpsState.target().x()), (int) screenZ(GpsState.target().z()));
        if (inOverworld()) GpsUi.arrow(context, screenX(client.player.getX()),
                screenZ(client.player.getZ()), client.player.getYaw());
        if (hover != null && mouseX < mapWidth() && mouseY < mapHeight())
            context.drawTooltip(textRenderer, Text.literal(hover), mouseX, mouseY);
        context.getMatrices().pop();
    }

    private int filterLeft() { return width - PANEL + 10; }

    private int tabTop() { return 36 + 2 * 22 + 8; }

    private int listTop() { return tabTop() + 17; }

    private int tabWidth() { return (PANEL - 24) / TABS.length; }

    private void drawPanel(DrawContext context, int mouseX, int mouseY) {
        int left = width - PANEL;
        GpsUi.panel(context, left + 4, 5, PANEL - 9, height - 11);
        // Caixa de busca.
        context.fill(left + 10, 10, width - 10, 29, GpsUi.INK);
        context.drawBorder(left + 10, 10, PANEL - 20, 19, search.isFocused() ? GpsUi.GOLD_LIGHT : GpsUi.GOLD_DARK);
        MapData.Kind[] kinds = MapData.Kind.values();
        String tip = null;
        for (int i = 0; i < kinds.length; i++) {
            // Filtros: cinco medalhões por fileira; apagado quer dizer escondido.
            int x = filterLeft() + i % 6 * 25, y = 36 + i / 6 * 22;
            boolean on = !HIDDEN.contains(kinds[i]);
            GpsUi.icon(context, GpsUi.iconName(kinds[i]), x + 9, y + 9, 16);
            if (!on) context.fill(x, y, x + 18, y + 18, 0xC0141B1F);
            else context.fill(x + 3, y + 19, x + 15, y + 20, MapData.color(kinds[i]));
            if (mouseX >= x && mouseX < x + 18 && mouseY >= y && mouseY < y + 18) tip = kinds[i].label;
        }
        for (int i = 0; i < TABS.length; i++) {
            int x = left + 12 + i * tabWidth();
            context.fill(x, tabTop() - 3, x + tabWidth() - 2, tabTop() + 11, i == tab ? 0xFF6E5230 : GpsUi.INK);
            context.drawCenteredTextWithShadow(textRenderer, TABS[i], x + tabWidth() / 2 - 1, tabTop(),
                    i == tab ? GpsUi.GOLD_LIGHT : GpsUi.MUTED);
        }
        context.fill(left + 12, listTop() - 4, width - 12, listTop() - 3, GpsUi.GOLD_DARK);
        int y = listTop();
        for (int i = scroll; i < results.size() && y + ROW <= height - 8; i++, y += ROW) {
            Entry entry = results.get(i);
            boolean hover = mouseX >= left && mouseY >= y && mouseY < y + ROW;
            if (hover || entry.equals(selected)) {
                context.fill(left + 8, y, width - 8, y + ROW - 1, 0x55C9A25A);
                context.fill(left + 8, y, left + 10, y + ROW - 1, GpsUi.GOLD_LIGHT);
            }
            String art = entry.kind() != null ? GpsUi.iconName(entry.kind())
                    : entry.mark() != null ? entry.mark().death ? "death" : "flag"
                    : entry.entity() >= 0 ? "person"
                    : entry.note().startsWith("Objetivo") ? "mission" : "town";
            GpsUi.icon(context, art, left + 20, y + 10, 16);
            context.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(entry.name(), PANEL - 42),
                    left + 31, y + 2, GpsUi.TEXT);
            context.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(entry.note() + distance(entry), PANEL - 42),
                    left + 31, y + 11, GpsUi.MUTED);
        }
        if (results.isEmpty())
            context.drawTextWithShadow(textRenderer, tab == 3 ? "Nenhuma missão em andamento." : "Nada encontrado.", left + 14, listTop(), GpsUi.MUTED);
        if (tip != null) context.drawTooltip(textRenderer, Text.literal(tip), mouseX, mouseY);
    }

    private String distance(Entry entry) {
        if (!inOverworld()) return "";
        double d = Math.hypot(entry.x() - client.player.getX(), entry.z() - client.player.getZ());
        return d < 1000 ? " · " + Math.round(d) + " m"
                : String.format(java.util.Locale.ROOT, " · %.1f km", d / 1000);
    }

    private void drawBar(DrawContext context) {
        int top = height - BAR - 2;
        GpsUi.panel(context, EDGE, top + 2, mapWidth() - EDGE, BAR - 5);
        String line = selected == null
                ? "Arraste, role para aproximar, clique num ponto. Botão direito marca."
                : selected.name() + "  ·  " + selected.note() + distance(selected)
                        + (inOverworld() ? " " + AtlasNavigationPolicy.direction(client.player.getX(),
                        client.player.getZ(), selected.x(), selected.z()) : "");
        context.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(line, mapWidth() - EDGE - 16),
                EDGE + 7, top + 8, selected == null ? GpsUi.MUTED : GpsUi.GOLD_LIGHT);
        teleport.active = selected != null && inOverworld();
        GpsState.Target now = GpsState.target();
        boolean same = now != null && (selected == null || now.x() == selected.x() && now.z() == selected.z());
        track.active = same || selected != null;
        track.setMessage(Text.literal(same ? "Parar" : "Rastrear"));
        boolean saved = selected != null && selected.mark() != null;
        mark.active = selected != null;
        mark.setMessage(Text.literal(saved ? "Apagar" : "Marcar"));
        rename.visible = saved;
    }

    /** O que está sob o cursor: um estabelecimento, um lugar ou o próprio ponto do chão. */
    private Entry at(double mouseX, double mouseY) {
        for (GpsConfig.Mark saved : GpsConfig.marksHere())
            if (Math.abs(mouseX - screenX(saved.x)) < 7 && Math.abs(mouseY - screenZ(saved.z)) < 7) return entry(saved);
        if (zoom <= 4 && inOverworld()) for (GpsRadar.Blip blip : GpsRadar.scan())
            if (Math.abs(mouseX - screenX(blip.entity().getX())) < 5
                    && Math.abs(mouseY - screenZ(blip.entity().getZ())) < 5) return entry(blip);
        if (zoom <= POI_ZOOM) for (String town : MapData.towns(terrain)) {
            Location place = terrain.byId.get(town);
            if (Math.abs(place.x - viewX) > mapWidth() * zoom / 2 + MapData.EXT) continue;
            for (MapData.Poi poi : MapData.ready(terrain, town))
                if (!HIDDEN.contains(poi.kind()) && Math.abs(mouseX - screenX(poi.x())) < 7
                        && Math.abs(mouseY - screenZ(poi.z())) < 7)
                    return new Entry(poi.name(), poi.x(), poi.z(), poi.kind(), place.name);
        }
        for (Location place : terrain.locations)
            if (Math.abs(mouseX - screenX(place.x)) < 7 && Math.abs(mouseY - screenZ(place.z)) < 7)
                return new Entry(place.name, place.x, place.z, null, place.region);
        int x = (int) Math.round(viewX + (mouseX - screenX(viewX)) * zoom);
        int z = (int) Math.round(viewZ + (mouseY - screenZ(viewZ)) * zoom);
        return new Entry("Ponto marcado", x, z, null, "X " + x + "  Z " + z);
    }

    private boolean onMap(double mouseX, double mouseY) {
        return mouseX >= EDGE && mouseY >= EDGE && mouseX < mapWidth() && mouseY < mapHeight();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) return true;
        setFocused(null);
        dragged = 0;
        if (onMap(mouseX, mouseY)) {
            if (button == 1) {
                select(at(mouseX, mouseY), false);
                GpsState.track(new GpsState.Target(selected.name(), selected.x(), selected.z(), false, selected.entity()));
            }
            return true;
        }
        int left = width - PANEL;
        if (mouseX < left) return false;
        MapData.Kind[] kinds = MapData.Kind.values();
        if (mouseY >= 36 && mouseY < 36 + 2 * 22) {
            int column = (int) (mouseX - filterLeft()) / 25;
            int i = (int) (mouseY - 36) / 22 * 6 + column;
            if (mouseX >= filterLeft() && column < 6 && i < kinds.length) {
                if (!HIDDEN.remove(kinds[i])) HIDDEN.add(kinds[i]);
                collect();
            }
        } else if (mouseY >= tabTop() - 3 && mouseY < tabTop() + 11) {
            int i = (int) (mouseX - left - 12) / tabWidth();
            if (i >= 0 && i < TABS.length) {
                tab = i;
                scroll = 0;
                collect();
            }
        } else if (mouseY >= listTop()) {
            int i = scroll + (int) (mouseY - listTop()) / ROW;
            if (i < results.size()) {
                select(results.get(i), true);
                // Na lista de missões, escolher já é rastrear.
                if (tab == 3) GpsState.track(new GpsState.Target(selected.name(), selected.x(), selected.z(), true, -1));
            }
        }
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        // Clique é soltar sem ter arrastado.
        if (button == 0 && dragged < 4 && onMap(mouseX, mouseY) && getFocused() == null)
            select(at(mouseX, mouseY), false);
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (button == 0 && onMap(mouseX, mouseY) && getFocused() == null) {
            dragged += Math.abs(deltaX) + Math.abs(deltaY);
            viewX -= deltaX * zoom;
            viewZ -= deltaY * zoom;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (!onMap(mouseX, mouseY)) {
            scroll = Math.max(0, Math.min(Math.max(0, results.size() - 3), scroll - (int) Math.signum(verticalAmount) * 3));
            return true;
        }
        double next = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, targetZoom * Math.pow(0.75, verticalAmount)));
        // O ponto sob o cursor fica parado enquanto se aproxima.
        viewX += (mouseX - screenX(viewX)) * (zoom - next);
        viewZ += (mouseY - screenZ(viewZ)) * (zoom - next);
        targetZoom = zoom = next;
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (renaming != null && (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER
                || keyCode == GLFW.GLFW_KEY_ESCAPE)) {
            finishRename(keyCode != GLFW.GLFW_KEY_ESCAPE);
            return true;
        }
        if (!search.isFocused()) {
            if (keyCode == GLFW.GLFW_KEY_M) { close(); return true; }
            if (keyCode == GLFW.GLFW_KEY_DELETE && selected != null && selected.mark() != null) {
                toggleMark();
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_T && selected != null) { teleport(); return true; }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() { return false; }
}
