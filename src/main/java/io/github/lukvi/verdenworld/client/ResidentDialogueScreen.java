package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.CutscenePath;
import io.github.lukvi.verdenworld.core.TalkUi;
import io.github.lukvi.verdenworld.network.VerdenDialogueChoicePayload;
import io.github.lukvi.verdenworld.network.VerdenDialoguePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Conversa em estilo de jogo: a câmera passa para cima do ombro, a fala aparece letra a letra
 * e as respostas ficam ao lado. Clique ou espaço avança; 1 a 9 responde.
 */
public final class ResidentDialogueScreen extends Screen {
    private static final float LETTERS_PER_TICK = 2.2F;
    private static final Map<String, String> LABELS = Map.ofEntries(
            Map.entry("lugar", "Sobre este lugar"),
            Map.entry("novidades", "Alguma novidade?"),
            Map.entry("pessoa", "E você?"),
            Map.entry("ajuda", "Precisa de ajuda?"),
            Map.entry("aceitar", "Eu ajudo"),
            Map.entry("entregar", "Concluir encargo"),
            Map.entry("entregar_carta", "Tenho uma entrega"),
            Map.entry("abandonar", "Desistir do encargo"),
            Map.entry("presentear", "Dar um presente"),
            Map.entry("convidar", "Venha comigo"),
            Map.entry("grupo", "Sobre o grupo"),
            Map.entry("conversar", "Conversar"),
            Map.entry("vinculo", "♥ Nós dois"),
            Map.entry("historia", "Contar uma história"),
            Map.entry("piada", "Fazer uma piada"),
            Map.entry("elogio", "Elogiar"),
            Map.entry("vida", "Perguntar da vida"),
            Map.entry("conselho", "Pedir conselho"),
            Map.entry("flerte", "Flertar"),
            Map.entry("namorar", "Quer namorar?"),
            Map.entry("noivar", "Casa comigo?"),
            Map.entry("casar", "Celebrar casamento"),
            Map.entry("morar", "Morar aqui"),
            Map.entry("terminar", "Terminar"),
            Map.entry("terminar_sim", "Sim, terminar"),
            Map.entry("voltar", "Voltar"),
            Map.entry("adeus", "Até logo"));

    private VerdenDialoguePayload page;
    private TalkUi.Layout layout;
    private List<List<String>> pages = List.of();
    private int index, selected, age, pageStart, choicesStart = -1, gain, gainStart = -100, waiting;
    private boolean skipped, previousHudHidden;
    private Perspective previousPerspective;

    public ResidentDialogueScreen(VerdenDialoguePayload page) {
        super(page.speaker());
        this.page = page;
    }

    int entityId() {
        return page.entityId();
    }

