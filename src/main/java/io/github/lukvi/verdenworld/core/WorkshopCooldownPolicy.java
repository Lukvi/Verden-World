package io.github.lukvi.verdenworld.core;

/** Política de recarga das oficinas, independente das entidades do Minecraft. */
public final class WorkshopCooldownPolicy {
    private WorkshopCooldownPolicy() { }

    public static boolean canProduce(long worldTick, long lastProductionTick, long cooldownTicks) {
        if (cooldownTicks <= 0L) return false;
        if (lastProductionTick == Long.MIN_VALUE) return true;

        // Um relógio que voltou para trás inicia uma nova linha temporal do mundo.
        if (worldTick < lastProductionTick) return true;

        // Evita overflow ao calcular o instante mínimo da próxima produção.
        if (lastProductionTick > Long.MAX_VALUE - cooldownTicks) return false;
        return worldTick >= lastProductionTick + cooldownTicks;
    }
}
