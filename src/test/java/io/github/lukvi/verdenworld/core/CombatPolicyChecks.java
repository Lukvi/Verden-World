package io.github.lukvi.verdenworld.core;

import io.github.lukvi.verdenworld.core.CombatPolicy.Element;
import io.github.lukvi.verdenworld.core.CombatPolicy.Reaction;
import io.github.lukvi.verdenworld.core.CombatPolicy.State;

public final class CombatPolicyChecks {
    public static void main(String[] args) {
        var fire = CombatPolicy.magicHit(State.EMPTY, Element.FIRE, 100);
        expect(fire.reaction() == Reaction.NONE && fire.next().markAt(101) == Element.FIRE, "marca");
        var flash = CombatPolicy.magicHit(fire.next(), Element.LIGHT, 120);
        expect(flash.reaction() == Reaction.FLASH && flash.multiplier() == 1.35F, "clarão");
        expect(flash.next().markAt(121) == Element.NONE, "reação consome a marca");
        expect(CombatPolicy.magicHit(fire.next(), Element.LIGHT, 220).reaction() == Reaction.NONE, "expira");
        expect(CombatPolicy.reaction(Element.SOUND, Element.FIRE) == Reaction.RESONANT_BURST, "explosão");
        expect(CombatPolicy.reaction(Element.LIGHT, Element.SOUND) == Reaction.PRISM, "prisma");
        expect(CombatPolicy.reaction(Element.FIRE, Element.FIRE) == Reaction.NONE, "mesmo elemento");

        expect(CombatPolicy.reaction(Element.ICE, Element.FIRE) == Reaction.THERMAL_SHOCK, "choque térmico");
        expect(CombatPolicy.reaction(Element.SOUND, Element.ICE) == Reaction.SHATTER, "estilhaço");
        expect(CombatPolicy.reaction(Element.ICE, Element.LIGHT) == Reaction.PRISM, "prisma de gelo");
        expect(CombatPolicy.elementOf("gelo") == Element.ICE
                && CombatPolicy.elementOf("pirocinese") == Element.FIRE, "grimório");
        expect(CombatPolicy.foe("troll").weakness() == Element.FIRE, "fraqueza");
        expect(CombatPolicy.foe("zombie").postureScale() == 1.0F, "inimigo comum");
        expect(CombatPolicy.weaponPosture("war_mace") > CombatPolicy.weaponPosture("longsword"), "maça");

        float max = CombatPolicy.maxPosture(20);
        var first = CombatPolicy.postureHit(State.EMPTY, 12, max, 0);
        expect(!first.justBroke() && first.next().postureAt(60) == 12, "acumula");
        expect(first.next().postureAt(108) == 0, "recupera");
        var second = CombatPolicy.postureHit(first.next(), 12, max, 10);
        expect(second.justBroke() && second.next().broken(11), "quebra");
        expect(CombatPolicy.magicHit(second.next(), Element.FIRE, 11).multiplier() == 1.5F, "bônus");
        expect(!CombatPolicy.postureHit(second.next(), 99, max, 100).justBroke(), "imunidade");
        expect(CombatPolicy.postureHit(second.next(), 99, max, 170).justBroke(), "imunidade acaba");
        expect(second.next().idle(170), "descartável");
        expect(CombatPolicy.maxPosture(1000) == 120, "teto para chefes");
        System.out.println("CombatPolicyChecks: OK");
    }

    private static void expect(boolean ok, String label) {
        if (!ok) throw new AssertionError(label);
    }
}
