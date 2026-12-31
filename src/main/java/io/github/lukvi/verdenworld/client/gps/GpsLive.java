package io.github.lukvi.verdenworld.client.gps;

import com.mojang.blaze3d.systems.RenderSystem;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Column;
import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

import java.util.Arrays;

/**
 * A imagem do minimapa, feita dos blocos de verdade em volta do jogador (construções incluídas).
 * Dentro de prédios e cavernas mostra a planta do andar em que se está.
 */
final class GpsLive {
    private static final int GRID = 512, MASK = GRID - 1, BUDGET = 3500, GENERATED = 700;
    private static final int VOID = 0xFF14191C;
    private static final long[] TAGS = new long[GRID * GRID];
    private static final int[] COLORS = new int[GRID * GRID];
    private static final short[] HEIGHTS = new short[GRID * GRID];
    private static final Column COLUMN = new Column();
    private static final BlockPos.Mutable POS = new BlockPos.Mutable();
    private static ClientWorld world;
    private static NativeImageBackedTexture texture;
    private static Identifier id;
    private static int step = 1, cursor;
    private static boolean indoors;
    private static int floor;

    private GpsLive() { }

    static boolean indoors() { return indoors; }

    static void forget() {
        Arrays.fill(TAGS, 0);
        world = null;
        cursor = 0;
    }

    /** Lê mais um pedaço da vizinhança; {@code reach} é o raio em blocos que precisa estar pronto. */
    static void scan(MinecraftClient client, double blocksPerPixel, double reach) {
        ClientWorld now = client.world;
        int px = client.player.getBlockX(), py = client.player.getBlockY(), pz = client.player.getBlockZ();
        boolean roofed = now.getDimension().hasCeiling()
                || now.getTopY(Heightmap.Type.MOTION_BLOCKING, px, pz) > py + 3
                && now.getLightLevel(LightType.SKY, POS.set(px, py + 1, pz)) < 12;
        int wanted = Math.max(1, (int) Math.round(blocksPerPixel));
        if (now != world || roofed != indoors || wanted != step || roofed && Math.abs(py - floor) > 2) {
            forget();
            world = now;
            indoors = roofed;
            step = wanted;
            floor = py;
        }
        int side = Math.min(GRID, (int) Math.ceil(reach * 2 / step) + 4);
        int x0 = Math.floorDiv(px, step) - side / 2, z0 = Math.floorDiv(pz, step) - side / 2;
        int generated = 0, total = side * side;
        for (int n = 0; n < Math.min(BUDGET, total); n++) {
            cursor = (cursor + 1) % total;
            int cx = x0 + cursor % side, cz = z0 + cursor / side;
            int slot = (cx & MASK) + (cz & MASK) * GRID;
            int x = cx * step + step / 2, z = cz * step + step / 2;
            if (now.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) {
                if (indoors) storey(now, x, z, slot);
                else surface(now, x, z, slot);
            } else if (TAGS[slot] == tag(cx, cz)) {
                continue;
            } else if (!indoors && GpsExplored.peek(x, z) != 0) {
                // Já esteve aqui: usa o que ficou guardado, com as construções.
                COLORS[slot] = GpsExplored.peek(x, z);
                HEIGHTS[slot] = 0;
            } else if (now.getRegistryKey() == World.OVERWORLD && !indoors && generated++ < GENERATED) {
                // Longe demais para o jogo ter carregado: usa o terreno do gerador.
                VerdenWorldMod.terrain().sample(x, z, COLUMN);
                COLORS[slot] = COLUMN.sea || COLUMN.hasWater() ? 0xFF33566E : 0xFF5F6E4E;
                HEIGHTS[slot] = (short) COLUMN.surface;
            } else {
                continue;
            }
            TAGS[slot] = tag(cx, cz);
        }
    }

    private static long tag(int cx, int cz) { return (long) cx << 32 ^ cz & 0xFFFFFFFFL ^ 0x5A00000000000000L; }

    private static void surface(ClientWorld now, int x, int z, int slot) {
        COLORS[slot] = topColor(now, x, z);
        HEIGHTS[slot] = (short) topHeight(now, x, z);
    }

    static int topHeight(ClientWorld now, int x, int z) {
        int y = now.getTopY(Heightmap.Type.WORLD_SURFACE, x, z) - 1;
        // Blocos invisíveis no alto (luz, barreira) não contam como relevo.
        for (int i = 0; i < 6 && now.getBlockState(POS.set(x, y, z)).getMapColor(now, POS) == MapColor.CLEAR; i++) y--;
        return y;
    }

    /** A cor do bloco mais alto visível na coluna. */
    static int topColor(ClientWorld now, int x, int z) {
        int y = topHeight(now, x, z);
        MapColor color = MapColor.CLEAR;
        BlockState state = null;
        for (int i = 0; i < 6 && color == MapColor.CLEAR; i++) {
            state = now.getBlockState(POS.set(x, y - i, z));
            color = state.getMapColor(now, POS);
        }
        return color == MapColor.CLEAR ? VOID
                : !state.getFluidState().isEmpty() && color == MapColor.WATER_BLUE ? 0xFF3F74B0 : 0xFF000000 | color.color;
    }

