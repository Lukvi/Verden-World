package io.github.lukvi.verdenworld.core;

/** Geometria da bússola do topo da tela, na convenção de ângulos do Minecraft (0 = sul). */
public final class CompassPolicy {
    /** Metade do campo mostrado pela barra, em graus. */
    public static final float HALF_FIELD = 90F;
    /** Desvio máximo para um lugar contar como "o que você está olhando". */
    public static final float FOCUS = 7F;

    private CompassPolicy() { }

    public static float wrap(float degrees) {
        float value = degrees % 360F;
        if (value >= 180F) value -= 360F;
        if (value < -180F) value += 360F;
        return value;
    }

    /** Diferença entre a direção do alvo e para onde o jogador olha; negativo fica à esquerda. */
    public static float relative(double dx, double dz, float playerYaw) {
        return wrap((float) Math.toDegrees(Math.atan2(-dx, dz)) - playerYaw);
    }

    /** Posição horizontal, em pixels a partir do centro da barra. */
    public static int offset(float relative, int halfWidth) {
        return Math.round(Math.max(-HALF_FIELD, Math.min(HALF_FIELD, relative)) / HALF_FIELD * halfWidth);
    }

    public static boolean visible(float relative) { return Math.abs(relative) <= HALF_FIELD; }
}
