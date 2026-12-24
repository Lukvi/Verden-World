package io.github.lukvi.verdenworld.client;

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

/**
 * Cutscene 3D com cenários construídos no mundo, câmera individual,
 * diálogos progressivos e controles de acessibilidade.
 */
public final class VerdenIntroductionScreen extends Screen {
    private static final int PANEL_HEIGHT = 190;
    private static final int ACTION_TIMEOUT_TICKS = 100;
    private final int stage;
    private final int choice;
    private int age;
    private boolean waiting;
    private boolean waitingTimedOut;
    private int waitingTicks;
    private boolean previousHudHidden;
    private int previousFov;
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
        previousHudHidden = client.options.hudHidden;
        previousFov = client.options.getFov().getValue();
        client.options.hudHidden = true;
        client.options.getFov().setValue(55);
    }

    @Override public void removed() {
        // O som pertence à etapa/tela atual. Ao pular, concluir ou trocar de
        // etapa, encerre-o junto com a interface para não vazar áudio da cena.
        stopActiveSound();
        if (client != null) {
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
        int bar = Math.max(12, height / 16);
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
        int panelTop = height - PANEL_HEIGHT - 10;
        g.fill(18, panelTop + 5, width - 18, height - 7, 0x99000000);
        g.fill(20, panelTop + 2, width - 20, height - 9, 0xD90B1118);
        g.fill(22, panelTop, width - 22, height - 10, 0xD91A2029);
        g.fill(22, panelTop, width - 22, panelTop + 2, 0xFFE7D2A4);
        g.fill(22, panelTop + 2, width - 22, panelTop + 3, 0x886F7F70);
        g.fill(22, panelTop + 3, 24, height - 10, 0xFF9B8057);
        g.fill(width - 24, panelTop + 3, width - 22, height - 10, 0x665C725F);
        g.fill(34, panelTop + 29, width - 34, panelTop + 30, 0x665E705F);
        // Pequeno selo geométrico da cena, sem depender de texturas externas.
        g.fill(30, panelTop + 12, 36, panelTop + 18, 0xFFB8955D);
        g.fill(32, panelTop + 14, 34, panelTop + 16, 0xFFFFE7B7);
        String heading = switch (stage) {
            case 0 -> tr("introduction.verden.heading.0");
            case 1 -> tr("introduction.verden.heading.1");
            case 2, 3 -> tr("introduction.verden.heading.2");
            case 4, 5 -> tr("introduction.verden.heading.4");
            case 6 -> tr("introduction.verden.heading.6");
            default -> tr("introduction.verden.heading.default");
        };
        g.drawTextWithShadow(textRenderer, Text.literal(heading), 42, panelTop + 14, 0xFFFFDFA2);
        if (stage >= 2 && stage < 99) {
            g.drawTextWithShadow(textRenderer, Text.literal("LYS"), width - 58, panelTop + 14, 0xFFD7DCCF);
        }
        int progressWidth = Math.max(24, Math.min(width - 100, 180));
        g.fill(width / 2 - progressWidth / 2, panelTop + 19,
                width / 2 + progressWidth / 2, panelTop + 20, 0x665D6A5E);
        g.fill(width / 2 - progressWidth / 2, panelTop + 19,
                width / 2 - progressWidth / 2 + (int)(progressWidth * Math.min(1.0, (stage + 1) / 7.0)),
                panelTop + 20, 0xFFD0AE70);
        String full = narrative();
        int visible = Math.min(full.length(), Math.max(1, age / (fastText ? 1 : 2) + 1));
        String shown = full.substring(0, visible);
        drawWrapped(g, shown, 38, panelTop + 34, width - 76,
                stage == 2 || stage == 4 ? 6 : 8, 13, 0xFFF0EEE8);

        if (stage == 2) {
            drawChoice(g, 0, tr("introduction.verden.choice.where"), panelTop, mouseX, mouseY);
            drawChoice(g, 1, tr("introduction.verden.choice.who"), panelTop, mouseX, mouseY);
            drawChoice(g, 2, tr("introduction.verden.choice.died"), panelTop, mouseX, mouseY);
            drawChoice(g, 3, tr("introduction.verden.choice.dream"), panelTop, mouseX, mouseY);
        } else if (stage == 4) {
            drawChoice(g, 0, tr("introduction.verden.choice.world"), panelTop, mouseX, mouseY);
            drawChoice(g, 1, tr("introduction.verden.choice.magic"), panelTop, mouseX, mouseY);
            drawChoice(g, 2, tr("introduction.verden.choice.peace"), panelTop, mouseX, mouseY);
            drawChoice(g, 3, tr("introduction.verden.choice.death_again"), panelTop, mouseX, mouseY);
        } else {
            String label = stage == 6 ? tr("introduction.verden.action.choose_name") : stage == 0 ? tr("introduction.verden.action.continue") :
                    stage == 1 ? tr("introduction.verden.action.open_eyes") : tr("introduction.verden.action.continue");
            drawButton(g, width - 198, height - 48, 162, 22, label, mouseX, mouseY);
        }
        if (stage < 99) drawButton(g, 30, 18, 92, 20, tr("introduction.verden.action.skip"), mouseX, mouseY);
        // Opções de acessibilidade permanecem disponíveis durante toda a introdução.
        drawButton(g, 30, 42, 78, 18, soundEnabled ? tr("introduction.verden.accessibility.sound_on") : tr("introduction.verden.accessibility.sound_off"), mouseX, mouseY);
        drawButton(g, 114, 42, 112, 18, soundCaptions ? tr("introduction.verden.accessibility.captions_on") : tr("introduction.verden.accessibility.captions_off"), mouseX, mouseY);
        drawButton(g, width - 194, 12, 82, 18, fastText ? tr("introduction.verden.accessibility.fast_text") : tr("introduction.verden.accessibility.normal_text"), mouseX, mouseY);
        drawButton(g, width - 106, 12, 94, 18, reducedFlashes ? tr("introduction.verden.accessibility.reduced_flash") : tr("introduction.verden.accessibility.normal_flash"), mouseX, mouseY);
        String keyboardHint = stage == 2 || stage == 4
                ? tr("introduction.verden.hint.choices")
                : tr("introduction.verden.hint.advance");
        g.drawCenteredTextWithShadow(textRenderer, Text.literal(keyboardHint),
                width / 2, height - 20, 0xFFD5CCB8);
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
        int x = 36 + col * ((width - 92) / 2);
        int y = panelTop + 118 + row * 23;
        drawButton(g, x, y, (width - 112) / 2, 21, label, mouseX, mouseY);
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

    private void drawWrapped(DrawContext g, String value, int x, int y, int maxWidth,
                             int maxLines, int lineHeight, int color) {
        StringBuilder line = new StringBuilder();
        int lines = 0;
        for (String word : value.split("\\s+")) {
            String candidate = line.isEmpty() ? word : line + " " + word;
            if (textRenderer.getWidth(candidate) <= maxWidth) {
                line.setLength(0); line.append(candidate);
            } else {
                if (lines >= maxLines) break;
                g.drawTextWithShadow(textRenderer, Text.literal(line.toString()), x, y + lines++ * lineHeight, color);
                line.setLength(0); line.append(word);
            }
        }
        if (!line.isEmpty() && lines < maxLines)
            g.drawTextWithShadow(textRenderer, Text.literal(line.toString()), x, y + lines * lineHeight, color);
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || waiting) return true;
        if (mouseY >= 42 && mouseY <= 60 && mouseX >= 30 && mouseX <= 108) {
            soundEnabled = !soundEnabled;
            if (soundEnabled) playStageSound(stage); else stopActiveSound();
            return true;
        }
        if (mouseY >= 42 && mouseY <= 60 && mouseX >= 114 && mouseX <= 226) {
            soundCaptions = !soundCaptions;
            return true;
        }
        if (mouseY >= 12 && mouseY <= 30 && mouseX >= width - 194 && mouseX <= width - 112) {
            fastText = !fastText;
            return true;
        }
        if (mouseY >= 12 && mouseY <= 30 && mouseX >= width - 106 && mouseX <= width - 12) {
            reducedFlashes = !reducedFlashes;
            return true;
        }
        if (mouseX >= 30 && mouseX <= 122 && mouseY >= 12 && mouseY <= 32) {
            requestAction(-1, -1);
            return true;
        }
        int panelTop = height - PANEL_HEIGHT - 10;
        if (stage == 2 || stage == 4) {
            for (int i = 0; i < 4; i++) {
                int x = 36 + (i % 2) * ((width - 92) / 2);
                int y = panelTop + 118 + (i / 2) * 23;
                if (mouseX >= x && mouseX <= x + (width - 112) / 2 && mouseY >= y && mouseY <= y + 21) {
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
