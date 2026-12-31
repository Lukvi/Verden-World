package io.github.lukvi.verdenworld.core;

import java.util.List;
import java.util.Map;

/** Trabalhos do comércio: trazer mercadoria que falta ou levar uma encomenda a outra loja. */
public final class JobPolicy {
    public static final int PER_DAY = 5;

    /** @param destination identificador da loja que recebe a encomenda; 0 nos pedidos de mercadoria */
    public record Job(boolean delivery, String item, int count, int reward, long destination, String destinationName) { }

    public record Destination(long shop, String name, int distance) { }

    private record Need(String item, int count, int reward, String name) { }

    private static Need need(String item, int count, int reward, String name) {
        return new Need("minecraft:" + item, count, reward, name);
    }

    private static final Map<String, Need> NEEDS = Map.ofEntries(
            Map.entry("GREENGROCER", need("wheat", 16, 9, "trigo")),
            Map.entry("BUTCHER", need("porkchop", 6, 12, "carne de porco crua")),
            Map.entry("FISH", need("cod", 6, 11, "bacalhau cru")),
            Map.entry("TAILOR", need("white_wool", 8, 11, "lã branca")),
            Map.entry("JEWELER", need("gold_ingot", 3, 30, "barras de ouro")),
            Map.entry("CARPENTER", need("oak_log", 16, 14, "troncos de carvalho")),
            Map.entry("POTTER", need("clay_ball", 16, 11, "bolas de argila")),
            Map.entry("WEAVER", need("string", 12, 10, "linhas")),
            Map.entry("ARMS", need("iron_ingot", 6, 20, "barras de ferro")),
            Map.entry("MAPS", need("paper", 12, 9, "folhas de papel")),
            Map.entry("ARCANE", need("lapis_lazuli", 8, 14, "lápis-lazúli")),
            Map.entry("FLOWERS", need("poppy", 8, 8, "papoulas")),
            Map.entry("LEATHER", need("leather", 6, 14, "couros")),
            Map.entry("CANDLES", need("coal", 12, 10, "carvão")),
            Map.entry("SPICES", need("sugar_cane", 10, 9, "cana")),
            Map.entry("GROCER", need("egg", 8, 9, "ovos")),
            Map.entry("BAKERY", need("wheat", 18, 10, "trigo")),
            Map.entry("TAVERN", need("cooked_chicken", 5, 13, "frangos assados")),
            Map.entry("BAR", need("cooked_porkchop", 5, 13, "lombos assados")),
            Map.entry("TEA", need("sweet_berries", 16, 9, "frutas silvestres")),
            Map.entry("WINE", need("sweet_berries", 20, 11, "frutas silvestres")));

    private JobPolicy() { }

    /** O pedido de hoje desta casa; dias e casas diferentes pedem coisas diferentes. */
    public static Job offer(long shop, long day, String trade, List<Destination> destinations) {
        int seed = Long.hashCode(shop * 31 + day);
        if (!destinations.isEmpty() && Math.floorMod(seed, 2) == 0) {
            Destination to = destinations.get(Math.floorMod(seed >> 3, destinations.size()));
            return new Job(true, "", 0, Math.min(15, 4 + to.distance() / 20), to.shop(), to.name());
        }
        Need need = NEEDS.getOrDefault(trade, NEEDS.get("GROCER"));
        return new Job(false, need.item(), need.count(), need.reward(), 0, "");
    }

    /** Prazo, em ticks, para a entrega de {@code blocks} blocos render gorjeta: um passo folgado e um minuto. */
    public static long expressTicks(double blocks) {
        return (60 + Math.round(blocks / 3)) * 20;
    }

    public static int tip(int reward) {
        return Math.max(2, reward / 2);
    }

    public static String itemName(String item) {
        for (Need need : NEEDS.values()) if (need.item().equals(item)) return need.name();
        return "mercadoria";
    }

    public static String describe(Job job) {
        return job.delivery()
                ? "Leve esta encomenda até " + job.destinationName() + ", aqui mesmo na cidade. Pago "
                        + job.reward() + " Monters quando ela chegar."
                : "Estou sem estoque. Traga " + job.count() + " × " + itemName(job.item()) + " e eu pago "
                        + job.reward() + " Monters.";
    }

    /** Freguês que ajuda paga menos: 10% depois de três trabalhos, 20% depois de oito. */
    public static int discountPercent(int jobsDone) {
        return jobsDone >= 8 ? 20 : jobsDone >= 3 ? 10 : 0;
    }

    /** Nunca fica abaixo do que a própria casa paga para recomprar. */
    public static int price(ShopCatalog.Good good, int jobsDone) {
        int cut = (good.price() * (100 - discountPercent(jobsDone)) + 99) / 100;
        return Math.max(good.buyback() + 1, cut);
    }
}
