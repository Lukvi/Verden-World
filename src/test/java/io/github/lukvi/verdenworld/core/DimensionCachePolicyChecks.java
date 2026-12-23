package io.github.lukvi.verdenworld.core;

public final class DimensionCachePolicyChecks {
    public static void main(String[] args) {
        require(DimensionCachePolicy.matches("minecraft:overworld", "minecraft:overworld"),
                "a cache may be reused in its own dimension");
        require(!DimensionCachePolicy.matches("minecraft:overworld", "minecraft:the_nether"),
                "a cache must not cross dimensions");
        require(!DimensionCachePolicy.matches("minecraft:the_end", "minecraft:overworld"),
                "the End cache must not leak into the Overworld");
        require(!DimensionCachePolicy.matches(null, "minecraft:overworld"),
                "an unknown cached dimension must invalidate the entry");
        require(!DimensionCachePolicy.matches("minecraft:overworld", null),
                "an unknown current dimension must invalidate the entry");
        System.out.println("DimensionCachePolicyChecks: OK");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
