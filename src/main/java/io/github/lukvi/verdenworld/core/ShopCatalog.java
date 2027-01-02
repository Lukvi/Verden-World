package io.github.lukvi.verdenworld.core;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/** O que cada estabelecimento vende e por quantos Monters. Preços e sortimento são adaptações de gameplay. */
public final class ShopCatalog {
    /** Quanto um jogador consegue ganhar vendendo em um dia do mundo. */
    public static final int DAILY_SALES = 80;

    /** @param count quantos itens vêm por {@code price} Monters */
    public record Good(String item, int count, int price) {
        /** Metade do preço, para baixo; 0 quer dizer que a casa não compra. */
        public int buyback() {
            return price / 2;
        }
    }

    private static Good v(String item, int count, int price) {
        return new Good("minecraft:" + item, count, price);
    }

    private static Good m(String item, int count, int price) {
        return new Good("verden_world:" + item, count, price);
    }

    private static final Map<String, List<Good>> GOODS = Map.ofEntries(
            Map.entry("GREENGROCER", List.of(v("apple", 4, 4), v("carrot", 6, 4), v("potato", 6, 4),
                    v("melon_slice", 8, 4), v("sweet_berries", 8, 4), v("pumpkin", 2, 4), v("wheat_seeds", 12, 3),
                    m("nabo", 4, 5), m("morango", 4, 6), m("cebola", 4, 5), m("pimenta", 4, 6), m("inhame", 4, 5))),
            Map.entry("BUTCHER", List.of(v("beef", 4, 6), v("porkchop", 4, 6), v("mutton", 4, 5), v("chicken", 4, 4),
                    v("cooked_beef", 3, 8), m("smoked_sausage", 2, 6))),
            Map.entry("FISH", List.of(v("cod", 4, 4), v("salmon", 4, 5), v("cooked_cod", 3, 6), m("smoked_trout", 2, 7),
                    v("fishing_rod", 1, 8), m("fishing_bait", 4, 4), m("rede_pesca", 1, 6))),
            Map.entry("TAILOR", List.of(m("traveler_hood", 1, 14), m("traveler_tunic", 1, 22),
                    m("traveler_trousers", 1, 18), m("traveler_boots", 1, 12), m("rough_cloth", 4, 6),
                    m("linen_bandage", 3, 6))),
            Map.entry("JEWELER", List.of(m("alianca", 1, 60), m("silver_heart_pendant", 1, 46),
                    v("amethyst_shard", 4, 8), v("gold_ingot", 2, 16), v("emerald", 1, 12))),
            Map.entry("CARPENTER", List.of(v("oak_planks", 16, 4), v("oak_log", 8, 6), v("chest", 2, 6),
                    v("crafting_table", 1, 3), m("wooden_crate", 2, 6), m("tavern_stool", 2, 6),
                    m("tavern_table", 1, 8))),
            Map.entry("POTTER", List.of(v("flower_pot", 3, 4), v("decorated_pot", 1, 6), v("brick", 8, 4),
                    v("terracotta", 8, 6), v("bowl", 6, 3))),
            Map.entry("WEAVER", List.of(v("white_wool", 6, 6), v("red_wool", 4, 5), v("blue_wool", 4, 5),
                    v("string", 8, 4), v("loom", 1, 5), v("red_carpet", 8, 5))),
            Map.entry("ARMS", List.of(v("iron_sword", 1, 22), v("shield", 1, 14), v("bow", 1, 14), v("arrow", 16, 6),
                    m("traveler_dagger", 1, 16), m("hunter_knife", 1, 14), m("whetstone", 2, 6))),
            Map.entry("MAPS", List.of(m("world_map", 1, 20), m("travel_compass", 1, 16), m("calendar", 1, 8),
                    m("map_case", 1, 10), v("paper", 12, 4), v("compass", 1, 14))),
            Map.entry("ARCANE", List.of(m("arcane_shard", 2, 16), m("aura_essence", 1, 20), m("healing_potion", 1, 16),
                    m("blank_parchment", 4, 6), v("lapis_lazuli", 6, 8), v("glass_bottle", 6, 4))),
            Map.entry("FLOWERS", List.of(v("poppy", 4, 2), v("blue_orchid", 3, 3), v("allium", 3, 3),
                    v("cornflower", 4, 2), v("rose_bush", 2, 4), m("vaso_ipe", 1, 8))),
            Map.entry("LEATHER", List.of(v("leather", 4, 8), v("leather_boots", 1, 10), v("leather_chestplate", 1, 20),
                    v("saddle", 1, 34), m("leather_pouch", 1, 8), m("deer_hide", 2, 8))),
            Map.entry("CANDLES", List.of(v("candle", 4, 4), v("lantern", 2, 6), v("torch", 16, 4), m("lamp_oil", 2, 6),
                    m("campfire_kit", 1, 8))),
            Map.entry("SPICES", List.of(v("sugar", 8, 4), v("cocoa_beans", 6, 6), m("sal_grosso", 4, 4),
                    m("herbal_bundle", 2, 6), m("herb_tea", 2, 6), m("dried_berries", 4, 4))),
            Map.entry("GROCER", List.of(v("bread", 4, 4), v("egg", 6, 4), m("cheese", 2, 6), m("field_rations", 2, 8),
                    m("traveler_rope", 1, 6), v("torch", 16, 4))),
            Map.entry("BAKERY", List.of(v("bread", 4, 4), m("pao_rustico", 3, 6), m("honey_oat_bread", 2, 6),
                    m("oat_cookies", 4, 6), m("wild_berry_tart", 1, 6), m("meat_pie", 1, 8))),
            Map.entry("TAVERN", List.of(m("travel_stew", 1, TavernServicePolicy.TRAVEL_STEW_PRICE),
                    m("farmer_stew", 1, 9), m("meat_pie", 1, 8), m("cheese_toast", 2, 8), m("travelers_tea", 1, 5),
                    m("berry_juice", 1, 4), m("mushroom_stew", 1, 9), m("fish_chowder", 1, 9),
                    m("pumpkin_soup", 1, 8), m("herb_roasted_fish", 1, 9), m("root_vegetable_pie", 1, 8),
                    m("honey_oat_bread", 2, 6), m("berry_porridge", 1, 6))),
            Map.entry("BAR", List.of(m("berry_juice", 1, 4), m("smoked_sausage", 2, 6), m("cheese", 2, 6),
                    m("meat_pie", 1, 8), m("roasted_roots", 2, 6))),
            Map.entry("TEA", List.of(m("herb_tea", 2, 6), m("travelers_tea", 1, 5), m("oat_cookies", 4, 6),
                    m("honeyed_carrots", 2, 6), m("wild_berry_tart", 1, 6))),
            Map.entry("WINE", List.of(m("berry_juice", 1, 4), m("apple_preserves", 2, 6), m("cheese", 2, 6),
                    m("pao_rustico", 3, 6))));

    private ShopCatalog() { }

    /**
     * O ofício de uma casa: o que a planta diz ou, nas placas próprias de um lugar, o que a placa anuncia.
     */
    public static String trade(String use, String trade, String sign) {
        if (GOODS.containsKey(trade)) return trade;
        if (use.equals("BAKERY")) return "BAKERY";
        if (use.equals("TAVERN") || use.equals("INN")) return "TAVERN";
        String words = sign.toLowerCase(Locale.ROOT);
        if (words.contains("armas") || words.contains("lança")) return "ARMS";
        if (words.contains("semente") || words.contains("fruta")) return "GREENGROCER";
        if (words.contains("tapete")) return "WEAVER";
        if (words.contains("rede") || words.contains("peix")) return "FISH";
        if (words.contains("flor") || words.contains("perfume")) return "FLOWERS";
        return "GROCER";
    }

    public static List<Good> goods(String trade) {
        return GOODS.getOrDefault(trade, GOODS.get("GROCER"));
    }

    public static java.util.Set<String> trades() {
        return GOODS.keySet();
    }
}
