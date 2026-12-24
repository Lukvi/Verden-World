package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import java.nio.file.Path;

/** Verifica cobertura mínima da infraestrutura que dá escala habitável ao continente. */
public final class RoadNetworkChecks {
    private RoadNetworkChecks() { }

    public static void main(String[] args) throws Exception {
        if (RoadNetworkStructures.routeCount() != 15)
            throw new AssertionError("A rede principal/regional deve manter as 15 ligações cartografadas.");
        if (!RoadNetworkStructures.isCuratedConnection("flerin", "intersecao_rios")
                || !RoadNetworkStructures.isCuratedConnection("intersecao_rios", "flerin"))
            throw new AssertionError("A ligação Flerin–Interseção precisa ser reconhecida nos dois sentidos.");
        if (RoadNetworkStructures.isCuratedConnection("flerin", "okse"))
            throw new AssertionError("Uma ligação indireta não pode ser classificada como estrada curada.");
        if (RuralRoadsideStructures.routeCount() != 4 || RuralRoadsideStructures.plotCount() != 8)
            throw new AssertionError("As quatro rotas principais devem prever oito propriedades rurais.");

        VerdenTerrain terrain = VerdenTerrain.loadFromDir(Path.of("src/main/resources/verden_world/maps"));
        Location from = terrain.byId.get("flerin");
        Location to = terrain.byId.get("intersecao_rios");
        if (from == null || to == null) throw new AssertionError("Localidades da rota principal ausentes.");
        int cx = (from.x + to.x) / 2;
        int cz = (from.z + to.z) / 2;
        int[] placements = {0};
        RoadNetworkStructures.render(terrain, cx - 1024, cz - 1024, cx + 1023, cz + 1023,
                (x, y, z, block) -> placements[0]++);
        if (placements[0] < 400)
            throw new AssertionError("A rota principal não emitiu 400 colocações no corredor de validação: " + placements[0]);
        System.out.println("RoadNetworkChecks: 15 rotas, 8 propriedades rurais previstas e "
                + placements[0] + " colocações verificadas no trecho Flerin–Interseção.");
    }
}
