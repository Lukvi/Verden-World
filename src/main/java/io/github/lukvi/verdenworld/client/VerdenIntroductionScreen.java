package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.network.VerdenIntroductionActionPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Introdução cinematográfica jogável: cidade, transição, encontro com Lys e despedida. */
public final class VerdenIntroductionScreen extends Screen {
    private static final int PANEL_HEIGHT = 112;
    private final int stage;
    private final int choice;
    private boolean waiting;

    public VerdenIntroductionScreen(int stage, int choice) {
        super(Text.literal("Uma segunda vida"));
        this.stage = stage;
        this.choice = choice;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackdrop(context);
        if (stage <= 1) renderModernScene(context);
        else renderWhiteHall(context);

        int panelTop = height - PANEL_HEIGHT - 18;
        context.fill(18, panelTop, width - 18, height - 18, 0xE9151720);
        context.fill(18, panelTop, width - 18, panelTop + 2, 0xFFE3C78B);

        String heading = switch (stage) {
            case 0 -> "UM DIA COMUM";
            case 1 -> "O ÚLTIMO INSTANTE";
            case 2, 3 -> "UM LUGAR QUE NÃO DEVERIA EXISTIR";
            case 4, 5 -> "UMA PROPOSTA";
            case 6 -> "UMA NOVA JORNADA";
            default -> "VERDEN";
        };
        context.drawTextWithShadow(textRenderer, Text.literal(heading),
                34, panelTop + 12, 0xFFFFDFA2);

        String narrative = narrative();
        drawWrapped(context, narrative, 34, panelTop + 31, width - 68, 3, 12, 0xFFF0EEE8);

        if (stage == 2) {
            drawChoice(context, 0, "Onde estou?", panelTop, mouseX, mouseY);
            drawChoice(context, 1, "Quem é você?", panelTop, mouseX, mouseY);
            drawChoice(context, 2, "Eu morri?", panelTop, mouseX, mouseY);
            drawChoice(context, 3, "Isso é um sonho?", panelTop, mouseX, mouseY);
        } else if (stage == 4) {
            drawChoice(context, 0, "Conte sobre o mundo.", panelTop, mouseX, mouseY);
            drawChoice(context, 1, "E quanto à magia?", panelTop, mouseX, mouseY);
            drawChoice(context, 2, "Posso viver em paz?", panelTop, mouseX, mouseY);
            drawChoice(context, 3, "E se eu morrer de novo?", panelTop, mouseX, mouseY);
        } else {
            String button = stage == 6 ? "Começar minha jornada" : stage == 0 ? "Continuar" :
                    stage == 1 ? "Abrir os olhos" : "Continuar";
            drawButton(context, width - 190, height - 48, 154, 22, button, mouseX, mouseY);
        }

        if (stage < 99) {
            drawButton(context, 30, 18, 92, 20, "Pular cena", mouseX, mouseY);
        }
        if (waiting) {
            context.drawCenteredTextWithShadow(textRenderer, Text.literal("…"),
                    width / 2, height - 14, 0xFFFFFFFF);
        }
        super.render(context, mouseX, mouseY, delta);
    }

    private void renderBackdrop(DrawContext context) {
        if (stage <= 1) {
            context.fillGradient(0, 0, width, height, 0xFF182A3A, 0xFF080B12);
        } else {
            context.fillGradient(0, 0, width, height, 0xFFF4EBDD, 0xFFB9C6D1);
        }
    }

