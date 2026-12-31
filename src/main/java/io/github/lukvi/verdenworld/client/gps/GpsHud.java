package io.github.lukvi.verdenworld.client.gps;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.text.Text;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import org.lwjgl.glfw.GLFW;

import java.util.List;
import java.util.Locale;

/**
 * Minimapa de canto no estilo GTA: gira com a câmera, mostra quem está por perto, a rota e as marcas.
 * M abre o mapa, U muda o modo, I muda o alcance e K marca o ponto para onde se olha.
 */
public final class GpsHud {
    private static final int MARGIN = 8;
    private static double zoom = 1.2, shown = 1;
    private static int active;
    /** Altura ocupada no canto inferior esquerdo, para o chat subir. */
    private static int chatLift;
    private static boolean wasDead;

    private GpsHud() { }

    public static int chatLift() { return chatLift; }

    public static void register() {
        KeyBinding open = key("key.verden_world.gps", GLFW.GLFW_KEY_M);
        KeyBinding mode = key("key.verden_world.minimap", GLFW.GLFW_KEY_U);
        KeyBinding range = key("key.verden_world.minimap_zoom", GLFW.GLFW_KEY_I);
        KeyBinding mark = key("key.verden_world.quick_mark", GLFW.GLFW_KEY_K);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            GpsConfig config = GpsConfig.get();
            while (mode.wasPressed()) {
                config.mode = (config.mode + 1) % GpsConfig.MODES.length;
                say(client, "Minimapa: " + GpsConfig.MODES[config.mode]);
                GpsConfig.save();
            }
            while (range.wasPressed()) {
                config.zoom = (config.zoom + 1) % GpsConfig.ZOOMS.length;
                say(client, "Alcance do minimapa: " + Math.round(GpsConfig.ZOOMS[config.zoom] * GpsConfig.PIXELS[config.size] / 2) + " m");
                GpsConfig.save();
            }
            boolean verden = inVerden(client);
            while (open.wasPressed()) if (verden && client.currentScreen == null) client.setScreen(new GpsScreen(null));
            while (mark.wasPressed()) if (verden) quickMark(client);
            if (client.player == null || client.world == null) return;
            death(client);
            GpsExplored.tick(client);
            if (config.mode != 2) {
                double wanted = GpsConfig.ZOOMS[config.zoom];
                Vec3d speed = client.player.getRootVehicle().getVelocity();
                // Em movimento rápido o mapa se afasta, como num carro do GTA.
                if (config.speedZoom && (client.player.hasVehicle() || speed.horizontalLength() > 0.35)) wanted *= 1.8;
                zoom += (wanted - zoom) * 0.15;
                double reach = GpsConfig.PIXELS[config.size] * zoom * (config.round ? 0.5 : 0.71);
                GpsLive.scan(client, zoom, reach);
                if (client.player.getVelocity().horizontalLengthSquared() > 0.002 || client.player.hurtTime > 0
                        || GpsState.target() != null || client.player.hasVehicle()) active = 100;
                else if (active > 0) active--;
            }
            if (!verden) return;
            GpsState.tick(client);
            if (config.trail && client.world.getTime() % 8 == 0 && !client.isPaused()) trail(client);
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(() -> {
            GpsExplored.close();
            GpsState.forget();
            GpsLive.forget();
            chatLift = 0;
        }));
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> GpsExplored.close());
        HudRenderCallback.EVENT.register((context, tickCounter) -> render(context, tickCounter.getTickDelta(false)));
    }

    private static KeyBinding key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyBinding(name, InputUtil.Type.KEYSYM, code, "category.verden_world"));
    }

    private static void say(MinecraftClient client, String text) {
        if (client.player != null) client.player.sendMessage(Text.literal(text), true);
    }

    private static boolean inVerden(MinecraftClient client) {
        return client.player != null && client.world != null && client.world.getRegistryKey() == World.OVERWORLD;
    }

    /** Marca na hora o ponto para onde se olha; de novo no mesmo lugar, desmarca. */
    private static void quickMark(MinecraftClient client) {
        Vec3d at = client.player.raycast(256, 1, false).getPos();
        int x = (int) Math.floor(at.x), z = (int) Math.floor(at.z);
        GpsState.Target now = GpsState.target();
        if (now != null && Math.hypot(now.x() - x, now.z() - z) < 12) {
            GpsState.stop();
            say(client, "Marca removida");
            return;
        }
        if (Math.hypot(client.player.getX() - x, client.player.getZ() - z) < 8) {
            say(client, "Olhe mais longe para marcar um ponto");
            return;
        }
        GpsState.track(new GpsState.Target("Ponto marcado", x, z, false));
        say(client, "Ponto marcado");
    }

    private static void death(MinecraftClient client) {
        boolean dead = client.player.isDead();
        if (dead && !wasDead) {
            GpsConfig.marks().removeIf(m -> m.death);
            GpsConfig.marks().add(new GpsConfig.Mark("Onde você morreu", GpsConfig.dimension(),
                    client.player.getBlockX(), client.player.getBlockZ(), true));
            GpsConfig.save();
        }
        wasDead = dead;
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

    /** Onde um ponto do mundo cai no radar, a partir do centro dele. */
    private record View(double x, double z, double blocksPerPixel, double sin, double cos) {
        double[] at(double wx, double wz) {
            double dx = wx - x, dz = wz - z;
            return new double[]{(-cos * dx - sin * dz) / blocksPerPixel, (sin * dx - cos * dz) / blocksPerPixel};
        }
    }

    /** Se o ponto está fora, traz para a borda. Devolve verdadeiro quando já estava dentro. */
    private static boolean clamp(double[] p, double radius, boolean round) {
        double far = round ? Math.hypot(p[0], p[1]) : Math.max(Math.abs(p[0]), Math.abs(p[1]));
        if (far <= radius) return true;
        p[0] *= radius / far;
        p[1] *= radius / far;
        return false;
    }

    private static void render(DrawContext context, float delta) {
        MinecraftClient client = MinecraftClient.getInstance();
        chatLift = 0;
        // Com o chat aberto o minimapa sai, para não cobrir as mensagens.
        if (client.player == null || client.world == null || client.options.hudHidden || client.currentScreen != null
                || client.getDebugHud().shouldShowDebugHud()) return;
        GpsConfig config = GpsConfig.get();
        if (config.mode == 2) return;
        boolean visible = config.mode == 0 || active > 0;
        shown += ((visible ? 1 : 0) - shown) * 0.12;
        if (shown < 0.02) return;

        int size = GpsConfig.PIXELS[config.size];
        boolean rightSide = config.corner >= 2, bottom = config.corner == 0 || config.corner == 3;
        int width = context.getScaledWindowWidth(), height = context.getScaledWindowHeight();
        // No modo dinâmico o mapa entra e sai deslizando pela lateral.
        int slide = (int) ((1 - shown) * (size + MARGIN * 2));
        int left = rightSide ? width - MARGIN - size + slide : MARGIN - slide;
        int top = bottom ? height - MARGIN - size : MARGIN;
        double x = client.player.prevX + (client.player.getX() - client.player.prevX) * delta;
        double z = client.player.prevZ + (client.player.getZ() - client.player.prevZ) * delta;
        float yaw = config.rotate ? client.player.getYaw(delta) : 180;
        int cx = left + size / 2, cy = top + size / 2;
        double radius = size / 2.0 - 5;

        GpsLive.Pose pose = GpsLive.draw(context, left, top, size, x, z, zoom, yaw, config.round);
        double rad = Math.toRadians(pose.yaw());
        View view = new View(pose.x(), pose.z(), pose.blocksPerPixel(), Math.sin(rad), Math.cos(rad));
        boolean verden = inVerden(client);
        GpsState.Target target = verden ? GpsState.target() : null;
        if (target != null) route(context, view, cx, cy, radius - 1, config.round);
        for (GpsRadar.Blip blip : GpsRadar.scan()) {
            double[] p = view.at(blip.entity().getX(), blip.entity().getZ());
            if (clamp(p, radius - 2, config.round))
                GpsRadar.dot(context, cx + (int) p[0], cy + (int) p[1], blip.type(),
                        blip.entity().getY() - client.player.getY());
        }
        for (GpsConfig.Mark mark : GpsConfig.marksHere()) {
            double[] p = view.at(mark.x, mark.z);
            if (clamp(p, radius - 2, config.round) || mark.death)
                GpsUi.icon(context, mark.death ? "death" : "flag", cx + (int) p[0], cy + (int) p[1], 11);
        }
        if (verden) for (String errand : io.github.lukvi.verdenworld.client.CompassHud.errands()) {
            Location place = VerdenWorldMod.terrain().byId.get(errand);
            if (place == null) continue;
            double[] p = view.at(place.x, place.z);
            clamp(p, radius - 2, config.round);
            GpsUi.icon(context, "mission", cx + (int) p[0], cy + (int) p[1], 12);
        }
        if (target != null) {
            double[] p = view.at(target.x(), target.z());
            // Fora do radar, o destino fica preso na borda, apontando o rumo.
            clamp(p, radius - 1, config.round);
            GpsUi.pin(context, cx + (int) p[0], cy + (int) p[1]);
        }
        GpsUi.arrow(context, cx, cy, config.rotate ? 180 : client.player.getYaw(delta));
        double[] north = view.at(x, z - 100000);
        clamp(north, radius, config.round);
        int nx = cx + (int) north[0], ny = cy + (int) north[1];
        context.fill(nx - 4, ny - 5, nx + 5, ny + 5, GpsUi.INK);
        context.drawCenteredTextWithShadow(client.textRenderer, "N", nx + 1, ny - 4, 0xFFFF9A7A);

        int text = info(context, client, target, left, top, size, bottom, rightSide, verden);
        if (config.corner == 0 && visible) chatLift = Math.max(0, height - text - 40);
    }

    /** O lugar, a hora e o destino, junto do mapa. Devolve a borda de cima do que foi desenhado. */
    private static int info(DrawContext context, MinecraftClient client, GpsState.Target target, int left, int top,
                            int size, boolean bottom, boolean rightSide, boolean verden) {
        int x = client.player.getBlockX(), z = client.player.getBlockZ();
        String place = GpsLive.indoors() ? "Interior" : "Ermos";
        if (verden) {
            double nearest = 1500;
            for (Location at : VerdenWorldMod.terrain().locations) {
                double d = Math.hypot(at.x - x, at.z - z);
                if (!at.pending && d < nearest) {
                    nearest = d;
                    place = at.name;
                }
            }
        }
        long time = (client.world.getTimeOfDay() + 6000) % 24000;
        String clock = String.format(Locale.ROOT, "%02d:%02d", time / 1000, time % 1000 * 60 / 1000);
        String where = x + ", " + client.player.getBlockY() + ", " + z + " · "
                + client.player.getInventory().count(VerdenWorldMod.MONTER) + " Mønters";
        int y = bottom ? top - 24 : top + size + 4;
        line(context, client, place + " · " + clock, left, y, size, rightSide, GpsUi.GOLD_LIGHT);
        line(context, client, where, left, y + 11, size, rightSide, GpsUi.TEXT);
        if (target == null) return y;
        double d = GpsState.distance(x, z);
        String far = d < 1000 ? Math.round(d) + " m" : String.format(Locale.ROOT, "%.1f km", d / 1000);
        int ty = bottom ? y - 27 : y + 25;
        String name = client.textRenderer.trimToWidth(target.name(), 150);
        int w = Math.max(client.textRenderer.getWidth(name), client.textRenderer.getWidth(far)) + 24;
        int tx = rightSide ? left + size - w : left;
        GpsUi.panel(context, tx, ty, w, 23);
        GpsUi.icon(context, target.mission() ? "mission" : "pin", tx + 10, ty + 11, 14);
        context.drawTextWithShadow(client.textRenderer, name, tx + 20, ty + 3, GpsUi.GOLD_LIGHT);
        context.drawTextWithShadow(client.textRenderer, far, tx + 20, ty + 13, 0xFFF29BE6);
        return bottom ? ty : y;
    }

    private static void line(DrawContext context, MinecraftClient client, String text, int left, int y, int size,
                             boolean rightSide, int color) {
        int w = client.textRenderer.getWidth(text), x = rightSide ? left + size - w : left;
        context.fill(x - 2, y - 1, x + w + 2, y + 9, 0x88101416);
        context.drawTextWithShadow(client.textRenderer, text, x, y, color);
    }

    /** A rota no radar, cortada na borda. */
    private static void route(DrawContext context, View view, int cx, int cy, double radius, boolean round) {
        List<int[]> route = GpsState.route();
        for (int i = 1; i < route.size(); i++) {
            double[] a = view.at(route.get(i - 1)[0], route.get(i - 1)[1]), b = view.at(route.get(i)[0], route.get(i)[1]);
            double dx = b[0] - a[0], dy = b[1] - a[1], from = 0, to = 1;
            if (round) {
                double aa = dx * dx + dy * dy, bb = 2 * (a[0] * dx + a[1] * dy),
                        cc = a[0] * a[0] + a[1] * a[1] - radius * radius, disc = bb * bb - 4 * aa * cc;
                if (aa < 1e-6 || disc <= 0) continue;
                from = Math.max(0, (-bb - Math.sqrt(disc)) / (2 * aa));
                to = Math.min(1, (-bb + Math.sqrt(disc)) / (2 * aa));
            } else {
                for (int axis = 0; axis < 2; axis++) {
                    double d = axis == 0 ? dx : dy, start = a[axis];
                    if (Math.abs(d) < 1e-6) {
                        if (Math.abs(start) > radius) to = -1;
                        continue;
                    }
                    double t0 = (-radius - start) / d, t1 = (radius - start) / d;
                    from = Math.max(from, Math.min(t0, t1));
                    to = Math.min(to, Math.max(t0, t1));
                }
            }
            if (from < to) segment(context, cx + a[0] + dx * from, cy + a[1] + dy * from,
                    cx + a[0] + dx * to, cy + a[1] + dy * to);
        }
    }

    private static void segment(DrawContext context, double ax, double ay, double bx, double by) {
        double length = Math.hypot(bx - ax, by - ay);
        context.getMatrices().push();
        context.getMatrices().translate(ax, ay, 0);
        context.getMatrices().multiply(RotationAxis.POSITIVE_Z.rotation((float) Math.atan2(by - ay, bx - ax)));
        context.fill(-1, -2, (int) Math.ceil(length) + 1, 3, 0xFF3A1244);
        context.fill(-1, -1, (int) Math.ceil(length) + 1, 2, GpsUi.ACCENT);
        context.getMatrices().pop();
    }

    /** A rota no mapa grande; {@code originX/Z} é onde cai o ponto zero do mundo na tela. */
    static void line(DrawContext context, List<int[]> route, double originX, double originZ, double blocksPerPixel) {
        polyline(context, route, originX, originZ, blocksPerPixel, 0xFF3A1244, GpsUi.ACCENT, 2);
    }

    /** Uma linha do mundo na tela: pula pontos juntos demais e o que está fora dela. */
    static void polyline(DrawContext context, List<int[]> points, double originX, double originZ,
                         double blocksPerPixel, int edge, int core, int half) {
        if (points.size() < 2) return;
        int width = context.getScaledWindowWidth(), height = context.getScaledWindowHeight();
        double ax = originX + points.get(0)[0] / blocksPerPixel, az = originZ + points.get(0)[1] / blocksPerPixel;
        for (int i = 1; i < points.size(); i++) {
            double bx = originX + points.get(i)[0] / blocksPerPixel, bz = originZ + points.get(i)[1] / blocksPerPixel;
            if (i < points.size() - 1 && Math.abs(bx - ax) < 3 && Math.abs(bz - az) < 3) continue;
            if (Math.max(ax, bx) >= 0 && Math.min(ax, bx) <= width && Math.max(az, bz) >= 0
                    && Math.min(az, bz) <= height) {
                double length = Math.hypot(bx - ax, bz - az);
                context.getMatrices().push();
                context.getMatrices().translate(ax, az, 0);
                context.getMatrices().multiply(RotationAxis.POSITIVE_Z.rotation((float) Math.atan2(bz - az, bx - ax)));
                context.fill(-1, -half, (int) Math.ceil(length) + 1, half + 1, edge);
                context.fill(-1, 1 - half, (int) Math.ceil(length) + 1, half, core);
                context.getMatrices().pop();
            }
            ax = bx;
            az = bz;
        }
    }
}
