package io.github.lukvi.verdenworld.core;

public final class ResidentHomePolicyChecks {
    public static void main(String[] args) {
        require(ResidentHomePolicy.isWithinDiscoveryBounds(0, 64, 0, 12, 72, -12),
                "horizontal and upper vertical search boundaries are inclusive");
        require(ResidentHomePolicy.isWithinDiscoveryBounds(0, 64, 0, -12, 56, 12),
                "lower vertical boundary is included");
        require(ResidentHomePolicy.isWithinDiscoveryBounds(0, 64, 0, 0, 72, 0),
                "beds on upper floors remain discoverable");
        require(ResidentHomePolicy.isWithinDiscoveryBounds(0, 64, 0, 0, 56, 0),
                "beds in basements remain discoverable");
        require(!ResidentHomePolicy.isWithinDiscoveryBounds(0, 64, 0, 13, 64, 0),
                "beds beyond horizontal radius are excluded");
        require(!ResidentHomePolicy.isWithinDiscoveryBounds(0, 64, 0, 0, 73, 0),
                "beds above vertical range are excluded");
        require(!ResidentHomePolicy.isWithinDiscoveryBounds(0, 64, 0, 0, 55, 0),
                "beds below vertical range are excluded");
        require(!ResidentHomePolicy.isWithinDiscoveryBounds(Integer.MIN_VALUE, 64, 0,
                        Integer.MAX_VALUE, 64, 0),
                "extreme coordinates cannot overflow the radius check");
        require(ResidentHomePolicy.isWithinAssignmentBounds(0, 64, 0, 48, 80, -48),
                "house assignment reaches existing homes across a settlement block");
        require(ResidentHomePolicy.isWithinAssignmentBounds(0, 64, 0, 0, 48, 0),
                "house assignment reaches basements");
        require(!ResidentHomePolicy.isWithinAssignmentBounds(0, 64, 0, 49, 64, 0),
                "house assignment excludes homes beyond its bounded radius");
        require(!ResidentHomePolicy.isWithinAssignmentBounds(0, 64, 0, 0, 81, 0),
                "house assignment excludes excessive vertical distance");
        require(!ResidentHomePolicy.isWithinAssignmentBounds(Integer.MIN_VALUE, 64, 0,
                        Integer.MAX_VALUE, 64, 0),
                "house assignment coordinates cannot overflow");
        System.out.println("ResidentHomePolicyChecks: OK");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
