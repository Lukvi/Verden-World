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
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Gera plantas superiores diretamente das chamadas dos renderizadores reais de estruturas.
 * É uma prévia 2D dos blocos emitidos, não uma captura de tela do cliente Minecraft.
 */
public final class StructurePreviewDiagnostics {
    private StructurePreviewDiagnostics() { }

    private record Cell(int y, String block) { }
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
            Map<Long, Cell> cells = capture(terrain, location, preview);
            Path image = output.resolve("cidade-" + preview.id + ".svg");
            Stats stats = writePreview(terrain, image, preview, location, cells);
            index.append("## ").append(preview.name).append("\n\n")
                    .append("- Células ocupadas: ").append(stats.occupied).append(".\n")
                    .append("- Construções/elementos: ").append(stats.buildings).append(" células.\n")
                    .append("- Ruas/caminhos: ").append(stats.roads).append(" células.\n")
                    .append("- Áreas verdes/mobiliário de parque: ").append(stats.parks).append(" células.\n")
                    .append("- Segmentos desconectados de vias (na resolução da planta): ").append(stats.roadComponents).append(".\n")
                    .append("- Ocupação por quadrante: ").append(stats.quadrants).append(".\n")
                    .append("- Prévia: [").append(image.getFileName()).append("](").append(image.getFileName()).append(")\n\n");
            System.out.println(preview.name + ": " + stats.occupied + " células, " + stats.roads
                    + " de vias, " + stats.roadComponents + " componentes de rua.");
        }
        Files.writeString(output.resolve("plantas-cidades.md"), index, StandardCharsets.UTF_8);
    }

    private static Map<Long, Cell> capture(VerdenTerrain terrain, Location location, Preview preview) {
        int minX = location.x - preview.radiusX, maxX = location.x + preview.radiusX;
        int minZ = location.z - preview.radiusZ, maxZ = location.z + preview.radiusZ;
        Map<Long, Cell> cells = new HashMap<>(32_768);
        Trees.Sink sink = (x, y, z, block) -> {
            long key = key(x, z);
            Cell old = cells.get(key);
            if (old == null || y >= old.y) cells.put(key, new Cell(y, block));
        };
        switch (preview.id) {
            case "flerin" -> FlerinStructures.render(terrain, minX, minZ, maxX, maxZ, sink);
            case "veroogh" -> VerooghStructures.render(terrain, minX, minZ, maxX, maxZ, sink);
            case "jord" -> JordStructures.render(terrain, minX, minZ, maxX, maxZ, sink);
            case "nagdaar" -> NagdaarStructures.render(terrain, minX, minZ, maxX, maxZ, sink);
            case "montainezz" -> MontainezzStructures.render(terrain, minX, minZ, maxX, maxZ, sink);
            case "geerd" -> GeerdStructures.render(terrain, minX, minZ, maxX, maxZ, sink);
            case "hyjnottir" -> HyjnottirStructures.render(terrain, minX, minZ, maxX, maxZ, sink);
            case "hejury" -> HejuryStructures.render(terrain, minX, minZ, maxX, maxZ, sink);
            case "okse" -> OkseStructures.render(terrain, minX, minZ, maxX, maxZ, sink);
            case "verfaeg" -> VerfaegStructures.render(terrain, minX, minZ, maxX, maxZ, sink);
            case "rodi" -> RodiStructures.render(terrain, minX, minZ, maxX, maxZ, sink);
            case "hjam" -> HjamStructures.render(terrain, minX, minZ, maxX, maxZ, sink);
            case "porto_jord" -> PortoJordStructures.render(terrain, minX, minZ, maxX, maxZ, sink);
            case "villaes" -> VillaesStructures.render(terrain, minX, minZ, maxX, maxZ, sink);
            default -> { }
        }
        io.github.lukvi.verdenworld.core.SettlementDressing.render(terrain, minX, minZ, maxX, maxZ, sink);
        io.github.lukvi.verdenworld.core.SettlementPocketParks.render(terrain, minX, minZ, maxX, maxZ, sink);
        SettlementRoadStructures.render(terrain, minX, minZ, maxX, maxZ, sink);
        RegionalRoadStructures.render(terrain, minX, minZ, maxX, maxZ, sink);
        return cells;
    }

    private record Stats(int occupied, int buildings, int roads, int parks, int roadComponents, String quadrants) { }

    private static Stats writePreview(VerdenTerrain terrain, Path file, Preview preview, Location location, Map<Long, Cell> cells) throws Exception {
        final int scale = 2;
        int width = preview.radiusX * 2 / scale + 1, height = preview.radiusZ * 2 / scale + 1;
        StringBuilder svg = new StringBuilder(Math.max(32_000, cells.size() * 90));
        svg.append("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"").append(width * 2)
                .append("\" height=\"").append(height * 2).append("\" viewBox=\"0 0 ")
                .append(width).append(' ').append(height).append("\">");
        svg.append("<rect width=\"100%\" height=\"100%\" fill=\"#202b32\"/>");
        Column ground = new Column();
        for (int px = 0; px < width; px++) for (int pz = 0; pz < height; pz++) {
            int wx = location.x - preview.radiusX + px * scale;
            int wz = location.z - preview.radiusZ + pz * scale;
            terrain.sample(wx, wz, ground);
            svg.append("<rect x=\"").append(px).append("\" y=\"").append(pz)
                    .append("\" width=\"1\" height=\"1\" fill=\"").append(terrainColor(ground)).append("\"/>");
        }
        int buildings = 0, roads = 0, parks = 0;
        boolean[][] roadGrid = new boolean[width][height];
        int[] quadrants = new int[4];
        for (Map.Entry<Long, Cell> entry : cells.entrySet()) {
            int x = (int) (entry.getKey() >> 32), z = (int) (long) entry.getKey();
            int px = Math.floorDiv(x - (location.x - preview.radiusX), scale);
            int pz = Math.floorDiv(z - (location.z - preview.radiusZ), scale);
            if (px < 0 || px >= width || pz < 0 || pz >= height) continue;
            String block = entry.getValue().block;
            String color;
            if (isRoad(block)) { color = "#d2b77b"; roads++; roadGrid[px][pz] = true; }
            else if (isPark(block)) { color = "#75a66a"; parks++; }
            else { color = buildingColor(block); buildings++; }
            svg.append("<rect x=\"").append(px).append("\" y=\"").append(pz)
                    .append("\" width=\"1\" height=\"1\" fill=\"").append(color).append("\"/>");
            int q = (px < width / 2 ? 0 : 1) + (pz < height / 2 ? 0 : 2);
            quadrants[q]++;
        }
        int components = roadComponents(roadGrid);
        svg.append("<text x=\"5\" y=\"10\" font-family=\"sans-serif\" font-size=\"6\" fill=\"#fff\">")
                .append(xml(preview.name)).append(" — planta superior / 1 célula ≈ 2 blocos</text>");
        svg.append("</svg>");
        Files.writeString(file, svg, StandardCharsets.UTF_8);
        return new Stats(cells.size(), buildings, roads, parks, components,
                quadrants[0] + "/" + quadrants[1] + "/" + quadrants[2] + "/" + quadrants[3]);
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

    private static boolean isRoad(String id) {
        return id.contains("dirt_path") || id.contains("coarse_dirt") || id.contains("gravel")
                || id.contains("cobblestone") || id.contains("smooth_quartz") || id.contains("polished_diorite")
                || id.contains("sandstone") || id.contains("polished_blackstone") || id.contains("deepslate_bricks")
                || id.equals("minecraft:sand") || id.equals("minecraft:oak_planks");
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
