package io.github.lukvi.verdenworld.core;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Inspeção offline do terreno e dos assentamentos. Mede dados do gerador real;
 * não substitui inspeção visual no cliente Minecraft.
 */
public final class TerrainDiagnostics {
    private TerrainDiagnostics() { }

    private record Finding(Location location, double nearestKm, String nearestName,
                           int minY, int maxY, double meanSlope, double maxSlope,
                           double plateauRatio, int drySamples, int samples, String severity,
                           List<String> issues) { }

    public static void main(String[] args) throws Exception {
        if (args.length < 1) throw new IllegalArgumentException("uso: TerrainDiagnostics <pasta maps> [pasta saída]");
        VerdenTerrain terrain = VerdenTerrain.loadFromDir(Path.of(args[0]));
        Path output = args.length > 1 ? Path.of(args[1]) : Path.of("build/verden-diagnostics");
        Files.createDirectories(output);
        List<Finding> findings = inspect(terrain);
        writeReport(findings, terrain, output.resolve("relatorio.md"));
        writeCsv(findings, output.resolve("assentamentos.csv"));
        writeMap(terrain, findings, output.resolve("mapa-geral.svg"));
        System.out.println("TerrainDiagnostics: " + findings.size() + " localidades analisadas.");
        System.out.println("Relatório: " + output.resolve("relatorio.md"));
        System.out.println("Mapa: " + output.resolve("mapa-geral.svg"));
        long warnings = findings.stream().filter(f -> !f.issues.isEmpty()).count();
        System.out.println("Localidades com pontos para revisão: " + warnings);
    }

    private static List<Finding> inspect(VerdenTerrain terrain) {
        List<Finding> result = new ArrayList<>();
        Column column = new Column(), neighbor = new Column();
        for (Location location : terrain.locations) {
            if (!location.isSettlement() || location.pending) continue;
            Location nearest = null;
            double nearestDistance = Double.POSITIVE_INFINITY;
            for (Location candidate : terrain.locations) {
                if (candidate == location || !candidate.isSettlement() || candidate.pending) continue;
                double distance = Math.hypot(location.x - candidate.x, location.z - candidate.z);
                if (distance < nearestDistance) { nearestDistance = distance; nearest = candidate; }
            }
            int radius = location.isCapital() ? 250 : "cidade-montanha".equals(location.kind) ? 90 : 112; // núcleo da cidade, não a encosta regional
            int minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE, dry = 0, samples = 0, plateau = 0;
            double slopeSum = 0, maxSlope = 0;
            for (int gx = -2; gx <= 2; gx++) for (int gz = -2; gz <= 2; gz++) {
                int x = location.x + gx * radius / 2, z = location.z + gz * radius / 2;
                terrain.sample(x, z, column);
                terrain.sample(x + 16, z, neighbor);
                double slope = Math.abs(column.surface - neighbor.surface) / 16.0;
                terrain.sample(x, z + 16, neighbor);
                slope = Math.max(slope, Math.abs(column.surface - neighbor.surface) / 16.0);
                minY = Math.min(minY, column.surface); maxY = Math.max(maxY, column.surface);
                slopeSum += slope; maxSlope = Math.max(maxSlope, slope);
                if (!column.sea && !column.hasWater() && !column.river && !column.lake) dry++;
                if (column.flat >= 0.6) plateau++;
                samples++;
            }
            double meanSlope = slopeSum / samples, plateauRatio = plateau / (double) samples;
            List<String> issues = new ArrayList<>();
            if (dry < samples * 0.9) issues.add("núcleo com água/terreno alagado (" + percent(dry / (double) samples) + " seco)");
            if (meanSlope > 0.22) issues.add("declividade média elevada (" + percent(meanSlope) + ")");
            if (maxY - minY > 18) issues.add("variação de altitude alta (" + (maxY - minY) + " blocos)");
            if (location.targetY() > 0 && plateauRatio < 0.30) issues.add("platô pouco presente (" + percent(plateauRatio) + " das amostras)");
            if (nearest != null && nearestDistance > 38_000) issues.add("isolamento regional: vizinho mais próximo a " + km(nearestDistance) + " km");
            String severity = issues.isEmpty() ? "OK" : issues.size() >= 3 ? "ALTO" : "REVISAR";
            result.add(new Finding(location, nearestDistance / 1000.0, nearest == null ? "" : nearest.name,
                    minY, maxY, meanSlope, maxSlope, plateauRatio, dry, samples, severity, issues));
        }
        result.sort(Comparator.comparing(f -> f.location.name));
        return result;
    }

