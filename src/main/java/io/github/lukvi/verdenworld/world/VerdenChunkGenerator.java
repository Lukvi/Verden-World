package io.github.lukvi.verdenworld.world;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.SafeTownPolicy;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.collection.Pool;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.SpawnSettings;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import io.github.lukvi.verdenworld.core.SurfaceDetails;
import io.github.lukvi.verdenworld.core.WaterCover;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.block.BlockState;
import net.minecraft.command.argument.BlockArgumentParser;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.BlockTags;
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
                    block = net.minecraft.block.Blocks.AIR.getDefaultState();
                }
            } else {
                // Um nome errado ou um mod ausente viraria ar sem ninguém perceber.
                if (!Registries.BLOCK.containsId(Identifier.of(k)) && Identifier.of(k).getNamespace().equals("minecraft"))
                    VerdenWorldMod.LOG.warn("Bloco ausente no worldgen (ficará vazio): {}", k);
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
        // Registra ocupações pré-arquitetura (vias, propriedades e marcos) neste chunk.
        // A arquitetura pode substituí-las apenas nas coordenadas efetivamente ocupadas.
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
        Set<Long> preArchitectureCells = new HashSet<>();
        // Árvores são registradas separadamente para que edifícios possam remover
        // apenas a vegetação natural gerada por Verden. A cobertura do solo vem depois,
        // mas continua respeitando árvores porque só ocupa células vazias.
        Set<Long> naturalTreeCells = new HashSet<>();
        io.github.lukvi.verdenworld.core.VerlaafFlora.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) ->
                placeOutsideCities(t, chunk, pos, preArchitectureCells, x, y, z, id));
        Trees.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
            pos.set(x, y, z);
            if (chunk.getBlockState(pos).isAir()) {
                chunk.setBlockState(pos, treeState(id), false);
                naturalTreeCells.add(pos.asLong());
            }
        });
        io.github.lukvi.verdenworld.core.GroundCover.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), sampledColumns, (x, y, z, id) -> {
            placeOutsideCities(t, chunk, pos, preArchitectureCells, x, y, z, id);
        });
        SurfaceDetails.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
            placeOutsideCities(t, chunk, pos, preArchitectureCells, x, y, z, id);
        });
        // Pontos de apoio distribuídos nas bordas habitáveis; ruas e arquitetura mantêm prioridade.
        io.github.lukvi.verdenworld.core.SettlementAmenityStructures.render(t, cp.getStartX(), cp.getStartZ(),
                cp.getEndX(), cp.getEndZ(), (x, y, z, id) ->
                        placeOutsideCities(t, chunk, pos, preArchitectureCells, x, y, z, id));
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
                (x, y, z, id) -> placeRoadBlock(t, chunk, pos, preArchitectureCells, x, y, z, id));
        // Pequenas propriedades rurais e áreas de cultivo nas clareiras adequadas junto às rotas.
        RuralRoadsideStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
            pos.set(x, y, z);
            long cell = pos.asLong();
            if (preArchitectureCells.contains(cell)) return;
            if (id.startsWith("minecraft:farmland")) {
                chunk.setBlockState(pos, state(id), false);
                preArchitectureCells.add(cell);
            } else if (chunk.getBlockState(pos).isAir()) {
                chunk.setBlockState(pos, state(id), false);
                preArchitectureCells.add(cell);
            }
        });
        // Vias locais e regionais são colocadas antes da arquitetura.
        // Assim, os edifícios têm prioridade nos pontos em que suas plantas cruzam as ruas.
        SettlementRoadStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(),
                (x, y, z, id) -> placeRoadBlock(t, chunk, pos, preArchitectureCells, x, y, z, id));
        RegionalRoadStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(),
                (x, y, z, id) -> placeRoadBlock(t, chunk, pos, preArchitectureCells, x, y, z, id));
        // Muzaloth e o cemitério próximo ao Templo Casthiel recebem marcos arquitetônicos próprios.
        NorthernLandmarksStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
            pos.set(x, y, z);
            if ("minecraft:air".equals(id)) {
                chunk.setBlockState(pos, state(id), false);
                naturalTreeCells.remove(pos.asLong());
                preArchitectureCells.remove(pos.asLong());
            } else {
                placeArchitectureBlock(t, chunk, pos, preArchitectureCells, naturalTreeCells, x, y, z, id, false);
            }
        });
        // Muzaloth e Motry são escavadas na rocha: substituem o terreno.
        StrongholdStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(),
                (x, y, z, id) -> placeCastleBlock(chunk, pos, x, y, z, id));
        // A Interseção dos Rios ganha travessia, margens de comércio e ponto de pesca.
        IntersectionStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
            pos.set(x, y, z);
            int sign = id.indexOf(CityStructures.SIGN);
            if (sign >= 0) {
                placeSign(chunk, pos.toImmutable(), state(id.substring(0, sign)),
                        id.substring(sign + CityStructures.SIGN.length()));
                return;
            }
            placeArchitectureBlock(t, chunk, pos, preArchitectureCells, naturalTreeCells, x, y, z, id, false);
        });
        // A beira do Lago Ged: plantas e árvores só em ar, capim ou água.
        LakeShore.plants(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
            BlockState existing = chunk.getBlockState(pos.set(x, y, z));
            boolean submerged = id.contains("seagrass");
            if (submerged ? !existing.isOf(Blocks.WATER)
                    : !existing.isAir() && !existing.isOf(Blocks.SHORT_GRASS) && !existing.isOf(Blocks.TALL_GRASS)) return;
            BlockState below = chunk.getBlockState(pos.set(x, y - 1, z));
            if (id.equals("minecraft:lily_pad") && !below.isOf(Blocks.WATER)) return;
            boolean upper = id.endsWith("[half=upper]");
            boolean rooted = id.endsWith("grass") || id.endsWith("fern") || id.endsWith("cornflower")
                    || id.endsWith("daisy") || id.endsWith("allium") || id.endsWith("bluet")
                    || id.endsWith("poppy") || id.endsWith("[half=lower]");
            if (rooted && !submerged && !below.isIn(net.minecraft.registry.tag.BlockTags.DIRT)) return;
            // A metade de cima só existe se a de baixo entrou.
            if (upper && !id.startsWith(net.minecraft.registry.Registries.BLOCK.getId(below.getBlock()).toString())) return;
            chunk.setBlockState(pos.set(x, y, z), state(id), false);
        });
        LakeShore.dockside(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(),
                (x, y, z, id) -> placeCastleBlock(chunk, pos, x, y, z, id));
        // Margens, salgueiros e a árvore vermelha do lago: só ocupam ar, capim ou água.
        IntersectionGarden.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
            BlockState existing = chunk.getBlockState(pos.set(x, y, z));
            boolean submerged = id.startsWith("minecraft:seagrass") || id.startsWith("minecraft:sea_pickle");
            if (submerged ? !existing.isOf(Blocks.WATER)
                    : !existing.isAir() && !existing.isOf(Blocks.SHORT_GRASS) && !existing.isOf(Blocks.TALL_GRASS)) return;
            // Plantas rasteiras precisam de terra embaixo (nada em cima das ruas); lírios, de água.
            BlockState below = chunk.getBlockState(pos.set(x, y - 1, z));
            boolean soil = below.isIn(net.minecraft.registry.tag.BlockTags.DIRT) || below.isOf(Blocks.SAND);
            if (id.equals("minecraft:lily_pad") && !below.isOf(Blocks.WATER)) return;
            if (id.equals("minecraft:sugar_cane") && !soil && !below.isOf(Blocks.SUGAR_CANE)) return;
            if (!soil && (id.endsWith("flowering_azalea") || id.endsWith("grass") || id.endsWith("fern")
                    || id.endsWith("cornflower") || id.endsWith("daisy") || id.endsWith("allium")
                    || id.endsWith("valley") || id.endsWith("bluet") || id.endsWith("poppy"))) return;
            chunk.setBlockState(pos.set(x, y, z), state(id), false);
        });
        // O oásis de Yettus escava o lago nas dunas e assenta ruínas e caravana.
        YettusDesert.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(),
                (x, y, z, id) -> placeCastleBlock(chunk, pos, x, y, z, id));
        // A espiral de flores, a árvore prateada e os moinhos dos Campos Sussurrantes.
        WhisperFields.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(),
                (x, y, z, id) -> placeCastleBlock(chunk, pos, x, y, z, id));
        // A margem gelada do Lago Ois.
        FrozenShore.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(),
                (x, y, z, id) -> placeCastleBlock(chunk, pos, x, y, z, id));
        // A trilha e o posto de pedágio dos Campos Malditos.
        CursedFields.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(),
                (x, y, z, id) -> placeCastleBlock(chunk, pos, x, y, z, id));
        // Cavernas, a fazenda dos Campos Verderinos e o acampamento das Andens Spids.
        Grottos.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(),
                (x, y, z, id) -> placeCastleBlock(chunk, pos, x, y, z, id));
        Homesteads.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(),
                (x, y, z, id) -> placeCastleBlock(chunk, pos, x, y, z, id));
        // Árvore Anciã, na campina ao sul da Interseção.
        AncientTree.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(),
                (x, y, z, id) -> placeCastleBlock(chunk, pos, x, y, z, id));
        // Castelos dos reinos: ocupam a área por inteiro, com salas, masmorras e baús.
        CastleStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(),
                (x, y, z, id) -> placeCastleBlock(chunk, pos, x, y, z, id));
        // As capitais, vilas e portos: ruas, casas, estabelecimentos, muralhas e pontes.
        CityStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(),
                (x, y, z, id) -> placeCastleBlock(chunk, pos, x, y, z, id));
        // Arquitetura canônica de Flerin: renderizada por chunk, com coordenadas determinísticas.
        FlerinStructures.landmarks(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
            // Flerin usa a mesma prioridade por célula das demais localidades:
            // casas e interiores substituem vias/marcos somente onde há sobreposição.
            placeArchitectureBlock(t, chunk, pos, preArchitectureCells, naturalTreeCells, x, y, z, id, false);
        });
        // Jord: capital sombria, ruas estreitas, forjas e Castelo do Crepúsculo.
        JordStructures.landmarks(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
            placeArchitectureBlock(t, chunk, pos, preArchitectureCells, naturalTreeCells, x, y, z, id, false);
        });
        // Nagdaar: cidade baixa de pedra escura e distrito rico de mansões.
        NagdaarStructures.landmarks(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
            placeArchitectureBlock(t, chunk, pos, preArchitectureCells, naturalTreeCells, x, y, z, id, false);
        });
        // Montainezz: cidade de montanha, pequenos templos, tendas, ipês rosas e Casa da Paz.
        MontainezzStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
            placeArchitectureBlock(t, chunk, pos, preArchitectureCells, naturalTreeCells, x, y, z, id, false);
        });
        // Veroogh: capital setentrional de mármore claro, portões de bronze e luzes púrpuras.
        VerooghStructures.landmarks(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
            placeArchitectureBlock(t, chunk, pos, preArchitectureCells, naturalTreeCells, x, y, z, id, false);
        });
        // Povoados dos reinos, vida de rua (bancas, postes, casas) e bairros das cidades.
        KingdomStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) ->
                placeArchitectureBlock(t, chunk, pos, preArchitectureCells, naturalTreeCells, x, y, z, id, false));
        StreetLife.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) ->
                {
            if (!CityStructures.covers(t, x, z)) placeArchitectureBlock(t, chunk, pos, preArchitectureCells, naturalTreeCells, x, y, z, id, false);
        });
        Districts.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) ->
                {
            if (!CityStructures.covers(t, x, z)) placeArchitectureBlock(t, chunk, pos, preArchitectureCells, naturalTreeCells, x, y, z, id, false);
        });
        // Quadros funcionais são colocados depois da arquitetura para não serem sobrescritos por casas/canais.
        NoticeBoardStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
            placeArchitectureBlock(t, chunk, pos, preArchitectureCells, naturalTreeCells, x, y, z, id, false);
        });
        // Detalhes de ambientação dos assentamentos: vegetação baixa, canteiros e pequenos elementos naturais.
        // São adaptações visuais genéricas e nunca substituem blocos já ocupados pela arquitetura.
        io.github.lukvi.verdenworld.core.SettlementDressing.render(t, cp.getStartX(), cp.getStartZ(),
                cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
                    placeOutsideCities(t, chunk, pos, preArchitectureCells, x, y, z, id);
                });
        // Pequenos jardins de bairro com bancos e iluminação; adaptação de gameplay, sem impor cânone cultural.
        io.github.lukvi.verdenworld.core.SettlementPocketParks.render(t, cp.getStartX(), cp.getStartZ(),
                cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
                    placeOutsideCities(t, chunk, pos, preArchitectureCells, x, y, z, id);
                });
        // Pontos utilitários de bairro, colocados por último e somente em células livres.
        io.github.lukvi.verdenworld.core.SettlementLifeStructures.render(t, cp.getStartX(), cp.getStartZ(),
                cp.getEndX(), cp.getEndZ(), (x, y, z, id) -> {
                    pos.set(x, y, z);
                    if (!CityStructures.covers(t, x, z) && !preArchitectureCells.contains(pos.asLong()) && chunk.getBlockState(pos).isAir())
                        chunk.setBlockState(pos, state(id), false);
                });
        // Marcos regionais preenchem florestas, pântanos, ilhas, cavernas, montanhas e povoados menores.
        RegionalLandmarkStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(),
                (x, y, z, id) -> {
                    // Onde a vila já foi desenhada, o marco antigo não entra por cima dos balcões.
                    if (!CityStructures.covers(t, x, z))
                        placeArchitectureBlock(t, chunk, pos, preArchitectureCells, naturalTreeCells, x, y, z, id, false);
                });
        // Lugares dos livros fora das localidades: aqui o último bloco escrito vale.
        BookLandmarksStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(),
                (x, y, z, id) -> placeCastleBlock(chunk, pos, x, y, z, id));
        MaarizStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(),
                (x, y, z, id) -> placeCastleBlock(chunk, pos, x, y, z, id));
        // A Ruína do Selo escava o terreno depois de tudo, para nada crescer por cima.
        io.github.lukvi.verdenworld.core.MorkeCave.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(),
                (x, y, z, id) -> placeCastleBlock(chunk, pos, x, y, z, id));
        DungeonStructures.render(t, cp.getStartX(), cp.getStartZ(), cp.getEndX(), cp.getEndZ(),
                (x, y, z, id) -> placeCastleBlock(chunk, pos, x, y, z, id));
        // Última etapa: a decoração e as estradas já foram aplicadas; nenhuma planta fica suspensa sobre pisos.
        // Remove plantas cujo solo foi substituído por ruas/edifícios e repara suportes ausentes.
        sanitizeGroundVegetation(t, chunk, cp, pos);
        if (markers) placeMarkers(t, chunk, cp, new Column(), pos);
        connectShapes(chunk, cp, pos);
        Heightmap.populateHeightmaps(chunk, java.util.EnumSet.of(Heightmap.Type.OCEAN_FLOOR_WG, Heightmap.Type.WORLD_SURFACE_WG));
        return CompletableFuture.completedFuture(chunk);
    }

    /**
     * Vidraças, cercas e muros são escritos direto no chunk e não "enxergam" os vizinhos: sem isto
     * aparecem como postes soltos. Marcados aqui, o jogo refaz as ligações ao carregar o chunk.
     */
    private static void connectShapes(Chunk chunk, ChunkPos cp, BlockPos.Mutable pos) {
        var sections = chunk.getSectionArray();
        for (int i = 0; i < sections.length; i++) {
            if (!sections[i].hasAny(VerdenChunkGenerator::connects)) continue;
            int base = chunk.getBottomY() + i * 16;
            for (int y = 0; y < 16; y++) for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++)
                if (connects(sections[i].getBlockState(x, y, z)))
                    chunk.markBlockForPostProcessing(pos.set(cp.getStartX() + x, base + y, cp.getStartZ() + z));
        }
    }

    private static boolean connects(BlockState state) {
        return state.getBlock() instanceof net.minecraft.block.HorizontalConnectingBlock
                || state.getBlock() instanceof net.minecraft.block.WallBlock;
    }

    /**
     * Renderiza vias antes das construções: substitui o terreno na superfície e limpa
     * vegetação acima do leito. A arquitetura posterior pode então ocupar o mesmo espaço.
     */
    private void placeRoadBlock(VerdenTerrain terrain, Chunk chunk, BlockPos.Mutable pos,
                                Set<Long> preArchitectureCells, int x, int y, int z, String id) {
        pos.set(x, y, z);
        int surface = terrain.surfaceY(x, z);
        BlockState existing = chunk.getBlockState(pos);
        if ("minecraft:air".equals(id)) {
            if (y > surface && isRoadClearable(existing))
                chunk.setBlockState(pos, Blocks.AIR.getDefaultState(), false);
            return;
        }
        if (y == surface) {
            // Ruas locais também precisam de gabarito livre: remove copas, troncos,
            // plantações e vegetação substituível, sem tocar em blocos sólidos de edifícios.
            for (int clear = 1; clear <= 5; clear++) {
                pos.set(x, surface + clear, z);
                BlockState above = chunk.getBlockState(pos);
                if (isRoadClearable(above))
                    chunk.setBlockState(pos, Blocks.AIR.getDefaultState(), false);
            }
            pos.set(x, y, z);
            chunk.setBlockState(pos, state(id), false);
            preArchitectureCells.add(pos.asLong());
        } else if (preArchitectureCells.remove(pos.asLong()) || existing.isAir() || isRoadClearable(existing)) {
            chunk.setBlockState(pos, state(id), false);
            preArchitectureCells.add(pos.asLong());
        }
    }

    private static boolean isRoadClearable(BlockState state) {
        return state.isReplaceable() || state.isIn(BlockTags.LEAVES) || state.isIn(BlockTags.LOGS)
                || state.getBlock() instanceof CropBlock;
    }

    /**
     * A arquitetura pode ocupar células de árvores geradas pelo próprio Verden.
     * O conjunto separado impede que jardins, cobertura do solo ou construções
     * posteriores removam árvores de outros autores/mods ou blocos de edifícios.
     */
    private void placeArchitectureBlock(VerdenTerrain terrain, Chunk chunk, BlockPos.Mutable pos,
                                        Set<Long> preArchitectureCells, Set<Long> naturalTreeCells,
                                        int x, int y, int z, String id, boolean allowWater) {
        if (CastleStructures.reserved(terrain, x, z)) return;
        if (id.indexOf(CastleStructures.LOOT) >= 0) {
            if (chunk.getBlockState(pos.set(x, y, z)).isAir()) placeCastleBlock(chunk, pos, x, y, z, id);
            return;
        }
        pos.set(x, y, z);
        if (naturalTreeCells.remove(pos.asLong())) {
            chunk.setBlockState(pos, state(id), false);
            return;
        }
        placeStructureBlock(terrain, chunk, pos, preArchitectureCells, x, y, z, id, allowWater);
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
    /** Decoradores genéricos não entram nas capitais, que já têm traçado próprio. */
    private void placeOutsideCities(VerdenTerrain terrain, Chunk chunk, BlockPos.Mutable pos,
                                    Set<Long> preArchitectureCells, int x, int y, int z, String id) {
        if (!CityStructures.covers(terrain, x, z))
            placeStructureBlock(terrain, chunk, pos, preArchitectureCells, x, y, z, id, false);
    }

    private void placeSign(Chunk chunk, BlockPos pos, BlockState placed, String text) {
        chunk.setBlockState(pos, placed, false);
        String[] lines = text.split("\\|");
        var messages = new net.minecraft.nbt.NbtList();
        for (int i = 0; i < 4; i++)
            messages.add(net.minecraft.nbt.NbtString.of("\"" + (i < lines.length ? lines[i] : "") + "\""));
        var front = new net.minecraft.nbt.NbtCompound();
        front.put("messages", messages);
        var nbt = new net.minecraft.nbt.NbtCompound();
        nbt.put("front_text", front);
        var sign = new net.minecraft.block.entity.SignBlockEntity(pos.toImmutable(), placed);
        sign.read(nbt, net.minecraft.registry.DynamicRegistryManager.EMPTY);
        chunk.setBlockEntity(sign);
    }

    private void placeCastleBlock(Chunk chunk, BlockPos.Mutable pos, int x, int y, int z, String id) {
        int sign = id.indexOf(CityStructures.SIGN);
        if (sign >= 0) {
            placeSign(chunk, pos.set(x, y, z), state(id.substring(0, sign)), id.substring(sign + CityStructures.SIGN.length()));
            return;
        }
        int loot = id.indexOf(CastleStructures.LOOT);
        BlockState placed = state(loot < 0 ? id : id.substring(0, loot));
        pos.set(x, y, z);
        chunk.setBlockState(pos, placed, false);
        if (loot < 0 || !placed.isOf(net.minecraft.block.Blocks.CHEST)) return;
        var chest = new net.minecraft.block.entity.ChestBlockEntity(pos.toImmutable(), placed);
        chest.setLootTable(net.minecraft.registry.RegistryKey.of(net.minecraft.registry.RegistryKeys.LOOT_TABLE,
                Identifier.of(id.substring(loot + CastleStructures.LOOT.length()))), pos.asLong());
        chunk.setBlockEntity(chest);
    }

    /** Pavimentação substitui o bloco superior do terreno para que ruas e calçadas fiquem niveladas. */
    private void placeStructureBlock(VerdenTerrain terrain, Chunk chunk, BlockPos.Mutable pos,
                                     Set<Long> preArchitectureCells, int x, int y, int z, String id, boolean allowWater) {
        if (CastleStructures.reserved(terrain, x, z)) return;
        if (id.indexOf(CastleStructures.LOOT) >= 0) {
            if (chunk.getBlockState(pos.set(x, y, z)).isAir()) placeCastleBlock(chunk, pos, x, y, z, id);
            return;
        }
        pos.set(x,y,z);
        BlockState existing=chunk.getBlockState(pos);
        // Só substitui uma via quando há registro exato de que esta célula foi
        // colocada por um gerador de estrada. Não usa heurística por material,
        // pois pedra, madeira e diorito também fazem parte da arquitetura.
        if (preArchitectureCells.remove(pos.asLong())) {
            chunk.setBlockState(pos,state(id),false);
            return;
        }
        // Folhas, flores, neve e plantas naturais não podem deixar buracos no piso de
        // castelos, casas e pátios. Blocos sólidos de terreno/arquitetura continuam protegidos.
        if(existing.isAir() || (existing.isReplaceable() && existing.getFluidState().isEmpty())
                || (allowWater && "minecraft:water".equals(id))) {
            chunk.setBlockState(pos, state(id), false);
            return;
        }
        if(isRoadSurface(id)&&y==terrain.surfaceY(x,z)&&existing.getFluidState().isEmpty())
            chunk.setBlockState(pos,state(id),false);
    }
    private static boolean isRoadSurface(String id) {
        return switch(id) {
            case "minecraft:dirt_path","minecraft:coarse_dirt","minecraft:gravel","minecraft:oak_planks","minecraft:cobblestone",
                 "minecraft:mossy_cobblestone","minecraft:mossy_stone_bricks","minecraft:stone_bricks",
                 "minecraft:polished_andesite","minecraft:polished_diorite","minecraft:smooth_quartz","minecraft:quartz_bricks",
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

    @Override
    public void generateFeatures(net.minecraft.world.StructureWorldAccess world, Chunk chunk,
                                 StructureAccessor structureAccessor) {
        super.generateFeatures(world, chunk, structureAccessor);
        CityFinishing.apply(world, chunk, this);
    }

    // --- v0.1: sem cavernas, sem entidades geradas, superfície já montada em populateNoise
    @Override public void carve(ChunkRegion chunkRegion, long seed, NoiseConfig noiseConfig, BiomeAccess biomeAccess, StructureAccessor structureAccessor, Chunk chunk, GenerationStep.Carver carverStep) { }
    @Override public void buildSurface(ChunkRegion region, StructureAccessor structures, NoiseConfig noiseConfig, Chunk chunk) { }
    @Override public void populateEntities(ChunkRegion region) { }

    /** Cidades e vilas são seguras: monstros só nascem sozinhos fora delas. */
    @Override
    public Pool<SpawnSettings.SpawnEntry> getEntitySpawnList(RegistryEntry<Biome> biome, StructureAccessor accessor,
                                                            SpawnGroup group, BlockPos pos) {
        // Nada vive em Karamarraw.
        if (io.github.lukvi.verdenworld.core.KaramarrawPolicy.onIsland(
                VerdenWorldMod.terrain().byId.get("karamarraw"), pos.getX(), pos.getZ()))
            return Pool.empty();
        if (group == SpawnGroup.MONSTER
                && SafeTownPolicy.inTown(VerdenWorldMod.terrain().locations, pos.getX(), pos.getZ()))
            return Pool.empty();
        return super.getEntitySpawnList(biome, accessor, group, pos);
    }
    @Override public int getWorldHeight() { return 384; }
    @Override public int getSeaLevel() { return VerdenTerrain.SEA; }
    @Override public int getMinimumY() { return VerdenTerrain.MIN_Y; }
}
