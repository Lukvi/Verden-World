package io.github.lukvi.verdenworld.world;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * O que cada estabelecimento vende: nome na placa, mercadoria na porta, mobília e toldo. Os nomes e
 * ofícios são conteúdo de gameplay; o jeito de cada reino (pedra escura, mármore, barro) vem do tema.
 */
final class Trades {
    private Trades() { }

    enum Kind { TAVERN, BAR, TEA, WINE, GREENGROCER, BUTCHER, FISH, TAILOR, JEWELER, CARPENTER, POTTER,
        WEAVER, ARMS, MAPS, ARCANE, FLOWERS, LEATHER, CANDLES, SPICES, GROCER }

    record Trade(Kind kind, String sign) { }

    private static final Map<String, Kind> BY_SIGN = new HashMap<>();

    private static List<Trade> list(Object... pairs) {
        var out = new java.util.ArrayList<Trade>();
        for (int i = 0; i < pairs.length; i += 2) {
            Trade t = new Trade((Kind) pairs[i], (String) pairs[i + 1]);
            BY_SIGN.put(t.sign(), t.kind());
            out.add(t);
        }
        return List.copyOf(out);
    }

    private static final List<Trade> SHOPS = list(
            Kind.GREENGROCER, "Quitanda", Kind.BUTCHER, "Açougue", Kind.TAILOR, "Alfaiataria",
            Kind.POTTER, "Olaria", Kind.ARMS, "Armas e|Escudos", Kind.GROCER, "Mercearia",
            Kind.CARPENTER, "Carpintaria", Kind.LEATHER, "Couros e|Botas", Kind.CANDLES, "Velas e|Lanternas",
            Kind.WEAVER, "Tecelagem", Kind.JEWELER, "Joalheria", Kind.FISH, "Peixaria",
            Kind.MAPS, "Mapas e|Bússolas", Kind.ARCANE, "Artigos|Arcanos", Kind.FLOWERS, "Flores",
            Kind.SPICES, "Especiarias");

    private static final List<Trade> ADOBE = list(
            Kind.SPICES, "Especiarias|do Deserto", Kind.WEAVER, "Tapetes e|Mosaicos", Kind.POTTER, "Cerâmica",
            Kind.GREENGROCER, "Tâmaras e|Frutas", Kind.JEWELER, "Ourivesaria", Kind.TAILOR, "Sedas e|Linhos");
    private static final List<Trade> DARK = list(
            Kind.ARMS, "Lâminas|Negras", Kind.ARCANE, "Antiguidades", Kind.CANDLES, "Círios e|Correntes",
            Kind.LEATHER, "Selaria", Kind.BUTCHER, "Charcutaria");
    private static final List<Trade> RUGGED = list(
            Kind.ARMS, "Ferro Velho", Kind.LEATHER, "Curtume", Kind.BUTCHER, "Carnes|Salgadas",
            Kind.GROCER, "Penhores", Kind.ARCANE, "Ossos e|Ervas");
    private static final List<Trade> MARBLE = list(
            Kind.JEWELER, "Joias e|Cristais", Kind.TAILOR, "Ateliê", Kind.FLOWERS, "Perfumes e|Flores",
            Kind.ARCANE, "Lentes e|Focos", Kind.MAPS, "Cartografia");

    private static final List<Trade> DRINKS = list(
            Kind.TAVERN, "Taverna", Kind.BAR, "Bar do|Barril", Kind.TEA, "Casa de Chá", Kind.WINE, "Adega");
    private static final List<Trade> DRINKS_ADOBE = list(
            Kind.TEA, "Chá do|Oásis", Kind.TAVERN, "Taverna do|Camelo", Kind.BAR, "Bar da|Sombra",
            Kind.WINE, "Vinhos de|Tâmara");
    private static final List<Trade> DRINKS_DARK = list(
            Kind.BAR, "Bar Meia|Noite", Kind.TAVERN, "Taverna do|Corvo", Kind.WINE, "Adega Rubra",
            Kind.TAVERN, "O Lobo e|a Lua");
    private static final List<Trade> DRINKS_RUGGED = list(
            Kind.BAR, "Cova do|Rato", Kind.TAVERN, "A Forca|Torta", Kind.BAR, "Caneca|Rachada",
            Kind.TAVERN, "Taverna do|Caolho");
    private static final List<Trade> DRINKS_MARBLE = list(
            Kind.WINE, "Adega das|Videiras", Kind.TEA, "Salão de Chá", Kind.TAVERN, "A Coroa|Púrpura",
            Kind.BAR, "Taça de|Cristal");
    private static final List<Trade> DRINKS_FROST = list(
            Kind.TAVERN, "O Urso|Branco", Kind.TEA, "Chá Quente", Kind.BAR, "Bar da|Geada",
            Kind.TAVERN, "Lareira|Acesa");

    /** A n-ésima loja de um lugar: as típicas do reino se intercalam com as comuns. */
    static Trade shop(CityStructures.Theme theme, int n) {
        List<Trade> local = switch (theme) {
            case ADOBE -> ADOBE;
            case DARK -> DARK;
            case RUGGED, STRAW -> RUGGED;
            case MARBLE -> MARBLE;
            default -> SHOPS;
        };
        if (local != SHOPS && n % 2 == 0) return local.get(n / 2 % local.size());
        return SHOPS.get((local == SHOPS ? n : n / 2) % SHOPS.size());
    }

    static Trade drink(CityStructures.Theme theme, int n) {
        List<Trade> local = switch (theme) {
            case ADOBE -> DRINKS_ADOBE;
            case DARK -> DRINKS_DARK;
            case RUGGED, STRAW -> DRINKS_RUGGED;
            case MARBLE -> DRINKS_MARBLE;
            case FROST -> DRINKS_FROST;
            default -> DRINKS;
        };
        return local.get(n % local.size());
    }

    /** O ofício anunciado na placa, ou nulo para placas próprias de um lugar. */
    static Kind of(String sign) {
        if (sign == null) return null;
        // Garante que as listas já registraram as placas.
        if (SHOPS.isEmpty() || DRINKS.isEmpty()) return null;
        return BY_SIGN.get(sign);
    }
}
