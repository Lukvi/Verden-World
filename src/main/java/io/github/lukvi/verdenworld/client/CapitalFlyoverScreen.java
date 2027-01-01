package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.CapitalFlyoverPath;
import io.github.lukvi.verdenworld.network.VerdenArrivalBannerPayload;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.Perspective;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** Cutscene curta na primeira visita a uma capital. Qualquer tecla de fechar pula. */
public final class CapitalFlyoverScreen extends Screen {
    private final VerdenArrivalBannerPayload place;
    private ArmorStandEntity camera;
    private CineDouble double_;
    private Vec3d origin;
    private boolean previousHudHidden;
    private Perspective previousPerspective;
    private float startHealth;
    private int ticks;

    public CapitalFlyoverScreen(VerdenArrivalBannerPayload place) {
        super(Text.literal(place.name()));
        this.place = place;
    }

    @Override protected void init() {
        // init() repete quando a janela muda de tamanho; a cena só começa uma vez.
        if (camera != null || client.player == null || client.world == null) return;
        origin = client.player.getPos();
        startHealth = client.player.getHealth();
        previousHudHidden = client.options.hudHidden;
        previousPerspective = client.options.getPerspective();
        client.options.hudHidden = true;
        client.options.setPerspective(Perspective.FIRST_PERSON);
        // Entidade só do cliente: não entra no mundo nem é vista pelo servidor.
        camera = new ArmorStandEntity(client.world, origin.x, origin.y, origin.z);
        move(0);
        move(0);
        client.setCameraEntity(camera);
        double_ = CineDouble.spawn(client.world, client.player);
    }

    private void move(int age) {
        CapitalFlyoverPath.Pose pose = CapitalFlyoverPath.pose(age,
                place.x() - origin.x, place.z() - origin.z);
        double x = origin.x + pose.x(), y = origin.y + pose.y(), z = origin.z + pose.z();
        // Sobe se o ponto da câmera cair dentro de um morro ou de uma torre.
        for (int i = 0; i < 32 && !client.world.getBlockState(BlockPos.ofFloored(x, y, z)).isAir(); i++) y++;
        camera.prevX = camera.lastRenderX = camera.getX();
        camera.prevY = camera.lastRenderY = camera.getY();
        camera.prevZ = camera.lastRenderZ = camera.getZ();
        camera.prevYaw = camera.getYaw();
        camera.prevHeadYaw = camera.headYaw;
        camera.prevPitch = camera.getPitch();
        camera.setPosition(x, y - camera.getStandingEyeHeight(), z);
        camera.setYaw(pose.yaw());
        camera.headYaw = pose.yaw();
        camera.setPitch(pose.pitch());
    }

    @Override public void tick() {
        // Perigo interrompe a cena na hora.
        if (camera == null || client.player == null || !client.player.isAlive()
                || client.player.getHealth() < startHealth) {
            close();
            return;
        }
        if (++ticks >= CapitalFlyoverPath.DURATION_TICKS) close();
        else move(ticks);
    }

    @Override public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) { }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        float age = ticks + delta;
        float in = Math.min(1F, age / 24F);
        float out = Math.min(1F, Math.max(0F, (CapitalFlyoverPath.DURATION_TICKS - age) / 20F));
        int bar = (int) (height / 9 * Math.min(in, out));
        context.fill(0, 0, width, bar, 0xFF000000);
        context.fill(0, height - bar, width, height, 0xFF000000);
        int alpha = (int) (255 * Math.min(Math.min(1F, Math.max(0F, (age - 30F) / 20F)), out));
        if (alpha < 8) return;
        context.getMatrices().push();
        context.getMatrices().translate(width / 2F, height - height / 9 - 40, 0);
        context.getMatrices().scale(2.5F, 2.5F, 1F);
        context.drawCenteredTextWithShadow(textRenderer, place.name(), 0, 0, alpha << 24 | 0xFFDFA0);
        context.getMatrices().pop();
        context.drawCenteredTextWithShadow(textRenderer, place.kind().equals("capital") ? "Capital descoberta" : "Lugar descoberto",
                width / 2, height - height / 9 - 14, alpha << 24 | 0xF0EEE8);
        context.drawTextWithShadow(textRenderer, "Esc: pular", 8, height - 12, 0xFF9A968C);
    }

    @Override public boolean shouldPause() { return false; }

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
