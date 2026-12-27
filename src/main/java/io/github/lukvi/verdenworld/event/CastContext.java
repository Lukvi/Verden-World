package io.github.lukvi.verdenworld.event;

/** Força, nível e tamanho da magia sendo lançada neste instante (servidor, uma por vez). */
final class CastContext {
    static int level = 1;
    static float power = 1.0F;
    static float size = 1.0F;

    private CastContext() { }

    static void set(int newLevel, float newPower, float newSize) {
        level = newLevel;
        power = newPower;
        size = newSize;
    }

    static void clear() {
        set(1, 1.0F, 1.0F);
    }
}
