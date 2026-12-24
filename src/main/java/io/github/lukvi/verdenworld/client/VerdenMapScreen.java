package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.AtlasNavigationPolicy;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.world.World;
import org.lwjgl.glfw.GLFW;

/**
 * Atlas de visão geral derivado do mesmo VerdenTerrain usado pelo gerador.
 * A miniatura é amostrada uma vez por sessão e os marcadores usam as coordenadas oficiais.
 */
public final class VerdenMapScreen extends Screen {
    private static final int MAP_W = 320, MAP_H = 240;
    private static final int[] MAP_COLORS = new int[MAP_W * MAP_H];
    private static boolean mapReady;
    private final VerdenTerrain terrain;
    private final Screen parent;
    private final List<Location> locations;
    private final Set<String> discoveredLocationIds;
    private final boolean hasDiscoverySnapshot;
    private Location selected;
    private int scroll;
    private static boolean atlasGuideSeen;
    private boolean guideVisible;
    private int guidePage;
    private int mapX, mapY, scale, listX, listY, visibleRows;

    public VerdenMapScreen() {
        this(null, null);
    }

    public VerdenMapScreen(Screen parent) {
        this(parent, null);
    }

    /** O atlas aberto pelo painel recebe o registro pessoal de descobertas do servidor. */
    public VerdenMapScreen(Screen parent, Set<String> discoveredLocationIds) {
        super(Text.literal("Atlas de Verden"));
        this.parent = parent;
        this.hasDiscoverySnapshot = discoveredLocationIds != null;
        this.discoveredLocationIds = discoveredLocationIds == null
                ? Set.of() : Set.copyOf(discoveredLocationIds);
        terrain = VerdenWorldMod.terrain();
        locations = terrain.locations.stream().sorted(Comparator
                .comparing((Location l) -> !l.isCapital()).thenComparing(l -> l.name)).toList();
        selected = terrain.byId.get("flerin");
        prepareMap();
    }

    private static synchronized void prepareMap() {
        if (mapReady) return;
        VerdenTerrain t = VerdenWorldMod.terrain();
        Column c = new Column(), east = new Column(), south = new Column();
        for (int py = 0; py < MAP_H; py++) for (int px = 0; px < MAP_W; px++) {
            double rasterX = (px + 0.5) * t.width / MAP_W;
            double rasterY = (py + 0.5) * t.height / MAP_H;
            int worldX = (int) Math.round((rasterX - t.ox) * t.bpp);
            int worldZ = (int) Math.round((rasterY - t.oy) * t.bpp);
            t.sample(worldX, worldZ, c);
            t.sample(worldX + 500, worldZ, east);
            t.sample(worldX, worldZ + 500, south);
            double reliefLight = 0.90 + (c.surface - east.surface) * 0.009
                    + (c.surface - south.surface) * 0.005;
            reliefLight = Math.max(0.66, Math.min(1.24, reliefLight));
            MAP_COLORS[py * MAP_W + px] = shade(color(c), reliefLight);
        }
        mapReady = true;
    }

