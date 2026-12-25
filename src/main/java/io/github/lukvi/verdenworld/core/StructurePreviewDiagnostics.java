package io.github.lukvi.verdenworld.core;

import io.github.lukvi.verdenworld.world.FlerinStructures;
import io.github.lukvi.verdenworld.world.GeerdStructures;
import io.github.lukvi.verdenworld.world.HejuryStructures;
import io.github.lukvi.verdenworld.world.HjamStructures;
import io.github.lukvi.verdenworld.world.HyjnottirStructures;
import io.github.lukvi.verdenworld.world.JordStructures;
import io.github.lukvi.verdenworld.world.MontainezzStructures;
import io.github.lukvi.verdenworld.world.NagdaarStructures;
import io.github.lukvi.verdenworld.world.OkseStructures;
import io.github.lukvi.verdenworld.world.PortoJordStructures;
import io.github.lukvi.verdenworld.world.RodiStructures;
import io.github.lukvi.verdenworld.world.VerfaegStructures;
import io.github.lukvi.verdenworld.world.RegionalRoadStructures;
import io.github.lukvi.verdenworld.world.SettlementRoadStructures;
import io.github.lukvi.verdenworld.world.VerooghStructures;
import io.github.lukvi.verdenworld.world.VillaesStructures;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Locale;
import java.util.Set;

/**
 * Gera plantas superiores diretamente das chamadas dos renderizadores reais de estruturas.
 * É uma prévia 2D dos blocos emitidos, não uma captura de tela do cliente Minecraft.
 */
public final class StructurePreviewDiagnostics {
    private StructurePreviewDiagnostics() { }

    private record Cell(int y, String block, int category) { }
    private record Preview(String id, String name, int radiusX, int radiusZ) { }

    public static void main(String[] args) throws Exception {
        if (args.length < 1) throw new IllegalArgumentException("uso: StructurePreviewDiagnostics <pasta maps> [pasta saída]");
        VerdenTerrain terrain = VerdenTerrain.loadFromDir(Path.of(args[0]));
        Path output = args.length > 1 ? Path.of(args[1]) : Path.of("build/verden-diagnostics");
        Files.createDirectories(output);
        Preview[] previews = {
                new Preview("flerin", "Flerin", 390, 330),
                new Preview("veroogh", "Veroogh", 360, 300),
                new Preview("jord", "Jord", 350, 330),
                new Preview("nagdaar", "Nagdaar", 330, 310),
                new Preview("montainezz", "Montainezz", 320, 320),
                new Preview("geerd", "Geerd", 220, 220),
                new Preview("hyjnottir", "Hyjnottir", 180, 180),
                new Preview("hejury", "Hejury", 220, 220),
                new Preview("okse", "Okse", 260, 260),
                new Preview("verfaeg", "Verfaeg", 150, 150),
                new Preview("rodi", "Rodi", 220, 220),
                new Preview("hjam", "Hjam", 180, 180),
                new Preview("porto_jord", "Porto de Jord", 220, 220),
                new Preview("villaes", "Villaes", 190, 190)
        };
        StringBuilder index = new StringBuilder("# Plantas automáticas das cidades\n\n");
        index.append("> Cada planta usa os blocos emitidos pelos renderizadores reais de estruturas, ruas e parques. É uma vista superior 2D: não mostra alturas em perspectiva, fachadas, iluminação, interiores nem colisões.\n\n");
        for (Preview preview : previews) {
            Location location = terrain.byId.get(preview.id);
            if (location == null) continue;
            Capture capture = capture(terrain, location, preview);
            Path image = output.resolve("cidade-" + preview.id + ".png");
            Stats stats = writePreview(terrain, image, preview, location,
                    capture.cells, capture.roadBuildingOverlaps);
            index.append("## ").append(preview.name).append("\n\n")
                    .append("- Células ocupadas: ").append(stats.occupied).append(".\n")
                    .append("- Construções/elementos: ").append(stats.buildings).append(" células.\n")
                    .append("- Ruas/caminhos: ").append(stats.roads).append(" células.\n")
                    .append("- Áreas verdes/mobiliário de parque: ").append(stats.parks).append(" células.\n")
                    .append("- Segmentos de vias comuns desconectados: ").append(stats.roadComponents).append(".\n")
                    .append("- Núcleos de construção separados: ").append(stats.buildingComponents).append(".\n")
                    .append("- Possíveis sobreposições entre piso de edifício e via: ").append(stats.roadBuildingOverlaps).append(".\n")
                    .append("- Relação vias/construções: ").append(String.format(Locale.ROOT, "%.2f", stats.roadBuildingRatio)).append(":1.\n")
                    .append("- Área construída da planta: ").append(String.format(Locale.ROOT, "%.1f%%", stats.buildingCoverage * 100)).append(".\n")
                    .append("- Ocupação por quadrante: ").append(stats.quadrants).append(".\n")
                    .append("- Alertas: ").append(String.join("; ", warnings(stats))).append(".\n")
                    .append("- Prévia: [").append(image.getFileName()).append("](").append(image.getFileName()).append(")\n\n");
            System.out.println(preview.name + ": " + stats.occupied + " células, " + stats.roads
                    + " de vias, " + stats.roadComponents + " componentes de rua.");
        }
        Files.writeString(output.resolve("plantas-cidades.md"), index, StandardCharsets.UTF_8);
    }