    /** A resposta chega na mesma cena: a câmera não sai do lugar. */
    void update(VerdenDialoguePayload next) {
        int before = page.card().getInt("affinity"), after = next.card().getInt("affinity");
        if (after > before) {
            gain = after - before;
            gainStart = age;
            client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.8F));
        }
        page = next;
        arrange();
    }

    @Override
    protected void init() {
        // init() repete quando a janela muda de tamanho; o estado anterior só é guardado uma vez.
        if (previousPerspective == null) {
            previousHudHidden = client.options.hudHidden;
            previousPerspective = client.options.getPerspective();
            client.options.hudHidden = true;
            client.options.setPerspective(Perspective.THIRD_PERSON_BACK);
            face();
        }
        arrange();
    }

    private void arrange() {
        List<String[]> options = new ArrayList<>();
        for (String option : page.options())
            options.add(new String[] {option, LABELS.getOrDefault(option, option)});
        layout = TalkUi.layout(width, height, options);
        List<String> speech = new ArrayList<>();
        for (Text line : page.lines()) speech.add(line.getString());
        pages = TalkUi.pages(new GuiPainter(null), speech, layout.textW());
        index = 0;
        selected = 0;
        waiting = 0;
        startPage();
    }

    private void startPage() {
        pageStart = age;
        choicesStart = -1;
        skipped = false;
    }

    private Entity speaker() {
        return client.world == null ? null : client.world.getEntityById(page.entityId());
    }

    private void face() {
        Entity speaker = speaker();
        if (speaker == null || client.player == null || client.player.hasVehicle()) return;
        float yaw = (float) Math.toDegrees(Math.atan2(-(speaker.getX() - client.player.getX()),
                speaker.getZ() - client.player.getZ()));
        client.player.setYaw(yaw);
        client.player.setPitch(0.0F);
        client.player.setHeadYaw(yaw);
        client.player.setBodyYaw(yaw);
    }

    /** Por cima do ombro direito do jogador, olhando para quem fala. */
    CutscenePath.Pose pose(float tickDelta, Entity focused) {
        Entity speaker = speaker();
        if (speaker == null) return null;
        Vec3d eye = focused.getCameraPosVec(tickDelta);
        Vec3d head = speaker.getLerpedPos(tickDelta).add(0.0, speaker.getHeight() * 0.82, 0.0);
        Vec3d ahead = new Vec3d(head.x - eye.x, 0.0, head.z - eye.z);
        if (ahead.lengthSquared() < 0.01) return null;
        ahead = ahead.normalize();
        Vec3d right = new Vec3d(-ahead.z, 0.0, ahead.x);
        Vec3d wanted = eye.subtract(ahead.multiply(1.5)).add(right.multiply(0.95)).add(0.0, 0.25, 0.0);
        Vec3d aim = head.subtract(right.multiply(0.1)).add(0.0, -0.15, 0.0);
        float k = Math.min(1.0F, (age + tickDelta) / 12.0F);
        float s = k * k * (3.0F - 2.0F * k);
        Vec3d from = eye.lerp(wanted, s);
        // Um respiro quase imperceptível, para a imagem não parecer parada.
        from = from.add(right.multiply(Math.sin((age + tickDelta) * 0.02) * 0.04));
        return new CutscenePath.Pose(from.x, from.y, from.z, aim.x, aim.y, aim.z);
    }

    private int typed(float time) {
        List<String> current = pages.get(index);
        return skipped ? TalkUi.length(current)
                : Math.min(TalkUi.length(current), (int) ((time - pageStart) * LETTERS_PER_TICK));
    }

    private boolean choosing() {
        return index == pages.size() - 1 && typed(age) >= TalkUi.length(pages.get(index));
    }

    @Override
    public void tick() {
        age++;
        if (waiting > 0) waiting--;
        Entity speaker = speaker();
        if (speaker == null || client.player == null || client.player.hurtTime > 0
                || client.player.squaredDistanceTo(speaker) > 81.0) {
            close();
            return;
        }
        if (choosing() && choicesStart < 0) choicesStart = age;
        int letters = typed(age);
        if (!skipped && letters < TalkUi.length(pages.get(index)) && age % 2 == 0) {
            // Cada pessoa tem um tom de voz.
            float voice = 0.8F + Math.floorMod(speaker.getUuid().hashCode(), 9) * 0.1F;
            client.getSoundManager().play(PositionedSoundInstance.master(
                    SoundEvents.BLOCK_NOTE_BLOCK_HAT.value(), voice, 0.12F));
        }
    }

    /** Termina a frase; se já terminou, passa à próxima. */
    private void advance() {
        if (typed(age) < TalkUi.length(pages.get(index))) {
            skipped = true;
        } else if (index < pages.size() - 1) {
            index++;
            startPage();
        }
    }

    private void choose(int option) {
        if (option < 0 || option >= layout.options().size() || waiting > 0) return;
        String id = layout.options().get(option).id();
        client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.2F));
        if ("adeus".equals(id)) {
            close();
            return;
        }
        waiting = 20;
        ClientPlayNetworking.send(new VerdenDialogueChoicePayload(page.entityId(), id));
    }

    private int hovered(double mouseX, double mouseY) {
        for (int i = 0; i < layout.options().size(); i++)
            if (layout.options().get(i).contains(mouseX, mouseY)) return i;
        return -1;
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        int over = hovered(mouseX, mouseY);
        if (over >= 0) selected = over;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        if (choosing()) choose(hovered(mouseX, mouseY));
        else advance();
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        move(vertical < 0 ? 1 : -1);
        return true;
    }

    private void move(int step) {
        if (!layout.options().isEmpty()) selected = Math.floorMod(selected + step, layout.options().size());
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // Códigos do GLFW: 32 espaço, 257 Enter, 265 cima, 264 baixo, 49 a 57 os números.
        if (keyCode == 32 || keyCode == 257) {
            if (choosing()) choose(selected);
            else advance();
            return true;
        }
        if (keyCode == 265 || keyCode == 264) {
            move(keyCode == 264 ? 1 : -1);
            return true;
        }
        if (keyCode >= 49 && keyCode <= 57) {
            if (choosing()) choose(keyCode - 49);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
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
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) { }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        NbtCompound card = page.card();
        float time = age + delta;
        float choices = choicesStart < 0 ? 0.0F : Math.min(1.0F, (time - choicesStart) / 7.0F);
        GuiPainter painter = new GuiPainter(context);
        TalkUi.draw(painter, layout, new TalkUi.Card(card.getString("name"), card.getString("role"),
                        card.getString("stage"), card.getInt("affinity"), card.getString("status"),
                        card.getString("temperament"), card.getInt("chats")),
                pages.get(index), typed(time), Math.min(1.0F, time / 10.0F), index < pages.size() - 1,
                choices, selected, time);
        TalkUi.gain(painter, gain, (time - gainStart) / 40.0F, height);
    }

    @Override
    public boolean shouldPause() { return false; }
}
