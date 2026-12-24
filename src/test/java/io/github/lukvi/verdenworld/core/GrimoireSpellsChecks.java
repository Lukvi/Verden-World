package io.github.lukvi.verdenworld.core;

public final class GrimoireSpellsChecks {
    public static void main(String[] args) {
        var ids = new java.util.HashSet<String>();
        for (var spell : GrimoireSpells.ALL) {
            require(ids.add(spell.id()), "id repetido " + spell.id());
            require(GrimoireSpells.byId(spell.id()) == spell, "busca " + spell.id());
            require(spell.auraCost() > 0 && spell.auraCost() <= 100, "Aura impossível " + spell.name());
            require(spell.price() >= 0 && spell.cooldownTicks() > 0, "custos " + spell.name());
        }
        require(GrimoireSpells.ALL.size() == 20, "o grimório tem 20 magias");
        System.out.println("GrimoireSpellsChecks: 20 magias OK.");
    }
    private static void require(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