    private static void storey(ClientWorld now, int x, int z, int slot) {
        HEIGHTS[slot] = (short) floor;
        BlockState head = now.getBlockState(POS.set(x, floor + 1, z));
        if (head.blocksMovement()) {
            COLORS[slot] = 0xFFB9B2A0;
            return;
        }
        for (int y = floor; y >= floor - 5; y--) {
            BlockState state = now.getBlockState(POS.set(x, y, z));
            if (state.isAir()) continue;
            MapColor color = state.getMapColor(now, POS);
            if (color == MapColor.CLEAR) continue;
            COLORS[slot] = shade(0xFF000000 | color.color, y < floor - 1 ? 0.45 : 0.72);
            return;
        }
        COLORS[slot] = VOID;
    }

    static int shade(int argb, double f) {
        return 0xFF000000 | Math.min(255, (int) ((argb >> 16 & 255) * f)) << 16
                | Math.min(255, (int) ((argb >> 8 & 255) * f)) << 8 | Math.min(255, (int) ((argb & 255) * f));
    }

    private static int colorAt(double x, double z) {
        int cx = Math.floorDiv((int) Math.floor(x), step), cz = Math.floorDiv((int) Math.floor(z), step);
        int slot = (cx & MASK) + (cz & MASK) * GRID;
        if (TAGS[slot] != tag(cx, cz)) return VOID;
        int north = (cx & MASK) + (cz - 1 & MASK) * GRID;
        if (indoors || TAGS[north] != tag(cx, cz - 1)) return COLORS[slot];
        int slope = Integer.signum(HEIGHTS[slot] - HEIGHTS[north]);
        return slope == 0 ? COLORS[slot] : shade(COLORS[slot], slope > 0 ? 1.16 : 0.8);
    }

    /** De onde a imagem na tela foi tirada; o que se desenha por cima usa o mesmo ponto de vista. */
    record Pose(double x, double z, double blocksPerPixel, float yaw) { }

    private static Pose built;
    private static boolean builtRound;
    private static long builtAt;

    /**
     * Desenha o mapa girado para o rumo {@code yaw}, redondo ou quadrado, já com a moldura.
     * O alto da tela é a frente do jogador.
     */
    static Pose draw(DrawContext context, int left, int top, int size, double x, double z, double blocksPerPixel,
                     float yaw, boolean round) {
        int dense = size * 2;
        boolean fresh = texture == null || texture.getImage().getWidth() != dense;
        if (fresh) {
            if (id != null) MinecraftClient.getInstance().getTextureManager().destroyTexture(id);
            texture = new NativeImageBackedTexture(new NativeImage(dense, dense, false));
            id = MinecraftClient.getInstance().getTextureManager().registerDynamicTexture("verden_gps_radar", texture);
        }
        // Refazer a imagem custa: no máximo 30 vezes por segundo, e parado só de vez em quando.
        long now = System.currentTimeMillis(), age = now - builtAt;
        boolean changed = built == null || builtRound != round || Math.hypot(x - built.x, z - built.z) > blocksPerPixel / 4
                || Math.abs(yaw - built.yaw) > 0.5F || Math.abs(blocksPerPixel - built.blocksPerPixel) > 0.01;
        if (fresh || age >= 250 || changed && age >= 33) {
            built = new Pose(x, z, blocksPerPixel, yaw);
            builtRound = round;
            builtAt = now;
            paint(dense, round);
        }
        RenderSystem.enableBlend();
        context.drawTexture(id, left, top, size, size, 0, 0, dense, dense, dense, dense);
        RenderSystem.disableBlend();
        return built;
    }

    private static void paint(int dense, boolean round) {
        double x = built.x, z = built.z, blocksPerPixel = built.blocksPerPixel;
        float yaw = built.yaw;
        NativeImage image = texture.getImage();
        double rad = Math.toRadians(yaw), sin = Math.sin(rad), cos = Math.cos(rad);
        double half = dense / 2.0, per = blocksPerPixel / 2;
        for (int py = 0; py < dense; py++) for (int px = 0; px < dense; px++) {
            double sx = px + 0.5 - half, sy = py + 0.5 - half;
            double edge = round ? half - Math.sqrt(sx * sx + sy * sy) : half - Math.max(Math.abs(sx), Math.abs(sy));
            int argb;
            if (edge < 0) argb = 0;
            else if (edge < 2) argb = GpsUi.INK;
            else if (edge < 5) argb = sy < 0 ? GpsUi.GOLD_LIGHT : GpsUi.GOLD;
            else if (edge < 6.5) argb = GpsUi.GOLD_DARK;
            else {
                // Direita da tela = direita do jogador; alto = para onde ele olha.
                double wx = x + (-cos * sx + sin * sy) * per, wz = z + (-sin * sx - cos * sy) * per;
                argb = colorAt(wx, wz);
                if (edge < 20) argb = shade(argb, 0.55 + 0.45 * (edge - 6.5) / 13.5);
            }
            image.setColor(px, py, argb & 0xFF00FF00 | argb >> 16 & 255 | (argb & 255) << 16);
        }
        texture.upload();
    }
}
