package io.github.lukvi.verdenworld.client.gps;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import io.github.lukvi.verdenworld.world.MapData;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Semaphore;

/**
 * O desenho do mapa em quadrados de 128 pontos, calculados fora da tela de jogo para nada travar.
 * No nível {@code n} cada ponto vale 2^n blocos.
 */
final class GpsTiles {
    static final int SIZE = 128, MAX_LEVEL = 11;
    private static final int CAPACITY = 384, CITY_LEVEL = 3;

    private record Key(int level, int x, int z) { }

    private record Done(Key key, NativeImage image) { }

    private static final Map<Key, Identifier> READY = new LinkedHashMap<>(64, 0.75F, true);
    private static final Set<Key> PENDING = new HashSet<>();
    private static final ConcurrentLinkedDeque<Key> WANTED = new ConcurrentLinkedDeque<>();
    private static final ConcurrentLinkedQueue<Done> FINISHED = new ConcurrentLinkedQueue<>();
    private static final Semaphore WORK = new Semaphore(0);
    private static boolean started;

    private GpsTiles() { }

    /** Desenha a área visível; enquanto um quadrado não chega, mostra o pedaço de um mais distante. */
    static void draw(DrawContext context, int left, int top, int width, int height,
                     double centerX, double centerZ, double blocksPerPixel) {
        upload();
        int level = Math.max(0, Math.min(MAX_LEVEL, (int) Math.floor(Math.log(blocksPerPixel) / Math.log(2) + 0.25)));
        double span = SIZE * (double) (1 << level);
        double west = centerX - width / 2.0 * blocksPerPixel, north = centerZ - height / 2.0 * blocksPerPixel;
        int x0 = (int) Math.floor(west / span), x1 = (int) Math.floor((west + width * blocksPerPixel) / span);
        int z0 = (int) Math.floor(north / span), z1 = (int) Math.floor((north + height * blocksPerPixel) / span);
        context.enableScissor(left, top, left + width, top + height);
        context.fill(left, top, left + width, top + height, 0xFF1F2D38);
        for (int tx = x0; tx <= x1; tx++) for (int tz = z0; tz <= z1; tz++) {
            double sx = left + (tx * span - west) / blocksPerPixel, sz = top + (tz * span - north) / blocksPerPixel;
            float scale = (float) (span / blocksPerPixel / SIZE);
            for (int up = 0; level + up <= MAX_LEVEL && up < 6; up++) {
                Key key = new Key(level + up, tx >> up, tz >> up);
                Identifier texture = READY.get(key);
                if (texture == null) {
                    if (up == 0) request(key);
                    continue;
                }
                int part = SIZE >> up, mask = (1 << up) - 1;
                context.getMatrices().push();
                context.getMatrices().translate(sx, sz, 0);
                context.getMatrices().scale(scale, scale, 1);
                context.drawTexture(texture, 0, 0, SIZE, SIZE, (tx & mask) * part, (tz & mask) * part,
                        part, part, SIZE, SIZE);
                context.getMatrices().pop();
                break;
            }
        }
        context.disableScissor();
    }

    private static void request(Key key) {
        if (!PENDING.add(key)) return;
        WANTED.addFirst(key);
        WORK.release();
        if (started) return;
        started = true;
        Thread worker = new Thread(GpsTiles::paint, "verden-gps");
        worker.setDaemon(true);
        worker.setPriority(Thread.MIN_PRIORITY + 1);
        worker.start();
    }

    private static void paint() {
        while (true) {
            try { WORK.acquire(); } catch (InterruptedException e) { return; }
            Key key = WANTED.pollFirst();
            if (key == null) continue;
            try {
                FINISHED.add(new Done(key, render(key)));
            } catch (RuntimeException e) {
                VerdenWorldMod.LOG.warn("Falha ao desenhar o mapa em {}", key, e);
            }
        }
    }

    private static void upload() {
        for (Done done; (done = FINISHED.poll()) != null; ) {
            Identifier id = MinecraftClient.getInstance().getTextureManager()
                    .registerDynamicTexture("verden_gps", new NativeImageBackedTexture(done.image()));
            READY.put(done.key(), id);
            PENDING.remove(done.key());
        }
        for (Iterator<Identifier> old = READY.values().iterator(); READY.size() > CAPACITY && old.hasNext(); ) {
            MinecraftClient.getInstance().getTextureManager().destroyTexture(old.next());
            old.remove();
        }
    }

