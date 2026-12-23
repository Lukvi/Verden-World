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
        System.out.println("MarketStockPolicyChecks: OK");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
