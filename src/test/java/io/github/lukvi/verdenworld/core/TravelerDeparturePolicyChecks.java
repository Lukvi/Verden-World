package io.github.lukvi.verdenworld.core;

public final class TravelerDeparturePolicyChecks {
    public static void main(String[] args) {
        long departure = TravelerDeparturePolicy.departureTick(10_000L, 48_000L);
        require(departure == 58_000L, "two-day lifetime is calculated from world time");
        require(!TravelerDeparturePolicy.shouldDepart(57_999L, departure, false, false, false),
                "traveler remains before the departure time");
        require(TravelerDeparturePolicy.shouldDepart(58_000L, departure, false, false, false),
                "traveler departs after the lifetime expires");
        require(!TravelerDeparturePolicy.shouldDepart(60_000L, departure, true, false, false),
                "traveler stays while a player is nearby");
        require(!TravelerDeparturePolicy.shouldDepart(60_000L, departure, false, true, false),
                "leashed traveler stays with the player");
        require(!TravelerDeparturePolicy.shouldDepart(60_000L, departure, false, false, true),
                "traveler carrying passengers does not disappear");
        require(TravelerDeparturePolicy.departureTick(20L, 0L) == 20L,
                "zero lifetime schedules immediate departure");
        require(TravelerDeparturePolicy.departureTick(20L, -1L) == 20L,
                "negative lifetime schedules immediate departure");
        require(TravelerDeparturePolicy.departureTick(Long.MAX_VALUE - 2L, 10L) == Long.MAX_VALUE,
                "departure time saturates instead of overflowing");
        require(!TravelerDeparturePolicy.shouldDepart(Long.MAX_VALUE, Long.MAX_VALUE, false, false, false),
                "unscheduled residents are not removed");
        System.out.println("TravelerDeparturePolicyChecks: OK");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
    private static void require(boolean condition, String message, Object... ignored) {
        if (!condition) throw new AssertionError(message);
    }
}
