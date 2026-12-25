package io.github.lukvi.verdenworld.core;

import java.util.List;

/** Verifica que oferta e preço respondam aos acontecimentos locais. */
public final class RegionalMarketChecks {
    public static void main(String[] args) {
        var normal = RegionalMarket.snapshot("Flerin", 12, List.of());
        check(normal.size() == 15, "mercado regional oferece quinze mercadorias");
        check(normal.stream().map(MarketQuote::itemId).distinct().count() == 15,
                "cada mercadoria tem identificador único");
        var trade = RegionalMarket.snapshot("Flerin", 12, List.of(event(WorldEvent.Category.TRADE)));
        var weather = RegionalMarket.snapshot("Flerin", 12, List.of(event(WorldEvent.Category.WEATHER)));
        check(trade.get(0).stock() == normal.get(0).stock() + 8, "feira aumenta oferta de trigo");
        check(trade.get(0).priceMonters() <= normal.get(0).priceMonters(), "feira reduz preço");
        check(weather.get(0).stock() == Math.max(0, normal.get(0).stock() - 8), "mau tempo reduz estoque de trigo");
        check(weather.get(0).priceMonters() > normal.get(0).priceMonters(), "mau tempo aumenta preço");
        var community = RegionalMarket.snapshot("Flerin", 12, List.of(event(WorldEvent.Category.COMMUNITY)));
        var carrot = normal.stream().filter(q -> q.itemId().equals("minecraft:carrot")).findFirst().orElseThrow();
        var communityCarrot = community.stream().filter(q -> q.itemId().equals("minecraft:carrot")).findFirst().orElseThrow();
        check(communityCarrot.stock() == Math.max(0, carrot.stock() - 6),
                "evento comunitário aumenta demanda por hortaliças");
        var cod = normal.stream().filter(q -> q.itemId().equals("minecraft:cod")).findFirst().orElseThrow();
        var weatherCod = weather.stream().filter(q -> q.itemId().equals("minecraft:cod")).findFirst().orElseThrow();
        check(weatherCod.stock() == Math.max(0, cod.stock() - 8),
                "mau tempo reduz a oferta de peixe");
        var chicken = normal.stream().filter(q -> q.itemId().equals("minecraft:cooked_chicken")).findFirst().orElseThrow();
        var travelChicken = RegionalMarket.snapshot("Flerin", 12, List.of(event(WorldEvent.Category.TRAVEL)))
                .stream().filter(q -> q.itemId().equals("minecraft:cooked_chicken")).findFirst().orElseThrow();
        check(travelChicken.stock() == chicken.stock() + 3,
                "movimento de viajantes aumenta a oferta de provisões");
        var torch = normal.stream().filter(q -> q.itemId().equals("minecraft:torch")).findFirst().orElseThrow();
        var discoveryTorch = RegionalMarket.snapshot("Flerin", 12, List.of(event(WorldEvent.Category.DISCOVERY)))
                .stream().filter(q -> q.itemId().equals("minecraft:torch")).findFirst().orElseThrow();
        check(discoveryTorch.stock() == Math.max(0, torch.stock() - 7),
                "expedições aumentam a procura por tochas");
        check(discoveryTorch.priceMonters() > torch.priceMonters(),
                "maior procura por iluminação eleva o preço das tochas");
        var crate = normal.stream().filter(q -> q.itemId().equals("verden_world:wooden_crate")).findFirst().orElseThrow();
        var tradeCrate = trade.stream().filter(q -> q.itemId().equals("verden_world:wooden_crate")).findFirst().orElseThrow();
        check(tradeCrate.stock() == crate.stock() + 8,
                "eventos comerciais aumentam a oferta de caixotes");
        check(normal.equals(RegionalMarket.snapshot("Flerin", 12, List.of())), "cotação é determinística no mesmo dia");
        check(normal.stream().anyMatch(q -> q.itemId().equals("minecraft:carrot")), "cenoura disponível no mercado");
        check(normal.stream().anyMatch(q -> q.itemId().equals("minecraft:cooked_chicken")), "frango assado disponível no mercado");
        check(normal.stream().anyMatch(q -> q.itemId().equals("minecraft:leather")), "couro disponível no mercado");
        check(normal.stream().anyMatch(q -> q.itemId().equals("verden_world:wooden_crate")), "caixote disponível no mercado");
        check(normal.stream().anyMatch(q -> q.itemId().equals("verden_world:tavern_stool")), "banqueta produzida por Ivo disponível no mercado");
        check(normal.stream().anyMatch(q -> q.itemId().equals("verden_world:tavern_table")), "mesa produzida por Ivo disponível no mercado");
        check(normal.stream().anyMatch(q -> q.itemId().equals("minecraft:bone_meal")), "farinha de osso das oficinas pode ser negociada");
        check(normal.stream().anyMatch(q -> q.itemId().equals("minecraft:oak_planks")), "tábuas das oficinas podem ser negociadas");
        check(normal.stream().anyMatch(q -> q.itemId().equals("minecraft:baked_potato")), "batata assada da oficina pode ser negociada");
        check(normal.stream().anyMatch(q -> q.itemId().equals("minecraft:torch")), "tochas disponíveis para expedições");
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
