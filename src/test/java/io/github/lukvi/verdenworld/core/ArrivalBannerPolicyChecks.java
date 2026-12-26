package io.github.lukvi.verdenworld.core;

public final class ArrivalBannerPolicyChecks {
    public static void main(String[] args) {
        if (ArrivalBannerPolicy.stillInside(null, 0, 0)) throw new AssertionError("sem local");
        System.out.println("ArrivalBannerPolicyChecks: OK");
    }
}
