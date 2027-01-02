package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.CineShot;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.Perspective;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.text.Text;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

/** Modo foto: a pessoa gira a câmera em volta do próprio personagem. A captura é a tecla do jogo (F2). */
public final class PhotoScreen extends Screen {
    private ArmorStandEntity camera;
    private CineDouble copy;
    private Vec3d origin;
    private boolean previousHudHidden;
    private Perspective previousPerspective;
    private float startHealth;
    private double angle, distance = 5, lift = 1.8, look = 1.1;
    private boolean bars;
    private int quiet;

    public PhotoScreen() {
        super(Text.literal("Modo foto"));
    }

    @Override protected void init() {
        if (camera != null || client.player == null || client.world == null) return;
        origin = client.player.getPos();
        startHealth = client.player.getHealth();
        angle = client.player.getYaw() + 90; // começa de frente
        previousHudHidden = client.options.hudHidden;
        previousPerspective = client.options.getPerspective();
        client.options.hudHidden = true;
        client.options.setPerspective(Perspective.FIRST_PERSON);
        camera = new ArmorStandEntity(client.world, origin.x, origin.y, origin.z);
        move();
        move();
        client.setCameraEntity(camera);
        copy = CineDouble.spawn(client.world, client.player);
    }

    private void move() {
        CineShot.Pose pose = new CineShot(1, distance, distance, angle, angle, lift, lift, look, look).pose(0, 0);
        Vec3d wanted = origin.add(pose.x(), pose.y(), pose.z());
        Vec3d eye = origin.add(0, 1.2, 0);
        HitResult hit = client.world.raycast(new RaycastContext(eye, wanted, RaycastContext.ShapeType.VISUAL,
                RaycastContext.FluidHandling.NONE, camera));
        if (hit.getType() != HitResult.Type.MISS) {
            wanted = hit.getPos().add(eye.subtract(hit.getPos()).normalize().multiply(0.35));
        }
        camera.prevX = camera.lastRenderX = camera.getX();
        camera.prevY = camera.lastRenderY = camera.getY();
        camera.prevZ = camera.lastRenderZ = camera.getZ();
        camera.prevYaw = camera.getYaw();
        camera.prevHeadYaw = camera.headYaw;
        camera.prevPitch = camera.getPitch();
        camera.setPosition(wanted.x, wanted.y - camera.getStandingEyeHeight(), wanted.z);
        camera.setYaw(pose.yaw());
        camera.headYaw = pose.yaw();
        camera.setPitch(pose.pitch());
    }

    @Override public void tick() {
        if (camera == null || client.player == null || !client.player.isAlive()
                || client.player.getHealth() < startHealth) {
            close();
            return;
        }
        quiet++;
        move();
    }

    @Override public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        angle += deltaX * 0.6;
        if (button == 1) look = clamp(look + deltaY * 0.03, -1, 8); // botão direito: para onde olhar
        else lift = clamp(lift + deltaY * 0.05, -0.5, 14);
        quiet = 0;
        return true;
    }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        distance = clamp(distance - vertical * 0.6, 1.5, 24);
        quiet = 0;
        return true;
    }

    @Override public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 66) { // B: faixas de cinema
            bars = !bars;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) { }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if (bars) {
            context.fill(0, 0, width, height / 9, 0xFF000000);
            context.fill(0, height - height / 9, width, height, 0xFF000000);
        }
        // A ajuda some sozinha, para não sair na foto.
        if (quiet < 60) {
            context.drawCenteredTextWithShadow(textRenderer,
                    "Arraste: girar  |  Botão direito: mirar  |  Roda: aproximar  |  B: faixas  |  F2: foto  |  Esc: sair",
                    width / 2, height - height / 9 - 14, 0xFFF3E2B0);
        }
    }

    private static double clamp(double value, double low, double high) {
        return Math.max(low, Math.min(high, value));
    }

    @Override public boolean shouldPause() {
        return false;
    }

    @Override public void removed() {
        if (camera != null && client.player != null) {
            client.setCameraEntity(client.player);
            client.options.hudHidden = previousHudHidden;
            client.options.setPerspective(previousPerspective);
            if (copy != null && client.world != null) copy.discardCopy(client.world);
        }
        super.removed();
    }
}
