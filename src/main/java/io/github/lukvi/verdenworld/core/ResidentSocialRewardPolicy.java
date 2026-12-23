package io.github.lukvi.verdenworld.core;

/** Recompensa social de interações com residentes próprios, limitada por dia. */
public final class ResidentSocialRewardPolicy {
    private ResidentSocialRewardPolicy() { }

    public static int experience(boolean firstMeeting, long lastInteractionDay, long currentDay) {
        if (firstMeeting) return 8;
        return currentDay > lastInteractionDay ? 2 : 0;
    }
}
