package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.CutscenePath;
import io.github.lukvi.verdenworld.network.VerdenJournalRequestPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

/** Um plano de cena dentro do mundo: tarjas, título e legendas enquanto a câmera se move. */
final class CutsceneScreen extends Screen {
    private static final int FADE = 14, LINE_TICKS = 34, WAIT = 100;
    private final CutscenePath.Shot shot;
    private final String heading;
    private final List<String> lines = new ArrayList<>();
    private final boolean last;
    private boolean previousHudHidden;
    private Perspective previousPerspective;
    private int age;

    CutsceneScreen(NbtCompound data) {
        super(Text.literal("Cena"));
        shot = new CutscenePath.Shot(data.getBoolean("follow"), data.getDouble("cx"), data.getDouble("cy"),
                data.getDouble("cz"), data.getFloat("a0"), data.getFloat("a1"), data.getFloat("r0"),
                data.getFloat("r1"), data.getFloat("h0"), data.getFloat("h1"), data.getFloat("lift"),
                data.getInt("ticks"));
        heading = data.getString("title");
        for (NbtElement line : data.getList("lines", NbtElement.STRING_TYPE)) lines.add(line.asString());
        last = data.getBoolean("last");
    }

    CutscenePath.Pose pose(float tickDelta, Vec3d subject) {
        return CutscenePath.pose(shot, age + tickDelta, subject.x, subject.y, subject.z);
    }

    @Override
    protected void init() {
        // init() repete quando a janela muda de tamanho; o estado anterior só é guardado uma vez.
        if (previousPerspective != null) return;
        previousHudHidden = client.options.hudHidden;
        previousPerspective = client.options.getPerspective();
        client.options.hudHidden = true;
        client.options.setPerspective(Perspective.THIRD_PERSON_BACK);
        client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.BLOCK_CHAIN_PLACE, 0.7F));
    }

    @Override
    public void removed() {
        if (previousPerspective != null) {
            client.options.hudHidden = previousHudHidden;
            client.options.setPerspective(previousPerspective);
            previousPerspective = null;
        }
        super.removed();
    }

    @Override
    public void tick() {
        age++;
        // O plano seguinte substitui esta tela; se não vier, ela se fecha sozinha.
        if (age >= shot.ticks() + (last ? 0 : WAIT) && client != null) client.setScreen(null);
    }

    /** Esc pula a cena inteira. */
    @Override
    public void close() {
        ClientPlayNetworking.send(new VerdenJournalRequestPayload("cena:pular"));
        super.close();
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) { }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        float time = age + delta;
        float dark = 1.0F - Math.max(0.0F, Math.min(1.0F, Math.min(time / FADE, (shot.ticks() - time) / FADE)));
        if (dark > 0.0F) context.fill(0, 0, width, height, (int) (dark * 255.0F) << 24);
        int bar = height / 8;
        context.fill(0, 0, width, bar, 0xFF000000);
        context.fill(0, height - bar - lines.size() * 6, width, height, 0xFF000000);
        context.fill(0, bar, width, bar + 1, 0xFF8E3A45);
        context.getMatrices().push();
        context.getMatrices().translate(width / 2.0F, bar / 2.0F - 7, 0.0F);
        context.getMatrices().scale(1.8F, 1.8F, 1.0F);
        context.drawCenteredTextWithShadow(textRenderer, heading, 0, 0, 0xFFFFD88A);
        context.getMatrices().pop();
        int top = height - (bar + lines.size() * 6) + 8;
        for (int i = 0; i < lines.size(); i++) {
            int alpha = (int) (Math.min(1.0F, (time - 10 - i * LINE_TICKS) / 12.0F) * 255.0F);
            if (alpha >= 24)
                context.drawCenteredTextWithShadow(textRenderer, lines.get(i), width / 2, top + i * 12,
                        alpha << 24 | 0xF0EEE8);
        }
        context.drawTextWithShadow(textRenderer, "Esc: pular", 6, height - 11, 0xFF77736A);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
