package io.github.lukvi.verdenworld.core;

public final class CombatShieldPolicyChecks {
    public static void main(String[] args) {
        var active = new CombatShieldPolicy.Shield(2, 0);
        var first = CombatShieldPolicy.absorb(active, 100, true);
        require(first.blocked() && first.next().hitsRemaining() == 1,
                "primeiro ataque deve consumir uma carga");
        var second = CombatShieldPolicy.absorb(first.next(), 101, true);
        require(second.blocked() && second.next() == null,
                "segundo ataque deve consumir a última carga");

        var timed = new CombatShieldPolicy.Shield(5, 500);
        var beforeExpiry = CombatShieldPolicy.absorb(timed, 499, true);
        require(beforeExpiry.blocked() && beforeExpiry.next().hitsRemaining() == 4,
                "barreira temporária deve funcionar antes do fim");
        var expired = CombatShieldPolicy.absorb(timed, 500, true);
        require(!expired.blocked() && expired.next() == null,
                "barreira deve expirar no limite exato");
        var nonAttack = CombatShieldPolicy.absorb(timed, 200, false);
        require(!nonAttack.blocked() && nonAttack.next().equals(timed),
                "dano sem atacante não deve consumir golpe da barreira");
        require(!CombatShieldPolicy.absorb(null, 10, true).blocked(),
                "ausência de barreira não bloqueia dano");
        System.out.println("CombatShieldPolicyChecks: cargas, expiração e origem do dano OK.");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
