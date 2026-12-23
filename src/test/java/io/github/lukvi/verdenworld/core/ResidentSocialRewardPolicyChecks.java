package io.github.lukvi.verdenworld.core;

/** Protege a progressão social contra recompensas ausentes ou duplicadas. */
public final class ResidentSocialRewardPolicyChecks {
    private ResidentSocialRewardPolicyChecks() { }

    public static void main(String[] args) {
        check(ResidentSocialRewardPolicy.experience(true, 0, 1) == 8,
                "primeiro encontro concede a recompensa maior");
        check(ResidentSocialRewardPolicy.experience(false, 4, 4) == 0,
                "interações no mesmo dia não repetem XP");
        check(ResidentSocialRewardPolicy.experience(false, 4, 5) == 2,
                "novo dia concede a recompensa diária");
        check(ResidentSocialRewardPolicy.experience(false, 5, 4) == 0,
                "dia anterior não concede XP");
        System.out.println("ResidentSocialRewardPolicyChecks: OK");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