    private static void writeReport(List<Finding> findings, VerdenTerrain terrain, Path file) throws IOException {
        StringBuilder out = new StringBuilder("# Diagnóstico automático de Verden\n\n");
        out.append("> Análise dos dados do gerador de terreno e das coordenadas do atlas. Não mede fachadas, interiores, estética 3D nem colisões de construções.\n\n");
        out.append("- Escala: ").append(String.format(Locale.ROOT, "%.0f", terrain.bpp)).append(" blocos por pixel.\n");
        out.append("- Assentamentos avaliados: ").append(findings.size()).append(".\n");
        int primaryRoutes = io.github.lukvi.verdenworld.world.RoadNetworkStructures.routeCount();
        int regionalLinks = io.github.lukvi.verdenworld.world.RegionalRoadStructures.connectionCount(terrain);
        io.github.lukvi.verdenworld.world.RoadNetworkStructures.RouteStats primaryStats =
                io.github.lukvi.verdenworld.world.RoadNetworkStructures.routeStats(terrain);
        io.github.lukvi.verdenworld.world.RoadConnectivityStructures.Stats connectivity =
                io.github.lukvi.verdenworld.world.RoadConnectivityStructures.inspect(terrain);
        out.append("- Localidades na análise topológica: ").append(connectivity.settlements()).append(".\n");
        out.append("- Ligações principais com endpoints válidos: ").append(connectivity.primaryLinks()).append(".\n");
        out.append("- Ligações regionais terrestres aceitas: ").append(connectivity.regionalLinks()).append(".\n");
        out.append("- Endpoints ausentes nas ligações principais: ").append(connectivity.missingEndpoints()).append(".\n");
        out.append("- Componentes conectados no grafo planeado: ").append(connectivity.components()).append(".\n");
        out.append("- Localidades isoladas no grafo planeado: ").append(connectivity.isolated()).append(".\n");
        out.append("- Localidades com apenas uma ligação (pontas da rede): ").append(connectivity.deadEnds()).append(".\n");
        out.append("\n## Acessibilidade por localidade\n\n");
        out.append("| Localidade | Ligações no grafo |\n|---|---:|\n");
        for (var access : connectivity.accessByLocation()) {
            out.append("| ").append(access.locationId()).append(" | ").append(access.degree()).append(" |\n");
        }
        out.append("\n## Componentes da rede planeada\n\n");
        for (var component : connectivity.componentMembers()) {
            out.append("- ").append(component.size()).append(" localidades: ")
                    .append(String.join(", ", component)).append(".\n");
        }
        if (!connectivity.isolatedIds().isEmpty())
            out.append("\nIsoladas: ").append(String.join(", ", connectivity.isolatedIds())).append(".\n");
        out.append("> Esta seção mede conectividade topológica entre localidades. Não comprova que cada rota principal seja transitável no terreno nem que a estrada tenha sido gerada no cliente.\n\n");
        out.append("- Rotas principais definidas: ").append(primaryRoutes).append(".\n");
        out.append("- Ligações regionais adicionais previstas: ").append(regionalLinks).append(".\n");
        out.append("- Total de traçados planejados: ").append(primaryRoutes + regionalLinks).append(".\n");
        out.append("- Rotas principais com endpoints ausentes: ").append(primaryStats.missingEndpoints()).append(".\n");
        out.append("- Rotas principais que cruzam mar: ").append(primaryStats.crossingSea()).append(".\n");
        out.append("- Rotas principais que cruzam lagos: ").append(primaryStats.crossingLake()).append(".\n");
        out.append("- Rotas principais que cruzam rios: ").append(primaryStats.crossingRiver()).append(".\n");
        out.append("- Amostras avaliadas nos traçados principais: ").append(primaryStats.sampledPoints()).append(".\n");
        out.append("- Amostras sobre água nos traçados principais: ").append(primaryStats.waterSamples()).append(".\n");
        out.append("- Maior sequência contínua de amostras aquáticas: ").append(primaryStats.maxWaterRun()).append(".\n");
        out.append("\n## Travessias por rota principal\n\n");
        out.append("| Rota | Mar | Lago | Rio | Amostras aquáticas | Maior sequência aquática | Inclinação média | Pico local | Trechos íngremes |\n");
        out.append("|---|---:|---:|---:|---:|---:|---:|---:|---:|\n");
        for (var route : primaryStats.routes()) {
            out.append("| ").append(route.name()).append(" | ").append(route.sea() ? "sim" : "não")
                    .append(" | ").append(route.lake() ? "sim" : "não")
                    .append(" | ").append(route.river() ? "sim" : "não")
                    .append(" | ").append(route.waterSamples())
                    .append(" | ").append(route.maxWaterRun())
                    .append(" | ").append(String.format(Locale.ROOT, "%.3f", route.meanAbsoluteGrade()))
                    .append(" | ").append(String.format(Locale.ROOT, "%.2f", route.maxAbsoluteGrade()))
                    .append(" | ").append(route.steepSamples()).append(" |\n");
        }
        out.append("> Contagem de projeto, não garantia de continuidade navegável: rotas principais dependem de endpoints válidos e ligações regionais são filtradas por terra firme.\n\n");
        out.append("## Pontos que merecem revisão\n\n");
        boolean any = false;
        for (Finding f : findings) if (!f.issues.isEmpty()) {
            any = true;
            out.append("- **").append(f.location.name).append("** (").append(f.severity).append("): ")
                    .append(String.join("; ", f.issues)).append(".\n");
        }
        if (!any) out.append("Nenhum alerta pelos limites heurísticos atuais. Isso não significa que a cidade esteja visualmente perfeita.\n");
        out.append("\n## Todas as localidades\n\n");
        out.append("| Localidade | Região | Vizinho mais próximo | Altitude | Declividade média | Platô | Estado |\n");
        out.append("|---|---|---:|---:|---:|---:|---|\n");
        for (Finding f : findings) out.append("| ").append(f.location.name).append(" | ").append(f.location.region)
                .append(" | ").append(f.nearestName).append(" (").append(String.format(Locale.ROOT, "%.1f", f.nearestKm)).append(" km) | ")
                .append(f.minY).append("–").append(f.maxY).append(" | ").append(percent(f.meanSlope))
                .append(" | ").append(percent(f.plateauRatio)).append(" | ").append(f.severity).append(" |\n");
        out.append("\n## Como interpretar\n\n");
        out.append("- **Declividade** é estimada comparando colunas vizinhas em uma pequena grade no núcleo urbano; não é uma avaliação de acessibilidade de cada rua.\n");
        out.append("- **Platô** conta amostras que o gerador marcou como parte do nivelamento local.\n");
        out.append("- **Isolamento** usa apenas a distância até outro assentamento registrado, não a qualidade real de uma estrada.\n");
        out.append("- O mapa SVG mostra biomas/água amostrados em escala regional e a posição dos assentamentos; não mostra casas individuais.\n");
        Files.writeString(file, out, StandardCharsets.UTF_8);
    }

