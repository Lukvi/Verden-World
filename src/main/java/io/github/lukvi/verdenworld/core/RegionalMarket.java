package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Mercado regional determinístico: estoque oscila por dia e região; eventos locais
 * alteram oferta e procura. Valores são uma adaptação de gameplay, não preços canônicos.
 */
public final class RegionalMarket {
    private record Good(String id, String label, int baseStock, int basePrice, int group) { }
    private static final List<Good> GOODS = List.of(
            new Good("minecraft:wheat", "Trigo", 34, 1, 0),
            new Good("minecraft:bread", "Pão", 20, 2, 1),
            new Good("minecraft:oak_log", "Madeira", 18, 2, 2),
            new Good("minecraft:cod", "Peixe", 16, 2, 3),
            new Good("verden_world:travel_stew", "Ensopado de viagem", 8, 4, 1),
            new Good("minecraft:carrot", "Cenoura", 26, 1, 0),
            new Good("minecraft:cooked_chicken", "Frango assado", 12, 3, 1),
            new Good("minecraft:leather", "Couro", 10, 4, 2),
            new Good("verden_world:wooden_crate", "Caixote", 7, 5, 2),
            new Good("verden_world:tavern_stool", "Banqueta", 5, 6, 2),
            new Good("verden_world:tavern_table", "Mesa de taverna", 3, 10, 2),
            new Good("minecraft:bone_meal", "Farinha de osso", 9, 3, 0),
            new Good("minecraft:oak_planks", "Tábuas", 22, 2, 2),
            new Good("minecraft:baked_potato", "Batata assada", 16, 2, 1),
            new Good("minecraft:torch", "Tocha", 24, 2, 4)
    );
    private RegionalMarket() { }

    public static List<MarketQuote> snapshot(String regionId, long day, List<WorldEvent> events) {
        if (regionId == null || regionId.isBlank() || day < 1) throw new IllegalArgumentException("Mercado sem região/data");
        String region = regionId.trim().toLowerCase(Locale.ROOT);
        boolean trade = false, community = false, weather = false, travel = false, discovery = false;
        if (events != null) for (WorldEvent event : events) {
            if (!event.regionId().equals(region) || !event.includesDay(day)) continue;
            switch (event.category()) {
                case TRADE -> trade = true;
                case COMMUNITY -> community = true;
                case WEATHER -> weather = true;
                case TRAVEL -> travel = true;
                case DISCOVERY -> discovery = true;
                default -> { }
            }
        }

        List<MarketQuote> quotes = new ArrayList<>();
        for (Good good : GOODS) {
            int variation = Math.floorMod(31 * region.hashCode() + (int) (day * 17L) + good.id().hashCode(), 11) - 5;
            int stock = Math.max(0, good.baseStock() + variation);
            int price = good.basePrice();
            if (trade) { stock += 8; price--; }
            if (travel && (good.group() == 1 || good.group() == 3)) stock += 3;
            if (community && (good.group() == 0 || good.group() == 1)) { stock -= 6; price++; }
            if (weather && (good.group() == 0 || good.group() == 3)) { stock -= 8; price += 2; }
            // Expedições consomem material de iluminação; a oferta fica mais escassa.
            if (discovery && good.group() == 4) { stock -= 7; price++; }
            stock = Math.max(0, stock);
            if (stock < good.baseStock() / 2) price += 2;
            else if (stock < good.baseStock()) price++;
            else if (stock > good.baseStock() + 10) price--;
            quotes.add(new MarketQuote(good.id(), good.label(), stock, Math.max(1, price)));
        }
        return List.copyOf(quotes);
    }

    /** Recalcula a cotação quando compras e vendas alteram o estoque intradiário. */
    public static MarketQuote withStock(MarketQuote baseline, int currentStock) {
        int stock = Math.max(0, currentStock);
        int shortage = Math.max(0, baseline.stock() - stock);
        int surplus = Math.max(0, stock - baseline.stock());
        int price = baseline.priceMonters() + shortage / 5 - surplus / 5;
        return new MarketQuote(baseline.itemId(), baseline.label(), stock, Math.max(1, price));
    }

    public static String serialize(List<MarketQuote> quotes) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < quotes.size(); i++) {
            if (i > 0) out.append('|');
            MarketQuote quote = quotes.get(i);
            out.append(quote.label()).append('~').append(quote.stock()).append('~').append(quote.priceMonters());
        }
        return out.toString();
    }
}