    private record Capture(Map<Long, Cell> cells, int roadBuildingOverlaps) { }
    private record Stats(int occupied, int buildings, int roads, int parks, int roadComponents,
                         int buildingComponents, double roadBuildingRatio, double buildingCoverage,
                         String quadrants, int roadBuildingOverlaps) { }

    private static final class Footprint {
        int minY = Integer.MAX_VALUE;
        int maxY = Integer.MIN_VALUE;
        void include(int y) { minY = Math.min(minY, y); maxY = Math.max(maxY, y); }
    }

    private static Capture capture(VerdenTerrain terrain, Location location, Preview preview) {
        int minX = location.x - preview.radiusX, maxX = location.x + preview.radiusX;
        int minZ = location.z - preview.radiusZ, maxZ = location.z + preview.radiusZ;
        Map<Long, Cell> cells = new HashMap<>(32_768);
        Map<Long, Footprint> buildingFootprints = new HashMap<>(16_384);
        Map<Long, Cell> roadCells = new HashMap<>(16_384);
        Trees.Sink structureBase = sink(cells, 3);
        Trees.Sink structureSink = (x, y, z, block) -> {
            structureBase.set(x, y, z, block);
            if (!"minecraft:air".equals(block))
                buildingFootprints.computeIfAbsent(key(x, z), ignored -> new Footprint()).include(y);
        };
        Trees.Sink decorationSink = sink(cells, 1);
        Trees.Sink roadBase = sink(cells, 2);
        Trees.Sink roadSink = (x, y, z, block) -> {
            roadBase.set(x, y, z, block);
            if (!"minecraft:air".equals(block)) {
                long key = key(x, z);
                Cell old = roadCells.get(key);
                if (old == null || y > old.y) roadCells.put(key, new Cell(y, block, 2));
            }
        };
        switch (preview.id) {
            case "flerin" -> FlerinStructures.render(terrain, minX, minZ, maxX, maxZ, structureSink);
            case "veroogh" -> VerooghStructures.render(terrain, minX, minZ, maxX, maxZ, structureSink);
            case "jord" -> JordStructures.render(terrain, minX, minZ, maxX, maxZ, structureSink);
            case "nagdaar" -> NagdaarStructures.render(terrain, minX, minZ, maxX, maxZ, structureSink);
            case "montainezz" -> MontainezzStructures.render(terrain, minX, minZ, maxX, maxZ, structureSink);
            case "geerd" -> GeerdStructures.render(terrain, minX, minZ, maxX, maxZ, structureSink);
            case "hyjnottir" -> HyjnottirStructures.render(terrain, minX, minZ, maxX, maxZ, structureSink);
            case "hejury" -> HejuryStructures.render(terrain, minX, minZ, maxX, maxZ, structureSink);
            case "okse" -> OkseStructures.render(terrain, minX, minZ, maxX, maxZ, structureSink);
            case "verfaeg" -> VerfaegStructures.render(terrain, minX, minZ, maxX, maxZ, structureSink);
            case "rodi" -> RodiStructures.render(terrain, minX, minZ, maxX, maxZ, structureSink);
            case "hjam" -> HjamStructures.render(terrain, minX, minZ, maxX, maxZ, structureSink);
            case "porto_jord" -> PortoJordStructures.render(terrain, minX, minZ, maxX, maxZ, structureSink);
            case "villaes" -> VillaesStructures.render(terrain, minX, minZ, maxX, maxZ, structureSink);
            default -> { }
        }
        io.github.lukvi.verdenworld.core.SettlementDressing.render(terrain, minX, minZ, maxX, maxZ, decorationSink);
        io.github.lukvi.verdenworld.core.SettlementPocketParks.render(terrain, minX, minZ, maxX, maxZ, decorationSink);
        SettlementRoadStructures.render(terrain, minX, minZ, maxX, maxZ, roadSink);
        RegionalRoadStructures.render(terrain, minX, minZ, maxX, maxZ, roadSink);
        int overlaps = 0;
        for (Map.Entry<Long, Cell> road : roadCells.entrySet()) {
            Footprint footprint = buildingFootprints.get(road.getKey());
            if (footprint != null && road.getValue().y >= footprint.minY - 1
                    && road.getValue().y <= footprint.minY + 1) overlaps++;
        }
        return new Capture(cells, overlaps);
    }

