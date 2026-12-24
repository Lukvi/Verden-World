package io.github.lukvi.verdenworld.world;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import io.github.lukvi.verdenworld.core.SurfaceDetails;
import io.github.lukvi.verdenworld.core.WaterCover;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.block.BlockState;
import net.minecraft.command.argument.BlockArgumentParser;
import net.minecraft.block.Blocks;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.ChunkRegion;
import net.minecraft.world.HeightLimitView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.biome.source.BiomeAccess;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.Blender;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.VerticalBlockSample;
import net.minecraft.world.gen.noise.NoiseConfig;

/**
 * Gerador do continente de Verden. Cada coluna vem de VerdenTerrain (determinístico, igual ao das imagens de pré-visualização).
 * Revisão visual: vegetação por bioma, detalhes aquáticos, dunas, formações de badlands/gelo e arquitetura inicial de Flerin.
 * Ainda sem cavernas ou estruturas vanilla; as estruturas próprias são geradas por classes do projeto.
 */
public class VerdenChunkGenerator extends ChunkGenerator {
    public static final MapCodec<VerdenChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(BiomeSource.CODEC.fieldOf("biome_source").forGetter(ChunkGenerator::getBiomeSource))
                    .apply(instance, instance.stable(VerdenChunkGenerator::new)));

    private final Map<String, BlockState> states = new java.util.concurrent.ConcurrentHashMap<>();
    // Obeliscos são apenas marcadores de depuração; não fazem parte da paisagem final.
    private final boolean markers = "true".equals(System.getProperty("verden.markers", "false"));
    // Scratch por thread: evita alocar 256 objetos Column a cada chunk e continua seguro em geração paralela.
    private final ThreadLocal<Column[]> columnScratch = ThreadLocal.withInitial(() -> {
        Column[] columns = new Column[16 * 16];
        for (int i = 0; i < columns.length; i++) columns[i] = new Column();
        return columns;
    });

    public VerdenChunkGenerator(BiomeSource biomeSource) { super(biomeSource); }

    @Override protected MapCodec<? extends ChunkGenerator> getCodec() { return CODEC; }

    private BlockState state(String id) {
        return states.computeIfAbsent(id, k -> {
            BlockState block;
            if (k.indexOf('[') >= 0) {
                // Estruturas podem declarar propriedades (orientação, lanternas suspensas etc.).
                try {
                    block = BlockArgumentParser.block(Registries.BLOCK.getReadOnlyWrapper(), k, false).blockState();
                } catch (CommandSyntaxException e) {
                    throw new IllegalStateException("Bloco inválido no worldgen: " + k, e);
                }
            } else {
                block = Registries.BLOCK.get(Identifier.of(k)).getDefaultState();
            }
            // Folhagens de estruturas e jardins também precisam ser persistentes no worldgen.
            return block.contains(net.minecraft.block.LeavesBlock.PERSISTENT)
                    ? block.with(net.minecraft.block.LeavesBlock.PERSISTENT, true) : block;
        });
    }

    /** Folhas geradas fora de ordem precisam de persistent=true, senão decaem no primeiro tick aleatório. */
    private BlockState treeState(String id) {
        return states.computeIfAbsent(id, k -> {
            BlockState s = Registries.BLOCK.get(Identifier.of(k)).getDefaultState();
            return s.contains(net.minecraft.block.LeavesBlock.PERSISTENT) ? s.with(net.minecraft.block.LeavesBlock.PERSISTENT, true) : s;
        });
    }

    @Override
    public CompletableFuture<Chunk> populateNoise(Blender blender, NoiseConfig noiseConfig, StructureAccessor structureAccessor, Chunk chunk) {
        VerdenTerrain t = VerdenWorldMod.terrain();
        ChunkPos cp = chunk.getPos();
        Column[] sampledColumns = columnScratch.get();
        BlockPos.Mutable pos = new BlockPos.Mutable();
        for (int lx = 0; lx < 16; lx++) for (int lz = 0; lz < 16; lz++) {
            int x = cp.getStartX() + lx, z = cp.getStartZ() + lz;
            Column sampled = sampledColumns[lx * 16 + lz];
            t.sample(x, z, sampled);
            sampledColumns[lx * 16 + lz] = sampled;
            int top = Math.max(sampled.surface, sampled.hasWater() ? sampled.water : sampled.surface);
            for (int y = VerdenTerrain.MIN_Y; y <= top; y++) {
                String id = t.blockAt(sampled, x, y, z);
                if (y == sampled.surface) id = io.github.lukvi.verdenworld.core.ForestFloor.surfaceBlock(sampled, x, z, id);
                if ("minecraft:air".equals(id)) continue;
                chunk.setBlockState(pos.set(x, y, z), state(id), false);
            }
        }
        Trees.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
            pos.set(x, y, z);
            if (chunk.getBlockState(pos).isAir()) chunk.setBlockState(pos, treeState(id), false);
        });
        io.github.lukvi.verdenworld.core.GroundCover.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), sampledColumns, (x, y, z, id) -> {
            placeStructureBlock(t, chunk, pos, x, y, z, id, false);
        });
        SurfaceDetails.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
            placeStructureBlock(t, chunk, pos, x, y, z, id, false);
        });
        WaterCover.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), sampledColumns, (x, y, z, id) -> {
            pos.set(x, y, z);
            BlockState existing = chunk.getBlockState(pos);
            if ("minecraft:lily_pad".equals(id)) {
                if (existing.isAir() && chunk.getBlockState(pos.down()).isOf(Blocks.WATER))
                    chunk.setBlockState(pos, state(id), false);
            } else if (existing.isOf(Blocks.WATER)) {
                chunk.setBlockState(pos, state(id), false);
            }
        });
        // Estradas principais curvadas: conectam capitais, cidades e a Interseção dos Rios.
        // São geradas antes das construções para que os edifícios mantenham prioridade.
        RoadNetworkStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(),
                (x, y, z, id) -> { pos.set(x, y, z); chunk.setBlockState(pos, state(id), false); });
        // Pequenas propriedades rurais e áreas de cultivo nas clareiras adequadas junto às rotas.
        RuralRoadsideStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
            pos.set(x, y, z);
            if (id.startsWith("minecraft:farmland")) chunk.setBlockState(pos, state(id), false);
            else if (chunk.getBlockState(pos).isAir()) chunk.setBlockState(pos, state(id), false);
        });
        // Muzaloth e o cemitério próximo ao Templo Casthiel recebem marcos arquitetônicos próprios.
        NorthernLandmarksStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
            pos.set(x, y, z);
            if ("minecraft:air".equals(id) || chunk.getBlockState(pos).isAir())
                chunk.setBlockState(pos, state(id), false);
        });
        // A Interseção dos Rios ganha travessia, margens de comércio e ponto de pesca.
        IntersectionStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
            pos.set(x, y, z);
            if (chunk.getBlockState(pos).isAir()) chunk.setBlockState(pos, state(id), false);
        });
        // Arquitetura canônica de Flerin: renderizada por chunk, com coordenadas determinísticas.
        FlerinStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
            pos.set(x, y, z);
            // A primeira estrutura que ocupa o espaço prevalece: ruas não cortam casas e jardins não apagam edifícios.
            if (chunk.getBlockState(pos).isAir()) chunk.setBlockState(pos, state(id), false);
        });
        // Okse: vilarejo praiano de madeira, jardins floridos e cais, conforme o Prelúdio.
        OkseStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
            placeStructureBlock(t, chunk, pos, x, y, z, id, false);
        });
        // Porto de Jord: cais de carga, quartel austero e pátio naval.
        PortoJordStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
            placeStructureBlock(t, chunk, pos, x, y, z, id, false);
        });
        // Jord: capital sombria, ruas estreitas, forjas e Castelo do Crepúsculo.
        JordStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
            placeStructureBlock(t, chunk, pos, x, y, z, id, false);
        });
        // Verfaeg: pequeno núcleo de pedra escura, campo arenoso e cerca de entrada.
        VerfaegStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
            placeStructureBlock(t, chunk, pos, x, y, z, id, false);
        });
        // Nagdaar: cidade baixa de pedra escura e distrito rico de mansões.
        NagdaarStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
            placeStructureBlock(t, chunk, pos, x, y, z, id, false);
        });
        // Montainezz: cidade de montanha, pequenos templos, tendas, ipês rosas e Casa da Paz.
        MontainezzStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
            placeStructureBlock(t, chunk, pos, x, y, z, id, false);
        });
        // Geerd: povoado frio com casas de pedra, hospedaria e estrebaria.
        GeerdStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
            placeStructureBlock(t, chunk, pos, x, y, z, id, false);
        });
        // Veroogh: capital setentrional de mármore claro, portões de bronze e luzes púrpuras.
        VerooghStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
            placeStructureBlock(t, chunk, pos, x, y, z, id, false);
        });
        // Hyjnottir: vila de pedra desgastada e pequeno mercado improvisado, conforme o Prelúdio.
        HyjnottirStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
            placeStructureBlock(t, chunk, pos, x, y, z, id, false);
        });
        // Hjam: casas, lojas e poço comunitário conforme a descrição do vilarejo.
        HjamStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
            placeStructureBlock(t, chunk, pos, x, y, z, id, false);
        });
        // Hejury: pequeno vilarejo rural com casas, chaminés e carroças.
        HejuryStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
            placeStructureBlock(t, chunk, pos, x, y, z, id, false);
        });
        // Rodi: canais estreitos, fachadas coloridas, pontes e pequenas gôndolas conforme o livro.
        RodiStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
            placeStructureBlock(t, chunk, pos, x, y, z, id, true);
        });
        // Villaes: pequeno povoado costeiro, cabanas de madeira, cais e taverna precária.
        VillaesStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
            placeStructureBlock(t, chunk, pos, x, y, z, id, false);
        });
        // Quadros funcionais são colocados depois da arquitetura para não serem sobrescritos por casas/canais.
        NoticeBoardStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
            placeStructureBlock(t, chunk, pos, x, y, z, id, false);
        });
        // Detalhes de ambientação dos assentamentos: vegetação baixa, canteiros e pequenos elementos naturais.
        // São adaptações visuais genéricas e nunca substituem blocos já ocupados pela arquitetura.
        io.github.lukvi.verdenworld.core.SettlementDressing.render(t, cp.getStartX(), cp.getStartZ(),
                cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
                    placeStructureBlock(t, chunk, pos, x, y, z, id, false);
                });
        // Pequenos jardins de bairro com bancos e iluminação; adaptação de gameplay, sem impor cânone cultural.
        io.github.lukvi.verdenworld.core.SettlementPocketParks.render(t, cp.getStartX(), cp.getStartZ(),
                cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
                    placeStructureBlock(t, chunk, pos, x, y, z, id, false);
                });
        // Ruas locais entram por último: conectam bairros sem substituir casas, mobiliário ou cais.
        SettlementRoadStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(),
                (x, y, z, id) -> placeStructureBlock(t, chunk, pos, x, y, z, id, false));
        // Caminhos regionais ligam povoados próximos dentro de cada região; pontes curtas cruzam rios.
        RegionalRoadStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(),
                (x, y, z, id) -> placeStructureBlock(t, chunk, pos, x, y, z, id, true));
        // Marcos regionais preenchem florestas, pântanos, ilhas, cavernas, montanhas e povoados menores.
        RegionalLandmarkStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(),
                (x, y, z, id) -> placeStructureBlock(t, chunk, pos, x, y, z, id, false));
        // Última etapa: a decoração e as estradas já foram aplicadas; nenhuma planta fica suspensa sobre pisos.
        // Remove plantas cujo solo foi substituído por ruas/edifícios e repara suportes ausentes.
        sanitizeGroundVegetation(t, chunk, cp, pos);
        if (markers) placeMarkers(t, chunk, cp, new Column(), pos);
        Heightmap.populateHeightmaps(chunk, java.util.EnumSet.of(Heightmap.Type.OCEAN_FLOOR_WG, Heightmap.Type.WORLD_SURFACE_WG));
        return CompletableFuture.completedFuture(chunk);
    }


    /**
     * Verifica a coluna inteira depois de todas as decorações. Isso cobre encostas, superfícies
     * alteradas por estruturas e plantas posicionadas acima da altura teórica do terreno.
     */
    private void sanitizeGroundVegetation(VerdenTerrain terrain, Chunk chunk, ChunkPos cp, BlockPos.Mutable pos) {
        Column column = new Column();
        for (int lx = 0; lx < 16; lx++) for (int lz = 0; lz < 16; lz++) {
            int x = cp.getStartX() + lx, z = cp.getStartZ() + lz;
            terrain.sample(x, z, column);
            // Cobertura e decoração rasteira são geradas junto à superfície; uma janela
            // limitada evita varrer centenas de blocos vazios por coluna em cada chunk.
            int minPlantY = Math.max(VerdenTerrain.MIN_Y + 1, column.surface - 2);
            int maxPlantY = Math.min(VerdenTerrain.MAX_Y, column.surface + 17);
            for (int y = minPlantY; y < maxPlantY; y++) {
                pos.set(x, y, z);
                BlockState plant = chunk.getBlockState(pos);
                String plantId = Registries.BLOCK.getId(plant.getBlock()).toString();
                if (!io.github.lukvi.verdenworld.core.GroundCover.isGroundVegetation(plantId)) continue;

                pos.set(x, y - 1, z);
                BlockState support = chunk.getBlockState(pos);
                String supportId = Registries.BLOCK.getId(support.getBlock()).toString();

                // Grama alta e samambaia grande ocupam dois blocos: a metade superior
                // é válida somente quando repousa sobre a metade inferior da mesma planta.
                if (plantId.equals(supportId)) continue;

                if (support.isAir() && y == column.surface + 1) {
                    String baseId = terrain.blockAt(column, x, column.surface, z);
                    baseId = io.github.lukvi.verdenworld.core.ForestFloor.surfaceBlock(column, x, z, baseId);
                    pos.set(x, column.surface, z);
                    chunk.setBlockState(pos, state(baseId), false);
                    continue;
                }

                if (!io.github.lukvi.verdenworld.core.GroundCover.hasValidSupport(plantId, supportId)) {
                    pos.set(x, y, z);
                    chunk.setBlockState(pos, Blocks.AIR.getDefaultState(), false);
                }
            }
        }
    }

    /** Pavimentação substitui o bloco superior do terreno para que ruas e calçadas fiquem niveladas. */
    private void placeStructureBlock(VerdenTerrain terrain, Chunk chunk, BlockPos.Mutable pos,
                                     int x, int y, int z, String id, boolean allowWater) {
        pos.set(x,y,z);
        BlockState existing=chunk.getBlockState(pos);
        if(existing.isAir()||(allowWater&&"minecraft:water".equals(id))){chunk.setBlockState(pos,state(id),false);return;}
        if(isRoadSurface(id)&&y==terrain.surfaceY(x,z)&&existing.getFluidState().isEmpty())
            chunk.setBlockState(pos,state(id),false);
    }
    private static boolean isRoadSurface(String id) {
        return switch(id) {
            case "minecraft:dirt_path","minecraft:coarse_dirt","minecraft:gravel","minecraft:oak_planks","minecraft:cobblestone",
                 "minecraft:mossy_cobblestone","minecraft:mossy_stone_bricks","minecraft:stone_bricks",
                 "minecraft:polished_andesite","minecraft:polished_diorite","minecraft:smooth_quartz",
                 "minecraft:sandstone","minecraft:cut_sandstone","minecraft:polished_blackstone",
                 "minecraft:deepslate_bricks","minecraft:sand" -> true;
            default -> false;
        };
    }

    /** Marcadores de depuração: um obelisco temporário em cada localidade. Ative com -Dverden.markers=true. */
    private void placeMarkers(VerdenTerrain t, Chunk chunk, ChunkPos cp, Column col, BlockPos.Mutable pos) {
        for (Location l : t.locations) {
            if (!isSettlement(l) || "flerin".equals(l.id) || l.x < cp.getStartX() || l.x > cp.getEndX() || l.z < cp.getStartZ() || l.z > cp.getEndZ()) continue;
            t.sample(l.x, l.z, col);
            if (col.sea || col.hasWater()) continue;
            int h = l.isCapital() ? 48 : 24;
            BlockState body = state(l.pending || l.status.equals("TEXTO") || l.status.equals("GUIA-POS?") ? "minecraft:orange_terracotta" : "minecraft:stone_bricks");
            for (int dy = 1; dy <= h; dy++) chunk.setBlockState(pos.set(l.x, col.surface + dy, l.z), body, false);
            chunk.setBlockState(pos.set(l.x, col.surface + h + 1, l.z), state(l.isCapital() ? "minecraft:gold_block" : "minecraft:glowstone"), false);
        }
    }
    private static boolean isSettlement(Location l) {
        switch (l.kind) {
            case "floresta": case "campos": case "pântano": case "caverna": case "lago": case "lago/confluência": case "deserto":
            case "tundra-geleira": case "reservas": case "cordilheira": case "acidente-marítimo": return false;
            default: return true;
        }
    }

    @Override
    public int getHeight(int x, int z, Heightmap.Type heightmap, HeightLimitView world, NoiseConfig noiseConfig) {
        Column c = VerdenWorldMod.terrain().sample(x, z);
        boolean floor = heightmap == Heightmap.Type.OCEAN_FLOOR || heightmap == Heightmap.Type.OCEAN_FLOOR_WG;
        return (!floor && c.hasWater() ? c.water : c.surface) + 1;
    }

    @Override
    public VerticalBlockSample getColumnSample(int x, int z, HeightLimitView world, NoiseConfig noiseConfig) {
        VerdenTerrain t = VerdenWorldMod.terrain();
        Column c = t.sample(x, z);
        BlockState[] arr = new BlockState[world.getHeight()];
        for (int i = 0; i < arr.length; i++) arr[i] = state(t.blockAt(c, x, world.getBottomY() + i, z));
        return new VerticalBlockSample(world.getBottomY(), arr);
    }

    @Override
    public void getDebugHudText(List<String> text, NoiseConfig noiseConfig, BlockPos pos) {
        VerdenTerrain t = VerdenWorldMod.terrain();
        Column c = t.sample(pos.getX(), pos.getZ());
        Location n = t.nearestLocation(pos.getX(), pos.getZ());
        double km = Math.hypot(n.x - pos.getX(), n.z - pos.getZ()) / 1000.0;
        text.add(String.format("Verden: %s | mais próximo: %s (%.1f km)", c.mcBiome, n.name, km));
    }

    // --- v0.1: sem cavernas, sem entidades geradas, superfície já montada em populateNoise
    @Override public void carve(ChunkRegion chunkRegion, long seed, NoiseConfig noiseConfig, BiomeAccess biomeAccess, StructureAccessor structureAccessor, Chunk chunk, GenerationStep.Carver carverStep) { }
    @Override public void buildSurface(ChunkRegion region, StructureAccessor structures, NoiseConfig noiseConfig, Chunk chunk) { }
    @Override public void populateEntities(ChunkRegion region) { }
    @Override public int getWorldHeight() { return 384; }
    @Override public int getSeaLevel() { return VerdenTerrain.SEA; }
    @Override public int getMinimumY() { return VerdenTerrain.MIN_Y; }
}
