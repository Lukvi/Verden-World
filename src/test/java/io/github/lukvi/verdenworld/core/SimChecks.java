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

    static long count(Town t, String name) { return t.lots.stream().filter(l -> l.name().equals(name)).count(); }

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
        VerdenTerrain terrain = VerdenTerrain.loadFromDir(Path.of(a[0]).resolveSibling("maps"));
        Location f = terrain.byId.get("flerin");
        PlaceRegistry base = new PlaceRegistry();
        base.loadPlaces(Files.readAllLines(Path.of(a[0], "places.txt")));
        base.loadResidents(Files.readAllLines(Path.of(a[0], "residents.txt")));
        java.util.function.IntBinaryOperator h = (x, z) -> terrain.sample(x, z).surface;
        Town town = new Town("flerin", f.x, f.z, base, h);
        check(town.size() > 1000 && town.size() == new Town("flerin", f.x, f.z, base, h).size(), "cidade determinística");
        check(count(town, "Moradias de Khemi") == 12 && count(town, "Moradias de Lóros") == 30, "todas as casas couberam");
        for (String n : new String[]{"Cervo de Bronze", "Câmara de Arenito", "Zigurate da Família Mubarak", "Praça-oásis"})
            check(count(town, n) == 1, "construído: " + n);
        for (Town.Lot l : town.lots) {
            for (int x = l.x1(); x <= l.x2(); x++) for (int z = l.z1(); z <= l.z2(); z++)
                if (!l.name().equals("Portão do deserto")) check(!town.road.containsKey(Town.key(x, z)), "construção na rua: " + l.name());
            check(Math.abs(h.applyAsInt(l.x1(), l.z1()) - h.applyAsInt(l.x2(), l.z2())) <= 1, "terreno plano sob " + l.name());
            if (fails > 10) break;
        }
        if (a.length > 1) {   // prévia vista de cima: x z bloco (o mais alto de cada coluna)
            java.util.Map<Long, Town.Block> top = new java.util.HashMap<>();
            for (int cx = (f.x - 1100) >> 4; cx <= (f.x + 400) >> 4; cx++) for (int cz = (f.z - 800) >> 4; cz <= (f.z + 200) >> 4; cz++)
                for (Town.Block b : town.chunk(cx, cz)) if (!b.state().endsWith(":air"))
                    top.merge(Town.key(b.x(), b.z()), b, (p1, p2) -> p1.y() >= p2.y() ? p1 : p2);
            StringBuilder sb = new StringBuilder();
            for (Town.Block b : top.values()) sb.append(b.x() - f.x).append(' ').append(b.z() - f.z).append(' ').append(b.state()).append('\n');
            Files.writeString(Path.of(a[1]), sb);
        }
        if (fails > 0) System.exit(1);
        System.out.println("OK: simulação");
    }
}
