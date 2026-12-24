package io.github.lukvi.verdenworld.core;

import java.util.List;

public final class MarketAccessPolicyChecks {
    public static void main(String[] args) {
        require(MarketAccessPolicy.isMarketDimension("minecraft:overworld"),
                "the Overworld hosts the physical regional market");
        require(!MarketAccessPolicy.isMarketDimension("minecraft:the_nether"),
                "the Nether cannot access the physical market");
        require(!MarketAccessPolicy.isMarketDimension("minecraft:the_end"),
                "the End cannot access the physical market");
        require(!MarketAccessPolicy.isMarketDimension(null),
                "unknown dimensions cannot access the physical market");
        var stalls = List.of(
                new MarketVendorCatalog.Stall("flerin", 0, 213, 56),
                new MarketVendorCatalog.Stall("flerin", 1, 257, 56),
                new MarketVendorCatalog.Stall("jord", 0, -158, 111));

        require(MarketAccessPolicy.isWithinStall("flerin", 213, 56, 0, 0, stalls, 12),
                "player at a stall can trade");
        require(MarketAccessPolicy.isWithinStall("flerin", 225, 56, 0, 0, stalls, 12),
                "stall access radius is inclusive");
        require(!MarketAccessPolicy.isWithinStall("flerin", 226, 56, 0, 0, stalls, 12),
                "players outside the stall radius cannot trade");
        require(!MarketAccessPolicy.isWithinStall("jord", 213, 56, 0, 0, stalls, 12),
                "a stall in another city cannot grant access");
        require(!MarketAccessPolicy.isWithinStall("unknown", 213, 56, 0, 0, stalls, 12),
                "unknown settlements have no market access");
        require(!MarketAccessPolicy.isWithinStall("flerin", 213, 56, 0, 0, stalls, -1),
                "negative radius is rejected");
        require(!MarketAccessPolicy.isWithinStall(null, 213, 56, 0, 0, stalls, 12),
                "null settlement is safe");
        require(!MarketAccessPolicy.isWithinStall("flerin", Integer.MAX_VALUE, 56,
                        Integer.MIN_VALUE, 0, stalls, 12),
                "extreme opposite X coordinates cannot overflow into market access");
        require(!MarketAccessPolicy.isWithinStall("flerin", 213, Integer.MAX_VALUE,
                        0, Integer.MIN_VALUE, stalls, 12),
                "extreme opposite Z coordinates cannot overflow into market access");
        var villaesStall = MarketVendorCatalog.stalls().stream()
                .filter(stall -> "villaes".equals(stall.locationId()))
                .findFirst().orElseThrow();
        require(MarketAccessPolicy.isWithinStall("villaes", villaesStall.xOffset(),
                        villaesStall.zOffset(), 0, 0, MarketVendorCatalog.stalls(), 12),
                "Villaes plaza stalls grant access in their own settlement");
        require(!MarketAccessPolicy.isWithinStall("flerin", villaesStall.xOffset(),
                        villaesStall.zOffset(), 0, 0, MarketVendorCatalog.stalls(), 12),
                "Villaes stalls cannot grant access to another settlement");
        System.out.println("MarketAccessPolicyChecks: OK");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
