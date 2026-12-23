package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.network.VerdenIntroductionActionPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/**
 * Cutscene ilustrada com composição cinematográfica, movimento de câmera simulado,
 * iluminação em camadas, partículas, texto progressivo e escolhas acessíveis.
 */
public final class VerdenIntroductionScreen extends Screen {
    private static final int PANEL_HEIGHT = 190;
    private final int stage;
    private final int choice;
    private int age;
    private boolean waiting;
    private boolean previousHudHidden;
    private int previousFov;
    private static boolean fastText;
    private static boolean reducedFlashes;

    public VerdenIntroductionScreen(int stage, int choice) {
        super(Text.literal("Verden — Uma segunda vida"));
        this.stage = stage;
        this.choice = choice;
    }

    @Override protected void init() {
        super.init();
        previousHudHidden = client.options.hudHidden;
        previousFov = client.options.getFov().getValue();
        client.options.hudHidden = true;
        client.options.getFov().setValue(55);
    }

    @Override public void removed() {
        if (client != null) {
            client.options.hudHidden = previousHudHidden;
            client.options.getFov().setValue(previousFov);
        }
        super.removed();
    }

    @Override public void tick() {
        super.tick();
        age++;
    }

    /** Deixa o mundo Minecraft continuar visível atrás do diálogo durante o encontro 3D. */
    @Override public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // As cenas da cidade ainda usam a composição 2D; o salão é renderizado pelo mundo 3D real.
    }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        float t = age + delta;
        // A abertura urbana é desenhada antes dos overlays; no salão (stage >= 2)
        // mantemos o mundo 3D real visível atrás do diálogo e da entidade Lys.
        if (stage <= 1) renderCity(context, t);
        if (age < 18) {
            int alpha = Math.max(0, 210 - age * 12);
            int tint = stage <= 1 ? 0x00000000 : 0x00FFFFFF;
            context.fill(0, 0, width, height, (alpha << 24) | tint);
        }
        if (stage <= 1) drawCinematicBars(context);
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

    private void renderCity(DrawContext g, float t) {
        g.fillGradient(0, 0, width, height, stage == 0 ? 0xFF526A80 : 0xFF25354A, 0xFF101722);
        int horizon = (int)(height * 0.59f);
        // Céu em camadas: luz urbana distante e nuvens alongadas.
        g.fillGradient(0, 0, width, horizon, stage == 0 ? 0xFF74899A : 0xFF28364A, 0xFF34465A);
        for (int i = 0; i < 6; i++) {
            int x = Math.floorMod(i * 173 + (int)(t * (stage == 0 ? 0.12f : 0.3f)), width + 180) - 90;
            int y = 42 + i * 19;
            g.fill(x, y, x + 95 + i * 12, y + 3, 0x228EABB8);
            g.fill(x + 20, y + 5, x + 125, y + 7, 0x168EABB8);
        }
        // Fachadas com profundidade e janelas acesas.
        for (int i = 0; i < 12; i++) {
            int baseX = i * (width / 10) - width / 12;
            int drift = (int)(Math.sin(t * 0.006 + i) * (stage == 0 ? 2 : 5));
            int x = baseX + drift;
            int w = width / 11 + 12;
            int h = height / 5 + Math.floorMod(i * 37, Math.max(50, height / 3));
            int top = horizon - h;
            int facade = (i % 2 == 0) ? 0xFF263544 : 0xFF1D2B39;
            g.fill(x, top, x + w, horizon + 10, facade);
            g.fill(x, top, x + w, top + 4, 0xFF66727B);
            g.fill(x + 4, top + 4, x + 7, horizon, 0x33202A35);
            for (int wy = top + 13; wy < horizon - 8; wy += 22) {
                for (int wx = x + 10; wx < x + w - 7; wx += 17) {
                    int light = ((wx + wy + i) % 3 == 0) ? 0xFFD9C69A : 0xFF71818B;
                    g.fill(wx, wy, wx + 7, wy + 11, stage == 0 ? light : 0xFF46515D);
                }
            }
        }
        // Rua em perspectiva.
        g.fill(0, horizon, width, height, 0xFF252B31);
        g.fill(width / 2 - 2, horizon, width / 2 + 2, height, 0xFFB7B4A8);
        g.fill(width / 2 - 1, horizon + 42, width / 2 + 1, height, 0xFFDAD2B8);
        g.fill(width / 2 - width / 3, horizon + 2, width / 2 + width / 3, horizon + 5, 0xFF424A50);
        for (int i = 0; i < 7; i++) {
            int y = horizon + 24 + i * 34;
            int half = 3 + i * 8;
            g.fill(width / 2 - half, y, width / 2 + half, y + 2 + i / 2, 0x667C8589);
        }
        // Silhuetas distantes de pedestres.
        for (int i = 0; i < 5; i++) {
            int px = width / 2 - 120 + i * 58 + (int)Math.sin(t * .025 + i) * 5;
            int py = horizon + 18 + (i % 2) * 14;
            g.fill(px - 3, py - 12, px + 3, py - 6, 0xFF111820);
            g.fill(px - 4, py - 6, px + 4, py + 7, 0xFF111820);
            g.fill(px - 3, py + 7, px - 1, py + 14, 0xFF111820);
            g.fill(px + 1, py + 7, px + 3, py + 14, 0xFF111820);
        }
        if (stage == 0) {
            // Vitrine de livraria e cartaz de exposição medieval: pequeno detalhe da vida anterior.
            int sx = width - 132, sy = horizon - 74;
            g.fill(sx - 5, sy - 5, sx + 92, sy + 62, 0xFF17212A);
            g.fill(sx, sy, sx + 87, sy + 57, 0xFF9A8060);
            g.fill(sx + 5, sy + 5, sx + 82, sy + 52, 0xFF263746);
            g.fill(sx + 22, sy + 24, sx + 65, sy + 46, 0xFFB6A47C);
            g.fill(sx + 31, sy + 11, sx + 56, sy + 25, 0xFFD5C6A1);
            g.fill(sx + 36, sy + 4, sx + 51, sy + 14, 0xFFD5C6A1);
            g.fill(sx + 39, sy + 32, sx + 46, sy + 46, 0xFF34485A);
            g.fill(sx + 10, sy + 48, sx + 77, sy + 51, 0xFFDFC99C);
            // Protagonista em primeiro plano, sem impor gênero ou aparência.
            int bob = (int)Math.sin(t * .12f) * 2;
            int px = width / 2, py = (int)(height * .72f) + bob;
            g.fill(px - 9, py - 34, px + 9, py - 16, 0xFF121820);
            g.fill(px - 13, py - 16, px + 13, py + 25, 0xFF17212A);
            g.fill(px - 11, py + 22, px - 5, py + 47, 0xFF10171D);
            g.fill(px + 5, py + 22, px + 11, py + 47, 0xFF10171D);
            g.fill(px - 19, py - 12, px - 13, py + 18, 0xFF17212A);
            g.fill(px + 13, py - 12, px + 19, py + 18, 0xFF17212A);
            // Reflexos da cidade no asfalto.
            for (int i = 0; i < 8; i++) {
                int x = Math.floorMod(i * 131 + (int)(t * .35f), width);
                g.fill(x, horizon + 40 + i * 12, x + 18 + i * 2, horizon + 42 + i * 12, 0x337E9AA8);
            }
        } else {
            // Faróis avançam em direção à câmera; o clarão é uma transição, não uma cena gráfica.
            float approach = Math.min(1f, t / 80f);
            int carY = horizon + 25 + (int)(approach * (height * .25f));
            int carW = 38 + (int)(approach * width * .18f);
            int carH = 15 + (int)(approach * 35);
            int cx = width / 2 + (int)(Math.sin(t * .04f) * 9);
            g.fill(cx - carW / 2, carY, cx + carW / 2, carY + carH, 0xFF111923);
            g.fill(cx - carW / 2 + 4, carY + 3, cx + carW / 2 - 4, carY + carH / 2, 0xFF354653);
            g.fill(cx - carW / 2, carY + carH - 5, cx - carW / 2 + 8, carY + carH, 0xFFB84D36);
            g.fill(cx + carW / 2 - 8, carY + carH - 5, cx + carW / 2, carY + carH, 0xFFB84D36);
            int glow = 0x44FFF1C4;
            g.fill(cx - carW / 2 - 28, carY + carH / 3, cx - carW / 2 + 9, carY + carH / 3 + 12, glow);
            g.fill(cx + carW / 2 - 9, carY + carH / 3, cx + carW / 2 + 28, carY + carH / 3 + 12, glow);
            int flash = Math.max(0, Math.min(150, (int)(Math.sin(t * .055f) * 80 + t * 1.2f)));
            if (reducedFlashes) flash = flash / 4;
            g.fill(0, 0, width, height, (Math.min(190, flash) << 24) | 0x00FFF1D6);
            if (t > 75) g.fill(0, 0, width, height, Math.min(255, (int)((t - 75) * 7)) << 24 | 0x00FFFFFF);
        }
        // Vinheta discreta para conduzir o olhar ao centro.
        g.fill(0, 0, width, 12, 0x22000000);
        g.fill(0, height - 16, width, height, 0x33000000);
    }

    private void renderHall(DrawContext g, float t) {
        g.fillGradient(0, 0, width, height, 0xFFFFFEF7, 0xFFB9C7D2);
        int horizon = (int)(height * .68f);
        // Claridade central pulsante e raios verticais.
        int pulse = 24 + (int)(Math.sin(t * .035f) * 12);
        int cx = width / 2;
        g.fill(cx - width / 3, 0, cx + width / 3, horizon, 0x18FFFFFF);
        for (int i = 0; i < 13; i++) {
            int x = i * width / 12;
            int alpha = 12 + Math.floorMod(i * 11 + (int)t, 18);
            g.fill(x, 0, x + 2, horizon, (alpha << 24) | 0x00FFFFFF);
        }
        // Colunas altas e bases em perspectiva.
        for (int i = 0; i < 8; i++) {
            int x = 18 + i * Math.max(1, (width - 36) / 7);
            int colW = Math.max(12, width / 48);
            int top = 35 + Math.abs(i - 4) * 9;
            g.fill(x - 7, top - 5, x + colW + 7, top + 3, 0x99FFFFFF);
            g.fill(x, top, x + colW, horizon - 12, 0x66FFFFFF);
            g.fill(x - 5, horizon - 14, x + colW + 5, horizon - 6, 0x99FFFFFF);
            g.fill(x + 3, top + 4, x + 5, horizon - 18, 0x33A3B4C2);
        }
        // Arcos sugeridos por linhas sobrepostas.
        for (int i = 0; i < 5; i++) {
            int y = 58 + i * 17;
            g.fill(width / 8, y, width * 7 / 8, y + 2, 0x22FFFFFF);
        }
        // Piso de mármore com linhas convergindo ao centro.
        g.fill(0, horizon, width, height, 0x44FFFFFF);
        for (int i = 0; i < 9; i++) {
            int y = horizon + 8 + i * 22;
            g.fill(0, y, width, y + 1, 0x33879BAA);
        }
        for (int i = 0; i < 9; i++) {
            int x = i * width / 8;
            g.fill(cx + (x - cx) / 5, horizon, x, height, 0x22879BAA);
        }
        // Lys é sugerida como presença de luz, sem estabelecer aparência física canônica.
        int ly = horizon - 100 + (int)(Math.sin(t * .025f) * 3);
        int aura = 0x22FFFFFF;
        g.fill(cx - 92, ly - 85, cx + 92, ly + 115, aura);
        g.fill(cx - 66, ly - 72, cx + 66, ly + 90, 0x33FFFFFF);
        g.fill(cx - 26, ly - 82, cx + 26, ly - 50, 0xAAFFFFFF);
        g.fill(cx - 35, ly - 48, cx + 35, ly + 44, 0x66FFFFFF);
        g.fill(cx - 54, ly - 18, cx + 54, ly + 2, 0x33FFF7D6);
        g.fill(cx - 28, ly + 42, cx - 8, ly + 100, 0x44FFFFFF);
        g.fill(cx + 8, ly + 42, cx + 28, ly + 100, 0x44FFFFFF);
        for (int i = 0; i < 26; i++) {
            int px = Math.floorMod(i * 97 + (int)(t * (0.4f + (i % 4) * .18f)), width);
            int py = Math.floorMod(i * 53 - (int)(t * (0.5f + (i % 3) * .2f)), Math.max(1, horizon));
            int size = i % 4 == 0 ? 3 : 1;
            g.fill(px, py, px + size, py + size, 0x99FFFFFF);
        }
        // Reflexo luminoso suave sob a presença.
        g.fill(cx - 100, horizon - 4, cx + 100, horizon + 2, 0x22FFFFFF);
        g.fill(0, 0, width, height, 0x0AFFFFFF);
    }

    private void renderDialogue(DrawContext g, int mouseX, int mouseY) {
        int panelTop = height - PANEL_HEIGHT - 10;
        g.fill(22, panelTop + 3, width - 22, height - 10, 0xB9161922);
        g.fill(22, panelTop, width - 22, panelTop + 2, 0xFFD7C18F);
        g.fill(22, panelTop + 2, 24, height - 10, 0x887E6948);
        String heading = switch (stage) {
            case 0 -> "UM DIA COMUM";
            case 1 -> "O ÚLTIMO INSTANTE";
            case 2, 3 -> "O SALÃO DE LYS";
            case 4, 5 -> "UMA PROPOSTA";
            case 6 -> "UMA NOVA JORNADA";
            default -> "VERDEN";
        };
        g.drawTextWithShadow(textRenderer, Text.literal(heading), 36, panelTop + 14, 0xFFFFDFA2);
        String full = narrative();
        int visible = Math.min(full.length(), Math.max(1, age / (fastText ? 1 : 2) + 1));
        String shown = full.substring(0, visible);
        drawWrapped(g, shown, 38, panelTop + 34, width - 76,
                stage == 2 || stage == 4 ? 6 : 8, 13, 0xFFF0EEE8);

        if (stage == 2) {
            drawChoice(g, 0, "Onde estou?", panelTop, mouseX, mouseY);
            drawChoice(g, 1, "Quem é você?", panelTop, mouseX, mouseY);
            drawChoice(g, 2, "Eu morri?", panelTop, mouseX, mouseY);
            drawChoice(g, 3, "Isso é um sonho?", panelTop, mouseX, mouseY);
        } else if (stage == 4) {
            drawChoice(g, 0, "Conte sobre o mundo.", panelTop, mouseX, mouseY);
            drawChoice(g, 1, "E quanto à magia?", panelTop, mouseX, mouseY);
            drawChoice(g, 2, "Posso viver em paz?", panelTop, mouseX, mouseY);
            drawChoice(g, 3, "E se eu morrer de novo?", panelTop, mouseX, mouseY);
        } else {
            String label = stage == 6 ? "Escolher meu nome" : stage == 0 ? "Continuar" :
                    stage == 1 ? "Abrir os olhos" : "Continuar";
            drawButton(g, width - 198, height - 48, 162, 22, label, mouseX, mouseY);
        }
        if (stage < 99) drawButton(g, 30, 18, 92, 20, "Pular cena", mouseX, mouseY);
        // Opções de acessibilidade permanecem disponíveis durante toda a introdução.
        drawButton(g, width - 194, 12, 82, 18, fastText ? "Texto rápido" : "Texto normal", mouseX, mouseY);
        drawButton(g, width - 106, 12, 94, 18, reducedFlashes ? "Flash reduzido" : "Flash normal", mouseX, mouseY);
        String keyboardHint = stage == 2 || stage == 4
                ? "1–4: escolher  ·  F: texto  ·  R: flashes  ·  S: pular"
                : "Enter/Espaço: avançar  ·  F: texto  ·  R: flashes  ·  S: pular";
        g.drawCenteredTextWithShadow(textRenderer, Text.literal(keyboardHint),
                width / 2, height - 20, 0xFFD5CCB8);
        if (waiting) g.drawCenteredTextWithShadow(textRenderer, Text.literal("…"), width / 2, height - 14, 0xFFFFFFFF);
    }

    private String narrative() {
        return switch (stage) {
            case 0 -> "A cidade segue seu ritmo. Pessoas passam apressadas, carros cruzam as ruas e você caminha sem imaginar que aquele dia será diferente de todos os outros. Por um instante, algo familiar chama sua atenção…";
            case 1 -> "Um ruído repentino. Luzes se aproximam rápido demais. Você tenta reagir, mas tudo acontece num instante. O som da cidade desaparece. Depois, só resta silêncio.";
            case 2 -> "Uma voz tranquila chega antes que você consiga entender o lugar. Calma. Você está seguro agora. Sei que deve estar assustado… e prometo tentar explicar tudo sem transformar isso numa palestra interminável.";
            case 3 -> switch (choice) {
                case 0 -> "Você está em um lugar de passagem, longe de tudo que conhece. Eu sei que não é exatamente uma resposta muito útil. Vamos por partes, está bem?";
                case 1 -> "Meu nome é Lys. Sou a deusa da vida e da luz. E, antes que pergunte, sim: eu sei que isso parece impossível. Também sei que você tem muitas perguntas.";
                case 2 -> "Sim. Sinto muito. Você morreu no seu mundo. Não vou fingir que isso é pouca coisa, nem pedir que aceite tudo de uma vez.";
                default -> "Se fosse um sonho, eu provavelmente teria escolhido uma decoração menos… branca. Mas não, isso está acontecendo. Você pode me perguntar o que quiser.";
            };
            case 4 -> "Existe um mundo chamado Verden. Ele tem cidades antigas, povos diferentes, florestas, mares, perigos e muitas possibilidades. Não vou escolher quem você será. Essa decisão continua sendo sua.";
            case 5 -> switch (choice) {
                case 0 -> "Verden não é um cenário feito para uma única história. Há lugares movimentados, comunidades pequenas, caminhos difíceis e cantos tranquilos. Você poderá descobrir tudo no seu próprio ritmo.";
                case 1 -> "A magia existe em Verden, mas não vou prometer que seja simples ou segura. Você poderá conhecê-la durante sua jornada, sem precisar decidir tudo agora.";
                case 2 -> "Pode tentar construir uma vida tranquila, sim. Não existe uma obrigação de se tornar herói, salvar reinos ou aceitar uma missão só porque chegou aqui.";
                default -> "Não tenho uma resposta que torne essa pergunta leve. Não quero assustar você, mas também não vou mentir. Por enquanto, concentre-se na oportunidade que está diante de você.";
            };
            case 6 -> "Não precisa ter todas as respostas agora. Escolha seu próprio caminho, conheça esse mundo e descubra o que deseja fazer dele. E… seja bem-vindo a Verden.";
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
        g.fill(x, y, x + w, y + h, hover ? 0xFF806544 : 0xFF514637);
        g.fill(x, y, x + w, y + 1, 0xFFE3C78B);
        g.fill(x, y + h - 1, x + w, y + h, 0xFF30271C);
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
        if (mouseY >= 12 && mouseY <= 30 && mouseX >= width - 194 && mouseX <= width - 112) {
            fastText = !fastText;
            return true;
        }
        if (mouseY >= 12 && mouseY <= 30 && mouseX >= width - 106 && mouseX <= width - 12) {
            reducedFlashes = !reducedFlashes;
            return true;
        }
        if (mouseX >= 30 && mouseX <= 122 && mouseY >= 12 && mouseY <= 32) {
            waiting = true;
            ClientPlayNetworking.send(new VerdenIntroductionActionPayload(-1, -1));
            return true;
        }
        int panelTop = height - PANEL_HEIGHT - 10;
        if (stage == 2 || stage == 4) {
            for (int i = 0; i < 4; i++) {
                int x = 36 + (i % 2) * ((width - 92) / 2);
                int y = panelTop + 118 + (i / 2) * 23;
                if (mouseX >= x && mouseX <= x + (width - 112) / 2 && mouseY >= y && mouseY <= y + 21) {
                    waiting = true;
                    ClientPlayNetworking.send(new VerdenIntroductionActionPayload(stage, i));
                    return true;
                }
            }
        } else {
            int x = width - 198, y = height - 48;
            if (mouseX >= x && mouseX <= x + 162 && mouseY >= y && mouseY <= y + 22) {
                waiting = true;
                ClientPlayNetworking.send(new VerdenIntroductionActionPayload(stage, -1));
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
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) return true;
        if (keyCode == GLFW.GLFW_KEY_S) {
            waiting = true;
            ClientPlayNetworking.send(new VerdenIntroductionActionPayload(-1, -1));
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
                waiting = true;
                ClientPlayNetworking.send(new VerdenIntroductionActionPayload(stage, selected));
                return true;
            }
        }
        if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER
                || keyCode == GLFW.GLFW_KEY_SPACE) {
            waiting = true;
            ClientPlayNetworking.send(new VerdenIntroductionActionPayload(stage, -1));
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override public boolean shouldPause() { return false; }
    @Override public boolean shouldCloseOnEsc() { return false; }
}
