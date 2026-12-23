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

        LifeProgress life = LifeProgress.EMPTY;
        check(life.level(LifeSkill.FARMING) == 0 && life.experienceToNextLevel(LifeSkill.FARMING) == 20, "agricultura começa no nível zero");
        life = life.add(LifeSkill.FARMING, 19);
        check(life.level(LifeSkill.FARMING) == 0 && life.experienceToNextLevel(LifeSkill.FARMING) == 1, "XP parcial de agricultura");
        life = life.add(LifeSkill.FARMING, 1);
        check(life.level(LifeSkill.FARMING) == 1 && life.experienceToNextLevel(LifeSkill.FARMING) == 35, "primeiro nível de agricultura");
        life = life.add(LifeSkill.COOKING, 35).add(LifeSkill.FISHING, 50).add(LifeSkill.GATHERING, 65);
        check(life.level(LifeSkill.COOKING) == 1 && life.level(LifeSkill.FISHING) == 1 && life.level(LifeSkill.GATHERING) == 2,
                "progressos das atividades são independentes");
        check(life.add(LifeSkill.FARMING, -10).farmingXp() == life.farmingXp(), "XP negativo não reduz progresso");
        check(LifeProgress.EMPTY.add(LifeSkill.FARMING, Long.MAX_VALUE).add(LifeSkill.FARMING, 1).farmingXp() == Long.MAX_VALUE,
                "XP não sofre overflow");
        ProfessionProgress professions = ProfessionProgress.empty();
        check(professions.level(Profession.LUMBERJACK) == 0 && professions.toNextLevel(Profession.MINER) == 20,
                "ofícios começam no nível zero");
        professions = professions.add(Profession.LUMBERJACK, 20).add(Profession.MINER, 35);
        check(professions.level(Profession.LUMBERJACK) == 1 && professions.level(Profession.MINER) == 1,
                "progressão de ofícios independente");
        check(professions.experience(Profession.COOK) == 0, "XP de um ofício não afeta os demais");
        check(ProfessionProgress.empty().add(Profession.ALCHEMIST, Long.MAX_VALUE).add(Profession.ALCHEMIST, 1)
                .experience(Profession.ALCHEMIST) == Long.MAX_VALUE, "XP de ofício não sofre overflow");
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
        int[] townMud = {0}, townConcrete = {0}, townMosaic = {0}, oasisPalms = {0};
        java.util.Set<Long> checkedChunks = new java.util.HashSet<>();
        for (Town.Lot lot : town.lots) {
            for (int cx = Math.floorDiv(lot.x1(), 16); cx <= Math.floorDiv(lot.x2(), 16); cx++)
                for (int cz = Math.floorDiv(lot.z1(), 16); cz <= Math.floorDiv(lot.z2(), 16); cz++)
                    if (checkedChunks.add(Town.key(cx, cz))) for (Town.Block b : town.chunk(cx, cz)) {
                        if (b.state().endsWith(":packed_mud") || b.state().endsWith(":mud_bricks")) townMud[0]++;
                        if (b.state().endsWith(":light_gray_concrete")) townConcrete[0]++;
                        if (b.state().startsWith("minecraft:orange_stained_glass_pane")) townMosaic[0]++;
                        if (b.state().startsWith("minecraft:acacia_log[axis=y]")) oasisPalms[0]++;
                    }
        }
        check(townMud[0] > 0 && townMosaic[0] > 0, "moradias usam adobe/barro e janelas coloridas");
        check(townConcrete[0] == 0, "moradias de Flerin não usam concreto moderno");
        check(oasisPalms[0] >= 4, "praça-oásis recebe palmeiras decorativas");
        for (String n : new String[]{"Cervo de Bronze", "Câmara de Arenito", "Zigurate da Família Mubarak", "Praça-oásis"})
            check(count(town, n) == 1, "construído: " + n);
        for (Town.Lot l : town.lots) {
            for (int x = l.x1(); x <= l.x2(); x++) for (int z = l.z1(); z <= l.z2(); z++)
                if (!l.name().equals("Portão do deserto")) check(!town.road.containsKey(Town.key(x, z)), "construção na rua: " + l.name());
            check(Math.abs(h.applyAsInt(l.x1(), l.z1()) - h.applyAsInt(l.x2(), l.z2())) <= 4, "terreno quase plano sob " + l.name());
            if (fails > 10) break;
        }
        City city = new City(f.x, f.z, 36_800, h, (x, z) -> terrain.sample(x, z).hasWater(), town);
        check(City.districtAt(0, -1400) == City.District.DJAR && City.districtAt(0, 0) == City.District.KHEMI && City.districtAt(0, 1400) == City.District.REAL, "Khemi entre Djar e o Real");
        check(City.districtAt(-9900, 0) == City.District.LOROS, "Lóros no extremo oeste");
        int[][] spots = {{0, 0}, {0, -1400}, {600, 600}, {4010, 316}, {-9800, 200}, {4000, 300}, {600, 3000}, {0, -10003}, {20000, 0}, {36700, 0}};
        int[] bazaar = {0}, sacredWindows = {0};
        for (int[] q : spots) {
            int[] n = {0};
            city.chunk((f.x + q[0]) >> 4, (f.z + q[1]) >> 4, (x, y, z, s) -> {
                n[0]++;
                check((x >> 4) == ((f.x + q[0]) >> 4) && (z >> 4) == ((f.z + q[1]) >> 4), "bloco fora do chunk");
                if (s.contains("orange_wool") || s.contains("yellow_wool") || s.contains("cyan_wool")) bazaar[0]++;
                if (s.contains("blue_stained_glass_pane")) sacredWindows[0]++;
            });
            check(n[0] > 0, "cidade vazia em " + q[0] + "," + q[1]);
        }
        // Varre chunks vizinhos ao centro dos distritos para não depender do alinhamento da origem com a grade.
        for (int[] center : new int[][]{{4000, 0}, {0, -1400}}) {
            int baseX = (f.x + center[0]) >> 4, baseZ = (f.z + center[1]) >> 4;
            for (int cx = baseX - 2; cx <= baseX + 2; cx++) for (int cz = baseZ - 2; cz <= baseZ + 2; cz++)
                city.chunk(cx, cz, (x, y, z, state) -> {
                    if (center[0] == 4000 && (state.contains("orange_wool") || state.contains("yellow_wool") || state.contains("red_wool"))) bazaar[0]++;
                    if (center[0] == 0 && state.contains("blue_stained_glass_pane")) sacredWindows[0]++;
                });
        }
        check(bazaar[0] > 0, "Akhen recebe toldos coloridos de comércio");
        check(sacredWindows[0] > 0, "Djar recebe janelas azuis emolduradas");
        if (a.length > 1) {   // prévia vista de cima: x z bloco (o mais alto de cada coluna)
            java.util.Map<Long, Town.Block> top = new java.util.HashMap<>();
            for (int cx = (f.x - 1100) >> 4; cx <= (f.x + 400) >> 4; cx++) for (int cz = (f.z - 800) >> 4; cz <= (f.z + 200) >> 4; cz++)
                for (Town.Block b : town.chunk(cx, cz)) if (!b.state().endsWith(":air"))
                    top.merge(Town.key(b.x(), b.z()), b, (p1, p2) -> p1.y() >= p2.y() ? p1 : p2);
            for (int cx = (f.x - 200) >> 4; cx <= (f.x + 200) >> 4; cx++) for (int cz = (f.z - 1000) >> 4; cz <= (f.z + 200) >> 4; cz++)
                city.chunk(cx, cz, (x, y, z, s) -> { if (!s.endsWith(":air")) top.merge(Town.key(x, z), new Town.Block(x, y, z, s), (p1, p2) -> p1.y() >= p2.y() ? p1 : p2); });
            StringBuilder sb = new StringBuilder();
            for (Town.Block b : top.values()) sb.append(b.x() - f.x).append(' ').append(b.z() - f.z).append(' ').append(b.state()).append('\n');
            Files.writeString(Path.of(a[1]), sb);
        }
        if (fails > 0) System.exit(1);
        System.out.println("OK: simulação");
    }
}