    private static Trees.Sink sink(Map<Long, Cell> cells, int category) {
        return (x, y, z, block) -> {
            long key = key(x, z);
            Cell old = cells.get(key);
            if (old == null || y > old.y || (y == old.y && category >= old.category))
                cells.put(key, new Cell(y, block, category));
        };
    }

    private static Stats writePreview(VerdenTerrain terrain, Path file, Preview preview, Location location,
                                      Map<Long, Cell> cells, int roadBuildingOverlaps) throws Exception {
        final int scale = 2, upscale = 2;
        int width = preview.radiusX * 2 / scale + 1, height = preview.radiusZ * 2 / scale + 1;
        BufferedImage image = new BufferedImage(width * upscale, height * upscale, BufferedImage.TYPE_INT_RGB);
        int[][] priority = new int[width][height];
        int[][] pixelColors = new int[width][height];
        Column ground = new Column();
        for (int px = 0; px < width; px++) for (int pz = 0; pz < height; pz++) {
            int wx = location.x - preview.radiusX + px * scale;
            int wz = location.z - preview.radiusZ + pz * scale;
            terrain.sample(wx, wz, ground);
            pixelColors[px][pz] = rgb(terrainColor(ground));
        }
        int buildings = 0, roads = 0, parks = 0;
        boolean[][] roadGrid = new boolean[width][height];
        boolean[][] buildingGrid = new boolean[width][height];
        int[] quadrants = new int[4];
        for (Map.Entry<Long, Cell> entry : cells.entrySet()) {
            int x = (int) (entry.getKey() >> 32), z = (int) (long) entry.getKey();
            int px = Math.floorDiv(x - (location.x - preview.radiusX), scale);
            int pz = Math.floorDiv(z - (location.z - preview.radiusZ), scale);
            if (px < 0 || px >= width || pz < 0 || pz >= height) continue;
            Cell cell = entry.getValue();
            int level = cell.category;
            int color;
            if (level == 2) { color = rgb("#d2b77b"); roads++; roadGrid[px][pz] = true; }
            else if (level == 1) { color = rgb("#75a66a"); parks++; }
            else { color = rgb(buildingColor(cell.block)); buildings++; buildingGrid[px][pz] = true; }
            if (level >= priority[px][pz]) {
                priority[px][pz] = level;
                pixelColors[px][pz] = color;
            }
            int q = (px < width / 2 ? 0 : 1) + (pz < height / 2 ? 0 : 2);
            quadrants[q]++;
        }
        for (int px = 0; px < width; px++) for (int pz = 0; pz < height; pz++) {
            int color = pixelColors[px][pz];
            for (int ox = 0; ox < upscale; ox++) for (int oz = 0; oz < upscale; oz++)
                image.setRGB(px * upscale + ox, pz * upscale + oz, color);
        }
        ImageIO.write(image, "png", file.toFile());
        int components = roadComponents(roadGrid);
        int buildingComponents = roadComponents(buildingGrid);
        double ratio = roads / (double) Math.max(1, buildings);
        double coverage = buildings / (double) (width * height);
        return new Stats(cells.size(), buildings, roads, parks, components, buildingComponents, ratio, coverage,
                quadrants[0] + "/" + quadrants[1] + "/" + quadrants[2] + "/" + quadrants[3],
                roadBuildingOverlaps);
    }

