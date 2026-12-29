package io.github.lukvi.verdenworld.core;

import java.nio.file.Files;
import java.nio.file.Path;

public final class TavernLifeChecks {
    public static void main(String[] args) {
        for (var lines : TavernTalk.all())
            for (String line : lines) check(!line.isBlank() && line.length() <= 70, "balão longo: " + line);
        for (var kind : TavernTalk.Kind.values()) check(TavernTalk.scene(kind, -7).size() >= 2, "cena curta");

        for (var good : TavernLifePolicy.contraband()) {
            if (good.item().startsWith("verden_world:"))
                check(Files.exists(Path.of("src/main/resources/assets/verden_world/models/item/"
                        + good.item().substring(13) + ".json")), "item não existe: " + good.item());
            for (String trade : ShopCatalog.trades())
                for (var shop : ShopCatalog.goods(trade))
                    if (shop.item().equals(good.item()))
                        check((double) shop.buyback() / shop.count() <= (double) good.price() / good.count(),
                                "revenda com lucro: " + good.item());
        }
        check(TavernLifePolicy.contraband(123L, 4).stream().distinct().count() == TavernLifePolicy.DEALS_PER_NIGHT,
                "oferta repetida");
        check(TavernLifePolicy.night(13000) == TavernLifePolicy.night(19000), "madrugada é a mesma noite");
        check(TavernLifePolicy.theft(2, 5) == 2, "não leva mais do que há");
        check(TavernLifePolicy.theft(100, -1) <= TavernLifePolicy.THEFT_MAX, "furto limitado");
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}
