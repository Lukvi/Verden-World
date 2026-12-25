package io.github.lukvi.verdenworld.core;

public final class MarketStockPolicyChecks {
    public static void main(String[] args) {
        require(MarketStockPolicy.initial(12) == 12, "valid initial stock is preserved");
        require(MarketStockPolicy.initial(-4) == 0, "negative initial stock is clamped");
        require(MarketStockPolicy.initial(Integer.MAX_VALUE) == MarketStockPolicy.MAX_STOCK,
                "initial stock is capped");
        require(MarketStockPolicy.adjust(10, 5) == 15, "positive trade increases stock");
        require(MarketStockPolicy.adjust(10, -5) == 5, "purchase decreases stock");
        require(MarketStockPolicy.adjust(2, -5) == 0, "stock never becomes negative");
        require(MarketStockPolicy.adjust(99_999, 5) == MarketStockPolicy.MAX_STOCK,
                "stock never exceeds the cap");
        require(MarketStockPolicy.adjust(Integer.MAX_VALUE, 1) == MarketStockPolicy.MAX_STOCK,
                "addition cannot overflow");
        require(MarketStockPolicy.adjust(Integer.MIN_VALUE, -1) == 0,
                "subtraction cannot overflow");
        require(MarketStockPolicy.canAcceptSale(0),
                "an empty market accepts sales");
        require(MarketStockPolicy.canAcceptSale(MarketStockPolicy.MAX_STOCK - 1),
                "the last available stock unit can be sold into");
        require(!MarketStockPolicy.canAcceptSale(MarketStockPolicy.MAX_STOCK),
                "a full market rejects sales instead of paying without stock");
        require(!MarketStockPolicy.canAcceptSale(MarketStockPolicy.MAX_STOCK + 1),
                "invalid over-cap stock cannot accept sales");
        require(!MarketStockPolicy.canAcceptSale(-1),
                "invalid negative stock cannot accept sales");
        require(MarketStockPolicy.isValidSavedEntry("flerin|minecraft:wheat|12", 20),
                "valid persisted market key is accepted");
        require(!MarketStockPolicy.isValidSavedEntry("flerin|minecraft:wheat|bad", 20),
                "malformed persisted day is rejected");
        require(!MarketStockPolicy.isValidSavedEntry("flerin|minecraft:wheat|12", -1),
                "negative persisted stock is rejected");
        require(!MarketStockPolicy.isValidSavedEntry("flerin|minecraft:wheat|12|extra", 20),
                "ambiguous persisted key is rejected");
        require(!MarketStockPolicy.isValidSavedEntry("flerin|minecraft:wheat|12|3", 20),
                "extra numeric key segment is rejected");
        require(MarketStockPolicy.isValidMarketKey("Flerin", "minecraft:wheat", 12),
                "valid region, item and day form a persistent stock key");
        require(!MarketStockPolicy.isValidMarketKey("Flerin|Jord", "minecraft:wheat", 12),
                "region separators are rejected");
        require(!MarketStockPolicy.isValidMarketKey("Flerin", "minecraft:wheat|minecraft:bread", 12),
                "item separators are rejected");
        require(!MarketStockPolicy.isValidMarketKey(" ", "minecraft:wheat", 12),
                "blank regions are rejected");
        require(!MarketStockPolicy.isValidMarketKey("Flerin", "", 12),
                "blank item identifiers are rejected");
        require(!MarketStockPolicy.isValidMarketKey("Flerin", "minecraft:wheat", -1),
                "negative days are rejected");
        require(MarketStockPolicy.shouldPruneEntry("flerin|minecraft:wheat|2", 10, 3),
                "entries outside retention window are pruned");
        require(!MarketStockPolicy.shouldPruneEntry("flerin|minecraft:wheat|7", 10, 3),
                "entries inside retention window are preserved");
        require(MarketStockPolicy.shouldPruneEntry("broken-key", 10, 3),
                "malformed entries are safely pruned");
        require(MarketStockPolicy.savedDay("flerin|minecraft:wheat|7") == 7L,
                "saved day is parsed for deterministic retention");
        require(MarketStockPolicy.savedDay("broken-key") == Long.MIN_VALUE,
                "invalid saved day sorts before valid entries");
        require(MarketStockPolicy.compareAge("flerin|minecraft:wheat|2",
                        "flerin|minecraft:bread|2") > 0,
                "same-day entries use stable key ordering");
        require(MarketStockPolicy.compareAge("flerin|minecraft:wheat|2",
                        "flerin|minecraft:wheat|9") < 0,
                "older stock entries sort before newer entries");
        require(!MarketStockPolicy.shouldPruneEntry("flerin|minecraft:wheat|7",
                        Long.MIN_VALUE, 3),
                "extreme negative day cannot overflow retention cutoff");
        java.util.List<String> history = new java.util.ArrayList<>();
        for (int day = 0; day < MarketStockPolicy.MAX_ENTRIES + 4; day++)
            history.add("flerin|minecraft:wheat|" + day);
        java.util.List<String> evicted = MarketStockPolicy.keysToEvict(
                history, MarketStockPolicy.MAX_ENTRIES);
        require(evicted.size() == 4, "history cap evicts exactly the excess");
        require(evicted.get(0).endsWith("|0") && evicted.get(3).endsWith("|3"),
                "history cap evicts the four oldest records first");
        require(MarketStockPolicy.keysToEvict(history, history.size()).isEmpty(),
                "history at the cap does not evict records");
        require(MarketStockPolicy.keysToEvict(history, 0).size() == history.size(),
                "zero cap evicts every record");
        java.util.List<String> protectedEvictions = MarketStockPolicy.keysToEvictExcept(
                history, MarketStockPolicy.MAX_ENTRIES, "flerin|minecraft:wheat|0");
        require(protectedEvictions.size() == 4,
                "protected-key eviction still removes exactly the excess");
        require(!protectedEvictions.contains("flerin|minecraft:wheat|0"),
                "the active stock entry is never evicted by its own update");
        require(protectedEvictions.get(0).endsWith("|1")
                        && protectedEvictions.get(3).endsWith("|4"),
                "the next-oldest entries are evicted when the oldest key is protected");
        require(MarketStockPolicy.keysToEvictExcept(history, history.size(),
                        "flerin|minecraft:wheat|0").isEmpty(),
                "protected-key eviction does nothing below the cap");
        require(MarketStockPolicy.shouldKeepCandidate("flerin|minecraft:wheat|1",
                        null, 0, 2),
                "a free history slot accepts a valid candidate");
        require(MarketStockPolicy.shouldKeepCandidate("flerin|minecraft:wheat|9",
                        "flerin|minecraft:wheat|2", 2, 2),
                "a newer candidate replaces the oldest retained entry");
        require(!MarketStockPolicy.shouldKeepCandidate("flerin|minecraft:wheat|1",
                        "flerin|minecraft:wheat|2", 2, 2),
                "an older candidate cannot displace newer retained entries");
        require(!MarketStockPolicy.shouldKeepCandidate("flerin|minecraft:wheat|1",
                        null, 0, 0),
                "a zero history cap accepts no entries");
        java.util.List<String> reverseHistory = new java.util.ArrayList<>(history);
        java.util.Collections.reverse(reverseHistory);
        java.util.TreeSet<String> retained = new java.util.TreeSet<>(MarketStockPolicy::compareAge);
        for (String candidate : reverseHistory) {
            String oldest = retained.isEmpty() ? null : retained.first();
            if (!MarketStockPolicy.shouldKeepCandidate(candidate, oldest,
                    retained.size(), MarketStockPolicy.MAX_ENTRIES)) continue;
            if (retained.size() >= MarketStockPolicy.MAX_ENTRIES) retained.pollFirst();
            retained.add(candidate);
        }
        require(retained.size() == MarketStockPolicy.MAX_ENTRIES,
                "loading an oversized history never exceeds the memory cap");
        require(MarketStockPolicy.savedDay(retained.first()) == 4L
                        && MarketStockPolicy.savedDay(retained.last()) == MarketStockPolicy.MAX_ENTRIES + 3L,
                "history retention is independent of the source iteration order");
        System.out.println("MarketStockPolicyChecks: OK");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