    private static void writeCsv(List<Finding> findings, Path file) throws IOException {
        StringBuilder out = new StringBuilder("id,nome,tipo,regiao,x,z,vizinho,distancia_vizinho_km,altitude_min,altitude_max,declividade_media,declividade_max,platô,seco,amostras,estado,alertas\n");
        for (Finding f : findings) {
            Location l = f.location;
            out.append(csv(l.id)).append(',').append(csv(l.name)).append(',').append(csv(l.kind)).append(',').append(csv(l.region))
                    .append(',').append(l.x).append(',').append(l.z).append(',').append(csv(f.nearestName)).append(',')
                    .append(String.format(Locale.ROOT, "%.2f", f.nearestKm)).append(',').append(f.minY).append(',').append(f.maxY).append(',')
                    .append(String.format(Locale.ROOT, "%.4f", f.meanSlope)).append(',')
                    .append(String.format(Locale.ROOT, "%.4f", f.maxSlope)).append(',')
                    .append(String.format(Locale.ROOT, "%.3f", f.plateauRatio)).append(',')
                    .append(f.drySamples).append(',').append(f.samples).append(',').append(f.severity).append(',')
                    .append(csv(String.join("; ", f.issues))).append('\n');
        }
        Files.writeString(file, out, StandardCharsets.UTF_8);
    }

