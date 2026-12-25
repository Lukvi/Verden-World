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
        require(ResidentHomePolicy.isSameBedReservation(10, 64, 10, 11, 64, 10, 10, 64, 10),
                "a resident anchor at the head reserves the bed");
        require(ResidentHomePolicy.isSameBedReservation(10, 64, 10, 11, 64, 10, 11, 64, 10),
                "legacy foot anchors reserve the same bed");
        require(!ResidentHomePolicy.isSameBedReservation(10, 64, 10, 11, 64, 10, 12, 64, 10),
                "a different adjacent block does not reserve the bed");
        require(!ResidentHomePolicy.isSameBedReservation(10, 64, 10, 11, 64, 10, 10, 65, 10),
                "a block above the bed does not reserve the bed");
        require(ResidentHomePolicy.isSameBedReservation(10, 64, 10, 11, 64, 10, 10, 64, 10),
                "a saved home anchor on the head reserves the whole bed");
        require(ResidentHomePolicy.isSameBedReservation(10, 64, 10, 11, 64, 10, 11, 64, 10),
                "legacy anchors on the foot cannot duplicate the same house bed");
        require(!ResidentHomePolicy.isSameBedReservation(10, 64, 10, 11, 64, 10, 12, 64, 10),
                "different beds remain independently assignable");
        require(ResidentHomePolicy.isSameHouseReservation(10, 64, 10, 16, 66, 16),
                "two beds inside the same building reserve one house");
        require(!ResidentHomePolicy.isSameHouseReservation(10, 64, 10, 20, 64, 10),
                "separate nearby buildings can have separate owners");
        require(!ResidentHomePolicy.isSameHouseReservation(10, 64, 10, 10, 72, 10),
                "separate stacked buildings can have separate owners");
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
        require(!ResidentHomePolicy.isDiscoveryCoolingDown(100L, 100L),
                "home discovery can retry exactly at the cooldown boundary");
        require(ResidentHomePolicy.isDiscoveryCoolingDown(99L, 100L),
                "home discovery waits before the retry boundary");
        require(ResidentHomePolicy.nextDiscoveryRetry(100L) == 700L,
                "missing home retries after the bounded interval");
        require(ResidentHomePolicy.nextDiscoveryRetry(Long.MAX_VALUE - 10L) == Long.MAX_VALUE,
                "retry timestamp saturates instead of overflowing");
        System.out.println("ResidentHomePolicyChecks: OK");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