    /** Sombreamento topográfico direcional: encostas e vales ficam legíveis no atlas. */
    private static int shade(int argb, double factor) {
        int r = Math.min(255, (int)(((argb >> 16) & 255) * factor));
        int g = Math.min(255, (int)(((argb >> 8) & 255) * factor));
        int b = Math.min(255, (int)((argb & 255) * factor));
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private static int color(Column c) {
        if (c.sea) return 0xFF294B62;
        if (c.hasWater()) return 0xFF54899A;
        return switch (c.biomeClass) {
            case VerdenTerrain.PLAINS -> 0xFF9DAA70;
            case VerdenTerrain.MEADOW -> 0xFFB6BD7B;
            case VerdenTerrain.FOREST_BROTTUS -> 0xFF426B48;
            case VerdenTerrain.FOREST_MORKE -> 0xFF294D3C;
            case VerdenTerrain.FOREST_GRON -> 0xFF55764A;
            case VerdenTerrain.FOREST_KARTOFFEL -> 0xFF38634A;
            case VerdenTerrain.FOREST_VERLAAF -> 0xFF456B50;
            case VerdenTerrain.SWAMP -> 0xFF596B50;
            case VerdenTerrain.MANGROVE -> 0xFF426B5A;
            case VerdenTerrain.DESERT -> 0xFFD2B16F;
            case VerdenTerrain.BADLANDS -> 0xFFA96F50;
            case VerdenTerrain.SNOW_PLAINS -> 0xFFD9DFD9;
            case VerdenTerrain.SNOW_TAIGA -> 0xFF9DAFA5;
            case VerdenTerrain.MOUNTAIN -> 0xFF92999A;
            case VerdenTerrain.JUNGLE -> 0xFF376D45;
            case VerdenTerrain.SPARSE_JUNGLE -> 0xFF66834D;
            case VerdenTerrain.TAIGA -> 0xFF54715D;
            case VerdenTerrain.ICE_SPIKES -> 0xFFB9D5DB;
            default -> 0xFF7D896D;
        };
    }

    @Override
    protected void init() {
        guideVisible = !atlasGuideSeen;
        scale = Math.max(1, Math.min(3, Math.min((width - 190) / MAP_W, (height - 100) / MAP_H)));
        mapX = Math.max(12, (width - (MAP_W * scale + 170)) / 2);
        mapY = Math.max(38, (height - MAP_H * scale) / 2);
        listX = mapX + MAP_W * scale + 14;
        listY = mapY + 2;
        visibleRows = Math.max(1, Math.min(locations.size(), (height - listY - 58) / 12));
        scroll = Math.max(0, Math.min(scroll, locations.size() - visibleRows));
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) { }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xF0111915);
        context.fill(8, 7, width - 8, 32, 0xFF263A30);
        context.fill(8, 30, width - 8, 32, 0xFF8B7048);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("ATLAS DE VERDEN"),
                width / 2, 12, 0xFFFFDFA0);
        context.drawTextWithShadow(textRenderer, Text.literal("Norte ↑"), mapX, mapY - 15, 0xFFE8E0C8);
        context.drawTextWithShadow(textRenderer,
                Text.literal("◆ Você   ★ Capital   • Localidade"),
                mapX + 70, mapY - 15, 0xFFE8E0C8);
        context.fill(mapX - 5, mapY - 5, mapX + MAP_W * scale + 5, mapY + MAP_H * scale + 5, 0xFF101713);
        context.fill(mapX - 3, mapY - 3, mapX + MAP_W * scale + 3, mapY + MAP_H * scale + 3, 0xFF92764A);
        context.fill(mapX - 1, mapY - 1, mapX + MAP_W * scale + 1, mapY + MAP_H * scale + 1, 0xFF26372D);
        for (int py = 0; py < MAP_H; py++) for (int px = 0; px < MAP_W; px++) {
            int col = MAP_COLORS[py * MAP_W + px];
            int x = mapX + px * scale, y = mapY + py * scale;
            context.fill(x, y, x + scale, y + scale, col);
        }
        drawRivers(context);
        drawMarkers(context, mouseX, mouseY);
        drawPlayerMarker(context);
        context.fill(listX - 7, mapY - 5, width - 8, height - 12, 0xFF101713);
        context.fill(listX - 5, mapY - 3, width - 10, height - 14, 0xFF26352C);
        context.fill(listX - 5, mapY - 3, width - 10, mapY + 15, 0xFF354B3D);
        context.drawTextWithShadow(textRenderer, Text.literal("LOCALIDADES"), listX, listY - 15, 0xFFFFDFA0);
        for (int i = 0; i < visibleRows; i++) {
            int index = scroll + i;
            if (index >= locations.size()) break;
            Location loc = locations.get(index);
            int y = listY + i * 12;
            boolean active = loc == selected;
            boolean hovered = mouseX >= listX - 3 && mouseX < width - 10
                    && mouseY >= y - 1 && mouseY < y + 11;
            if (active || hovered) {
                context.fill(listX - 3, y - 1, width - 12, y + 11,
                        active ? 0xFF5B6848 : 0xFF394A3E);
                context.fill(listX - 3, y - 1, listX - 1, y + 11, active ? 0xFFE3BC78 : 0xFF71836D);
            }
            boolean discovered = discoveredLocationIds.contains(loc.id);
            int color = discovered ? 0xFFB9D99A : loc.isCapital() ? 0xFFFFD779 : 0xFFE4E0D2;
            String marker = discovered ? "✓ " : loc.isCapital() ? "★ " : "• ";
            context.drawTextWithShadow(textRenderer, Text.literal(marker + loc.name), listX, y, color);
        }
        int detailY = mapY + MAP_H * scale + 12;
        if (selected != null) {
            context.fill(mapX - 3, detailY - 5, mapX + MAP_W * scale + 3, detailY + 37, 0xFF1E2B24);
            context.fill(mapX - 3, detailY - 5, mapX + MAP_W * scale + 3, detailY - 4, 0xFF8B7048);
            String line = selected.name + "  ·  " + selected.region;
            context.drawTextWithShadow(textRenderer, Text.literal(textRenderer.trimToWidth(
                    line, MAP_W * scale - 12)), mapX + 5, detailY, 0xFFFFD98C);
            context.drawTextWithShadow(textRenderer,
                    Text.literal("X " + selected.x + "  Z " + selected.z + "  ·  " + selected.status),
                    mapX + 5, detailY + 12, 0xFFD7D3C8);
            String distance = selectedDistanceLabel();
            boolean discovered = discoveredLocationIds.contains(selected.id);
            String discovery = hasDiscoverySnapshot
                    ? Text.translatable(discovered ? "screen.verden_world.atlas.discovery_registered"
                            : "screen.verden_world.atlas.discovery_unknown").getString()
                    : "";
            String travelInfo = discovery.isEmpty() ? distance
                    : distance == null ? discovery : discovery + "  ·  " + distance;
            if (travelInfo != null) {
                context.drawTextWithShadow(textRenderer,
                        Text.literal(textRenderer.trimToWidth(travelInfo, MAP_W * scale - 12)),
                        mapX + 5, detailY + 24, discovered ? 0xFFB9D99A : 0xFFBFD9E5);
            }
        }
        context.drawTextWithShadow(textRenderer,
                Text.literal(textRenderer.trimToWidth("Clique numa localidade · ↑/↓ selecionar · PgUp/PgDn navegar · Esc voltar",
                        width - 24)), 12, height - 14, 0xFFB9B5AA);
        if (guideVisible) drawAtlasGuide(context);
        super.render(context, mouseX, mouseY, delta);
    }

    /** Marca a posição atual do jogador no mesmo referencial do terreno de Verden. */
    private void drawPlayerMarker(DrawContext context) {
        if (client == null || client.player == null || client.world == null
                || client.world.getRegistryKey() != World.OVERWORLD) return;
        AtlasNavigationPolicy.MapPoint point = AtlasNavigationPolicy.mapPoint(
                client.player.getX(), client.player.getZ(), terrain.ox, terrain.oy,
                terrain.bpp, terrain.width, terrain.height, MAP_W, MAP_H);
        if (point.x() <= 0 || point.x() >= MAP_W - 1 || point.y() <= 0 || point.y() >= MAP_H - 1) return;
        int px = mapX + point.x() * scale;
        int py = mapY + point.y() * scale;
        int unit = Math.max(1, scale);
        context.fill(px - 5 * unit, py - unit, px + 6 * unit, py + 2 * unit, 0xFF18201C);
        context.fill(px - unit, py - 5 * unit, px + 2 * unit, py + 6 * unit, 0xFF18201C);
        context.fill(px - 3 * unit, py - unit, px + 4 * unit, py + 2 * unit, 0xFFF2F0D9);
        context.fill(px - unit, py - 3 * unit, px + 2 * unit, py + 4 * unit, 0xFFF2F0D9);
        context.fill(px, py, px + unit, py + unit, 0xFF70D8E8);
    }

    /** Distância em linha reta e rumo aproximado; não promete uma rota caminhável. */
    private String selectedDistanceLabel() {
        if (client == null || client.player == null || client.world == null
                || client.world.getRegistryKey() != World.OVERWORLD || selected == null) return null;
        double distance = AtlasNavigationPolicy.distanceBlocks(
                client.player.getX(), client.player.getZ(), selected.x, selected.z);
        String bearing = AtlasNavigationPolicy.direction(
                client.player.getX(), client.player.getZ(), selected.x, selected.z);
        if (distance < 1000.0) return Math.round(distance) + " m em linha reta · " + bearing;
        String km = String.format(java.util.Locale.ROOT, "%.1f", distance / 1000.0).replace('.', ',');
        return km + " km em linha reta · " + bearing;
    }


    private void drawAtlasGuide(DrawContext context) {
        int boxWidth = Math.min(330, width - 28);
        int left = (width - boxWidth) / 2;
        int top = Math.max(42, height / 2 - 62);
        context.fill(left - 3, top - 3, left + boxWidth + 3, top + 91, 0xD9000000);
        context.fill(left, top, left + boxWidth, top + 88, 0xF01B2821);
        context.fill(left, top, left + boxWidth, top + 2, 0xFFE3BC78);
        String[] headings = {"SEU ATLAS", "COMO LER O MAPA", "DESCUBRA VERDEN"};
        String[][] lines = {
                {"Esta é a visão geral do mundo. Flerin é o seu ponto de partida.",
                 "O mapa usa o mesmo terreno do mundo gerado; não é um mapa inventado."},
                {"★ indica capitais; pontos menores indicam outras localidades.",
                 "Selecione um marcador ou nome para consultar região e coordenadas.",
                 "O símbolo azul mostra sua posição atual."},
                {"Localidades descobertas ficam destacadas em verde.",
                 "A distância é em linha reta, não uma promessa de estrada caminhável.",
                 "Explore no seu ritmo. O Atlas estará disponível sempre que precisar."}
        };
        context.drawCenteredTextWithShadow(textRenderer, Text.literal(headings[guidePage]),
                width / 2, top + 10, 0xFFFFDFA0);
        int lineY = top + 29;
        for (String line : lines[guidePage]) {
            context.drawCenteredTextWithShadow(textRenderer,
                    Text.literal(textRenderer.trimToWidth(line, boxWidth - 20)),
                    width / 2, lineY, 0xFFE8E0CF);
            lineY += 13;
        }
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal(guidePage == 2 ? "Enter: começar a explorar  ·  Esc: fechar guia"
                        : "Enter / Espaço: próximo  ·  Esc: fechar guia"),
                width / 2, top + 73, 0xFFE3BC78);
    }

    private void advanceAtlasGuide() {
        if (!guideVisible) return;
        if (guidePage < 2) guidePage++;
        else dismissAtlasGuide();
    }

    private void dismissAtlasGuide() {
        guideVisible = false;
        atlasGuideSeen = true;
    }

    private void selectLocation(int index) {
        if (locations.isEmpty()) return;
        int bounded = Math.max(0, Math.min(locations.size() - 1, index));
        selected = locations.get(bounded);
        if (bounded < scroll) scroll = bounded;
        else if (bounded >= scroll + visibleRows) scroll = bounded - visibleRows + 1;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (guideVisible) {
            if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_SPACE) { advanceAtlasGuide(); return true; }
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) { dismissAtlasGuide(); return true; }
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) return super.keyPressed(keyCode, scanCode, modifiers);
        int current = Math.max(0, locations.indexOf(selected));
        if (keyCode == GLFW.GLFW_KEY_UP) {
            selectLocation(current - 1);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_DOWN) {
            selectLocation(current + 1);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_PAGE_UP) {
            selectLocation(current - Math.max(1, visibleRows));
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_PAGE_DOWN) {
            selectLocation(current + Math.max(1, visibleRows));
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_HOME) {
            selectLocation(0);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_END) {
            selectLocation(locations.size() - 1);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    /** Cursos d'água cartografados desenhados por cima do relevo para não sumirem na miniatura. */
    private void drawRivers(DrawContext context) {
        for (VerdenTerrain.RiverInfo river : terrain.riverInfos()) {
            if (river.xs.length < 2) continue;
            int color = river.pending ? 0xFF8DB7C0 : 0xFFB8E7EF;
            for (int i = 0; i + 1 < river.xs.length; i++)
                drawMapLine(context, mapPixelX(river.xs[i]), mapPixelY(river.zs[i]),
                        mapPixelX(river.xs[i + 1]), mapPixelY(river.zs[i + 1]), color, river.pending ? 1 : 2);
        }
    }
    private int mapPixelX(double x) { return (int)Math.round((terrain.ox+x/terrain.bpp)/terrain.width*MAP_W); }
    private int mapPixelY(double z) { return (int)Math.round((terrain.oy+z/terrain.bpp)/terrain.height*MAP_H); }
    private void drawMapLine(DrawContext context,int x0,int y0,int x1,int y1,int color,int thickness) {
        int dx=Math.abs(x1-x0),sx=x0<x1?1:-1,dy=-Math.abs(y1-y0),sy=y0<y1?1:-1,error=dx+dy;
        while(true) {
            if(x0>=0&&x0<MAP_W&&y0>=0&&y0<MAP_H) {
                int left=mapX+x0*scale-(thickness-1)*scale/2,top=mapY+y0*scale-(thickness-1)*scale/2;
                context.fill(left,top,left+thickness*scale,top+thickness*scale,color);
            }
            if(x0==x1&&y0==y1)break;
            int twice=2*error;
            if(twice>=dy){error+=dy;x0+=sx;}
            if(twice<=dx){error+=dx;y0+=sy;}
        }
    }

    private void drawMarkers(DrawContext context, int mouseX, int mouseY) {
        Location hovered = null;
        int best = 36;
        for (Location loc : locations) {
            int px = mapX + (int) ((terrain.ox + loc.x / terrain.bpp) / terrain.width * MAP_W) * scale;
            int py = mapY + (int) ((terrain.oy + loc.z / terrain.bpp) / terrain.height * MAP_H) * scale;
            int size = loc.isCapital() ? Math.max(4, scale + 2) : Math.max(2, scale);
            boolean discovered = discoveredLocationIds.contains(loc.id);
            int color = discovered ? 0xFFB9D99A : loc.isCapital() ? 0xFFFFD36E : 0xFFF4E8C8;
            context.fill(px - size / 2, py - size / 2, px + size / 2 + 1, py + size / 2 + 1, 0xFF29251D);
            context.fill(px - size / 2 + 1, py - size / 2 + 1, px + size / 2, py + size / 2, color);
            int d = (int) ((mouseX - px) * (mouseX - px) + (mouseY - py) * (mouseY - py));
            if (d < best) { best = d; hovered = loc; }
        }
        if (hovered != null) {
            context.fill(mouseX + 7, mouseY + 5, mouseX + 7 + textRenderer.getWidth(hovered.name) + 8, mouseY + 19, 0xEE171717);
            context.drawTextWithShadow(textRenderer, Text.literal(hovered.name), mouseX + 11, mouseY + 8, 0xFFFFE7B0);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && mouseX >= listX - 3 && mouseX < width - 8) {
            int row = (int) ((mouseY - listY) / 12);
            int index = scroll + row;
            if (row >= 0 && row < visibleRows && index >= 0 && index < locations.size()) {
                selected = locations.get(index);
                return true;
            }
        }
        if (button == 0) {
            Location nearest = null;
            double best = 64;
            for (Location loc : locations) {
                double px = mapX + (terrain.ox + loc.x / terrain.bpp) / terrain.width * MAP_W * scale;
                double py = mapY + (terrain.oy + loc.z / terrain.bpp) / terrain.height * MAP_H * scale;
                double d = (mouseX - px) * (mouseX - px) + (mouseY - py) * (mouseY - py);
                if (d < best) { best = d; nearest = loc; }
            }
            if (nearest != null) { selected = nearest; return true; }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (mouseX >= listX - 5) {
            scroll = Math.max(0, Math.min(locations.size() - visibleRows, scroll - (int) Math.signum(verticalAmount) * 3));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override public void close() {
        if (parent != null && client != null) client.setScreen(parent);
        else super.close();
    }

    @Override public boolean shouldPause() { return false; }
}