package io.github.lukvi.verdenworld.core;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Modelo simples de produção e consumo por assentamento.
 * Quantidades e taxas são adaptação de gameplay, não números canônicos dos livros.
 */
public final class RegionalProduction {
    public static final String WHEAT = "minecraft:wheat";
    public static final String BREAD = "minecraft:bread";
    public static final String OAK_LOG = "minecraft:oak_log";
    public static final String COD = "minecraft:cod";
    public static final String CARROT = "minecraft:carrot";
    public static final String LEATHER = "minecraft:leather";
    public static final String COOKED_CHICKEN = "minecraft:cooked_chicken";
    public static final String TRAVEL_STEW = "verden_world:travel_stew";
    public static final List<String> TRADE_GOODS = List.of(
            WHEAT, BREAD, OAK_LOG, COD, CARROT, LEATHER, COOKED_CHICKEN, TRAVEL_STEW);

    private RegionalProduction() { }

    /** Retorna variação líquida diária por mercadoria a partir dos ofícios virtuais do assentamento. */
    public static Map<String, Integer> dailyNet(int population, Map<String, Integer> occupationCounts) {
        if (population < 0 || occupationCounts == null) throw new IllegalArgumentException("População inválida");
        Map<String, Integer> net = new HashMap<>();
        int farmers = count(occupationCounts, "agricultor");
        int bakers = count(occupationCounts, "padeiro");
        int carpenters = count(occupationCounts, "carpinteiro");
        int fishers = count(occupationCounts, "pescador");
        int tanners = count(occupationCounts, "curtidor");
        int cooks = count(occupationCounts, "cozinheiro") + count(occupationCounts, "estalajadeiro");
        int animalKeepers = count(occupationCounts, "criador");
        int merchants = count(occupationCounts, "mercador") + count(occupationCounts, "comerciante");

        produce(net, WHEAT, farmers, 5);
        produce(net, CARROT, farmers, 8);
        produce(net, BREAD, bakers, 5);
        produce(net, OAK_LOG, carpenters, 7);
        produce(net, COD, fishers, 5);
        produce(net, LEATHER, tanners, 7);
        produce(net, COOKED_CHICKEN, cooks + animalKeepers, 9);
        produce(net, TRAVEL_STEW, cooks, 12);

        int dailyDemand = population == 0 ? 0 : Math.max(1, population / 120);
        consume(net, BREAD, dailyDemand + (population == 0 ? 0 : RegionalLogisticsCatalog.marketDemand(BREAD) / 3));
        consume(net, WHEAT, dailyDemand / 3);
        consume(net, CARROT, dailyDemand / 3 + (population == 0 ? 0 : RegionalLogisticsCatalog.marketDemand(CARROT) / 3));
        consume(net, COD, dailyDemand / 4 + (population == 0 ? 0 : RegionalLogisticsCatalog.marketDemand(COD) / 3));
        consume(net, COOKED_CHICKEN, dailyDemand / 4);
        consume(net, TRAVEL_STEW, Math.max(0, merchants / 20));
        return Map.copyOf(net);
    }

    private static int count(Map<String, Integer> counts, String fragment) {
        int total = 0;
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            String occupation = entry.getKey().toLowerCase(Locale.ROOT);
            if (occupation.contains(fragment)) total += Math.max(0, entry.getValue());
        }
        return total;
    }

    private static void produce(Map<String, Integer> net, String item, int workers, int divisor) {
        if (workers > 0) net.merge(item, Math.max(1, workers / divisor), Integer::sum);
    }

    private static void consume(Map<String, Integer> net, String item, int amount) {
        if (amount > 0) net.merge(item, -amount, Integer::sum);
    }
}
