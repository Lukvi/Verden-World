package io.github.lukvi.verdenworld.core;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;

public final class ShopCatalogChecks {
    public static void main(String[] args) throws Exception {
        var cheapest = new HashMap<String, Double>();
        var best = new HashMap<String, Double>();
        for (String trade : ShopCatalog.trades()) {
            for (ShopCatalog.Good good : ShopCatalog.goods(trade)) {
                check(good.count() > 0 && good.count() <= 64 && good.price() > 0, "preço: " + good);
                if (good.item().startsWith("verden_world:"))
                    check(Files.exists(Path.of("src/main/resources/assets/verden_world/models/item/"
                            + good.item().substring(13) + ".json")), "item não existe: " + good.item());
                cheapest.merge(good.item(), (double) good.price() / good.count(), Math::min);
                best.merge(good.item(), (double) good.buyback() / good.count(), Math::max);
            }
        }
        // Comprar numa loja e revender em outra nunca dá lucro.
        for (var entry : best.entrySet())
            check(entry.getValue() < cheapest.get(entry.getKey()), "revenda com lucro: " + entry.getKey());

        // Toda placa escrita pelo gerador cai num ofício com mercadoria.
        String trades = Files.readString(Path.of("src/main/java/io/github/lukvi/verdenworld/world/Trades.java"));
        var kinds = java.util.regex.Pattern.compile("enum Kind \\{([^}]*)\\}").matcher(trades);
        check(kinds.find(), "lista de ofícios");
        for (String kind : kinds.group(1).split(","))
            check(ShopCatalog.trades().contains(kind.strip()), "ofício sem mercadoria: " + kind.strip());
        check(ShopCatalog.trade("SHOP", "", "Armas e|Lanças").equals("ARMS"), "placa própria");
        check(ShopCatalog.trade("SHOP", "", "Armazém de|Darius").equals("GROCER"), "armazém");
        check(ShopCatalog.trade("INN", "", "Estalagem").equals("TAVERN"), "estalagem");

    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}
