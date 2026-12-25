package io.github.lukvi.verdenworld.core;

/** Medidas do painel de diálogo, compartilhadas pelo desenho e pelos cliques. */
public final class IntroductionPanelPolicy {
    private IntroductionPanelPolicy() { }

    public static int baseHeight(int screenHeight, boolean choices) {
        return Math.min(choices ? 150 : 112, Math.max(choices ? 138 : 96, screenHeight / 4));
    }

    /** Quanto o painel cresce para cima para a fala não ficar sob os botões. */
    public static int extraHeight(int lines, int baseHeight, boolean choices) {
        int textBottom = 34 + lines * 12;
        // Escolhas começam em +88; o botão de avanço fica 30 px acima da base.
        int limit = choices ? 88 : baseHeight - 30;
        return Math.max(0, textBottom + 2 - limit);
    }
}
