package io.github.lukvi.verdenworld.core;

import java.util.HashSet;
import java.util.Set;

public final class CommunityActivityCatalogChecks {
    public static void main(String[] args) {
        check(CommunityActivityCatalog.size() == 1_000, "catalog must contain exactly 1000 activities");
        check(CommunityActivityCatalog.hasUniqueIds(), "all activity ids must be unique");
        Set<String> descriptions = new HashSet<>();
        for (var pillar : CommunityActivityCatalog.Pillar.values()) {
            var activities = CommunityActivityCatalog.forPillar(pillar);
            check(activities.size() == 100, "each pillar must have 100 activities: " + pillar);
            for (var activity : activities) {
                check(activity.pillar() == pillar, "activity must be indexed in its pillar");
                check(!activity.scene().isBlank() && !activity.action().isBlank(), "scene and action required");
                check(!activity.destination().isBlank(), "destination required");
                descriptions.add(activity.description());
            }
        }
        check(descriptions.size() == 1_000, "all descriptions should be distinct");
        var residentA = CommunityActivityCatalog.forResident("morador_01", "agricultor", 12);
        var residentB = CommunityActivityCatalog.forResident("morador_01", "agricultor", 12);
        check(residentA.equals(residentB), "selection must be deterministic");
        check(residentA.pillar() == CommunityActivityCatalog.Pillar.COZY, "farmer should get cozy activity");
        check(CommunityActivityCatalog.forResident("guard_01", "guarda", 0).pillar()
                == CommunityActivityCatalog.Pillar.COMBAT, "guard should get combat activity");
        check(CommunityActivityCatalog.forResident("mage_01", "mago", 0).pillar()
                == CommunityActivityCatalog.Pillar.MAGIC, "mage should get magic activity");
        expectFailure(() -> CommunityActivityCatalog.forResident("", "agricultor", 0));
        expectFailure(() -> CommunityActivityCatalog.forResident("resident", "agricultor", -1));
        System.out.println("CommunityActivityCatalogChecks: OK (1000 activities)");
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
