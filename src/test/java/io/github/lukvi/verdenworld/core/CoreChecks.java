package io.github.lukvi.verdenworld.core;

import java.nio.file.Path;

/** Verificações do núcleo (sem JUnit, para rodar com javac puro): java CoreChecks <pasta maps>. Sai com código 1 se algo falhar. */
public class CoreChecks {
    static int fails = 0;
    static void check(boolean ok, String msg) { if (!ok) { fails++; System.out.println("FALHOU: " + msg); } }

    public static void main(String[] a) throws Exception {
        // Direção de câmera da introdução: poses finitas, movimento suave e enquadramentos seguros.
        for (int stage = 0; stage <= 6; stage++) {
            CinematicCameraPath.Pose previous = null;
            for (int tick = 0; tick <= 100; tick += 5) {
                CinematicCameraPath.Pose pose = CinematicCameraPath.sample(stage, tick);
                check(Double.isFinite(pose.x()) && Double.isFinite(pose.y()) && Double.isFinite(pose.z())
                        && Float.isFinite(pose.yaw()) && Float.isFinite(pose.pitch()),
                        "câmera cinematográfica produz pose finita no estágio " + stage);
                check(pose.yaw() >= -180.0F && pose.yaw() <= 180.0F
                        && pose.pitch() >= -90.0F && pose.pitch() <= 90.0F,
                        "rotação normalizada da câmera permanece dentro dos limites no estágio " + stage);
                if (stage >= 2) {
                    double radius = Math.hypot(pose.x(), pose.z());
                    check(radius >= 2.8 && radius <= 4.5,
                            "órbita da câmera mantém distância segura de Lys no estágio " + stage);
                }
                if (previous != null) {
                    double movement = Math.sqrt(Math.pow(pose.x() - previous.x(), 2)
                            + Math.pow(pose.y() - previous.y(), 2)
                            + Math.pow(pose.z() - previous.z(), 2));
                    check(movement < 0.35,
                            "trajetória da câmera não apresenta salto entre quadros no estágio " + stage);
                }
                previous = pose;
            }
        }
        check(Math.abs(CinematicCameraPath.sample(0, 0).z() - 19.5) < 0.001,
                "câmera inicia na posição de observação da rua");
        check(Math.abs(Math.abs(CinematicCameraPath.sample(1, 100).yaw()) - 180.0F) < 0.001,
                "tremor do impacto termina sem rotação residual");
        // Bancas físicas: três por capital, sem IDs duplicados nem localidades fora do escopo.
        java.util.Set<String> vendorTags = new java.util.HashSet<>();
        java.util.Map<String, Integer> vendorCounts = new java.util.HashMap<>();
        for (MarketVendorCatalog.Stall stall : MarketVendorCatalog.stalls()) {
            check(vendorTags.add(stall.tag()), "banca de mercado possui identificador único: " + stall.tag());
            check(stall.index() >= 0 && stall.index() < 3,
                    "índice da banca permanece dentro do catálogo: " + stall.tag());
            vendorCounts.merge(stall.locationId(), 1, Integer::sum);
        }
        check(MarketVendorCatalog.stalls().size() == 9,
                "catálogo contém nove bancas físicas de mercado");
        check(vendorCounts.getOrDefault("flerin", 0) == 3
                        && vendorCounts.getOrDefault("veroogh", 0) == 3
                        && vendorCounts.getOrDefault("jord", 0) == 3
                        && vendorCounts.size() == 3,
                "comerciantes ficam restritos às três praças de mercado configuradas");
        Location village = new Location("test_village", "Vila teste", "vila", "Teste",
                0, 0, 0, 0, "CANON", false);
        Location mine = new Location("test_mine", "Mina teste", "minas", "Teste",
                0, 0, 0, 0, "TEXTO", false);
        Location tower = new Location("test_tower", "Torre teste", "torre", "Teste",
                0, 0, 0, 0, "CANON", false);
        Location forest = new Location("test_forest", "Floresta teste", "floresta", "Teste",
                0, 0, 0, 0, "CANON", false);
        check(village.isSettlement(), "vilas recebem população");
        check(mine.isSettlement(), "minas podem receber trabalhadores locais");
        check(new Location("test_mountain_city", "Cidade montanhosa", "cidade-montanha", "Teste",
                0, 0, 0, 0, "CANON", false).isSettlement(), "cidades montanhosas recebem população");
        check(new Location("test_island_city", "Cidade insular", "ilha-cidade", "Teste",
                0, 0, 0, 0, "CANON", false).isSettlement(), "cidades insulares recebem população");
        check(!new Location("test_fortress", "Fortaleza", "fortaleza-torre", "Teste",
                0, 0, 0, 0, "CANON", false).isSettlement(), "torres-fortaleza não recebem população civil automática");
        check(!tower.isSettlement(), "torres não recebem população civil automaticamente");
        check(!forest.isSettlement(), "florestas não recebem população civil automaticamente");

        VerdenTerrain t = VerdenTerrain.loadFromDir(Path.of(a[0]));
        VerdenTerrain t2 = VerdenTerrain.loadFromDir(Path.of(a[0]));
        Column c = new Column(), d = new Column();

        // 0c. progressão RPG: habilidades sobem por uso, sem classe obrigatória.
        SkillProgress emptySkill = SkillProgress.empty();
        check(emptySkill.level() == 0 && emptySkill.experience() == 0L, "habilidade começa no nível zero");
        check(emptySkill.progressToNextLevel() == 0.0, "progresso inicial da habilidade");
        SkillProgress almostFirst = emptySkill.addingExperience(99);
        check(almostFirst.level() == 0 && almostFirst.experienceIntoLevel() == 99L,
                "XP parcial não antecipa o nível");
        SkillProgress firstLevel = almostFirst.addingExperience(1);
        check(firstLevel.level() == 1 && firstLevel.experienceIntoLevel() == 0L,
                "primeiro nível no limiar exato");
        check(firstLevel.experienceToNextLevel() == 200L, "XP necessário entre níveis");
        check(new SkillProgress(599).masteryBonus() == 0, "maestria não antecipa o nível 3");
        check(new SkillProgress(600).masteryBonus() == 1, "primeiro marco de maestria no nível 3");
        check(new SkillProgress(2_100).masteryBonus() == 2, "segundo marco de maestria no nível 6");
        check(new SkillProgress(4_500).masteryBonus() == 3, "terceiro marco de maestria no nível 9");
        check(new SkillProgress(5_500).masteryBonus() == 3, "maestria permanece limitada a três bônus");
        check(firstLevel.addingExperience(199).level() == 1, "segundo nível não antecipa");
        check(firstLevel.addingExperience(200).level() == 2, "segundo nível no limiar exato");
        SkillProgress maxSkill = emptySkill.addingExperience(Long.MAX_VALUE);
        check(maxSkill.level() == SkillProgress.MAX_LEVEL
                && maxSkill.experience() == SkillProgress.thresholdForLevel(SkillProgress.MAX_LEVEL)
                && maxSkill.isMaxLevel(), "XP limitado ao nível máximo");
        check(maxSkill.addingExperience(100) == maxSkill, "habilidade máxima não acumula XP excedente");
        boolean rejectedNegativeXp = false;
        try { emptySkill.addingExperience(-1); } catch (IllegalArgumentException expected) { rejectedNegativeXp = true; }
        check(rejectedNegativeXp, "ganho de XP rejeita valor negativo");

        PlayerProgress playerProgress = PlayerProgress.empty();
        PlayerProgress afterForaging = playerProgress.earning(PlayerProgress.Skill.FORAGING, 125);
        PlayerProgress afterFarming = afterForaging.earning(PlayerProgress.Skill.FARMING, 300);
        check(playerProgress.developedSkills() == 0, "progresso anterior permanece imutável");
        check(afterFarming.skill(PlayerProgress.Skill.FORAGING).level() == 1
                && afterFarming.skill(PlayerProgress.Skill.FARMING).level() == 2,
                "habilidades evoluem independentemente");
        check(afterFarming.developedSkills() == 2 && afterFarming.totalLevels() == 3,
                "resumo das habilidades desenvolvidas");
        check(afterFarming.skills().size() == PlayerProgress.Skill.values().length,
                "catálogo completo de habilidades");

        // 0d. exploração: descoberta em células de 64x64, inclusive coordenadas negativas.
        ExplorationProgress explored = ExplorationProgress.empty();
        ExplorationProgress firstArea = explored.discovering(0, 0);
        check(firstArea.discoveredAreas() == 1 && firstArea.hasVisited(63, 63),
                "primeira área de exploração registrada");
        check(firstArea.discovering(20, 20) == firstArea,
                "andar dentro da mesma área não concede nova descoberta");
        ExplorationProgress nextArea = firstArea.discovering(64, 0);
        check(nextArea.discoveredAreas() == 2 && nextArea.hasVisited(64, 0),
                "cruzar limite de 64 blocos descobre nova área");
        check(firstArea.discoveredAreas() == 1,
                "registro anterior de exploração permanece imutável");
        ExplorationProgress negativeArea = nextArea.discovering(-1, -1);
        check(negativeArea.hasVisited(-64, -64) && !negativeArea.hasVisited(-1, 0),
                "células negativas usam divisão de piso correta");
        ExplorationProgress restored = ExplorationProgress.fromVisitedCells(negativeArea.toLongArray());
        check(restored.discoveredAreas() == negativeArea.discoveredAreas()
                && restored.hasVisited(-1, -1) && restored.hasVisited(64, 0),
                "áreas descobertas podem ser serializadas e restauradas");

        // 0. calendário: meses de 28 dias, limites exatos, relógio e tempo negativo defensivo.
        check(VerdenCalendar.atWorldTicks(0).dayOfWorld() == 1
                && VerdenCalendar.atWorldTicks(0).monthNumber() == 1
                && VerdenCalendar.atWorldTicks(0).dayOfMonth() == 1, "data inicial do calendário");
        check(VerdenCalendar.atWorldTicks(27L * VerdenCalendar.TICKS_PER_DAY).dayOfMonth() == 28,
                "último dia do mês");
        VerdenCalendar.Date nextMonth = VerdenCalendar.atWorldTicks(28L * VerdenCalendar.TICKS_PER_DAY);
        check(nextMonth.monthNumber() == 2 && nextMonth.dayOfMonth() == 1 && nextMonth.dayOfWorld() == 29,
                "transição entre meses");
        check(VerdenCalendar.atWorldTicks(-1).dayOfWorld() == 1, "tempo negativo do calendário");
        check(VerdenCalendar.atDayTicks(0).formatted().equals("06:00"), "relógio no início do dia Minecraft");
        check(VerdenCalendar.atDayTicks(6_000).formatted().equals("12:00"), "relógio ao meio-dia");
        check(VerdenCalendar.atDayTicks(18_000).formatted().equals("00:00"), "relógio à meia-noite");
        check(VerdenCalendar.atDayTicks(24_000).formatted().equals("06:00"), "relógio após ciclo completo");
        check(VerdenCalendar.atDayTicks(-1).formatted().equals("05:59"), "relógio com tick negativo");
        check(VerdenCalendar.minuteOfDayAtDayTicks(0) == 6 * 60, "agenda usa relógio de Verden às 06:00");
        check(VerdenCalendar.minuteOfDayAtDayTicks(6_000) == 12 * 60, "agenda usa relógio de Verden ao meio-dia");
        check(VerdenCalendar.minuteOfDayAtDayTicks(18_000) == 0, "agenda usa relógio de Verden à meia-noite");
        check(VerdenCalendar.minuteOfDayAtDayTicks(24_000) == 6 * 60, "minutos da agenda reiniciam após o ciclo");

        // 0b. agendas diárias: limites, lacunas, destino e rejeição de sobreposição.
        DailyRoutine routine = new DailyRoutine(java.util.List.of(
                new DailyRoutine.Segment(8 * 60, 12 * 60, DailyRoutine.Activity.WORK, "oficina"),
                new DailyRoutine.Segment(13 * 60, 17 * 60, DailyRoutine.Activity.SHOPPING, "mercado"),
                new DailyRoutine.Segment(18 * 60, 20 * 60, DailyRoutine.Activity.SOCIAL, "taverna")));
        check(routine.activityAt(7 * 60 + 59) == null, "agenda sem atividade antes do primeiro compromisso");
        check(routine.activityAt(8 * 60) == DailyRoutine.Activity.WORK, "início inclusivo da atividade");
        check(routine.activityAt(12 * 60) == null, "fim exclusivo e intervalo livre da agenda");
        check("mercado".equals(routine.destinationAt(13 * 60 + 30)), "destino da atividade");
        check(routine.activityAt(17 * 60) == null, "fim exclusivo do segundo compromisso");
        check(routine.activityAt(18 * 60) == DailyRoutine.Activity.SOCIAL, "atividade social à noite");
        check(routine.activityAt(24 * 60 + 8 * 60) == DailyRoutine.Activity.WORK, "agenda cíclica após 24 horas");
        check(DailyRoutine.empty().activityAt(600) == null, "agenda vazia não inventa atividade");
        boolean overlapRejected = false;
        try {
            new DailyRoutine(java.util.List.of(
                    new DailyRoutine.Segment(8 * 60, 11 * 60, DailyRoutine.Activity.WORK, null),
                    new DailyRoutine.Segment(10 * 60, 12 * 60, DailyRoutine.Activity.REST, null)));
        } catch (IllegalArgumentException expected) { overlapRejected = true; }
        check(overlapRejected, "agenda rejeita atividades sobrepostas");
        check(routine.segmentAt(-1) == null, "minuto negativo normalizado para o fim do dia");
        check(routine.activityAt(24 * 60 + 8 * 60) == DailyRoutine.Activity.WORK,
                "agenda consulta o mesmo horário em ciclos posteriores");
        check(routine.segments().get(0).startMinute() == 8 * 60,
                "segmentos expostos em ordem cronológica");
        boolean immutable = false;
        try { routine.segments().clear(); }
        catch (UnsupportedOperationException expected) { immutable = true; }
        check(immutable, "lista de segmentos não pode ser alterada externamente");
        boolean nullSegmentRejected = false;
        try { new DailyRoutine(java.util.Arrays.asList((DailyRoutine.Segment) null)); }
        catch (NullPointerException expected) { nullSegmentRejected = true; }
        check(nullSegmentRejected, "agenda rejeita segmento nulo explicitamente");

        // 0c. catálogo de habitantes: cadastro explícito, identidade única e consultas por localidade.
        InhabitantProfile profileA = new InhabitantProfile(
                "habitante_teste_a", "Pessoa de Teste", "flerin", "flerin_oficina", routine);
        InhabitantProfile profileB = new InhabitantProfile(
                "habitante_teste_b", "Outra Pessoa", "flerin", null, DailyRoutine.empty());
        PopulationDirectory emptyPopulation = PopulationDirectory.empty();
        PopulationDirectory population = emptyPopulation.with(profileA).with(profileB);
        check(emptyPopulation.isEmpty(), "catálogo original permanece vazio após cadastro imutável");
        check(population.size() == 2, "catálogo mantém perfis cadastrados");
        check(population.find("habitante_teste_a").orElse(null) == profileA, "consulta de perfil por ID");
        check(population.residentsOf("flerin").size() == 2, "consulta de residentes por localidade");
        check(population.workersAt("flerin_oficina").size() == 1, "consulta de trabalhadores por local de trabalho");
        boolean residentIndexImmutable = false;
        try { population.residentsOf("flerin").clear(); }
        catch (UnsupportedOperationException expected) { residentIndexImmutable = true; }
        check(residentIndexImmutable, "índice de residentes não pode ser alterado externamente");
        check(population.workersAt("localidade_inexistente").isEmpty(), "índice sem trabalhadores retorna lista vazia");
        check(population.residentsOf("localidade_inexistente").isEmpty(), "localidade sem moradores retorna lista vazia");
        boolean duplicateIdRejected = false;
        try { population.with(profileA); }
        catch (IllegalArgumentException expected) { duplicateIdRejected = true; }
        check(duplicateIdRejected, "catálogo rejeita ID de habitante duplicado");
        boolean duplicateBatchRejected = false;
        try { PopulationDirectory.of(java.util.List.of(profileA, profileA)); }
        catch (IllegalArgumentException expected) { duplicateBatchRejected = true; }
        check(duplicateBatchRejected, "carga inicial rejeita IDs duplicados");
        boolean unknownReplacementRejected = false;
        try { emptyPopulation.replacing(profileA); }
        catch (IllegalArgumentException expected) { unknownReplacementRejected = true; }
        check(unknownReplacementRejected, "substituição exige habitante previamente cadastrado");
        PopulationDirectory changedProfile = population.replacing(new InhabitantProfile(
                "habitante_teste_a", "Nome Atualizado", "flerin", "flerin_oficina", routine));
        check("Pessoa de Teste".equals(population.find("habitante_teste_a").orElseThrow().displayName()),
                "substituição não altera versão anterior do catálogo");
        check("Nome Atualizado".equals(changedProfile.find("habitante_teste_a").orElseThrow().displayName()),
                "substituição atualiza versão nova do catálogo");
        check(changedProfile.without("habitante_teste_b").size() == 1, "remoção cria catálogo sem o perfil");
        check(population.without("nao_existe") == population, "remover ID ausente não altera catálogo");
        boolean invalidNameRejected = false;
        try { new InhabitantProfile("id_valido", "   ", null, null, DailyRoutine.empty()); }
        catch (IllegalArgumentException expected) { invalidNameRejected = true; }
        check(invalidNameRejected, "perfil rejeita nome de exibição vazio");
        boolean invalidLocationIdRejected = false;
        try { new InhabitantProfile("id_valido", "Nome", "Flerin com espaço", null, DailyRoutine.empty()); }
        catch (IllegalArgumentException expected) { invalidLocationIdRejected = true; }
        check(invalidLocationIdRejected, "perfil rejeita ID de localidade inválido");

        // 0d. simulação temporal: projeção sob demanda, sem entidades ou deslocamentos inventados.
        DailyRoutine simulationRoutine = new DailyRoutine(java.util.List.of(
                new DailyRoutine.Segment(6 * 60, 8 * 60, DailyRoutine.Activity.HOME, null),
                new DailyRoutine.Segment(8 * 60, 12 * 60, DailyRoutine.Activity.WORK, null),
                new DailyRoutine.Segment(12 * 60, 13 * 60, DailyRoutine.Activity.SHOPPING, "mercado"),
                new DailyRoutine.Segment(18 * 60, 20 * 60, DailyRoutine.Activity.SOCIAL, "praca")));
        InhabitantProfile simulationProfile = new InhabitantProfile(
                "simulado", "Habitante Simulado", "casa_teste", "oficina_teste", simulationRoutine);
        PopulationDirectory simulationPopulation = PopulationDirectory.empty().with(simulationProfile).with(profileB);
        PopulationSimulation.InhabitantState homeState = PopulationSimulation.stateAt(simulationProfile, 7 * 60);
        check(homeState.activity() == DailyRoutine.Activity.HOME && "casa_teste".equals(homeState.locationId()),
                "atividade HOME usa residência cadastrada");
        PopulationSimulation.InhabitantState workState = PopulationSimulation.stateAt(simulationProfile, 9 * 60);
        check(workState.activity() == DailyRoutine.Activity.WORK && "oficina_teste".equals(workState.locationId()),
                "atividade WORK usa local de trabalho cadastrado");
        PopulationSimulation.InhabitantState shoppingState = PopulationSimulation.stateAt(simulationProfile, 12 * 60 + 20);
        check(shoppingState.activity() == DailyRoutine.Activity.SHOPPING && "mercado".equals(shoppingState.locationId()),
                "destino explícito prevalece na atividade");
        PopulationSimulation.InhabitantState gapState = PopulationSimulation.stateAt(simulationProfile, 15 * 60);
        check(gapState.activity() == null && gapState.locationId() == null,
                "lacuna de agenda não inventa atividade nem localização");
        PopulationSimulation.InhabitantState socialState = PopulationSimulation.stateAt(simulationProfile, 19 * 60);
        check(socialState.activity() == DailyRoutine.Activity.SOCIAL && "praca".equals(socialState.locationId()),
                "atividade social respeita destino explícito");
        check(PopulationSimulation.stateAt(simulationProfile, 31 * 60).minuteOfDay() == 7 * 60,
                "projeção normaliza horários além de 24 horas");
        java.util.Map<String, PopulationSimulation.InhabitantState> snapshot =
                PopulationSimulation.snapshot(simulationPopulation, 2_000L); // 08:00
        check(snapshot.size() == 2, "snapshot inclui todos os perfis registrados");
        check(snapshot.get("simulado").activity() == DailyRoutine.Activity.WORK,
                "snapshot converte o relógio Minecraft para o horário da agenda");
        check(PopulationSimulation.residentsSnapshot(simulationPopulation, "flerin", 2_000L).size() == 1,
                "snapshot local filtra pela residência");
        boolean snapshotImmutable = false;
        try { snapshot.clear(); }
        catch (UnsupportedOperationException expected) { snapshotImmutable = true; }
        check(snapshotImmutable, "snapshot não pode ser alterado externamente");

        // 1. determinismo (duas instâncias, mesmas colunas) e limites verticais
        java.util.Random r = new java.util.Random(42);
        double ext = 250000;
        for (int i = 0; i < 20000; i++) {
            int x = (int) ((r.nextDouble() * 2 - 1) * ext), z = (int) ((r.nextDouble() * 2 - 1) * ext);
            t.sample(x, z, c); t2.sample(x, z, d);
            check(c.surface == d.surface && c.water == d.water && c.mcBiome.equals(d.mcBiome), "não determinístico em " + x + "," + z);
            check(c.surface >= VerdenTerrain.MIN_Y + 8 && c.surface <= VerdenTerrain.MAX_Y - 6, "altura fora do limite em " + x + "," + z + ": " + c.surface);
            check(c.water == Column.NO_WATER || c.water > c.surface, "água não acima do solo em " + x + "," + z);
            check(c.mcBiome != null && c.topBlock != null, "bioma/bloco nulo em " + x + "," + z);
            if (fails > 20) break;
        }
        // 2. independência de ordem (mesma coluna após amostrar outras)
        t.sample(12345, -6789, c); int s1 = c.surface; for (int i = 0; i < 1000; i++) t.sample(i * 7, i * 13, d); t.sample(12345, -6789, c);
        check(c.surface == s1, "resultado depende da ordem de amostragem");

        // 2b. amostragem paralela: geração de chunks pode consultar o mesmo terreno em várias threads.
        {
            final int count = 4096, workers = 8;
            int[] xs = new int[count], zs = new int[count], surfaces = new int[count], waters = new int[count], classes = new int[count];
            String[] biomes = new String[count];
            java.util.Random coords = new java.util.Random(20261222L);
            for (int i = 0; i < count; i++) {
                xs[i] = coords.nextInt(240001) - 120000;
                zs[i] = coords.nextInt(240001) - 120000;
                t.sample(xs[i], zs[i], c);
                surfaces[i] = c.surface; waters[i] = c.water; classes[i] = c.biomeClass; biomes[i] = c.mcBiome;
            }
            java.util.concurrent.ExecutorService pool = java.util.concurrent.Executors.newFixedThreadPool(workers);
            try {
                java.util.List<java.util.concurrent.Future<?>> jobs = new java.util.ArrayList<>();
                for (int w = 0; w < workers; w++) {
                    final int worker = w;
                    jobs.add(pool.submit(() -> {
                        Column local = new Column();
                        for (int i = worker; i < count; i += workers) {
                            for (int repeat = 0; repeat < 3; repeat++) {
                                t.sample(xs[i], zs[i], local);
                                if (local.surface != surfaces[i] || local.water != waters[i]
                                        || local.biomeClass != classes[i] || !biomes[i].equals(local.mcBiome)) {
                                    throw new AssertionError("amostragem paralela inconsistente em " + xs[i] + "," + zs[i]);
                                }
                            }
                        }
                    }));
                }
                for (java.util.concurrent.Future<?> job : jobs) job.get();
            } catch (Exception e) {
                fails++;
                System.out.println("FALHOU: amostragem paralela: " + e.getMessage());
            } finally {
                pool.shutdownNow();
            }
        }
        // 3. localidades: em terra firme (exceto marítimas) e platô no lugar
        for (Location l : t.locations) {
            t.sample(l.x, l.z, c);
            boolean marine = l.kind.equals("acidente-marítimo");
            check(marine || !c.sea, "localidade no mar: " + l.id + " (costa " + c.coastPx + ")");
            if (l.targetY > 0) check(Math.abs(c.surface - l.targetY) <= 1, "platô de " + l.id + " fora do alvo: " + c.surface + " vs " + l.targetY);
        }
        // 4. capitais: núcleo urbano plano e seco, sem nivelar quilômetros de paisagem ao redor.
        for (Location l : t.locations) if (l.isCapital()) {
            int min = 999, max = -999;
            for (int dx = -100; dx <= 100; dx += 25) for (int dz = -100; dz <= 100; dz += 25) {
                t.sample(l.x + dx, l.z + dz, c); min = Math.min(min, c.surface); max = Math.max(max, c.surface); check(!c.hasWater(), "água dentro do núcleo urbano de " + l.id);
            }
            check(max - min <= 2, "núcleo urbano de " + l.id + " não é plano: " + min + ".." + max);
        }
        // 5. rios definitivos têm água no meio do curso
        for (VerdenTerrain.RiverInfo rv : t.riverInfos()) {
            int m = rv.xs.length / 2; int x = (int) ((rv.xs[m] + rv.xs[m + 1]) / 2), z = (int) ((rv.zs[m] + rv.zs[m + 1]) / 2);
            t.sample(x, z, c); check(c.river && c.hasWater(), "rio sem água: " + rv.id + " em " + x + "," + z);
        }
        // 6. Interseção dos Rios é lago; mar profundo existe; montanhas passam de y=200
        t.sample(0, 0, c); check(c.lake && c.hasWater(), "Interseção dos Rios sem lago");
        t.sample(35, 0, c); check(!c.lake, "poça da Interseção dos Rios excede a margem leste");
        t.sample(0, 27, c); check(!c.lake, "poça da Interseção dos Rios excede a margem sul");
        t.sample(-300000, 0, c); check(c.sea && c.surface < 30, "oceano profundo ausente");
        t.sample(t.byId.get("andens_spids").x, t.byId.get("andens_spids").z, c); check(c.surface > 150, "Andens Spids baixo: " + c.surface);
        // 8. árvores: determinísticas, sem emenda entre chunks, só onde faz sentido
        {
            int wx = -56800, wz = -9200; // dentro da Floresta Morke
            java.util.Map<String, String> big = new java.util.TreeMap<>(), left = new java.util.TreeMap<>();
            Trees.Sink sb = (x, y, z, id) -> big.putIfAbsent(x + "," + y + "," + z, id);
            Trees.render(t, wx, wz, wx + 31, wz + 15, sb);
            Trees.render(t, wx, wz, wx + 15, wz + 15, (x, y, z, id) -> left.putIfAbsent(x + "," + y + "," + z, id));
            Trees.render(t, wx + 16, wz, wx + 31, wz + 15, (x, y, z, id) -> left.putIfAbsent(x + "," + y + "," + z, id));
            check(big.equals(left), "árvores diferem entre janela única e dois chunks (emenda)");
            int[] logs = {0};
            Trees.render(t, wx, wz, wx + 255, wz + 255, (x, y, z, id) -> { if (id.endsWith("_log")) logs[0]++; });
            check(logs[0] > 100, "Floresta Morke quase sem árvores: " + logs[0]);
            int[] bad = {0};
            Location jord = t.byId.get("jord");
            Trees.render(t, jord.x - 160, jord.z - 160, jord.x + 160, jord.z + 160, (x, y, z, id) -> bad[0]++);
            check(bad[0] == 0, "árvores no núcleo urbano de Jord");
            bad[0] = 0;
            Trees.render(t, -300000, 0, -299800, 200, (x, y, z, id) -> bad[0]++);
            Trees.render(t, t.byId.get("deserto_yettus").x, t.byId.get("deserto_yettus").z, t.byId.get("deserto_yettus").x + 200, t.byId.get("deserto_yettus").z + 200, (x, y, z, id) -> bad[0]++);
            check(bad[0] == 0, "árvores no mar ou no deserto");
        }
        // 9. cobertura de chão: determinística, sem emenda, só em terra seca
        {
            int mx = (int) ((680 - 742) * 400L), mz = (int) ((630 - 503) * 400L); // Campos Verderinos
            java.util.Map<String, String> gc1 = new java.util.TreeMap<>(), gc2 = new java.util.TreeMap<>();
            GroundCover.render(t, mx, mz, mx + 31, mz + 15, (x, y, z, id) -> gc1.put(x + "," + y + "," + z, id));
            GroundCover.render(t, mx, mz, mx + 15, mz + 15, (x, y, z, id) -> gc2.put(x + "," + y + "," + z, id));
            GroundCover.render(t, mx + 16, mz, mx + 31, mz + 15, (x, y, z, id) -> gc2.put(x + "," + y + "," + z, id));
            check(gc1.equals(gc2), "cobertura de chão diferente entre janelas");
            check(gc1.size() > 40, "poucas plantas nos Campos Verderinos: " + gc1.size());
            int[] bad = {0};
            GroundCover.render(t, -300000, 0, -299900, 100, (x, y, z, id) -> bad[0]++);
            for (java.util.Map.Entry<String, String> e : gc1.entrySet()) { String[] q = e.getKey().split(","); t.sample(Integer.parseInt(q[0]), Integer.parseInt(q[2]), c); if (c.hasWater() || c.surface + 1 != Integer.parseInt(q[1])) bad[0]++; }
            check(bad[0] == 0, "planta no mar, na água ou fora da superfície");
        }
        // 9b. materiais do sub-bosque: determinísticos, em manchas e limitados à superfície gramada.
        {
            int fx = -56800, fz = -9200; // Floresta Morke
            java.util.Map<String, String> whole = new java.util.TreeMap<>(), split = new java.util.TreeMap<>();
            for (int x = fx; x < fx + 32; x++) for (int z = fz; z < fz + 16; z++) {
                t.sample(x, z, c);
                String original = t.blockAt(c, x, c.surface, z);
                String result = ForestFloor.surfaceBlock(c, x, z, original);
                whole.put(x + "," + z, result);
                if (!result.equals(original)) check(c.biomeClass == VerdenTerrain.FOREST_MORKE
                        && "minecraft:grass_block".equals(original), "material de sub-bosque fora do gramado florestal");
            }
            for (int x = fx; x < fx + 16; x++) for (int z = fz; z < fz + 16; z++) {
                t.sample(x, z, c);
                split.put(x + "," + z, ForestFloor.surfaceBlock(c, x, z, t.blockAt(c, x, c.surface, z)));
            }
            for (int x = fx + 16; x < fx + 32; x++) for (int z = fz; z < fz + 16; z++) {
                t.sample(x, z, c);
                split.put(x + "," + z, ForestFloor.surfaceBlock(c, x, z, t.blockAt(c, x, c.surface, z)));
            }
            check(whole.equals(split), "materiais do sub-bosque diferem entre chunks");
            long varied = whole.values().stream().filter(v -> !v.equals("minecraft:grass_block")).count();
            check(varied > 0, "nenhuma mancha de solo florestal foi gerada em Morke");
        }
        // 9b2. praias: manchas de cascalho são determinísticas e só alteram areia costeira.
        {
            Column beach = new Column(), inland = new Column();
            beach.beach = true;
            int x0 = -256, z0 = 512;
            java.util.Map<String, String> whole = new java.util.TreeMap<>(), split = new java.util.TreeMap<>();
            long pebbles = 0;
            for (int x = x0; x < x0 + 256; x++) for (int z = z0; z < z0 + 256; z++) {
                String result = ForestFloor.surfaceBlock(beach, x, z, "minecraft:sand");
                whole.put(x + "," + z, result);
                if ("minecraft:gravel".equals(result)) pebbles++;
                check("minecraft:sand".equals(ForestFloor.surfaceBlock(inland, x, z, "minecraft:sand")),
                        "mancha de cascalho fora de praia");
            }
            for (int x = x0; x < x0 + 128; x++) for (int z = z0; z < z0 + 256; z++)
                split.put(x + "," + z, ForestFloor.surfaceBlock(beach, x, z, "minecraft:sand"));
            for (int x = x0 + 128; x < x0 + 256; x++) for (int z = z0; z < z0 + 256; z++)
                split.put(x + "," + z, ForestFloor.surfaceBlock(beach, x, z, "minecraft:sand"));
            check(whole.equals(split), "manchas de cascalho diferem entre janelas");
            check(pebbles > 0, "nenhuma mancha de cascalho gerada no teste de praia");
        }
        // 9c. pétalas em clareiras: presença, superfície válida e continuidade entre janelas.
        {
            Location gron = t.byId.get("floresta_gron");
            int x0 = gron.x - 64, z0 = gron.z - 64;
            java.util.Map<String, String> whole = new java.util.TreeMap<>(), split = new java.util.TreeMap<>();
            GroundCover.render(t, x0, z0, x0 + 127, z0 + 127,
                    (x, y, z, id) -> whole.put(x + "," + y + "," + z, id));
            GroundCover.render(t, x0, z0, x0 + 63, z0 + 127,
                    (x, y, z, id) -> split.put(x + "," + y + "," + z, id));
            GroundCover.render(t, x0 + 64, z0, x0 + 127, z0 + 127,
                    (x, y, z, id) -> split.put(x + "," + y + "," + z, id));
            check(whole.equals(split), "pétalas/cobertura de Gron diferem entre janelas");
            long petals = whole.values().stream().filter(v -> "minecraft:pink_petals".equals(v)).count();
            check(petals > 0, "nenhuma mancha de pétalas apareceu nas clareiras de Gron");
            for (java.util.Map.Entry<String, String> e : whole.entrySet()) if ("minecraft:pink_petals".equals(e.getValue())) {
                String[] q = e.getKey().split(",");
                t.sample(Integer.parseInt(q[0]), Integer.parseInt(q[2]), c);
                check(!c.sea && !c.hasWater() && c.biomeClass == VerdenTerrain.FOREST_GRON
                        && c.surface + 1 == Integer.parseInt(q[1]), "pétala fora da superfície seca de Gron");
            }
        }
        // 9d. vegetação aquática: mesma distribuição entre janelas e somente sob água.
        {
            Location okse = t.byId.get("okse");
            int x0 = okse.x - 128, z0 = okse.z - 128;
            java.util.Map<String, String> whole = new java.util.TreeMap<>(), split = new java.util.TreeMap<>();
            WaterCover.render(t, x0, z0, x0 + 255, z0 + 255, null,
                    (x, y, z, id) -> whole.put(x + "," + y + "," + z, id));
            WaterCover.render(t, x0, z0, x0 + 127, z0 + 255, null,
                    (x, y, z, id) -> split.put(x + "," + y + "," + z, id));
            WaterCover.render(t, x0 + 128, z0, x0 + 255, z0 + 255, null,
                    (x, y, z, id) -> split.put(x + "," + y + "," + z, id));
            check(whole.equals(split), "vegetação aquática difere entre janelas");
            for (java.util.Map.Entry<String, String> e : whole.entrySet()) {
                String[] q = e.getKey().split(",");
                t.sample(Integer.parseInt(q[0]), Integer.parseInt(q[2]), c);
                int y = Integer.parseInt(q[1]);
                if ("minecraft:seagrass".equals(e.getValue()))
                    check(c.hasWater() && y == c.surface + 1 && c.water > y, "seagrass fora do leito submerso");
                if ("minecraft:kelp".equals(e.getValue()))
                    check(c.sea && c.water - c.surface > 9 && y > c.surface && y < c.water, "kelp fora de água marinha profunda");
                if ("minecraft:lily_pad".equals(e.getValue()))
                    check(c.hasWater() && y == c.water + 1, "nenúfar fora da superfície da água");
            }
        }
        // 7. desempenho: 16 chunks inteiros
        long t0 = System.nanoTime(); for (int cx = 0; cx < 4; cx++) for (int cz = 0; cz < 4; cz++) for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) t.sample(cx * 16 + x, cz * 16 + z, c);
        double ms = (System.nanoTime() - t0) / 1e6 / 16; System.out.printf("~%.2f ms por chunk (amostragem de 256 colunas)%n", ms);
        check(ms < 50, "amostragem lenta: " + ms + " ms/chunk");

        System.out.println(fails == 0 ? "OK: todas as verificações passaram" : fails + " falha(s)");
        System.exit(fails == 0 ? 0 : 1);
    }
}
