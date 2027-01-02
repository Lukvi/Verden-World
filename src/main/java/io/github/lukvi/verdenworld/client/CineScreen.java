package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.CineShot;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.Perspective;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.text.Text;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

/** Toca uma sequência de planos com o mundo do jogo. Esc pula; dano interrompe. */
public final class CineScreen extends Screen {
    private final List<CineShot> shots;
    private final Supplier<Vec3d> focus;
    private final double heading;
    private final String caption;
    private ArmorStandEntity camera;
    private CineDouble double_;
    private Vec3d lastFocus;
    private boolean previousHudHidden;
    private Perspective previousPerspective;
    private float startHealth;
    private int shot, age, total;

    public CineScreen(List<CineShot> shots, Supplier<Vec3d> focus, double heading, String caption) {
        super(Text.literal(caption));
        this.shots = shots;
        this.focus = focus;
        this.heading = heading;
        this.caption = caption;
    }

    @Override protected void init() {
        if (camera != null || client.player == null || client.world == null) return;
        startHealth = client.player.getHealth();
        previousHudHidden = client.options.hudHidden;
        previousPerspective = client.options.getPerspective();
        client.options.hudHidden = true;
        client.options.setPerspective(Perspective.FIRST_PERSON);
        lastFocus = focus.get() == null ? client.player.getPos() : focus.get();
        // Só existe no cliente: o servidor não a vê.
        camera = new ArmorStandEntity(client.world, lastFocus.x, lastFocus.y, lastFocus.z);
        move();
        move();
        client.setCameraEntity(camera);
        double_ = CineDouble.spawn(client.world, client.player);
    }

    private void move() {
        Vec3d now = focus.get();
        if (now != null) lastFocus = now; // o alvo pode sumir no meio da cena
        CineShot.Pose pose = shots.get(shot).pose(age, heading);
        Vec3d wanted = lastFocus.add(pose.x(), pose.y(), pose.z());
        // Se houver parede no caminho, a câmera chega mais perto em vez de atravessá-la.
        Vec3d eye = lastFocus.add(0, 1.2, 0);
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
        total++;
        if (++age >= shots.get(shot).ticks()) {
            if (++shot >= shots.size()) {
                shot--;
                close();
                return;
            }
            age = 0;
            move();
            move(); // corte seco: sem deslizar de um plano ao outro
        } else {
            move();
        }
    }

    @Override public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) { }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int bar = (int) (height / 9F * Math.min(1F, (total + delta) / 20F));
        context.fill(0, 0, width, bar, 0xFF000000);
        context.fill(0, height - bar, width, height, 0xFF000000);
        // Um piscar escuro em cada corte.
        float dark = 1F - Math.min(1F, (age + delta) / 8F);
        if (dark > 0.03F) context.fill(0, bar, width, height - bar, (int) (dark * 255) << 24);
        // O último plano escurece antes de devolver o controle.
        if (shot == shots.size() - 1) {
            float end = (age + delta - (shots.get(shot).ticks() - 16)) / 16F;
            if (end > 0F) context.fill(0, bar, width, height - bar, (int) (Math.min(1F, end) * 255) << 24);
        }
        if (!caption.isEmpty() && total > 30) {
            context.drawTextWithShadow(textRenderer, caption, 14, height - bar - 18, 0xFFF3E2B0);
        }
        context.drawTextWithShadow(textRenderer, "Esc: pular", width - 66, height - 12, 0xFF8C887E);
    }

    @Override public boolean shouldPause() {
        return false;
    }

    @Override public void removed() {
        if (camera != null && client.player != null) {
            client.setCameraEntity(client.player);
            client.options.hudHidden = previousHudHidden;
            client.options.setPerspective(previousPerspective);
            if (double_ != null && client.world != null) double_.discardCopy(client.world);
        }
        super.removed();
    }
}
