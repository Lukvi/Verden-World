package io.github.lukvi.verdenworld.core;

public final class NightSkyPolicyChecks {
    public static void main(String[] args) {
        check(!NightSkyPolicy.night(6000));
        check(NightSkyPolicy.auroraStrength(18000) == 1F);
        check(NightSkyPolicy.auroraStrength(13500) == 0F);
        check(NightSkyPolicy.northern("geerd") && !NightSkyPolicy.northern("jord"));
        System.out.println("NightSkyPolicyChecks: OK");
    }

    private static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }
}
