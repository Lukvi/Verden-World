package io.github.lukvi.verdenworld.core;

public final class PrisonPolicyChecks {
    public static void main(String[] args) {
        check(PrisonPolicy.phase(0) == PrisonPolicy.Phase.CHAMADA, "amanhecer é chamada");
        check(PrisonPolicy.phase(1500) == PrisonPolicy.Phase.CAFE, "depois vem o café");
        check(PrisonPolicy.phase(3000) == PrisonPolicy.Phase.TRABALHO, "manhã de trabalho");
        check(PrisonPolicy.phase(8000) == PrisonPolicy.Phase.PATIO, "tarde no pátio");
        check(PrisonPolicy.phase(12000) == PrisonPolicy.Phase.JANTA, "janta");
        check(PrisonPolicy.phase(18000 + 24000L * 3) == PrisonPolicy.Phase.RECOLHER, "noite trancado");
        check(!PrisonPolicy.Phase.RECOLHER.open && PrisonPolicy.Phase.TRABALHO.open, "portão acompanha a rotina");
        check(PrisonPolicy.sentence(5) > PrisonPolicy.sentence(1), "pena cresce com as estrelas");
        check(PrisonPolicy.motrySentence(3) > PrisonPolicy.sentence(3), "Motry pesa mais que o calabouço");
        check(PrisonPolicy.clock(4800).equals("4:00") && PrisonPolicy.clock(130).equals("0:07"), "relógio da pena");
        check(PrisonPolicy.sees(1.5, -1, true), "encostado não há esconderijo");
        check(PrisonPolicy.sees(10, 0.9, false) && !PrisonPolicy.sees(10, 0.9, true), "agachado passa mais perto");
        check(!PrisonPolicy.sees(5, -0.5, false), "de costas não vê");

        var shot = new CutscenePath.Shot(true, 0, 0, 0, 0, 90, 10, 4, 3, 1, 1, 100);
        var start = CutscenePath.pose(shot, 0, 100, 64, 100);
        var end = CutscenePath.pose(shot, 500, 100, 64, 100);
        check(Math.abs(start.x() - 110) < 0.01 && Math.abs(start.y() - 67) < 0.01, "começa a leste, no alto");
        check(Math.abs(end.z() - 104) < 0.01 && Math.abs(end.x() - 100) < 0.01, "termina ao sul, perto");
        check(Math.abs(end.yaw()) - 180 < 0.01 && end.yaw() != 0, "olha de volta para o centro");
        check(CutscenePath.pose(shot, 0, 100, 64, 100).pitch() > 0, "do alto a câmera olha para baixo");
        System.out.println("Prisão e cenas: regras conferidas.");
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
