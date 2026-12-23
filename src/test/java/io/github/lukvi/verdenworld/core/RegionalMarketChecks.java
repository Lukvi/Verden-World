package io.github.lukvi.verdenworld.core;

import java.util.List;

/** Verifica que oferta e preço respondam aos acontecimentos locais. */
public final class RegionalMarketChecks {
    public static void main(String[] args) {
        var normal = RegionalMarket.snapshot("Flerin", 12, List.of());
        check(normal.size() == 9, "mercado regional oferece oito mercadorias");
        check(normal.stream().map(MarketQuote::itemId).distinct().count() == 9,
                "cada mercadoria tem identificador único");
        var trade = RegionalMarket.snapshot("Flerin", 12, List.of(event(WorldEvent.Category.TRADE)));
        var weather = RegionalMarket.snapshot("Flerin", 12, List.of(event(WorldEvent.Category.WEATHER)));
        check(trade.get(0).stock() == normal.get(0).stock() + 8, "feira aumenta oferta de trigo");
        check(trade.get(0).priceMonters() <= normal.get(0).priceMonters(), "feira reduz preço");
        check(weather.get(0).stock() == Math.max(0, normal.get(0).stock() - 8), "mau tempo reduz estoque de trigo");
        check(weather.get(0).priceMonters() > normal.get(0).priceMonters(), "mau tempo aumenta preço");
        check(normal.equals(RegionalMarket.snapshot("Flerin", 12, List.of())), "cotação é determinística no mesmo dia");
        check(normal.stream().anyMatch(q -> q.itemId().equals("minecraft:carrot")), "cenoura disponível no mercado");
        check(normal.stream().anyMatch(q -> q.itemId().equals("minecraft:cooked_chicken")), "frango assado disponível no mercado");
        check(normal.stream().anyMatch(q -> q.itemId().equals("minecraft:leather")), "couro disponível no mercado");
        check(normal.stream().anyMatch(q -> q.itemId().equals("verden_world:wooden_crate")), "caixote disponível no mercado");
        var stew = normal.stream().filter(q -> q.itemId().equals("verden_world:travel_stew")).findFirst().orElseThrow();
        var travel = RegionalMarket.snapshot("Flerin", 12, List.of(event(WorldEvent.Category.TRAVEL)));
        var travelStew = travel.stream().filter(q -> q.itemId().equals("verden_world:travel_stew")).findFirst().orElseThrow();
        check(travelStew.stock() == stew.stock() + 3, "movimento de viajantes aumenta estoque de ensopado");
        var tradeStew = RegionalMarket.snapshot("Flerin", 12, List.of(event(WorldEvent.Category.TRADE)))
                .stream().filter(q -> q.itemId().equals("verden_world:travel_stew")).findFirst().orElseThrow();
        check(tradeStew.stock() == stew.stock() + 8, "movimento comercial aumenta oferta de ensopado");
        var initial = normal.get(0);
        check(RegionalMarket.withStock(initial, initial.stock() - 5).priceMonters()
                == initial.priceMonters() + 1, "escassez causada por compras aumenta preço");
        check(RegionalMarket.withStock(initial, initial.stock() + 5).priceMonters()
                == Math.max(1, initial.priceMonters() - 1), "excesso causado por vendas reduz preço");
        System.out.println("RegionalMarketChecks: OK");
    }
    private static WorldEvent event(WorldEvent.Category category) {
        return new WorldEvent("market_test", "Teste", "Evento de teste", "flerin",
                category, WorldEvent.Origin.GAMEPLAY_ADAPTATION, "teste", 12, 1);
    }
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
