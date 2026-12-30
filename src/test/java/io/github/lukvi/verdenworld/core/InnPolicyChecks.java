package io.github.lukvi.verdenworld.core;

public final class InnPolicyChecks {
    public static void main(String[] args) {
        long now = 1000;
        long paid = InnPolicy.extend(0, now);
        require(paid == now + InnPolicy.DAY, "a primeira diária conta a partir de agora");
        require(InnPolicy.active(paid, now) && !InnPolicy.active(paid, paid), "vence no prazo");
        require(InnPolicy.daysLeft(paid, now) == 1 && InnPolicy.daysLeft(paid, paid + 1) == 0, "diárias restantes");
        for (int i = 1; i < InnPolicy.MAX_DAYS; i++) paid = InnPolicy.extend(paid, now);
        require(InnPolicy.daysLeft(paid, now) == InnPolicy.MAX_DAYS, "acumula até o limite");
        require(InnPolicy.extend(paid, now) == paid, "não passa do limite");
        System.out.println("InnPolicyChecks OK");
    }

    private static void require(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}
