package io.github.lukvi.verdenworld.core;

import java.util.List;

/**
 * Dezenove bancas atendidas por comerciantes físicos em Flerin, Veroogh, Jord e Villaes.
 * Coordenadas relativas às localidades; são adaptações de gameplay, não pontos canônicos.
 */
public final class MarketVendorCatalog {
    public record Stall(String locationId, int index, int xOffset, int zOffset) {
        public String tag() {
            return "verden_market_vendor_" + locationId + "_" + index;
        }
    }

    private static final List<Stall> STALLS = List.of(
            // Akhen, setor comercial de Flerin: seis bancas físicas; o NPC fica
            // na frente de cada toldo, sem ocupar o balcão ou o centro da banca.
            new Stall("flerin", 0, 213, 56),
            new Stall("flerin", 1, 257, 56),
            new Stall("flerin", 2, 213, 100),
            new Stall("flerin", 3, 257, 100),
            new Stall("flerin", 4, 235, 53),
            new Stall("flerin", 5, 235, 103),
            // Veroogh: cinco bancas na praça de mercado, com atendimento frontal.
            new Stall("veroogh", 0, -129, 96),
            new Stall("veroogh", 1, -117, 96),
            new Stall("veroogh", 2, -105, 96),
            new Stall("veroogh", 3, -93, 96),
            new Stall("veroogh", 4, -81, 96),
            // Jord: cinco bancas na praça de pedra escura.
            new Stall("jord", 0, -171, 111),
            new Stall("jord", 1, -158, 111),
            new Stall("jord", 2, -145, 111),
            new Stall("jord", 3, -132, 111),
            new Stall("jord", 4, -119, 111),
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
