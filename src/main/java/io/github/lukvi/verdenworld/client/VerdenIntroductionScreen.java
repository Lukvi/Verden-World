package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.DialogueTextPolicy;
import io.github.lukvi.verdenworld.core.IntroductionPanelPolicy;
import io.github.lukvi.verdenworld.network.VerdenIntroductionActionPayload;
import io.github.lukvi.verdenworld.sound.VerdenIntroductionSounds;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundCategory;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * Cutscene 3D com cenários construídos no mundo, câmera individual,
 * diálogos progressivos e controles de acessibilidade.
 */
public final class VerdenIntroductionScreen extends Screen {
    private static final int PANEL_HEIGHT = 112;
    private static final int SKIP_W = 112;
    private static final int ACTION_TIMEOUT_TICKS = 100;
    private final int stage;
    private final int choice;
    private int age;
    private boolean waiting;
    private boolean waitingTimedOut;
    private int waitingTicks;
    private boolean previousHudHidden;
    private int previousFov;
    private boolean clientStateSaved;
    private boolean textSkipped;
    private static boolean fastText;
    private static boolean reducedFlashes;
    private static boolean soundEnabled = true;
    private static boolean soundCaptions = true;
    private static SoundEvent activeSound;

    public VerdenIntroductionScreen(int stage, int choice) {
        super(Text.translatable("introduction.verden.title"));
        this.stage = stage;
        this.choice = choice;
        playStageSound(stage);
    }

    /** Interrompe apenas o evento da introdução, sem silenciar sons do mundo. */
    private static void stopActiveSound() {
        if (activeSound == null) return;
        MinecraftClient.getInstance().getSoundManager().stopSounds(
                activeSound.getId(), SoundCategory.MASTER);
        activeSound = null;
    }

    /** Efeitos curtos de transição; o controle usa o volume principal do Minecraft. */
    private static void playStageSound(int stage) {
        if (!soundEnabled) return;
        SoundEvent sound = switch (stage) {
            case 0 -> VerdenIntroductionSounds.CITY;
            case 1 -> VerdenIntroductionSounds.TRANSITION;
            case 2 -> VerdenIntroductionSounds.HALL;
            case 6 -> VerdenIntroductionSounds.ARRIVAL;
            default -> null;
        };
        if (sound == null) return;
        stopActiveSound();
        activeSound = sound;
        float pitch = switch (stage) {
            case 0 -> 0.82F;
            case 1 -> 0.72F;
            case 2 -> 1.08F;
            default -> 1.22F;
        };
        MinecraftClient.getInstance().getSoundManager().play(
                PositionedSoundInstance.master(sound, pitch, 0.28F));
    }

    @Override protected void init() {
        super.init();
        // init() roda de novo ao redimensionar: guardar só os ajustes originais.
        if (!clientStateSaved) {
            previousHudHidden = client.options.hudHidden;
            previousFov = client.options.getFov().getValue();
            clientStateSaved = true;
        }
        client.options.hudHidden = true;
        client.options.getFov().setValue(55);
    }

    @Override public void removed() {
        // O som pertence à etapa/tela atual. Ao pular, concluir ou trocar de
        // etapa, encerre-o junto com a interface para não vazar áudio da cena.
        stopActiveSound();
        if (client != null && clientStateSaved) {
            clientStateSaved = false;
            client.options.hudHidden = previousHudHidden;
            client.options.getFov().setValue(previousFov);
        }
        super.removed();
    }

    @Override public void tick() {
        super.tick();
        age++;
        if (waiting && ++waitingTicks >= ACTION_TIMEOUT_TICKS) {
            // Uma resposta perdida não pode deixar a introdução bloqueada para sempre.
            // O jogador pode repetir a ação; o servidor responde com o estágio autoritativo.
            waiting = false;
            waitingTimedOut = true;
        }
    }

