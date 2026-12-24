package io.github.lukvi.verdenworld.core;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** Testa volume, variedade e estabilidade das novas decorações de assentamentos. */
public final class SettlementDressingChecks {
    public static void main(String[] args) throws Exception {
        VerdenTerrain terrain = VerdenTerrain.loadFromDir(Path.of(args[0]));
        Map<String, String> whole = new HashMap<>();
        SettlementDressing.render(terrain, -120_000, -120_000, 120_000, 120_000,
                (x, y, z, id) -> whole.put(x + "," + y + "," + z, id));
        long plants = whole.values().stream().filter(v -> v.endsWith("_flower")
                || v.endsWith("_tulip") || v.equals("minecraft:short_grass")
                || v.equals("minecraft:tall_grass") || v.equals("minecraft:fern")
                || v.equals("minecraft:large_fern") || v.equals("minecraft:dead_bush")
                || v.equals("minecraft:pink_petals") || v.equals("minecraft:leaf_litter")
                || v.equals("minecraft:moss_carpet")).count();
        if (whole.size() < 500) throw new AssertionError("menos de 500 detalhes de assentamento: " + whole.size());
        if (plants < 300) throw new AssertionError("variedade vegetal insuficiente: " + plants);
        Location villaes = terrain.byId.get("villaes");
        if (villaes == null) throw new AssertionError("Villaes precisa existir no atlas");
        Map<String, String> compactVillage = new HashMap<>();
        SettlementDressing.render(terrain, villaes.x - 130, villaes.z - 130,
                villaes.x + 130, villaes.z + 130,
                (x, y, z, id) -> compactVillage.put(x + "," + y + "," + z, id));
        for (String key : compactVillage.keySet()) {
            String[] coords = key.split(",");
            int x = Integer.parseInt(coords[0]), z = Integer.parseInt(coords[2]);
            if (Math.abs(x - villaes.x) > 68 || Math.abs(z - villaes.z) > 68)
                throw new AssertionError("a decoração de uma vila pequena ultrapassou o núcleo compacto: " + key);
        }
        Map<String, String> repeat = new HashMap<>();
        SettlementDressing.render(terrain, -120_000, -120_000, 120_000, 120_000,
                (x, y, z, id) -> repeat.put(x + "," + y + "," + z, id));
        if (!whole.equals(repeat)) throw new AssertionError("decoração não determinística");
        // Percorre chunks reais de 16x16 ao redor de Villaes. Cada renderização
        // precisa escrever somente dentro do próprio chunk, inclusive os detalhes
        // secundários dos pequenos agrupamentos de plantas.
        int minChunkX = Math.floorDiv(villaes.x - 80, 16) * 16;
        int maxChunkX = Math.floorDiv(villaes.x + 80, 16) * 16;
        int minChunkZ = Math.floorDiv(villaes.z - 80, 16) * 16;
        int maxChunkZ = Math.floorDiv(villaes.z + 80, 16) * 16;
        long chunkDetails = 0;
        Map<String, String> sampleChunk = new HashMap<>();
        int sampleMinX = minChunkX, sampleMinZ = minChunkZ;
        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX += 16) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ += 16) {
                final int cx = chunkX, cz = chunkZ;
                Map<String, String> chunk = new HashMap<>();
                SettlementDressing.render(terrain, cx, cz, cx + 15, cz + 15,
                        (x, y, z, id) -> {
                            if (x < cx || x > cx + 15 || z < cz || z > cz + 15)
                                throw new AssertionError("detalhe vegetal vazou do chunk "
                                        + cx + "," + cz + ": " + x + "," + z);
                            chunk.put(x + "," + y + "," + z, id);
                        });
                chunkDetails += chunk.size();
                if (chunkX == minChunkX && chunkZ == minChunkZ) sampleChunk.putAll(chunk);
            }
        }
        if (chunkDetails == 0)
            throw new AssertionError("a verificação por chunks não encontrou decoração perto de Villaes");
        Map<String, String> sampleRepeat = new HashMap<>();
        SettlementDressing.render(terrain, sampleMinX, sampleMinZ,
                sampleMinX + 15, sampleMinZ + 15,
                (x, y, z, id) -> sampleRepeat.put(x + "," + y + "," + z, id));
        if (!sampleChunk.equals(sampleRepeat))
            throw new AssertionError("decoração de chunk não é determinística");

        Map<String, String> amenities = new HashMap<>();
        SettlementAmenityStructures.render(terrain, -280_000, -210_000, 280_000, 210_000,
                (x,y,z,id) -> amenities.put(x+","+y+","+z,id));
        if (amenities.size() < 100) throw new AssertionError("menos de 100 pontos de apoio: "+amenities.size());
        if (amenities.values().stream().distinct().count() < 8)
            throw new AssertionError("variedade insuficiente de pontos de apoio");
        Map<String,String> repeatAmenities = new HashMap<>();
        SettlementAmenityStructures.render(terrain, -280_000, -210_000, 280_000, 210_000,
                (x,y,z,id) -> repeatAmenities.put(x+","+y+","+z,id));
        if (!amenities.equals(repeatAmenities)) throw new AssertionError("pontos de apoio não determinísticos");

        // Cada adereço, inclusive blocos secundários, deve permanecer no chunk
        // que está sendo gerado. Testa limites em torno de uma vila real do atlas.
        Location amenityVillage = terrain.byId.get("villaes");
        if (amenityVillage == null) throw new AssertionError("Villaes precisa existir para o teste de borda dos adereços");
        int amenityMinX = Math.floorDiv(amenityVillage.x - 112, 16) * 16;
        int amenityMaxX = Math.floorDiv(amenityVillage.x + 112, 16) * 16;
        int amenityMinZ = Math.floorDiv(amenityVillage.z - 112, 16) * 16;
        int amenityMaxZ = Math.floorDiv(amenityVillage.z + 112, 16) * 16;
        long[] amenityChunkWrites = {0};
        for (int cx = amenityMinX; cx <= amenityMaxX; cx += 16) {
            for (int cz = amenityMinZ; cz <= amenityMaxZ; cz += 16) {
                final int chunkX = cx, chunkZ = cz;
                SettlementAmenityStructures.render(terrain, chunkX, chunkZ,
                        chunkX + 15, chunkZ + 15, (x, y, z, id) -> {
                            if (x < chunkX || x > chunkX + 15 || z < chunkZ || z > chunkZ + 15)
                                throw new AssertionError("adereço vazou do chunk "
                                        + chunkX + "," + chunkZ + ": " + x + "," + z + " (" + id + ")");
                            amenityChunkWrites[0]++;
                        });
            }
        }
        if (amenityChunkWrites[0] == 0)
            throw new AssertionError("teste por chunks não encontrou adereços próximos de Villaes");
        System.out.println("SettlementDressingChecks: " + whole.size()
                + " detalhes únicos, " + plants + " elementos vegetais; determinismo e bordas OK.");
    }
}
