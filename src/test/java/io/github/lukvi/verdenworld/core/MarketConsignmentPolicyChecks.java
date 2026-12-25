package io.github.lukvi.verdenworld.core;

public final class MarketConsignmentPolicyChecks {
    public static void main(String[] args) {
        require("flerin".equals(MarketConsignmentPolicy.normalizeRegion("  FLERIN  ")),
                "regional keys are trimmed and case-normalized");
        require(MarketConsignmentPolicy.normalizeRegion("  ") == null,
                "blank regional keys are rejected");
        require(MarketConsignmentPolicy.normalizeRegion(null) == null,
                "null regional keys are rejected");
        require(MarketConsignmentPolicy.transferCount(12, 20, 100_000) == 8,
                "one cycle is capped at eight units");
        require(MarketConsignmentPolicy.transferCount(3, 20, 100_000) == 3,
                "only available physical items are transferred");
        require(MarketConsignmentPolicy.transferCount(20, 99_996, 100_000) == 4,
                "transfer respects remaining stock capacity");
        require(MarketConsignmentPolicy.transferCount(20, 100_000, 100_000) == 0,
                "full market stock does not consume physical goods");
        require(MarketConsignmentPolicy.transferCount(0, 20, 100_000) == 0,
                "empty storage does not create stock");
        require(MarketConsignmentPolicy.transferCount(20, -5, 100_000) == 8,
                "invalid negative current stock is treated as empty");
        require(MarketConsignmentPolicy.transferCount(20, 0, 0) == 0,
                "zero capacity disables transfer");
        require(MarketConsignmentPolicy.transferCount(20, 0, 100_000, 5) == 5,
                "multiple stalls share one regional per-cycle transfer budget");
        require(MarketConsignmentPolicy.transferCount(20, 0, 100_000, 0) == 0,
                "exhausted regional cycle budget prevents further transfers");
        require(MarketConsignmentPolicy.transferCount(20, 0, 100_000, -2) == 0,
                "negative regional cycle budget is safely rejected");
        require(MarketConsignmentPolicy.isConsignmentContainer("Consignação"),
                "accented consignment marker is accepted");
        require(MarketConsignmentPolicy.isConsignmentContainer("  CONSIGNACAO DE VERDEN  "),
                "normalized explicit marker is accepted");
        require(!MarketConsignmentPolicy.isConsignmentContainer("Baú de ferramentas"),
                "ordinary storage is never consumed");
        require(!MarketConsignmentPolicy.isConsignmentContainer(null),
                "unnamed storage is never consumed");
        System.out.println("MarketConsignmentPolicyChecks: OK");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
