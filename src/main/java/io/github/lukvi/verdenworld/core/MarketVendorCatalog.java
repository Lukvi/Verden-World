package io.github.lukvi.verdenworld.core;

import java.util.List;

/**
 * Bancas atendidas por comerciantes físicos em capitais e povoados com praça.
 * Coordenadas relativas às localidades; são adaptações de gameplay, não pontos canônicos.
 */
public final class MarketVendorCatalog {
    public record Stall(String locationId, int index, int xOffset, int zOffset) {
        public String tag() {
            return "verden_market_vendor_" + locationId + "_" + index;
        }
    }

    private static final List<Stall> STALLS = List.of(
            new Stall("flerin", 0, 213, 56),
            new Stall("flerin", 1, 257, 56),
            new Stall("flerin", 2, 235, 103),
            new Stall("veroogh", 0, -117, 96),
            new Stall("veroogh", 1, -105, 96),
            new Stall("veroogh", 2, -93, 96),
            new Stall("jord", 0, -158, 111),
            new Stall("jord", 1, -145, 111),
            new Stall("jord", 2, -132, 111),
            // Villaes possui uma praça central aberta de 17×17 blocos.
            // Estas posições são adaptação de gameplay, não coordenadas canônicas.
            new Stall("villaes", 0, -5, -5),
            new Stall("villaes", 1, 5, -5),
            new Stall("villaes", 2, 0, 5)
    );

    /** Horário de atendimento em minutos locais do dia; adaptação de gameplay. */
    public static final int MINUTES_PER_DAY = 24 * 60;
    public static final int OPENING_MINUTE = 6 * 60;
    public static final int CLOSING_MINUTE = 20 * 60;
    public static final int ATTENTION_INTERVAL_TICKS = 20;
    public static final int STALL_REFRESH_INTERVAL_TICKS = 100;

    public static boolean shouldUpdateAttention(long worldTime) {
        return Math.floorMod(worldTime, ATTENTION_INTERVAL_TICKS) == 0L;
    }

    public static boolean shouldRefreshStalls(long worldTime) {
        return Math.floorMod(worldTime, STALL_REFRESH_INTERVAL_TICKS) == 0L;
    }

    /** Converte o relógio de 24.000 ticks do Minecraft para minutos do dia. */
    public static int minuteOfDay(long worldTimeOfDay) {
        long dayTime = Math.floorMod(worldTimeOfDay, 24000L);
        return (int) (dayTime * MINUTES_PER_DAY / 24000L);
    }

    public static boolean isOpenAt(int minuteOfDay) {
        int minute = Math.floorMod(minuteOfDay, MINUTES_PER_DAY);
        return minute >= OPENING_MINUTE && minute < CLOSING_MINUTE;
    }

    private MarketVendorCatalog() { }

    public static List<Stall> stalls() {
        return STALLS;
    }
}
