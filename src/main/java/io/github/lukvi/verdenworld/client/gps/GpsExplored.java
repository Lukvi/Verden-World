package io.github.lukvi.verdenworld.client.gps;

import com.mojang.blaze3d.systems.RenderSystem;
import io.github.lukvi.verdenworld.core.ExploredMap;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.Identifier;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/** O histórico de exploração: guarda os blocos vistos e os desenha sobre o mapa grande. */
final class GpsExplored {
    static final double MAX_ZOOM = 8;
    private static final int SIDE = ExploredMap.SIDE, TEXTURES = 180;

    private record Shown(NativeImageBackedTexture texture, Identifier id, int[] version) { }

    private static final Map<Long, Shown> SHOWN = new LinkedHashMap<>(64, 0.75F, true);
    private static ExploredMap map;
    private static ClientWorld world;
    private static int far, near, ticks;

    private GpsExplored() { }

    /** Grava tudo e solta o mundo; chamado ao sair. */
    static void close() {
        if (map != null) map.close();
        map = null;
        world = null;
        for (Shown shown : SHOWN.values()) MinecraftClient.getInstance().getTextureManager().destroyTexture(shown.id());
        SHOWN.clear();
    }

    private static void open(MinecraftClient client) {
        if (client.world == world) return;
        close();
        world = client.world;
        String name = GpsConfig.worldKey();
        map = new ExploredMap(client.runDirectory.toPath().resolve("verden_world_mapa")
                .resolve(name.replaceAll("[^A-Za-z0-9_-]", "_") + "_" + Integer.toHexString(name.hashCode()))
                .resolve(GpsConfig.dimension().replaceAll("[^A-Za-z0-9_-]", "_")));
    }

    /** Anota alguns pedaços do mundo por vez: os vizinhos com frequência, os distantes aos poucos. */
    static void tick(MinecraftClient client) {
        open(client);
        // Em dimensões com teto, a vista de cima só mostraria o teto.
        if (world.getDimension().hasCeiling()) return;
        int cx = client.player.getBlockX() >> 4, cz = client.player.getBlockZ() >> 4;
        int radius = Math.min(12, client.options.getViewDistance().getValue()), side = radius * 2 + 1;
        for (int n = 0; n < 2; n++) {
            near = (near + 1) % 25;
            chunk(cx - 2 + near % 5, cz - 2 + near / 5);
        }
        for (int n = 0; n < 4; n++) {
            far = (far + 1) % (side * side);
            chunk(cx - radius + far % side, cz - radius + far / side);
        }
        if (++ticks % 600 == 0) map.save();
    }

    private static void chunk(int cx, int cz) {
        if (!world.getChunkManager().isChunkLoaded(cx, cz)) return;
        for (int z = cz << 4; z < (cz << 4) + 16; z++)
            for (int x = cx << 4; x < (cx << 4) + 16; x++) {
                int color = GpsLive.topColor(world, x, z), height = GpsLive.topHeight(world, x, z);
                int north = world.getChunkManager().isChunkLoaded(x >> 4, z - 1 >> 4)
                        ? GpsLive.topHeight(world, x, z - 1) : height;
                if (height != north) color = GpsLive.shade(color, height > north ? 1.16 : 0.8);
                map.set(x, z, color);
            }
    }

    /** A cor já vista, para o minimapa preencher o que o jogo não carregou. */
    static int peek(int x, int z) { return map == null ? 0 : map.peek(x, z); }

    static void draw(DrawContext context, int left, int top, int width, int height,
                     double centerX, double centerZ, double blocksPerPixel) {
        if (map == null || blocksPerPixel > MAX_ZOOM) return;
        double west = centerX - width / 2.0 * blocksPerPixel, north = centerZ - height / 2.0 * blocksPerPixel;
        int x0 = (int) Math.floor(west / SIDE), x1 = (int) Math.floor((west + width * blocksPerPixel) / SIDE);
        int z0 = (int) Math.floor(north / SIDE), z1 = (int) Math.floor((north + height * blocksPerPixel) / SIDE);
        // Lê do disco e envia à tela poucas regiões por quadro, para não engasgar.
        int budget = 3;
        context.enableScissor(left, top, left + width, top + height);
        RenderSystem.enableBlend();
        for (int rx = x0; rx <= x1; rx++) for (int rz = z0; rz <= z1; rz++) {
            if (!map.has(rx, rz)) continue;
            long key = (long) rx << 32 | rz & 0xFFFFFFFFL;
            Shown shown = SHOWN.get(key);
            boolean ready = map.isLoaded(rx, rz);
            if (!ready && shown == null && budget-- <= 0) continue;
            ExploredMap.Region region = ready || shown == null ? map.region(rx, rz, false) : null;
            if (region != null && (shown == null || shown.version()[0] != region.version)) {
                if (shown == null) {
                    var texture = new NativeImageBackedTexture(new NativeImage(SIDE, SIDE, true));
                    shown = new Shown(texture, MinecraftClient.getInstance().getTextureManager()
                            .registerDynamicTexture("verden_gps_visto", texture), new int[]{-1});
                    SHOWN.put(key, shown);
                }
                NativeImage image = shown.texture().getImage();
                for (int i = 0; i < SIDE * SIDE; i++) {
                    int argb = region.colors[i];
                    image.setColor(i % SIDE, i / SIDE, argb & 0xFF00FF00 | argb >> 16 & 255 | (argb & 255) << 16);
                }
                shown.texture().upload();
                shown.version()[0] = region.version;
            }
            if (shown == null) continue;
            float scale = (float) (1 / blocksPerPixel);
            context.getMatrices().push();
            context.getMatrices().translate(left + (rx * (double) SIDE - west) / blocksPerPixel,
                    top + (rz * (double) SIDE - north) / blocksPerPixel, 0);
            context.getMatrices().scale(scale, scale, 1);
            context.drawTexture(shown.id(), 0, 0, SIDE, SIDE, 0, 0, SIDE, SIDE, SIDE, SIDE);
            context.getMatrices().pop();
        }
        RenderSystem.disableBlend();
        context.disableScissor();
        for (Iterator<Shown> old = SHOWN.values().iterator(); SHOWN.size() > TEXTURES && old.hasNext(); ) {
            MinecraftClient.getInstance().getTextureManager().destroyTexture(old.next().id());
            old.remove();
        }
    }
}
