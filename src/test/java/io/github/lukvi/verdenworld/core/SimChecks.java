package io.github.lukvi.verdenworld.core;

import io.github.lukvi.verdenworld.core.sim.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;

/** Verificações da simulação: java SimChecks <pasta sim>. */
public class SimChecks {
    static int fails = 0;
    static void check(boolean ok, String msg) { if (!ok) { fails++; System.out.println("FALHOU: " + msg); } }

    public static void main(String[] a) throws Exception {
        GameCalendar cal = new GameCalendar(30, 12, 1);
        check(cal.at(0).hour() == 6 && cal.at(0).day() == 1, "começa às 06:00 do dia 1");
        check(cal.at(18000).hour() == 0 && cal.at(18000).day() == 2, "vira à meia-noite");
        check(cal.at(24000L * 30).month() == 2, "vira o mês");
        check(cal.at(24000L * 360).year() == 2 && cal.at(24000L * 360).month() == 1, "vira o ano");

        CharacterProfile p = CharacterProfile.create("Ana d'Ávila", new int[]{0, 1, 2, 3, 4, 5, 6, 0});
        check(CharacterProfile.parse(p.serialize()).equals(p), "personagem vai e volta");
        check(p.money() == 0 && p.profession().isEmpty() && p.properties().isEmpty(), "começa sem nada");
        for (String bad : new String[]{"", "A", "x\ty", "§cAna", "a".repeat(25)}) check(!CharacterProfile.validName(bad), "nome recusado: " + bad);
        try { CharacterProfile.create("Ana", new int[]{9, 0, 0, 0, 0, 0, 0, 0}); check(false, "opção fora da lista"); }
        catch (IllegalArgumentException ok) { }

        Properties bad = new Properties();
        bad.setProperty("dias_por_mes", "0");
        check(SimConfig.from(bad).calendar().daysPerMonth() == 30, "configuração inválida volta ao padrão");

        PlaceRegistry reg = new PlaceRegistry();
        reg.loadPlaces(Files.readAllLines(Path.of(a[0], "places.txt")));
        reg.loadResidents(Files.readAllLines(Path.of(a[0], "residents.txt")));
        check(reg.errors.isEmpty(), "registros sem erro: " + reg.errors);
        check(!reg.residents().isEmpty(), "há habitantes");
        reg.loadResidents(List.of("x|X|flerin|y|8:nao_existe"));
        check(reg.errors.size() == 1, "lugar inexistente é recusado");
        for (Resident r : reg.residents()) {
            Resident.State prev = r.stateAt(0, reg);
            for (int m = 1; m <= 24 * 60; m++) {       // sem saltos ao longo do dia, inclusive à meia-noite
                Resident.State s = r.stateAt((m % 1440) / 60.0, reg);
                check(Math.hypot(s.dx() - prev.dx(), s.dz() - prev.dz()) <= Resident.BLOCKS_PER_HOUR / 60 + 0.01, r.id() + " saltou no minuto " + m);
                prev = s;
                if (fails > 5) break;
            }
        }
        if (fails > 0) System.exit(1);
        System.out.println("OK: simulação");
    }
}