    private static int rgb(String hex) { return Integer.parseInt(hex.substring(1), 16); }

    private static java.util.List<String> warnings(Stats stats) {
        java.util.List<String> result = new java.util.ArrayList<>();
        if (stats.roadBuildingRatio > 3.0) result.add("vias dominam a área construída");
        if (stats.buildingCoverage < 0.015) result.add("ocupação construída muito esparsa");
        if (stats.roadComponents > 8) result.add("malha comum fragmentada");
        if (stats.roadBuildingOverlaps > 0) result.add("possíveis conflitos entre vias e pisos de edifícios exigem revisão visual");
        if (result.isEmpty()) result.add("nenhum alerta estrutural heurístico");
        return result;
    }

    private static int roadComponents(boolean[][] grid) {
        int width = grid.length, height = grid[0].length, count = 0;
        boolean[][] seen = new boolean[width][height];
        int[] dx = {-1, 0, 1, -1, 1, -1, 0, 1}, dz = {-1, -1, -1, 0, 0, 1, 1, 1};
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        for (int x = 0; x < width; x++) for (int z = 0; z < height; z++) {
            if (!grid[x][z] || seen[x][z]) continue;
            count++; seen[x][z] = true; queue.add(x * height + z);
            while (!queue.isEmpty()) {
                int cell = queue.removeFirst(), cx = cell / height, cz = cell % height;
                for (int i = 0; i < dx.length; i++) {
                    int nx = cx + dx[i], nz = cz + dz[i];
                    if (nx < 0 || nx >= width || nz < 0 || nz >= height || seen[nx][nz] || !grid[nx][nz]) continue;
                    seen[nx][nz] = true; queue.addLast(nx * height + nz);
                }
            }
        }
        return count;
    }

    private static boolean isPark(String id) {
        return id.contains("flower") || id.contains("tulip") || id.contains("dandelion")
                || id.contains("poppy") || id.contains("grass") || id.contains("fern")
                || id.contains("lantern") || id.contains("oak_stairs") || id.contains("oak_fence")
                || id.contains("azalea") || id.contains("leaves");
    }

    private static String terrainColor(Column c) {
        if (c.sea) return "#315c79";
        if (c.hasWater() || c.river || c.lake) return "#4b91ad";
        return switch (c.biomeClass) {
            case VerdenTerrain.DESERT -> "#c9b06f";
            case VerdenTerrain.BADLANDS -> "#a96d4d";
            case VerdenTerrain.SNOW_PLAINS, VerdenTerrain.SNOW_TAIGA, VerdenTerrain.ICE_SPIKES -> "#cbd8d8";
            case VerdenTerrain.MOUNTAIN -> c.surface > 170 ? "#aeb4b5" : "#777e72";
            case VerdenTerrain.SWAMP, VerdenTerrain.MANGROVE -> "#526c50";
            case VerdenTerrain.FOREST_BROTTUS, VerdenTerrain.FOREST_MORKE, VerdenTerrain.FOREST_GRON,
                    VerdenTerrain.FOREST_KARTOFFEL, VerdenTerrain.FOREST_VERLAAF, VerdenTerrain.JUNGLE -> "#47734f";
            case VerdenTerrain.TAIGA -> "#587d69";
            default -> "#8b9b68";
        };
    }

    private static String buildingColor(String id) {
        if (id.contains("glass")) return "#8ecbd0";
        if (id.contains("wood") || id.contains("log") || id.contains("planks") || id.contains("stairs")) return "#9b7653";
        if (id.contains("sandstone") || id.contains("mud_brick")) return "#c49b61";
        if (id.contains("quartz") || id.contains("diorite")) return "#c9d0cf";
        if (id.contains("copper") || id.contains("bronze")) return "#b77952";
        if (id.contains("lantern") || id.contains("glowstone")) return "#e5c96c";
        return "#777d87";
    }

    private static long key(int x, int z) { return ((long) x << 32) ^ (z & 0xffffffffL); }
    private static String xml(String value) { return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;"); }
}
