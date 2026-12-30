package io.github.lukvi.verdenworld.client.gps;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Opções do minimapa e do radar. */
final class GpsOptionsScreen extends Screen {
    private final Screen parent;
    private final List<Runnable> labels = new ArrayList<>();
    private int slot;

    GpsOptionsScreen(Screen parent) {
        super(Text.literal("Opções do mapa"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        GpsConfig c = GpsConfig.get();
        labels.clear();
        slot = 0;
        option(() -> "Minimapa: " + GpsConfig.MODES[c.mode], () -> c.mode = (c.mode + 1) % GpsConfig.MODES.length);
        option(() -> "Canto: " + GpsConfig.CORNERS[c.corner], () -> c.corner = (c.corner + 1) % GpsConfig.CORNERS.length);
        option(() -> "Tamanho: " + GpsConfig.SIZES[c.size], () -> c.size = (c.size + 1) % GpsConfig.SIZES.length);
        option(() -> "Formato: " + (c.round ? "Redondo" : "Quadrado"), () -> c.round = !c.round);
        option(() -> "Girar com a câmera: " + yes(c.rotate), () -> c.rotate = !c.rotate);
        option(() -> "Afastar ao correr: " + yes(c.speedZoom), () -> c.speedZoom = !c.speedZoom);
        option(() -> "Trilha no chão: " + yes(c.trail), () -> c.trail = !c.trail);
        option(() -> "Pessoas no radar: " + yes(c.people), () -> c.people = !c.people);
        option(() -> "Hostis no radar: " + yes(c.hostiles), () -> c.hostiles = !c.hostiles);
        option(() -> "Animais no radar: " + yes(c.animals), () -> c.animals = !c.animals);
        option(() -> "Jogadores no radar: " + yes(c.players), () -> c.players = !c.players);
        option(() -> "Veículos no radar: " + yes(c.vehicles), () -> c.vehicles = !c.vehicles);
        option(() -> "Histórico no mapa: " + yes(c.explored), () -> c.explored = !c.explored);
        addDrawableChild(GpsUi.button(width / 2 - 60, top() + 7 * 22 + 6, 120, "Voltar", b -> close()));
    }

    private static String yes(boolean on) { return on ? "Sim" : "Não"; }

    private int top() { return Math.max(34, height / 2 - 90); }

    private void option(Supplier<String> label, Runnable change) {
        int x = width / 2 + (slot % 2 == 0 ? -154 : 4), y = top() + slot / 2 * 22;
        slot++;
        GpsUi.Button button = addDrawableChild(GpsUi.button(x, y, 150, label.get(), b -> {
            change.run();
            GpsConfig.save();
            labels.forEach(Runnable::run);
        }));
        labels.add(() -> button.setMessage(Text.literal(label.get())));
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xB0101416);
        GpsUi.panel(context, width / 2 - 164, top() - 26, 328, 7 * 22 + 58);
        context.drawCenteredTextWithShadow(textRenderer, "OPÇÕES DO MAPA", width / 2, top() - 16, GpsUi.GOLD_LIGHT);
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() { return false; }
}
