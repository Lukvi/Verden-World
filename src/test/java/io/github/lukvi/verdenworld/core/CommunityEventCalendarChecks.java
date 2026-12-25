package io.github.lukvi.verdenworld.core;

import java.util.HashSet;
import java.util.Set;

public final class CommunityEventCalendarChecks {
    public static void main(String[] args) {
        validatesWeeklyCycle();
        rotatesAcrossSevenDays();
        offsetsDifferentSettlements();
        checksEventBoundaries();
        rejectsInvalidInputs();
        System.out.println("CommunityEventCalendarChecks: OK");
    }

    private static void validatesWeeklyCycle() {
        check(CommunityEventCalendar.eventCount() == 7, "seven community events expected");
        Set<String> ids = new HashSet<>();
        for (var event : CommunityEventCalendar.cycle()) {
            check(ids.add(event.id()), "event ids must be unique");
            check(!event.title().isBlank() && !event.description().isBlank(), "event text required");
            check(event.startTick() % 100L == 0L, "event start must align with server routine cadence");
            check(event.endTick() <= 24_000L, "event must end within the day");
        }
    }

    private static void rotatesAcrossSevenDays() {
        Set<String> ids = new HashSet<>();
        for (long day = 0; day < 7; day++) ids.add(CommunityEventCalendar.forDay("flerin", day).id());
        check(ids.size() == 7, "each locality should experience all seven events per week");
        check(CommunityEventCalendar.forDay("flerin", 0).id()
                .equals(CommunityEventCalendar.forDay("flerin", 7).id()), "weekly cycle must repeat");
    }

    private static void offsetsDifferentSettlements() {
        boolean different = false;
        for (long day = 0; day < 7; day++) {
            if (!CommunityEventCalendar.forDay("flerin", day).id()
                    .equals(CommunityEventCalendar.forDay("jord", day).id())) {
                different = true;
                break;
            }
        }
        check(different, "settlements should not all share an identical weekly schedule");
    }

    private static void checksEventBoundaries() {
        var event = CommunityEventCalendar.cycle().get(0);
        check(!event.activeAt(event.startTick() - 1), "event must not start early");
        check(event.activeAt(event.startTick()), "event should start at its start tick");
        check(event.activeAt(event.endTick() - 1), "event should remain active until its end");
        check(!event.activeAt(event.endTick()), "event should end at its end tick");
        check(event.startsAt(event.startTick()), "start marker should match");
        check(!event.startsAt(event.startTick() + 1), "start marker should be exact");
    }

    private static void rejectsInvalidInputs() {
        expectFailure(() -> CommunityEventCalendar.forDay("", 0));
        expectFailure(() -> CommunityEventCalendar.forDay("flerin", -1));
        expectFailure(() -> CommunityEventCalendar.forDay(null, 0));
    }

    private static void expectFailure(Runnable action) {
        try {
            action.run();
            throw new AssertionError("invalid input should fail");
        } catch (IllegalArgumentException expected) { }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
