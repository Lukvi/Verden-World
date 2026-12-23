package io.github.lukvi.verdenworld.core;

/** Cotação simplificada de um bem no mercado de uma região. */
public record MarketQuote(String itemId, String label, int stock, int priceEmeralds) {
    public MarketQuote {
        if (itemId == null || itemId.isBlank() || label == null || label.isBlank())
            throw new IllegalArgumentException("Bem de mercado inválido");
        if (stock < 0 || priceEmeralds < 1) throw new IllegalArgumentException("Estoque/preço inválido");
    }
}
