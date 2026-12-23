package io.github.lukvi.verdenworld.core;

/** Limites seguros para o estoque regional persistente, sem overflow aritmético. */
public final class MarketStockPolicy {
    public static final int MAX_STOCK = 100_000;
    public static final int MAX_ENTRIES = 4_096;
    public static final int RETAINED_DAYS = 3;

    private MarketStockPolicy() { }

    public static int initial(int value) {
        return clamp(value);
    }

    /** Valida os componentes antes de formar uma chave persistente região/produto/dia. */
    public static boolean isValidMarketKey(String region, String itemId, long day) {
        if (region == null || itemId == null || day < 0L
                || region.indexOf('|') >= 0 || itemId.indexOf('|') >= 0) return false;
        String safeRegion = region.trim().toLowerCase(java.util.Locale.ROOT);
        if (safeRegion.isBlank() || itemId.isBlank()) return false;
        return isValidSavedEntry(safeRegion + "|" + itemId + "|" + day, 0);
    }

    public static int adjust(int current, int delta) {
        return clamp((long) current + delta);
    }

    /** Impede vendas que seriam pagas sem poder entrar no estoque regional. */
    public static boolean canAcceptSale(int currentStock) {
        return currentStock >= 0 && currentStock < MAX_STOCK;
    }

    /** Rejeita chaves malformadas e valores que não pertencem ao formato persistido. */
    public static boolean isValidSavedEntry(String key, int stock) {
        if (key == null || key.isBlank() || key.length() > 192 || stock < 0 || stock > MAX_STOCK)
            return false;
        int first = key.indexOf('|');
        int second = first < 0 ? -1 : key.indexOf('|', first + 1);
        int last = key.lastIndexOf('|');
        if (first <= 0 || second <= first + 1 || second != last || last == key.length() - 1)
            return false;
        try {
            return Long.parseLong(key.substring(last + 1)) >= 0L;
        } catch (NumberFormatException ignored) {
            return false;
        }
    }

    /** Dia persistido para ordenação determinística; chaves inválidas são consideradas mais antigas. */
    public static long savedDay(String key) {
        if (key == null) return Long.MIN_VALUE;
        int separator = key.lastIndexOf('|');
        if (separator < 0 || separator == key.length() - 1) return Long.MIN_VALUE;
        try {
            long day = Long.parseLong(key.substring(separator + 1));
            return day >= 0L ? day : Long.MIN_VALUE;
        } catch (NumberFormatException ignored) {
            return Long.MIN_VALUE;
        }
    }

    /** Ordem estável: registros mais antigos primeiro, desempate pela chave. */
    public static int compareAge(String left, String right) {
        int byDay = Long.compare(savedDay(left), savedDay(right));
        return byDay != 0 ? byDay : String.valueOf(left).compareTo(String.valueOf(right));
    }

    /** Decide se uma entrada merece ocupar uma vaga ou substituir o registro mais antigo. */
    public static boolean shouldKeepCandidate(String candidate, String oldestRetained,
                                               int retainedCount, int maximumEntries) {
        if (retainedCount < 0 || maximumEntries < 0)
            throw new IllegalArgumentException("entry counts must not be negative");
        if (retainedCount < maximumEntries) return true;
        return maximumEntries > 0 && oldestRetained != null
                && compareAge(candidate, oldestRetained) > 0;
    }

    /** Seleciona exatamente o excesso mais antigo, preservando uma ordem estável. */
    public static java.util.List<String> keysToEvict(java.util.Collection<String> keys, int maximumEntries) {
        if (maximumEntries < 0) throw new IllegalArgumentException("maximumEntries must not be negative");
        int excess = keys.size() - maximumEntries;
        if (excess <= 0) return java.util.List.of();
        return keys.stream().sorted(MarketStockPolicy::compareAge).limit(excess).toList();
    }

    /**
     * Aplica o limite sem expulsar a chave que acabou de ser atualizada.
     * Evita que uma negociação bem-sucedida perca imediatamente seu próprio estoque
     * quando muitos produtos/regiões compartilham o mesmo dia de retenção.
     */
    public static java.util.List<String> keysToEvictExcept(java.util.Collection<String> keys,
                                                            int maximumEntries, String protectedKey) {
        if (maximumEntries < 0) throw new IllegalArgumentException("maximumEntries must not be negative");
        if (maximumEntries == 0 || protectedKey == null || !keys.contains(protectedKey))
            return keysToEvict(keys, maximumEntries);
        int excess = keys.size() - maximumEntries;
        if (excess <= 0) return java.util.List.of();
        return keys.stream().filter(key -> !key.equals(protectedKey))
                .sorted(MarketStockPolicy::compareAge).limit(excess).toList();
    }

    /** Remove somente entradas cuja data seja anterior à janela de retenção. */
    public static boolean shouldPruneEntry(String key, long currentDay, int retainedDays) {
        if (key == null || retainedDays < 0) return true;
        int separator = key.lastIndexOf('|');
        if (separator < 0 || separator == key.length() - 1) return true;
        try {
            long savedDay = Long.parseLong(key.substring(separator + 1));
            long oldestDay = currentDay <= retainedDays ? 0L : currentDay - retainedDays;
            return savedDay < oldestDay;
        } catch (NumberFormatException ignored) {
            return true;
        }
    }

    private static int clamp(long value) {
        return (int) Math.max(0L, Math.min(MAX_STOCK, value));
    }
}