    private static void writeMap(VerdenTerrain terrain, List<Finding> findings, Path file) throws IOException {
        final int width = 400, height = 300;
        double minX = -terrain.pixelX(0) * terrain.bpp, minZ = -terrain.pixelY(0) * terrain.bpp;
        double maxX = (terrain.width - terrain.pixelX(0)) * terrain.bpp;
        double maxZ = (terrain.height - terrain.pixelY(0)) * terrain.bpp;
        double stepX = (maxX - minX) / width, stepZ = (maxZ - minZ) / height;
        StringBuilder svg = new StringBuilder(2_000_000);
        svg.append("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"1200\" height=\"900\" viewBox=\"0 0 400 300\">");
        svg.append("<rect width=\"400\" height=\"300\" fill=\"#17232c\"/>");
        Column c = new Column();
        for (int py = 0; py < height; py++) for (int px = 0; px < width; px++) {
            int x = (int) (minX + (px + 0.5) * stepX), z = (int) (minZ + (py + 0.5) * stepZ);
            terrain.sample(x, z, c);
            String color = color(c);
            svg.append("<rect x=\"").append(px).append("\" y=\"").append(py)
                    .append("\" width=\"1.02\" height=\"1.02\" fill=\"").append(color).append("\"/>");
        }
        for (Finding f : findings) {
            Location l = f.location;
            int px = (int) ((l.x - minX) / (maxX - minX) * width);
            int py = (int) ((l.z - minZ) / (maxZ - minZ) * height);
            String fill = f.severity.equals("ALTO") ? "#ff4d4d" : f.severity.equals("REVISAR") ? "#ffd166" : "#f7f7f2";
            svg.append("<circle cx=\"").append(px).append("\" cy=\"").append(py)
                    .append("\" r=\"3.2\" fill=\"").append(fill).append("\" stroke=\"#17232c\" stroke-width=\"1.2\"/>");
            svg.append("<text x=\"").append(px + 5).append("\" y=\"").append(py - 4)
                    .append("\" font-family=\"sans-serif\" font-size=\"7\" fill=\"#ffffff\" stroke=\"#17232c\" stroke-width=\"1.8\" paint-order=\"stroke\">")
                    .append(xml(l.name)).append("</text>");
        }
        svg.append("<text x=\"8\" y=\"10\" fill=\"#fff\" font-family=\"sans-serif\" font-size=\"10\">VERDEN — MAPA DE DIAGNÓSTICO (amostragem regional)</text>");
        svg.append("<text x=\"8\" y=\"292\" fill=\"#fff\" font-family=\"sans-serif\" font-size=\"8\">● OK   ● Revisar   ● Alto risco — pontos indicam assentamentos; células ≈ escala regional</text>");
        svg.append("</svg>");
        Files.writeString(file, svg, StandardCharsets.UTF_8);
    }

    private static String color(Column c) {
        if (c.sea) return c.mcBiome != null && c.mcBiome.contains("frozen") ? "#b8dce8" : "#315c79";
        if (c.hasWater() || c.river || c.lake) return "#4b91ad";
        return switch (c.biomeClass) {
            case VerdenTerrain.DESERT -> "#d9bd75";
            case VerdenTerrain.BADLANDS -> "#a96d4d";
            case VerdenTerrain.SNOW_PLAINS, VerdenTerrain.SNOW_TAIGA, VerdenTerrain.ICE_SPIKES -> "#d8e1e0";
            case VerdenTerrain.MOUNTAIN -> c.surface > 170 ? "#aeb4b5" : "#777e72";
            case VerdenTerrain.SWAMP, VerdenTerrain.MANGROVE -> "#526c50";
            case VerdenTerrain.FOREST_BROTTUS, VerdenTerrain.FOREST_MORKE, VerdenTerrain.FOREST_GRON,
                    VerdenTerrain.FOREST_KARTOFFEL, VerdenTerrain.FOREST_VERLAAF, VerdenTerrain.JUNGLE -> "#3d704d";
            case VerdenTerrain.TAIGA -> "#587d69";
            default -> "#8b9b68";
        };
    }

    private static String percent(double value) { return String.format(Locale.ROOT, "%.1f%%", value * 100); }
    private static String km(double value) { return String.format(Locale.ROOT, "%.1f", value / 1000.0); }
    private static String csv(String value) { return "\"" + value.replace("\"", "\"\"") + "\""; }
    private static String xml(String value) { return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;"); }
}