    private static NativeImage render(Key key) {
        VerdenTerrain terrain = VerdenWorldMod.terrain();
        int step = 1 << key.level();
        int originX = key.x() * SIZE * step, originZ = key.z() * SIZE * step, span = SIZE * step;
        List<String> towns = key.level() > CITY_LEVEL ? List.of() : MapData.towns(terrain).stream().filter(id -> {
            var at = terrain.byId.get(id);
            return at.x + MapData.EXT >= originX && at.x - MapData.EXT <= originX + span
                    && at.z + MapData.EXT >= originZ && at.z - MapData.EXT <= originZ + span;
        }).toList();
        // Uma linha e uma coluna a mais servem ao sombreado do relevo.
        int[] heights = new int[(SIZE + 1) * (SIZE + 1)], colors = new int[SIZE * SIZE];
        Column c = new Column();
        for (int pz = 0; pz <= SIZE; pz++) for (int px = 0; px <= SIZE; px++) {
            terrain.sample(originX + (px - 1) * step + step / 2, originZ + (pz - 1) * step + step / 2, c);
            heights[pz * (SIZE + 1) + px] = c.sea || c.hasWater() ? c.water : c.surface;
            if (px > 0 && pz > 0) colors[(pz - 1) * SIZE + px - 1] = color(c);
        }
        NativeImage image = new NativeImage(SIZE, SIZE, false);
        for (int pz = 0; pz < SIZE; pz++) for (int px = 0; px < SIZE; px++) {
            int here = heights[(pz + 1) * (SIZE + 1) + px + 1];
            double slope = (here - heights[pz * (SIZE + 1) + px]) / (double) step;
            int argb = shade(colors[pz * SIZE + px], Math.max(0.7, Math.min(1.22, 1 + slope * 0.22)));
            for (String town : towns) {
                int city = MapData.cityColor(terrain, town, originX + px * step + step / 2,
                        originZ + pz * step + step / 2);
                if (city != 0) argb = city;
            }
            // A imagem guarda as cores na ordem ABGR.
            image.setColor(px, pz, argb & 0xFF00FF00 | argb >> 16 & 255 | (argb & 255) << 16);
        }
        return image;
    }

    private static int shade(int argb, double f) {
        return 0xFF000000 | Math.min(255, (int) ((argb >> 16 & 255) * f)) << 16
                | Math.min(255, (int) ((argb >> 8 & 255) * f)) << 8 | Math.min(255, (int) ((argb & 255) * f));
    }

    private static int color(Column c) {
        if (c.sea) return 0xFF2F5670;
        if (c.hasWater()) return 0xFF4F8CAB;
        return switch (c.biomeClass) {
            case VerdenTerrain.PLAINS -> 0xFF8FA363;
            case VerdenTerrain.MEADOW -> 0xFFA7B572;
            case VerdenTerrain.FOREST_BROTTUS, VerdenTerrain.FOREST_GRON, VerdenTerrain.FOREST_KARTOFFEL,
                 VerdenTerrain.FOREST_VERLAAF, VerdenTerrain.TAIGA -> 0xFF4A7048;
            case VerdenTerrain.FOREST_MORKE, VerdenTerrain.JUNGLE -> 0xFF33573B;
            case VerdenTerrain.SPARSE_JUNGLE -> 0xFF66834D;
            case VerdenTerrain.SWAMP, VerdenTerrain.MANGROVE -> 0xFF556B50;
            case VerdenTerrain.DESERT -> 0xFFCDAE70;
            case VerdenTerrain.BADLANDS -> 0xFFA96F50;
            case VerdenTerrain.SNOW_PLAINS, VerdenTerrain.SNOW_TAIGA, VerdenTerrain.ICE_SPIKES -> 0xFFD6E0E0;
            case VerdenTerrain.MOUNTAIN -> 0xFF8F9496;
            default -> 0xFF7D896D;
        };
    }
}
