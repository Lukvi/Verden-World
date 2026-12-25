package io.github.lukvi.verdenworld.core;

/** Verifica alcance, elegibilidade, idempotência e limite de descobertas nomeadas. */
public final class LocationDiscoveryChecks {
    private LocationDiscoveryChecks() { }

    public static void main(String[] args) {
        Location capital = new Location("flerin", "Flerin", "capital", "Flerin (Leste)",
                1_000, -2_000, 165, 120, "CANON", false);
        int radius = LocationDiscoveryPolicy.discoveryRadius(capital);
        check(radius == 195, "raio usa platô e transição da localidade");
        check(LocationDiscoveryPolicy.isWithinDiscoveryRange(capital, 1_195, -2_000),
                "limite exato do raio é descoberto");
        check(!LocationDiscoveryPolicy.isWithinDiscoveryRange(capital, 1_196, -2_000),
                "fora do raio não descobre localidade");
        check(!LocationDiscoveryPolicy.isWithinDiscoveryRange(capital, 1_138, -1_862),
                "distância diagonal respeita o círculo, não o quadrado");
        check(LocationDiscoveryPolicy.isWithinDiscoveryRange(capital, 1_000, -2_000),
                "centro cartográfico é descoberto");
        check(LocationDiscoveryPolicy.totalExperience(false, 1) == 10
                        && LocationDiscoveryPolicy.totalExperience(true, 1) == 13
                        && LocationDiscoveryPolicy.totalExperience(true, 0) == 3,
                "recompensa informa a soma de localidade e área quando ambas são descobertas");
        Location point = new Location("templo", "Templo", "templo", "Centro",
                -400, 800, 0, 0, "CANON", false);
        check(LocationDiscoveryPolicy.discoveryRadius(point) == LocationDiscoveryPolicy.MIN_DISCOVERY_RADIUS,
                "pontos sem platô recebem raio mínimo");
        check(LocationDiscoveryPolicy.isWithinDiscoveryRange(point, -400, 896),
                "raio mínimo inclui coordenadas negativas");
        Location pending = new Location("ilha_pendente", "Ilha", "ilha", "Mar",
                0, 0, 160, 100, "GUIA", true);
        check(!LocationDiscoveryPolicy.isDiscoverable(pending)
                        && !LocationDiscoveryPolicy.isWithinDiscoveryRange(pending, 0, 0),
                "localidades pendentes não concedem descoberta");
        check(LocationDiscoveryPolicy.isValidLocationId("templo_casthiel"),
                "IDs snake_case são aceitos");
        check(!LocationDiscoveryPolicy.isValidLocationId("Templo Casthiel")
                        && !LocationDiscoveryPolicy.isValidLocationId("bad|id")
                        && !LocationDiscoveryPolicy.isValidLocationId(null),
                "IDs inválidos são rejeitados");

        LocationDiscoveryProgress empty = LocationDiscoveryProgress.empty();
        LocationDiscoveryProgress first = empty.discovering("flerin", 12L);
        check(first != empty && first.discoveredCount() == 1,
                "primeira descoberta cria progresso");
        check(first.hasDiscovered("flerin"), "localidade fica registrada");
        check(first.firstDiscoveredDay("flerin") == 12L, "primeira data de visita fica registrada");
        check(first.discovering("flerin", 30L) == first
                        && first.firstDiscoveredDay("flerin") == 12L,
                "revisitas não sobrescrevem a primeira data");
        check(first.discovering("flerin") == first, "revisitas não criam duplicatas");
        check(first.discovering("../flerin") == first, "ID inválido não altera o progresso");
        check(!first.hasDiscovered(null), "consulta com ID ausente é segura");
        LocationDiscoveryProgress restored = LocationDiscoveryProgress.fromLocationIds(
                new String[]{"jord", "flerin", "jord", "", "Bad ID"});
        check(restored.discoveredCount() == 2
                        && restored.hasDiscovered("flerin") && restored.hasDiscovered("jord"),
                "restauração remove IDs inválidos e duplicados");
        LocationDiscoveryProgress dated = LocationDiscoveryProgress.fromLocationRecords(
                new String[]{"jord", "flerin", "templo"}, new long[]{18L, 12L, 0L});
        check(dated.firstDiscoveredDay("flerin") == 12L
                        && dated.firstDiscoveredDay("jord") == 18L
                        && dated.firstDiscoveredDay("templo") == 0L,
                "restauração preserva datas e compatibilidade com registros sem data");
        check(java.util.Arrays.equals(dated.recentlyDiscovered(2), new String[]{"jord", "flerin"}),
                "diário ordena descobertas recentes primeiro");
        check(dated.recentlyDiscovered(0).length == 0,
                "consulta sem limite não devolve entradas");
        check(dated.firstDiscoveredDay("ausente") == 0L,
                "localidade não descoberta não possui data");
        check(LocationDiscoveryProgress.fromLocationIds(null) == empty,
                "dados ausentes restauram estado vazio");
        check(LocationDiscoveryProgress.fromLocationIds(new String[]{null, "flerin"}).hasDiscovered("flerin"),
                "IDs nulos não interrompem a recuperação");

        String[] oversized = new String[LocationDiscoveryProgress.MAX_DISCOVERED_LOCATIONS + 32];
        for (int i = 0; i < oversized.length; i++) oversized[i] = String.format(java.util.Locale.ROOT, "poi_%04d", i);
        LocationDiscoveryProgress bounded = LocationDiscoveryProgress.fromLocationIds(oversized);
        check(bounded.discoveredCount() == LocationDiscoveryProgress.MAX_DISCOVERED_LOCATIONS,
                "restauração limita localidades por jogador");
        check(bounded.discovering("z_extra") == bounded,
                "limite impede crescimento ilimitado");
        System.out.println("LocationDiscoveryChecks: OK");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
