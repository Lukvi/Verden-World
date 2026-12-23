package io.github.lukvi.verdenworld.core;

public final class ResidentHomePolicyChecks {
    public static void main(String[] args) {
        require(ResidentHomePolicy.isWithinDiscoveryBounds(0, 64, 0, 12, 68, -12),
                "horizontal and vertical search boundaries are inclusive");
        require(ResidentHomePolicy.isWithinDiscoveryBounds(0, 64, 0, -12, 61, 12),
                "lower vertical boundary is included");
        require(!ResidentHomePolicy.isWithinDiscoveryBounds(0, 64, 0, 13, 64, 0),
                "beds beyond horizontal radius are excluded");
        require(!ResidentHomePolicy.isWithinDiscoveryBounds(0, 64, 0, 0, 69, 0),
                "beds above vertical range are excluded");
        require(!ResidentHomePolicy.isWithinDiscoveryBounds(0, 64, 0, 0, 60, 0),
                "beds below vertical range are excluded");
        require(!ResidentHomePolicy.isWithinDiscoveryBounds(Integer.MIN_VALUE, 64, 0,
                        Integer.MAX_VALUE, 64, 0),
                "extreme coordinates cannot overflow the radius check");
        System.out.println("ResidentHomePolicyChecks: OK");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