    private void renderModernScene(DrawContext context) {
        int horizon = height / 2 + 12;
        context.fill(0, horizon, width, height, stage == 0 ? 0xFF30333B : 0xFF151923);
        int buildingColor = stage == 0 ? 0xFF202A38 : 0xFF101722;
        for (int i = 0; i < 9; i++) {
            int x = i * (width / 8) - 20;
            int w = width / 9 + 12;
            int h = 70 + Math.floorMod(i * 47, Math.max(80, height / 3));
            context.fill(x, horizon - h, x + w, horizon, buildingColor);
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 2; col++) {
                    int wx = x + 9 + col * 18;
                    int wy = horizon - h + 12 + row * 22;
                    context.fill(wx, wy, wx + 7, wy + 9, stage == 0 ? 0xFFB6A47C : 0xFF59616C);
                }
            }
        }
        context.fill(width / 2 - 2, horizon + 18, width / 2 + 2, height, 0xFFB7B5AE);
        context.fill(width / 2 - 1, horizon + 52, width / 2 + 1, height, 0xFFDDD7C7);
        if (stage == 0) {
            // Silhueta simples do protagonista; aparência permanece livre para o jogador.
            int px = width / 2 - 8, py = horizon - 2;
            context.fill(px - 5, py - 24, px + 5, py - 14, 0xFF171820);
            context.fill(px - 7, py - 13, px + 7, py + 12, 0xFF171820);
            context.fill(px - 6, py + 11, px - 1, py + 30, 0xFF171820);
            context.fill(px + 1, py + 11, px + 6, py + 30, 0xFF171820);
        } else {
            context.fill(width / 2 - 150, horizon - 30, width / 2 + 150, horizon + 30, 0x44FFFFFF);
            context.fill(width / 2 - 80, horizon - 10, width / 2 + 80, horizon + 10, 0x99E6E9F0);
            context.fill(0, 0, width, height, 0x553D4961);
        }
    }

    private void renderWhiteHall(DrawContext context) {
        context.fill(0, 0, width, height, 0x22FFFFFF);
        int floor = height - PANEL_HEIGHT - 26;
        context.fill(0, floor - 24, width, floor + 12, 0x33FFFFFF);
        for (int i = 0; i < 7; i++) {
            int x = 30 + i * Math.max(1, (width - 60) / 6);
            context.fill(x, 46, x + 22, floor - 20, 0x55FFFFFF);
            context.fill(x - 5, 42, x + 27, 49, 0x77FFFFFF);
            context.fill(x - 5, floor - 24, x + 27, floor - 16, 0x77FFFFFF);
        }
        // Representação luminosa simbólica, sem fixar aparência física canônica para Lys.
        int cx = width / 2, cy = Math.max(100, floor / 2);
        context.fill(cx - 22, cy - 50, cx + 22, cy + 18, 0x33FFFFFF);
        context.fill(cx - 12, cy - 65, cx + 12, cy - 43, 0x66FFFFFF);
        context.fill(cx - 40, cy - 42, cx + 40, cy - 30, 0x22FFFFFF);
        context.fill(cx - 58, cy + 20, cx + 58, cy + 25, 0x22FFFFFF);
    }

    private String narrative() {
        return switch (stage) {
            case 0 -> "A cidade segue seu ritmo. Pessoas passam apressadas, carros cruzam as ruas e você caminha sem imaginar que aquele dia será diferente de todos os outros. Por um instante, algo familiar chama sua atenção…";
            case 1 -> "Um ruído repentino. Luzes se aproximam rápido demais. Você tenta reagir, mas tudo acontece num instante. O som da cidade desaparece. Depois, só resta silêncio.";
            case 2 -> "Uma voz tranquila chega antes que você consiga entender o lugar. "Calma. Você está seguro agora. Sei que deve estar assustado… e prometo tentar explicar tudo sem transformar isso numa palestra interminável."";
            case 3 -> switch (choice) {
                case 0 -> "Você está em um lugar de passagem, longe de tudo que conhece. "Eu sei que não é exatamente uma resposta muito útil. Vamos por partes, está bem?"";
                case 1 -> ""Meu nome é Lys. Sou a deusa da Luz. E, antes que pergunte, sim: eu sei que isso parece impossível. Também sei que você tem muitas perguntas."";
                case 2 -> ""Sim. Sinto muito. Você morreu no seu mundo. Não vou fingir que isso é pouca coisa, nem pedir que aceite tudo de uma vez."";
                default -> ""Se fosse um sonho, eu provavelmente teria escolhido uma decoração menos… branca. Mas não, isso está acontecendo. Você pode me perguntar o que quiser."";
            };
            case 4 -> ""Existe um mundo chamado Verden. Ele tem cidades antigas, povos diferentes, florestas, mares, perigos e muitas possibilidades. Não vou escolher quem você será. Essa decisão continua sendo sua."";
            case 5 -> switch (choice) {
                case 0 -> ""Verden não é um cenário feito para uma única história. Há lugares movimentados, comunidades pequenas, caminhos difíceis e cantos tranquilos. Você poderá descobrir tudo no seu próprio ritmo."";
                case 1 -> ""A magia existe em Verden, mas não vou prometer que seja simples ou segura. Você poderá conhecê-la durante sua jornada, sem precisar decidir tudo agora."";
                case 2 -> ""Pode tentar construir uma vida tranquila, sim. Não existe uma obrigação de se tornar herói, salvar reinos ou aceitar uma missão só porque chegou aqui."";
                default -> ""Não tenho uma resposta que torne essa pergunta leve. Não quero assustar você, mas também não vou mentir. Por enquanto, concentre-se na oportunidade que está diante de você."";
            };
            case 6 -> ""Não precisa ter todas as respostas agora. Escolha seu próprio caminho, conheça esse mundo e descubra o que deseja fazer dele. E… seja bem-vindo a Verden."";
            default -> "";
        };
    }

    private void drawChoice(DrawContext context, int index, String label, int panelTop, int mouseX, int mouseY) {
        int col = index % 2;
        int row = index / 2;
        int x = 34 + col * ((width - 86) / 2);
        int y = panelTop + 72 + row * 24;
        drawButton(context, x, y, (width - 104) / 2, 20, label, mouseX, mouseY);
    }

    private void drawButton(DrawContext context, int x, int y, int w, int h,
                            String label, int mouseX, int mouseY) {
        boolean hovered = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
        context.fill(x, y, x + w, y + h, hovered ? 0xFF79613F : 0xFF514637);
        context.fill(x, y, x + w, y + 1, 0xFFE3C78B);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal(label),
                x + w / 2, y + (h - 8) / 2, 0xFFFFF1D4);
    }

    private void drawWrapped(DrawContext context, String value, int x, int y, int maxWidth,
                             int maxLines, int lineHeight, int color) {
        StringBuilder line = new StringBuilder();
        int lines = 0;
        for (String word : value.split("\\s+")) {
            String candidate = line.isEmpty() ? word : line + " " + word;
            if (textRenderer.getWidth(candidate) <= maxWidth) {
                line.setLength(0);
                line.append(candidate);
            } else {
                if (lines >= maxLines) break;
                context.drawTextWithShadow(textRenderer, Text.literal(line.toString()), x, y + lines++ * lineHeight, color);
                line.setLength(0);
                line.append(word);
            }
        }
        if (!line.isEmpty() && lines < maxLines)
            context.drawTextWithShadow(textRenderer, Text.literal(line.toString()), x, y + lines * lineHeight, color);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || waiting) return true;
        if (mouseX >= 30 && mouseX <= 122 && mouseY >= 18 && mouseY <= 38) {
            waiting = true;
            ClientPlayNetworking.send(new VerdenIntroductionActionPayload(-1, -1));
            return true;
        }
        int panelTop = height - PANEL_HEIGHT - 18;
        if (stage == 2 || stage == 4) {
            for (int i = 0; i < 4; i++) {
                int col = i % 2, row = i / 2;
                int x = 34 + col * ((width - 86) / 2);
                int y = panelTop + 72 + row * 24;
                if (mouseX >= x && mouseX <= x + (width - 104) / 2
                        && mouseY >= y && mouseY <= y + 20) {
                    waiting = true;
                    ClientPlayNetworking.send(new VerdenIntroductionActionPayload(stage, i));
                    return true;
                }
            }
        } else {
            int x = width - 190, y = height - 48;
            if (mouseX >= x && mouseX <= x + 154 && mouseY >= y && mouseY <= y + 22) {
                waiting = true;
                ClientPlayNetworking.send(new VerdenIntroductionActionPayload(stage, -1));
                return true;
            }
        }
        return true;
    }

    @Override public boolean shouldPause() { return false; }
    @Override public boolean shouldCloseOnEsc() { return false; }
}
