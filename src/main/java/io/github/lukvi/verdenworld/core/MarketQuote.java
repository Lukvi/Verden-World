package io.github.lukvi.verdenworld.core;

/** Cotação simplificada de um bem no mercado de uma região, expressa em Mønters. */
public record MarketQuote(String itemId, String label, int stock, int priceMonters) {
    public MarketQuote {
        if (itemId == null || itemId.isBlank() || label == null || label.isBlank())
            throw new IllegalArgumentException("Bem de mercado inválido");
        if (stock < 0 || priceMonters < 1) throw new IllegalArgumentException("Estoque/preço inválido");
    }
}