    /** Deixa o mundo Minecraft continuar visível atrás do diálogo durante o encontro 3D. */
    @Override public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // A rua e o salão são cenários 3D do mundo; não aplicar um fundo opaco.
    }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // A rua e o salão já existem no mundo 3D; esta tela desenha apenas
        // legendas, escolhas e controles sem cobrir os cenários.
        if (age < 18) {
            int alpha = Math.max(0, 210 - age * 12);
            int tint = stage <= 1 ? 0x00000000 : 0x00FFFFFF;
            context.fill(0, 0, width, height, (alpha << 24) | tint);
        }
        if (stage <= 1) drawCinematicBars(context);
        renderSoundCaption(context);
        if (stage == 1 && age < (reducedFlashes ? 5 : 14)) {
            int duration = reducedFlashes ? 5 : 14;
            int peakAlpha = reducedFlashes ? 42 : 128;
            int alpha = Math.max(0, (int) (peakAlpha * (1.0 - age / (double) duration)));
            context.fill(0, 0, width, height, (alpha << 24) | 0x00FFF2D6);
        }
        renderDialogue(context, mouseX, mouseY);
        super.render(context, mouseX, mouseY, delta);
    }

    private void drawCinematicBars(DrawContext context) {
        // As barras entram deslizando no primeiro plano da cena.
        float slide = stage == 0 ? Math.min(1.0F, age / 20.0F) : 1.0F;
        int bar = Math.round(Math.max(12, height / 16) * slide * (2.0F - slide));
        context.fill(0, 0, width, bar, 0xE9000000);
        context.fill(0, height - bar, width, height, 0xE9000000);
        context.fill(0, bar, width, bar + 1, 0x33E8D7B2);
        context.fill(0, height - bar - 1, width, height - bar, 0x33E8D7B2);
    }

    /** Legendas visuais dos efeitos sonoros, independentes do volume do jogo. */
    private void renderSoundCaption(DrawContext context) {
        if (!soundCaptions || age > 60) return;
        String key = switch (stage) {
            case 0 -> "introduction.verden.caption.city";
            case 1 -> "introduction.verden.caption.transition";
            case 2 -> "introduction.verden.caption.hall";
            case 6 -> "introduction.verden.caption.arrival";
            default -> null;
        };
        if (key == null) return;
        String caption = tr(key);
        int boxWidth = Math.min(width - 40, textRenderer.getWidth(caption) + 24);
        int left = (width - boxWidth) / 2;
        int top = Math.max(66, height / 5);
        context.fill(left, top, left + boxWidth, top + 22, 0xB20A1110);
        context.fill(left, top, left + boxWidth, top + 1, 0xFFD0AE70);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal(caption),
                width / 2, top + 7, 0xFFF4E9D2);
    }

    private void renderDialogue(DrawContext g, int mouseX, int mouseY) {
        int choiceStage = stage == 2 || stage == 4 ? 1 : 0;
        int baseHeight = Math.min(choiceStage == 1 ? 150 : PANEL_HEIGHT,
                IntroductionPanelPolicy.baseHeight(height, choiceStage == 1));
        List<String> lines = dialogueLines();
        int extra = IntroductionPanelPolicy.extraHeight(lines.size(), baseHeight, choiceStage == 1);
        int choiceTop = height - baseHeight - 8;
        int panelTop = choiceTop - extra;
        int panelLeft = Math.max(18, width / 14);
        int panelRight = width - panelLeft;
        g.fill(panelLeft - 3, panelTop + 5, panelRight + 3, height - 7, 0x99000000);
        g.fill(panelLeft - 1, panelTop + 2, panelRight + 1, height - 9, 0xD90B1118);
        g.fill(panelLeft, panelTop, panelRight, height - 10, 0xD91A2029);
        g.fill(panelLeft, panelTop, panelRight, panelTop + 2, 0xFFE7D2A4);
        g.fill(panelLeft, panelTop + 2, panelRight, panelTop + 3, 0x886F7F70);
        g.fill(panelLeft, panelTop + 3, panelLeft + 2, height - 10, 0xFF9B8057);
        g.fill(panelRight - 2, panelTop + 3, panelRight, height - 10, 0x665C725F);
        g.fill(panelLeft + 12, panelTop + 29, panelRight - 12, panelTop + 30, 0x665E705F);
        // Pequeno selo geométrico da cena, sem depender de texturas externas.
        g.fill(panelLeft + 8, panelTop + 12, panelLeft + 14, panelTop + 18, 0xFFB8955D);
        g.fill(panelLeft + 10, panelTop + 14, panelLeft + 12, panelTop + 16, 0xFFFFE7B7);
        String heading = switch (stage) {
            case 0 -> tr("introduction.verden.heading.0");
            case 1 -> tr("introduction.verden.heading.1");
            case 2, 3 -> tr("introduction.verden.heading.2");
            case 4, 5 -> tr("introduction.verden.heading.4");
            case 6 -> tr("introduction.verden.heading.6");
            default -> tr("introduction.verden.heading.default");
        };
        g.drawTextWithShadow(textRenderer, Text.literal(heading), panelLeft + 20, panelTop + 14, 0xFFFFDFA2);
        if (stage >= 2 && stage < 99) {
            g.drawTextWithShadow(textRenderer, Text.literal("LYS"), panelRight - 36, panelTop + 14, 0xFFD7DCCF);
        }
        int progressWidth = Math.max(24, Math.min(panelRight - panelLeft - 180, 140));
        g.fill(width / 2 - progressWidth / 2, panelTop + 19,
                width / 2 + progressWidth / 2, panelTop + 20, 0x665D6A5E);
        g.fill(width / 2 - progressWidth / 2, panelTop + 19,
                width / 2 - progressWidth / 2 + (int)(progressWidth * Math.min(1.0, (stage + 1) / 7.0)),
                panelTop + 20, 0xFFD0AE70);
        int line = 0;
        for (String shown : DialogueTextPolicy.reveal(lines, lines.size(), visibleCharacters(lines)))
            g.drawTextWithShadow(textRenderer, Text.literal(shown), panelLeft + 16,
                    panelTop + 34 + line++ * 12, 0xFFF0EEE8);

        if (stage == 2) {
            drawChoice(g, 0, tr("introduction.verden.choice.where"), choiceTop, mouseX, mouseY);
            drawChoice(g, 1, tr("introduction.verden.choice.who"), choiceTop, mouseX, mouseY);
            drawChoice(g, 2, tr("introduction.verden.choice.died"), choiceTop, mouseX, mouseY);
            drawChoice(g, 3, tr("introduction.verden.choice.dream"), choiceTop, mouseX, mouseY);
        } else if (stage == 4) {
            drawChoice(g, 0, tr("introduction.verden.choice.world"), choiceTop, mouseX, mouseY);
            drawChoice(g, 1, tr("introduction.verden.choice.magic"), choiceTop, mouseX, mouseY);
            drawChoice(g, 2, tr("introduction.verden.choice.peace"), choiceTop, mouseX, mouseY);
            drawChoice(g, 3, tr("introduction.verden.choice.death_again"), choiceTop, mouseX, mouseY);
        } else {
            String label = stage == 6 ? tr("introduction.verden.action.choose_name") : stage == 0 ? tr("introduction.verden.action.continue") :
                    stage == 1 ? tr("introduction.verden.action.open_eyes") : tr("introduction.verden.action.continue");
            drawButton(g, panelRight - 150, height - 38, 132, 19, label, mouseX, mouseY);
        }
        if (stage < 99) drawButton(g, 20, 12, SKIP_W, 17, tr("introduction.verden.action.skip"), mouseX, mouseY);
        // Opções de acessibilidade permanecem disponíveis durante toda a introdução.
        drawButton(g, 20, 32, 68, 16, soundEnabled ? tr("introduction.verden.accessibility.sound_on") : tr("introduction.verden.accessibility.sound_off"), mouseX, mouseY);
        drawButton(g, 94, 32, 96, 16, soundCaptions ? tr("introduction.verden.accessibility.captions_on") : tr("introduction.verden.accessibility.captions_off"), mouseX, mouseY);
        drawButton(g, width - 174, 12, 76, 16, fastText ? tr("introduction.verden.accessibility.fast_text") : tr("introduction.verden.accessibility.normal_text"), mouseX, mouseY);
        drawButton(g, width - 92, 12, 80, 16, reducedFlashes ? tr("introduction.verden.accessibility.reduced_flash") : tr("introduction.verden.accessibility.normal_flash"), mouseX, mouseY);
        String keyboardHint = stage == 2 || stage == 4
                ? tr("introduction.verden.hint.choices")
                : tr("introduction.verden.hint.advance");
        g.drawCenteredTextWithShadow(textRenderer, Text.literal(keyboardHint),
                width / 2, height - 13, 0xFFD5CCB8);
        if (waitingTimedOut) {
            g.drawCenteredTextWithShadow(textRenderer,
                    Text.translatable("introduction.verden.timeout"),
                    width / 2, panelTop + 100, 0xFFFFD18A);
        }
        if (waiting) g.drawCenteredTextWithShadow(textRenderer, Text.literal("…"), width / 2, height - 14, 0xFFFFFFFF);
    }

    private static String tr(String key) { return Text.translatable(key).getString(); }

    private String narrative() {
        return switch (stage) {
            case 0 -> tr("introduction.verden.stage.0");
            case 1 -> tr("introduction.verden.stage.1");
            case 2 -> tr("introduction.verden.stage.2");
            case 3 -> switch (choice) {
                case 0 -> tr("introduction.verden.stage.3.choice.0");
                case 1 -> tr("introduction.verden.stage.3.choice.1");
                case 2 -> tr("introduction.verden.stage.3.choice.2");
                default -> tr("introduction.verden.stage.3.choice.3");
            };
            case 4 -> tr("introduction.verden.stage.4");
            case 5 -> switch (choice) {
                case 0 -> tr("introduction.verden.stage.5.choice.0");
                case 1 -> tr("introduction.verden.stage.5.choice.1");
                case 2 -> tr("introduction.verden.stage.5.choice.2");
                default -> tr("introduction.verden.stage.5.choice.3");
            };
            case 6 -> tr("introduction.verden.stage.6");
            default -> "";
        };
    }

    private void drawChoice(DrawContext g, int index, String label, int panelTop, int mouseX, int mouseY) {
        int col = index % 2, row = index / 2;
        int panelLeft = Math.max(18, width / 14);
        int panelWidth = width - panelLeft * 2;
        int x = panelLeft + 12 + col * (panelWidth / 2);
        int y = panelTop + 88 + row * 18;
        drawButton(g, x, y, (panelWidth - 36) / 2, 17, label, mouseX, mouseY);
    }

    private void drawButton(DrawContext g, int x, int y, int w, int h, String label, int mouseX, int mouseY) {
        boolean hover = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
        int face = hover ? 0xFF806C4D : 0xFF465348;
        g.fill(x + 2, y + 2, x + w + 2, y + h + 2, 0x88000000);
        g.fill(x, y, x + w, y + h, 0xFF101713);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, face);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, 0xFFE3C78B);
        g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, 0xFF292D27);
        g.fill(x + 1, y + 2, x + 2, y + h - 2, hover ? 0xFFFFE2A8 : 0xFF8D9B7F);
        g.drawCenteredTextWithShadow(textRenderer, Text.literal(label), x + w / 2, y + (h - 8) / 2, 0xFFFFF1D4);
    }

    private List<String> dialogueLines() {
        int textWidth = width - Math.max(18, width / 14) * 2 - 32;
        return DialogueTextPolicy.wrap(narrative(), textWidth, textRenderer::getWidth);
    }

    private int visibleCharacters(List<String> lines) {
        int total = DialogueTextPolicy.length(lines, lines.size());
        return textSkipped ? total : Math.min(total, age / (fastText ? 1 : 2) + 1);
    }

    /** Completa a fala em andamento; devolve false se ela já estava inteira. */
    private boolean completeText() {
        List<String> lines = dialogueLines();
        if (visibleCharacters(lines) >= DialogueTextPolicy.length(lines, lines.size())) return false;
        textSkipped = true;
        return true;
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || waiting) return true;
        if (mouseY >= 32 && mouseY <= 48 && mouseX >= 20 && mouseX <= 88) {
            soundEnabled = !soundEnabled;
            if (soundEnabled) playStageSound(stage); else stopActiveSound();
            return true;
        }
        if (mouseY >= 32 && mouseY <= 48 && mouseX >= 94 && mouseX <= 190) {
            soundCaptions = !soundCaptions;
            return true;
        }
        if (mouseY >= 12 && mouseY <= 28 && mouseX >= width - 174 && mouseX <= width - 98) {
            fastText = !fastText;
            return true;
        }
        if (mouseY >= 12 && mouseY <= 28 && mouseX >= width - 92 && mouseX <= width - 12) {
            reducedFlashes = !reducedFlashes;
            return true;
        }
        if (mouseX >= 20 && mouseX <= 20 + SKIP_W && mouseY >= 12 && mouseY <= 29) {
            requestAction(-1, -1);
            return true;
        }
        // Mesma altura usada no desenho, para o clique cair sobre o botão visível.
        int panelTop = height - IntroductionPanelPolicy.baseHeight(height, stage == 2 || stage == 4) - 8;
        if (stage == 2 || stage == 4) {
            for (int i = 0; i < 4; i++) {
                int panelLeft = Math.max(18, width / 14);
                int panelWidth = width - panelLeft * 2;
                int x = panelLeft + 12 + (i % 2) * (panelWidth / 2);
                int y = panelTop + 88 + (i / 2) * 18;
                if (mouseX >= x && mouseX <= x + (panelWidth - 36) / 2 && mouseY >= y && mouseY <= y + 17) {
                    requestAction(stage, i);
                    return true;
                }
            }
        } else {
            int x = width - 198, y = height - 48;
            if (mouseX >= x && mouseX <= x + 162 && mouseY >= y && mouseY <= y + 22) {
                requestAction(stage, -1);
                return true;
            }
        }
        completeText(); // Clique fora dos botões revela a fala inteira.
        return true;
    }

    /** Controles equivalentes por teclado para escolhas, avanço e opções de acessibilidade. */
    @Override public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (waiting) return true;
        if (keyCode == GLFW.GLFW_KEY_F) {
            fastText = !fastText;
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_R) {
            reducedFlashes = !reducedFlashes;
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_C) {
            soundCaptions = !soundCaptions;
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_M) {
            soundEnabled = !soundEnabled;
            if (soundEnabled) {
                playStageSound(stage);
            } else {
                stopActiveSound();
            }
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) return true;
        if (keyCode == GLFW.GLFW_KEY_S) {
            requestAction(-1, -1);
            return true;
        }
        if (stage == 2 || stage == 4) {
            int selected = switch (keyCode) {
                case GLFW.GLFW_KEY_1, GLFW.GLFW_KEY_KP_1 -> 0;
                case GLFW.GLFW_KEY_2, GLFW.GLFW_KEY_KP_2 -> 1;
                case GLFW.GLFW_KEY_3, GLFW.GLFW_KEY_KP_3 -> 2;
                case GLFW.GLFW_KEY_4, GLFW.GLFW_KEY_KP_4 -> 3;
                default -> -1;
            };
            if (selected >= 0) {
                requestAction(stage, selected);
                return true;
            }
        }
        if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER
                || keyCode == GLFW.GLFW_KEY_SPACE) {
            // O primeiro toque completa a fala; o seguinte avança.
            if (completeText() || stage == 2 || stage == 4) return true;
            requestAction(stage, -1);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void requestAction(int requestedStage, int requestedChoice) {
        waiting = true;
        waitingTicks = 0;
        waitingTimedOut = false;
        ClientPlayNetworking.send(new VerdenIntroductionActionPayload(requestedStage, requestedChoice));
    }

    @Override public boolean shouldPause() { return false; }
    @Override public boolean shouldCloseOnEsc() { return false; }
}
