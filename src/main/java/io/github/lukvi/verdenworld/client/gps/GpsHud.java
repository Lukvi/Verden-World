package io.github.lukvi.verdenworld.client.gps;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/** Minimapa no canto, como um radar, e a trilha dourada no chão até o destino. M abre o mapa. */
public final class GpsHud {
    private static final int SIDE = 92, LEFT = 8, TOP = 8;
    private static final double ZOOM = 2.0;
    private static boolean minimap = true;

    private GpsHud() { }

    public static void register() {
        KeyBinding open = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.verden_world.gps", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_M, "category.verden_world"));
        KeyBinding toggle = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.verden_world.minimap", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_U, "category.verden_world"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.wasPressed()) minimap = !minimap;
            boolean verden = inVerden(client);
            while (open.wasPressed()) if (verden && client.currentScreen == null) client.setScreen(new GpsScreen(null));
            if (!verden) return;
            GpsState.tick(client);
            if (client.world.getTime() % 8 == 0 && !client.isPaused()) trail(client);
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> GpsState.forget());
        HudRenderCallback.EVENT.register((context, tickCounter) -> render(context, tickCounter.getTickDelta(false)));
    }

    private static boolean inVerden(MinecraftClient client) {
        return client.player != null && client.world != null && client.world.getRegistryKey() == World.OVERWORLD;
    }

    /** Faíscas ao longo dos próximos passos da rota. */
    private static void trail(MinecraftClient client) {
        List<int[]> route = GpsState.route();
        if (GpsState.target() == null || route.size() < 2) return;
        double px = client.player.getX(), pz = client.player.getZ();
        int nearest = 0;
        for (int i = 1; i < route.size(); i++)
            if (Math.hypot(route.get(i)[0] - px, route.get(i)[1] - pz)
                    < Math.hypot(route.get(nearest)[0] - px, route.get(nearest)[1] - pz)) nearest = i;
        double x = px, z = pz, left = 24, carry = 2;
        for (int i = Math.min(nearest + 1, route.size() - 1); i < route.size() && left > 0; i++) {
            double dx = route.get(i)[0] + 0.5 - x, dz = route.get(i)[1] + 0.5 - z, length = Math.hypot(dx, dz);
            for (; carry < length && left > 0; carry += 2, left -= 2) {
                double ax = x + dx * carry / length, az = z + dz * carry / length;
                int y = client.world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                        (int) Math.floor(ax), (int) Math.floor(az));
                // Sob um teto a faísca fica junto dos pés, não no telhado.
                if (y > client.player.getY() + 4) y = client.player.getBlockY();
                client.world.addParticle(ParticleTypes.WAX_ON, ax, y + 0.25, az, 0, 0, 0);
            }
            carry -= length;
            x += dx;
            z += dz;
        }
    }

    private static void render(DrawContext context, float delta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!inVerden(client) || client.options.hudHidden || client.currentScreen != null
                || client.getDebugHud().shouldShowDebugHud()) return;
        double x = client.player.getX(), z = client.player.getZ();
        GpsState.Target target = GpsState.target();
        int below = TOP;
        if (minimap) {
            GpsTiles.draw(context, LEFT, TOP, SIDE, SIDE, x, z, ZOOM);
            context.enableScissor(LEFT, TOP, LEFT + SIDE, TOP + SIDE);
            double half = SIDE / 2.0;
            if (target != null) {
                line(context, GpsState.route(), LEFT + half - x / ZOOM, TOP + half - z / ZOOM, ZOOM);
                // Fora do radar, o destino fica preso na borda, apontando o rumo.
                int mx = (int) Math.max(LEFT + 4, Math.min(LEFT + SIDE - 4, LEFT + half + (target.x() - x) / ZOOM));
                int mz = (int) Math.max(TOP + 4, Math.min(TOP + SIDE - 4, TOP + half + (target.z() - z) / ZOOM));
                GpsUi.pin(context, mx, mz);
            }
            context.disableScissor();
            GpsUi.arrow(context, LEFT + SIDE / 2.0, TOP + SIDE / 2.0, client.player.getYaw(delta));
            GpsUi.frame(context, LEFT, TOP, SIDE, SIDE);
            context.drawCenteredTextWithShadow(client.textRenderer, "N", LEFT + SIDE / 2, TOP + 2, 0xFFFF9A7A);
            below = TOP + SIDE + 8;
        }
        if (target != null) {
            double d = Math.hypot(target.x() - x, target.z() - z);
            String far = d < 1000 ? Math.round(d) + " m"
                    : String.format(java.util.Locale.ROOT, "%.1f km", d / 1000);
            String name = client.textRenderer.trimToWidth(target.name(), 150);
            int w = Math.max(client.textRenderer.getWidth(name), client.textRenderer.getWidth(far)) + 26;
            GpsUi.panel(context, LEFT - 3, below - 2, Math.max(w, SIDE + 6), 24);
            GpsUi.icon(context, target.mission() ? "mission" : "pin", LEFT + 7, below + 10, 16);
            context.drawTextWithShadow(client.textRenderer, name, LEFT + 18, below + 2, GpsUi.GOLD_LIGHT);
            context.drawTextWithShadow(client.textRenderer, far, LEFT + 18, below + 12, GpsUi.TEXT);
        }
    }

    /** A rota como uma linha; {@code originX/Z} é onde cai o ponto zero do mundo na tela. */
    static void line(DrawContext context, List<int[]> route, double originX, double originZ, double blocksPerPixel) {
        for (int i = 1; i < route.size(); i++) {
            double ax = originX + route.get(i - 1)[0] / blocksPerPixel, az = originZ + route.get(i - 1)[1] / blocksPerPixel;
            double bx = originX + route.get(i)[0] / blocksPerPixel, bz = originZ + route.get(i)[1] / blocksPerPixel;
            double length = Math.hypot(bx - ax, bz - az);
            context.getMatrices().push();
            context.getMatrices().translate(ax, az, 0);
            context.getMatrices().multiply(RotationAxis.POSITIVE_Z.rotation((float) Math.atan2(bz - az, bx - ax)));
            context.fill(-1, -2, (int) Math.ceil(length) + 1, 3, 0xFF3A1244);
            context.fill(-1, -1, (int) Math.ceil(length) + 1, 2, GpsUi.ACCENT);
            context.getMatrices().pop();
        }
    }
}
