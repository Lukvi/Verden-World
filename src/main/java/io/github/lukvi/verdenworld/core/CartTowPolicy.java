package io.github.lukvi.verdenworld.core;

/** Reboque da carroça: ela segue quem puxa a uma distância fixa, como um carrinho com varais. */
public final class CartTowPolicy {
    /** Distância horizontal entre o centro da carroça e o de quem puxa. */
    public static final double HITCH_DISTANCE = 2.6;
    /** Deslocamento máximo por tick, para não atravessar blocos ao alcançar o cavalo. */
    public static final double MAX_STEP = 1.0;

    private CartTowPolicy() { }

    /** Passo horizontal e direção (graus, convenção do Minecraft). */
    public record Step(double dx, double dz, float yaw) { }

    /** @param dx e dz vetor da carroça até quem puxa; null quando não há folga a recolher. */
    public static Step follow(double dx, double dz) {
        return follow(dx, dz, HITCH_DISTANCE);
    }

    public static Step follow(double dx, double dz, double hitch) {
        double distance = Math.hypot(dx, dz);
        if (!Double.isFinite(distance) || distance <= hitch) return null;
        double move = Math.min(MAX_STEP, distance - hitch);
        float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        return new Step(dx / distance * move, dz / distance * move, yaw);
    }
}
