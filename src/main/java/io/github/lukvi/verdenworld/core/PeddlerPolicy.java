package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.List;

/** Mascates dos povoados sem banca de praça: quantos são e o que cada um leva. */
public final class PeddlerPolicy {
    private PeddlerPolicy() { }

    /** @param trade ofício no {@link ShopCatalog} */
    public record Ware(String trade, String sign) { }

    public static final List<Ware> WARES = List.of(new Ware("GROCER", "Mantimentos"),
            new Ware("GREENGROCER", "Frutas e Sementes"), new Ware("SPICES", "Temperos e Ervas"),
            new Ware("CANDLES", "Lampiões e Velas"), new Ware("LEATHER", "Couros"), new Ware("POTTER", "Louças"),
            new Ware("MAPS", "Mapas e Bússolas"), new Ware("ARCANE", "Curiosidades Arcanas"),
            new Ware("BAKERY", "Pães e Doces"));

    /** Povoados que ganham mascate: os que têm gente, menos os que já têm banca e a ilha de Maariz. */
    public static boolean visits(Location town) {
        if (town.pending || !town.isSettlement() || "Maariz".equalsIgnoreCase(town.region)) return false;
        return MarketVendorCatalog.stalls().stream().noneMatch(stall -> stall.locationId().equals(town.id));
    }

    /** Três nas capitais, um nos demais; sempre os mesmos para o mesmo lugar, sem repetir mercadoria. */
    public static List<Ware> wares(Location town) {
        int count = town.isCapital() ? 3 : 1, start = Math.floorMod(town.id.hashCode(), WARES.size());
        List<Ware> wares = new ArrayList<>();
        for (int i = 0; i < count; i++) wares.add(WARES.get((start + i * 2) % WARES.size()));
        return wares;
    }
}
