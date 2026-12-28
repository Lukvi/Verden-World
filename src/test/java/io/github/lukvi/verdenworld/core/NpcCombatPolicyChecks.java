package io.github.lukvi.verdenworld.core;

import java.util.List;

public final class NpcCombatPolicyChecks {
    public static void main(String[] args) {
        var fire = move("Chama", "bolt", "fire", "-");
        var gale = move("Rajada", "nova", "wind", "-");
        var cut = move("Corte", "cleave", "steel", "-");
        var cure = move("Cura", "heal", "light", "group");
        var guard = move("Guarda", "ward", "light", "-");
        var dash = move("Salto", "leap", "wind", "-");
        check(NpcCombatPolicy.form("pickpocket").isEmpty(), "exploração não entra na luta");
        check(NpcCombatPolicy.form("summon").isEmpty(), "invocação fica de fora");
        List<NpcCombatPolicy.Move> kit = List.of(fire, gale, cure, guard);
        check(pick(kit, 4, 1.0F, false, 1, "", false) == gale, "usa o golpe mais forte em alcance");
        check(pick(kit, 4, 0.5F, false, 1, "", false) == cure, "ferido se cura");
        check(pick(kit, 4, 1.0F, true, 1, "", false) == cure, "socorre o aliado");
        check(pick(List.of(fire, guard), 4, 0.4F, false, 1, "", false) == guard, "ferido se protege");
        check(pick(kit, 4, 1.0F, false, 1, "wind", false) == fire, "responde à marca com o elemento que combina");
        check(pick(kit, 4, 1.0F, false, 3, "", false) == gale, "área contra grupo");
        check(pick(kit, 10, 1.0F, false, 1, "", false) == fire, "de longe usa projétil");
        check(pick(List.of(cut, dash), 10, 1.0F, false, 1, "", false) == dash, "corpo a corpo avança");
        check(pick(kit, 4, 1.0F, false, 1, "", true) == null, "em retirada não ataca");
        check(NpcCombatPolicy.choose(kit, m -> false, now(4, 1.0F, false, 1, "", false)).isEmpty(), "em recarga");
        check(NpcCombatPolicy.unlocked(kit, 1).size() == 2, "novato");
        check(NpcCombatPolicy.unlocked(kit, 12).size() == 4, "veterano");
        check(NpcCombatPolicy.comboMultiplier(2) > NpcCombatPolicy.comboMultiplier(0), "terceiro golpe");
        check(NpcCombatPolicy.ranged("bow", List.of(cut)), "arco é de longe");
        check(!NpcCombatPolicy.ranged("iron_sword", List.of(fire)), "espada é de perto");
        check(NpcCombatPolicy.ranged("air", List.of(fire)), "mago é de longe");
    }

    private static NpcCombatPolicy.Move move(String name, String kind, String school, String arg) {
        var art = new ArcaneArts.Art(kind, school, arg, 10, 20);
        return NpcCombatPolicy.move(name, art, "", 10).orElseThrow();
    }

    private static NpcCombatPolicy.Situation now(double distance, float health, boolean hurt, int crowd,
                                                 String mark, boolean retreating) {
        return new NpcCombatPolicy.Situation(distance, health, hurt, crowd, mark, retreating);
    }

    private static NpcCombatPolicy.Move pick(List<NpcCombatPolicy.Move> kit, double distance, float health,
                                             boolean hurt, int crowd, String mark, boolean retreating) {
        return NpcCombatPolicy.choose(kit, m -> true, now(distance, health, hurt, crowd, mark, retreating))
                .orElse(null);
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}
