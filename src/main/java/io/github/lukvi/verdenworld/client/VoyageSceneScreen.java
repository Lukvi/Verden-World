package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.VoyageCameraPath;
import io.github.lukvi.verdenworld.network.VerdenVoyagePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.Perspective;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** Cena curta de partida e chegada: a câmera contorna o veículo. Esc pula. */
public final class VoyageSceneScreen extends Screen {
    private final VerdenVoyagePayload scene;
    private ArmorStandEntity camera;
    private boolean previousHudHidden;
    private Perspective previousPerspective;
    private float startHealth;
    private int ticks;

    private VoyageSceneScreen(VerdenVoyagePayload scene) {
        super(Text.literal(scene.destination()));
        this.scene = scene;
    }

    static void register() {
        ClientPlayNetworking.registerGlobalReceiver(VerdenVoyagePayload.ID, (payload, context) -> {
            var client = context.client();
            // Não toma o lugar de outra tela (inventário, menu).
            if (client.currentScreen == null || client.currentScreen instanceof net.minecraft.client.gui.screen.ChatScreen)
                client.setScreen(new VoyageSceneScreen(payload));
        });
    }

    @Override protected void init() {
        if (camera != null || client.player == null || client.world == null) return;
        startHealth = client.player.getHealth();
        previousHudHidden = client.options.hudHidden;
        previousPerspective = client.options.getPerspective();
        client.options.hudHidden = true;
        client.options.setPerspective(Perspective.FIRST_PERSON);
        // Entidade só do cliente: não entra no mundo nem é vista pelo servidor.
        camera = new ArmorStandEntity(client.world, client.player.getX(), client.player.getY(), client.player.getZ());
        move(0);
        move(0);
        client.setCameraEntity(camera);
    }

    private Vec3d anchor;

    private void move(int age) {
        // O foco é o navio da cena ou o próprio passageiro; o navio pode demorar um instante a chegar.
        var subject = scene.focus() < 0 ? client.player : client.world.getEntityById(scene.focus());
        if (subject == null) subject = client.player;
        Vec3d focus = subject.getPos();
        if (anchor == null && subject != client.player || anchor == null && scene.focus() < 0) {
            double[] offset = VoyageCameraPath.anchor(scene.heading(), scene.arrival());
            anchor = focus.add(offset[0], offset[1], offset[2]);
        }
        Vec3d eye = anchor != null ? anchor : focus.add(0, 8, 12);
        double x = eye.x, y = eye.y, z = eye.z;
        for (int i = 0; i < 24 && !client.world.getBlockState(BlockPos.ofFloored(x, y, z)).isAir(); i++) y++;
        float[] look = VoyageCameraPath.look(focus.x - x, focus.y + 1.5 - y, focus.z - z);
        camera.prevX = camera.lastRenderX = camera.getX();
        camera.prevY = camera.lastRenderY = camera.getY();
        camera.prevZ = camera.lastRenderZ = camera.getZ();
        camera.prevYaw = camera.getYaw();
        camera.prevHeadYaw = camera.headYaw;
        camera.prevPitch = camera.getPitch();
        camera.setPosition(x, y - camera.getStandingEyeHeight(), z);
        camera.setYaw(look[0]);
        camera.headYaw = look[0];
        camera.setPitch(look[1]);
        // Sem isto a rotação daria uma volta inteira ao cruzar 180 graus.
        camera.prevYaw = camera.prevHeadYaw =
                look[0] - net.minecraft.util.math.MathHelper.wrapDegrees(look[0] - camera.prevYaw);
    }

    @Override public void tick() {
        if (camera == null || client.player == null || !client.player.isAlive()
                || client.player.getHealth() < startHealth) {
            close();
            return;
        }
        if (++ticks >= VoyageCameraPath.DURATION_TICKS) close();
        else move(ticks);
    }

    @Override public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) { }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        float age = ticks + delta;
        float fade = Math.max(0F, Math.min(Math.min(1F, age / 20F),
                (VoyageCameraPath.DURATION_TICKS - age) / 20F));
        int bar = (int) (height / 9 * fade);
        context.fill(0, 0, width, bar, 0xFF000000);
        context.fill(0, height - bar, width, height, 0xFF000000);
        int alpha = (int) (255 * fade);
        if (alpha < 8) return;
        context.drawCenteredTextWithShadow(textRenderer,
                (scene.arrival() ? "Chegada: " : "Rumo a ") + scene.destination(),
                width / 2, height - height / 9 - 16, alpha << 24 | 0xFFDFA0);
        context.drawTextWithShadow(textRenderer, "Esc: pular", 8, height - 12, 0xFF9A968C);
    }

    @Override public boolean shouldPause() { return false; }

    @Override public void removed() {
        if (camera != null && client.player != null) {
            client.setCameraEntity(client.player);
            client.options.hudHidden = previousHudHidden;
            client.options.setPerspective(previousPerspective);
        }
        super.removed();
    }
}
