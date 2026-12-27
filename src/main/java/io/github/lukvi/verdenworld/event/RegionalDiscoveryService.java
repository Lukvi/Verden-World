package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/**
 * Descobertas de viagem em pontos já presentes na cartografia do mundo.
 * As recompensas são adaptações de gameplay; os nomes e posições vêm dos dados cartográficos.
 */
public final class RegionalDiscoveryService {
    private static final double DISCOVERY_RADIUS_SQUARED = 112.0 * 112.0;
    private static final String KEY_PREFIX = "regional_discovery:";

    private record Site(String id, String title, Item reward, int count, int explorationXp) { }

    // 50 pontos distribuídos pelo continente e pelos mares. Locais com posição GUIA-POS?
    // ou explicitamente pendente foram deixados de fora até confirmação cartográfica.
    private static final List<Site> SITES = List.of(
            new Site("jord", "Jord — centro político do Sul", Items.GOLD_NUGGET, 4, 30),
            new Site("nagdaar", "Nagdaar — muralhas do Oeste", Items.IRON_INGOT, 3, 30),
            new Site("flerin", "Flerin — zigurate do Leste", Items.BREAD, 4, 30),
            new Site("veroogh", "Veroogh — cidade do Norte", Items.SNOWBALL, 8, 30),
            new Site("montainezz", "Montainezz — cidade das montanhas", Items.PACKED_ICE, 4, 24),
            new Site("geerd", "Geerd — povoado do Norte", Items.HONEY_BOTTLE, 1, 18),
            new Site("hejury", "Hejury — povoado do Oeste", Items.COOKED_BEEF, 2, 18),
            new Site("okse", "Okse — porto do Sul", Items.COOKED_COD, 2, 20),
            new Site("suttbahr", "Suttbahr — travessia entre regiões", Items.LEATHER, 3, 18),
            new Site("verfaeg", "Verfaeg — povoado do Leste", Items.PUMPKIN_PIE, 2, 18),
            new Site("rodi", "Rodi — povoado dos canais", Items.LILY_PAD, 5, 20),
            new Site("hjam", "Hjam — povoado de Yettus", Items.CACTUS, 5, 18),
            new Site("juttok", "Juttok — povoado insular", Items.PRISMARINE_SHARD, 3, 22),
            new Site("cambehy", "Cambehy — reservas de Koold", Items.SWEET_BERRIES, 8, 20),
            new Site("torre_merlim", "Torre de Merlim", Items.AMETHYST_SHARD, 3, 24),
            new Site("muzaloth", "Muzaloth — fortaleza-torre", Items.OBSIDIAN, 2, 28),
            new Site("minas_yettus", "Minas de Yettus", Items.RAW_GOLD, 4, 24),
            new Site("maariz", "Maariz — porto pirata", Items.GOLD_INGOT, 1, 30),
            new Site("karamarraw", "Karamarraw — ilha amaldiçoada", Items.GHAST_TEAR, 1, 35),
            new Site("templo_casthiel", "Templo de Casthiel", Items.AMETHYST_SHARD, 5, 35),
            new Site("xasof", "Xasof — ilha dos duendes", Items.GLOW_BERRIES, 6, 24),
            new Site("barvyl", "Barvyl — ilha do Mar Venstre", Items.NAUTILUS_SHELL, 1, 22),
            new Site("aslogy", "Aslogy — ilha do Mar Venstre", Items.KELP, 12, 20),
            new Site("motry", "Motry — Ilha Presídio", Items.CHAIN, 4, 28),
            new Site("chronyth", "Arena Chronyth", Items.IRON_SWORD, 1, 28),
            new Site("ost_sirener", "Ost Sirener — cidade insular", Items.PRISMARINE_CRYSTALS, 4, 28),
            new Site("runes", "Runes — ilha do Mar Hojre", Items.RAW_IRON, 4, 20),
            new Site("belins", "Belins — ilha do Mar Hojre", Items.TURTLE_SCUTE, 2, 22),
            new Site("muros_terror", "Muros de Terror", Items.SHIELD, 1, 30),
            new Site("floresta_brottus", "Floresta Brottus", Items.SPRUCE_SAPLING, 6, 22),
            new Site("floresta_morke", "Floresta Morke", Items.DARK_OAK_SAPLING, 6, 22),
            new Site("floresta_gron", "Floresta Gron", Items.OAK_SAPLING, 6, 22),
            new Site("floresta_kartoffel", "Floresta Kartoffel", Items.BIRCH_SAPLING, 6, 22),
            new Site("floresta_verlaaf", "Floresta Verlaaf", Items.JUNGLE_SAPLING, 6, 22),
            new Site("pantano_kapenge", "Pântano de Kapenge", Items.SLIME_BALL, 4, 24),
            new Site("pantano_palusfor", "Pântano Palusfor", Items.FROGSPAWN, 3, 24),
            new Site("deserto_yettus", "Deserto Yettus", Items.DEAD_BUSH, 8, 22),
            new Site("koold", "Koold — terras geladas", Items.BLUE_ICE, 2, 28),
            new Site("lago_ged", "Lago Ged", Items.COD, 5, 18),
            new Site("lago_ois", "Lago Ois", Items.PUFFERFISH, 2, 20),
            new Site("intersecao_rios", "Interseção dos Rios", Items.HEART_OF_THE_SEA, 1, 35),
            new Site("campos_malditos", "Campos Malditos", Items.WITHER_ROSE, 1, 30),
            new Site("campos_sussurrantes", "Campos Sussurrantes", Items.POPPY, 8, 18),
            new Site("caverna_gelada", "Caverna Gelada", Items.PACKED_ICE, 6, 22),
            new Site("caverna_orme", "Caverna Órme", Items.RAW_IRON, 5, 22),
            new Site("caverna_fulys", "Caverna Fulys", Items.GLOW_INK_SAC, 3, 24),
            new Site("caverna_frajorn", "Caverna Frajorn", Items.DIAMOND, 1, 30),
            new Site("andens_spids", "Andens Spids", Items.SNOW_BLOCK, 8, 28),
            new Site("porto_jord", "Porto de Jord", Items.BARREL, 2, 22),
            new Site("hyjnottir", "Hyjnottir — povoado do Oeste", Items.COOKED_MUTTON, 2, 18)
    );


    private record Waypoint(String id, String anchorId, int dx, int dz, String title,
                            Item reward, int count, int explorationXp) { }

    // 100 marcos secundários de exploração. São adaptações de gameplay posicionadas
    // em torno de localidades cartográficas; não acrescentam cânone aos livros.
    private static final List<Waypoint> WAYPOINTS = List.of(
            new Waypoint("jord_acampamento_dos_cartografos", "jord", 320, 0, "Acampamento dos Cartógrafos — arredores de Jord", Items.PAPER, 1, 18),
            new Waypoint("jord_marco_da_estrada_sul", "jord", -320, 0, "Marco da Estrada Sul — arredores de Jord", Items.TORCH, 3, 22),
            new Waypoint("jord_posto_de_vigilia_das_muralhas", "jord", 0, -520, "Posto de Vigília das Muralhas — arredores de Jord", Items.IRON_INGOT, 3, 26),
            new Waypoint("jord_cisterna_antiga", "jord", 0, -320, "Cisterna Antiga — arredores de Jord", Items.WHEAT, 2, 30),
            new Waypoint("jord_horta_abandonada", "jord", 450, 450, "Horta Abandonada — arredores de Jord", Items.APPLE, 2, 18),
            new Waypoint("jord_pedreira_dos_artesaos", "jord", -450, 450, "Pedreira dos Artesãos — arredores de Jord", Items.HONEY_BOTTLE, 4, 22),
            new Waypoint("jord_santuario_da_estrada", "jord", 450, -450, "Santuário da Estrada — arredores de Jord", Items.LEATHER, 1, 26),
            new Waypoint("jord_ponte_dos_carreiros", "jord", -450, -450, "Ponte dos Carreiros — arredores de Jord", Items.STRING, 3, 30),
            new Waypoint("jord_mirante_do_sul", "jord", 640, 160, "Mirante do Sul — arredores de Jord", Items.COOKED_COD, 3, 18),
            new Waypoint("jord_entreposto_de_carga", "jord", -640, -160, "Entreposto de Carga — arredores de Jord", Items.AMETHYST_SHARD, 2, 22),
            new Waypoint("nagdaar_posto_dos_batedores", "nagdaar", 320, 0, "Posto dos Batedores — arredores de Nagdaar", Items.WHEAT, 1, 18),
            new Waypoint("nagdaar_ruinas_da_guarnicao", "nagdaar", -320, 0, "Ruínas da Guarnição — arredores de Nagdaar", Items.APPLE, 3, 22),
            new Waypoint("nagdaar_forja_esquecida", "nagdaar", 0, 320, "Forja Esquecida — arredores de Nagdaar", Items.HONEY_BOTTLE, 3, 26),
            new Waypoint("nagdaar_trilha_dos_corvos", "nagdaar", 0, -320, "Trilha dos Corvos — arredores de Nagdaar", Items.LEATHER, 2, 30),
            new Waypoint("nagdaar_acampamento_dos_lenhadores", "nagdaar", 450, 450, "Acampamento dos Lenhadores — arredores de Nagdaar", Items.STRING, 2, 18),
            new Waypoint("nagdaar_altar_de_pedra", "nagdaar", -450, 450, "Altar de Pedra — arredores de Nagdaar", Items.COOKED_COD, 4, 22),
            new Waypoint("nagdaar_torre_de_sinalizacao", "nagdaar", 450, -450, "Torre de Sinalização — arredores de Nagdaar", Items.AMETHYST_SHARD, 1, 26),
            new Waypoint("nagdaar_abrigo_do_vigia", "nagdaar", -450, -450, "Abrigo do Vigia — arredores de Nagdaar", Items.SNOWBALL, 3, 30),
            new Waypoint("nagdaar_mina_superficial", "nagdaar", 640, 160, "Mina Superficial — arredores de Nagdaar", Items.SPRUCE_SAPLING, 3, 18),
            new Waypoint("nagdaar_passagem_da_fronteira", "nagdaar", -640, -160, "Passagem da Fronteira — arredores de Nagdaar", Items.GOLD_NUGGET, 2, 22),
            new Waypoint("flerin_pomar_da_colina", "flerin", 320, 0, "Pomar da Colina — arredores de Flerin", Items.LEATHER, 1, 18),
            new Waypoint("flerin_cabana_do_apicultor", "flerin", -320, 0, "Cabana do Apicultor — arredores de Flerin", Items.STRING, 3, 22),
            new Waypoint("flerin_moinho_dos_campos", "flerin", 0, 320, "Moinho dos Campos — arredores de Flerin", Items.COOKED_COD, 3, 26),
            new Waypoint("flerin_ponte_de_arenito", "flerin", 0, -320, "Ponte de Arenito — arredores de Flerin", Items.AMETHYST_SHARD, 2, 30),
            new Waypoint("flerin_acampamento_dos_viajantes", "flerin", 450, 450, "Acampamento dos Viajantes — arredores de Flerin", Items.SNOWBALL, 2, 18),
            new Waypoint("flerin_jardim_de_ervas", "flerin", -450, 450, "Jardim de Ervas — arredores de Flerin", Items.SPRUCE_SAPLING, 4, 22),
            new Waypoint("flerin_pedra_dos_encontros", "flerin", 450, -450, "Pedra dos Encontros — arredores de Flerin", Items.GOLD_NUGGET, 1, 26),
            new Waypoint("flerin_deposito_de_carrocas", "flerin", -450, -450, "Depósito de Carroças — arredores de Flerin", Items.OBSIDIAN, 3, 30),
            new Waypoint("flerin_observatorio_rural", "flerin", 640, 160, "Observatório Rural — arredores de Flerin", Items.BONE, 3, 18),
            new Waypoint("flerin_fonte_da_trilha", "flerin", -640, -160, "Fonte da Trilha — arredores de Flerin", Items.CAMPFIRE, 2, 22),
            new Waypoint("veroogh_mirante_de_marmore", "veroogh", 320, 0, "Mirante de Mármore — arredores de Veroogh", Items.AMETHYST_SHARD, 1, 18),
            new Waypoint("veroogh_jardim_das_colunas", "veroogh", -320, 0, "Jardim das Colunas — arredores de Veroogh", Items.SNOWBALL, 3, 22),
            new Waypoint("veroogh_arquivo_dos_mensageiros", "veroogh", 0, 320, "Arquivo dos Mensageiros — arredores de Veroogh", Items.SPRUCE_SAPLING, 3, 26),
            new Waypoint("veroogh_fonte_dos_viajantes", "veroogh", 0, -320, "Fonte dos Viajantes — arredores de Veroogh", Items.GOLD_NUGGET, 2, 30),
            new Waypoint("veroogh_pavilhao_dos_artesaos", "veroogh", 450, 450, "Pavilhão dos Artesãos — arredores de Veroogh", Items.OBSIDIAN, 2, 18),
            new Waypoint("veroogh_escadaria_antiga", "veroogh", -450, 450, "Escadaria Antiga — arredores de Veroogh", Items.BONE, 4, 22),
            new Waypoint("veroogh_posto_dos_guardas", "veroogh", 450, -450, "Posto dos Guardas — arredores de Veroogh", Items.CAMPFIRE, 1, 26),
            new Waypoint("veroogh_jardim_de_lanternas", "veroogh", -450, -450, "Jardim de Lanternas — arredores de Veroogh", Items.MAP, 3, 30),
            new Waypoint("veroogh_trilha_das_neves", "veroogh", 640, 160, "Trilha das Neves — arredores de Veroogh", Items.LANTERN, 3, 18),
            new Waypoint("veroogh_refugio_dos_escribas", "veroogh", -640, -160, "Refúgio dos Escribas — arredores de Veroogh", Items.BLUE_ICE, 2, 22),
            new Waypoint("montainezz_abrigo_dos_alpinistas", "montainezz", 320, 0, "Abrigo dos Alpinistas — arredores de Montainezz", Items.GOLD_NUGGET, 1, 18),
            new Waypoint("montainezz_ponte_de_gelo", "montainezz", -320, 0, "Ponte de Gelo — arredores de Montainezz", Items.OBSIDIAN, 3, 22),
            new Waypoint("montainezz_mirante_das_nuvens", "montainezz", 0, 320, "Mirante das Nuvens — arredores de Montainezz", Items.BONE, 3, 26),
            new Waypoint("montainezz_capela_da_montanha", "montainezz", 0, -320, "Capela da Montanha — arredores de Montainezz", Items.CAMPFIRE, 2, 30),
            new Waypoint("montainezz_cabana_dos_pastores", "montainezz", 450, 450, "Cabana dos Pastores — arredores de Montainezz", Items.MAP, 2, 18),
            new Waypoint("montainezz_mina_de_cristal", "montainezz", -450, 450, "Mina de Cristal — arredores de Montainezz", Items.LANTERN, 4, 22),
            new Waypoint("montainezz_trilha_dos_pinheiros", "montainezz", 450, -450, "Trilha dos Pinheiros — arredores de Montainezz", Items.BLUE_ICE, 1, 26),
            new Waypoint("montainezz_posto_de_sinal", "montainezz", -450, -450, "Posto de Sinal — arredores de Montainezz", Items.IRON_PICKAXE, 3, 30),
            new Waypoint("montainezz_caverna_de_abrigo", "montainezz", 640, 160, "Caverna de Abrigo — arredores de Montainezz", Items.CACTUS, 3, 18),
            new Waypoint("montainezz_jardim_de_inverno", "montainezz", -640, -160, "Jardim de Inverno — arredores de Montainezz", Items.RABBIT_STEW, 2, 22),
            new Waypoint("maariz_cais_das_redes", "maariz", 320, 0, "Cais das Redes — arredores de Maariz", Items.CAMPFIRE, 1, 18),
            new Waypoint("maariz_acampamento_dos_navegantes", "maariz", -320, 0, "Acampamento dos Navegantes — arredores de Maariz", Items.MAP, 3, 22),
            new Waypoint("maariz_farol_das_correntes", "maariz", 0, 320, "Farol das Correntes — arredores de Maariz", Items.LANTERN, 3, 26),
            new Waypoint("maariz_armazem_salino", "maariz", 0, -320, "Armazém Salino — arredores de Maariz", Items.BLUE_ICE, 2, 30),
            new Waypoint("maariz_enseada_dos_desterrados", "maariz", 450, 450, "Enseada dos Desterrados — arredores de Maariz", Items.IRON_PICKAXE, 2, 18),
            new Waypoint("maariz_naufragio_raso", "maariz", -450, 450, "Naufrágio Raso — arredores de Maariz", Items.CACTUS, 4, 22),
            new Waypoint("maariz_gruta_das_mares", "maariz", 450, -450, "Gruta das Marés — arredores de Maariz", Items.RABBIT_STEW, 1, 26),
            new Waypoint("maariz_mirante_dos_navegantes", "maariz", -450, -450, "Mirante dos Navegantes — arredores de Maariz", Items.CUT_SANDSTONE, 3, 30),
            new Waypoint("maariz_posto_de_pesca", "maariz", 640, 160, "Posto de Pesca — arredores de Maariz", Items.BARREL, 3, 18),
            new Waypoint("maariz_santuario_costeiro", "maariz", -640, -160, "Santuário Costeiro — arredores de Maariz", Items.GLASS_BOTTLE, 2, 22),
            new Waypoint("karamarraw_circulo_de_pedras", "karamarraw", 320, 0, "Círculo de Pedras — arredores de Karamarraw", Items.BLUE_ICE, 1, 18),
            new Waypoint("karamarraw_acampamento_abandonado", "karamarraw", -320, 0, "Acampamento Abandonado — arredores de Karamarraw", Items.IRON_PICKAXE, 3, 22),
            new Waypoint("karamarraw_arvore_torcida", "karamarraw", 0, 320, "Árvore Torcida — arredores de Karamarraw", Items.CACTUS, 3, 26),
            new Waypoint("karamarraw_fenda_sombria", "karamarraw", 0, -320, "Fenda Sombria — arredores de Karamarraw", Items.RABBIT_STEW, 2, 30),
            new Waypoint("karamarraw_altar_deteriorado", "karamarraw", 450, 450, "Altar Deteriorado — arredores de Karamarraw", Items.CUT_SANDSTONE, 2, 18),
            new Waypoint("karamarraw_trilha_das_cinzas", "karamarraw", -450, 450, "Trilha das Cinzas — arredores de Karamarraw", Items.BARREL, 4, 22),
            new Waypoint("karamarraw_cripta_sem_nome", "karamarraw", 450, -450, "Cripta sem Nome — arredores de Karamarraw", Items.GLASS_BOTTLE, 1, 26),
            new Waypoint("karamarraw_poco_esquecido", "karamarraw", -450, -450, "Poço Esquecido — arredores de Karamarraw", Items.MAGMA_BLOCK, 3, 30),
            new Waypoint("karamarraw_vigia_das_brumas", "karamarraw", 640, 160, "Vigia das Brumas — arredores de Karamarraw", Items.GUNPOWDER, 3, 18),
            new Waypoint("karamarraw_monolito_quebrado", "karamarraw", -640, -160, "Monólito Quebrado — arredores de Karamarraw", Items.DEAD_BUSH, 2, 22),
            new Waypoint("torre_merlim_circulo_de_estudo", "torre_merlim", 320, 0, "Círculo de Estudo — arredores de Torre de Merlim", Items.RABBIT_STEW, 1, 18),
            new Waypoint("torre_merlim_observatorio_arcano", "torre_merlim", -320, 0, "Observatório Arcano — arredores de Torre de Merlim", Items.CUT_SANDSTONE, 3, 22),
            new Waypoint("torre_merlim_arquivo_dos_aprendizes", "torre_merlim", 0, 320, "Arquivo dos Aprendizes — arredores de Torre de Merlim", Items.BARREL, 3, 26),
            new Waypoint("torre_merlim_jardim_de_fungos", "torre_merlim", 0, -320, "Jardim de Fungos — arredores de Torre de Merlim", Items.GLASS_BOTTLE, 2, 30),
            new Waypoint("torre_merlim_sala_dos_mapas", "torre_merlim", 450, 450, "Sala dos Mapas — arredores de Torre de Merlim", Items.MAGMA_BLOCK, 2, 18),
            new Waypoint("torre_merlim_pedra_de_foco", "torre_merlim", -450, 450, "Pedra de Foco — arredores de Torre de Merlim", Items.GUNPOWDER, 4, 22),
            new Waypoint("torre_merlim_refugio_do_copista", "torre_merlim", 450, -450, "Refúgio do Copista — arredores de Torre de Merlim", Items.DEAD_BUSH, 1, 26),
            new Waypoint("torre_merlim_escada_oculta", "torre_merlim", -450, -450, "Escada Oculta — arredores de Torre de Merlim", Items.PRISMARINE_SHARD, 3, 30),
            new Waypoint("torre_merlim_fonte_de_cristal", "torre_merlim", 640, 160, "Fonte de Cristal — arredores de Torre de Merlim", Items.COOKED_MUTTON, 3, 18),
            new Waypoint("torre_merlim_mirante_das_estrelas", "torre_merlim", -640, -160, "Mirante das Estrelas — arredores de Torre de Merlim", Items.PAPER, 2, 22),
            new Waypoint("koold_posto_dos_trapistas", "koold", 320, 0, "Posto dos Trapistas — arredores de Koold", Items.GLASS_BOTTLE, 1, 18),
            new Waypoint("koold_abrigo_da_geada", "koold", -320, 0, "Abrigo da Geada — arredores de Koold", Items.MAGMA_BLOCK, 3, 22),
            new Waypoint("koold_ponte_dos_glaciares", "koold", 0, 320, "Ponte dos Glaciares — arredores de Koold", Items.GUNPOWDER, 3, 26),
            new Waypoint("koold_caverna_dos_cristais", "koold", 0, -320, "Caverna dos Cristais — arredores de Koold", Items.DEAD_BUSH, 2, 30),
            new Waypoint("koold_marco_da_tundra", "koold", 450, 450, "Marco da Tundra — arredores de Koold", Items.PRISMARINE_SHARD, 2, 18),
            new Waypoint("koold_cabana_dos_cacadores", "koold", -450, 450, "Cabana dos Caçadores — arredores de Koold", Items.COOKED_MUTTON, 4, 22),
            new Waypoint("koold_bosque_de_coniferas", "koold", 450, -450, "Bosque de Coníferas — arredores de Koold", Items.PAPER, 1, 26),
            new Waypoint("koold_acampamento_de_expedicao", "koold", -450, -450, "Acampamento de Expedição — arredores de Koold", Items.TORCH, 3, 30),
            new Waypoint("koold_posto_de_observacao", "koold", 640, 160, "Posto de Observação — arredores de Koold", Items.IRON_INGOT, 3, 18),
            new Waypoint("koold_mina_de_gelo", "koold", -640, -160, "Mina de Gelo — arredores de Koold", Items.WHEAT, 2, 22),
            new Waypoint("deserto_yettus_oasis_dos_viajantes", "deserto_yettus", 320, 0, "Oásis dos Viajantes — arredores de Yettus", Items.DEAD_BUSH, 1, 18),
            new Waypoint("deserto_yettus_acampamento_das_dunas", "deserto_yettus", -320, 0, "Acampamento das Dunas — arredores de Yettus", Items.PRISMARINE_SHARD, 3, 22),
            new Waypoint("deserto_yettus_ruinas_de_arenito", "deserto_yettus", 0, 320, "Ruínas de Arenito — arredores de Yettus", Items.COOKED_MUTTON, 3, 26),
            new Waypoint("deserto_yettus_posto_dos_caravaneiros", "deserto_yettus", 0, -320, "Posto dos Caravaneiros — arredores de Yettus", Items.PAPER, 2, 30),
            new Waypoint("deserto_yettus_fonte_soterrada", "deserto_yettus", 450, 450, "Fonte Soterrada — arredores de Yettus", Items.TORCH, 2, 18),
            new Waypoint("deserto_yettus_trilha_das_pedras_quentes", "deserto_yettus", -450, 450, "Trilha das Pedras Quentes — arredores de Yettus", Items.IRON_INGOT, 4, 22),
            new Waypoint("deserto_yettus_abrigo_dos_mercadores", "deserto_yettus", 450, -450, "Abrigo dos Mercadores — arredores de Yettus", Items.WHEAT, 1, 26),
            new Waypoint("deserto_yettus_mirante_das_tempestades", "deserto_yettus", -450, -450, "Mirante das Tempestades — arredores de Yettus", Items.APPLE, 3, 30),
            new Waypoint("deserto_yettus_jardim_resistente", "deserto_yettus", 640, 160, "Jardim Resistente — arredores de Yettus", Items.HONEY_BOTTLE, 3, 18),
            new Waypoint("deserto_yettus_marco_do_extremo_leste", "deserto_yettus", -640, -160, "Marco do Extremo Leste — arredores de Yettus", Items.LEATHER, 2, 22)
    );

    private RegionalDiscoveryService() { }

    public static void discoverNearby(ServerWorld world, ServerPlayerEntity player) {
        if (player == null || player.isCreative() || player.isSpectator() || !player.isAlive()
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        PlayerProgressState progress = PlayerProgressState.get(world);
        for (Site site : SITES) {
            Location location = VerdenWorldMod.terrain().byId.get(site.id());
            if (location == null || player.squaredDistanceTo(location.x, player.getY(), location.z)
                    > DISCOVERY_RADIUS_SQUARED) continue;
            String key = KEY_PREFIX + site.id();
            if (!progress.completeRequest(player.getUuid(), key)) continue;

            ItemStack reward = new ItemStack(site.reward(), site.count());
            if (!player.giveItemStack(reward)) player.dropItem(reward, false);
            PlayerSkillEvents.award(world, player,
                    io.github.lukvi.verdenworld.core.PlayerProgress.Skill.EXPLORATION,
                    site.explorationXp());
            player.sendMessage(Text.literal("Novo lugar descoberto: " + site.title()
                    + " · recompensa recebida").formatted(Formatting.GOLD), false);
        }
        for (Waypoint waypoint : WAYPOINTS) {
            Location anchor = VerdenWorldMod.terrain().byId.get(waypoint.anchorId());
            if (anchor == null) continue;
            int x = anchor.x + waypoint.dx();
            int z = anchor.z + waypoint.dz();
            if (player.squaredDistanceTo(x, player.getY(), z) > DISCOVERY_RADIUS_SQUARED) continue;
            if (!progress.completeRequest(player.getUuid(), KEY_PREFIX + waypoint.id())) continue;
            ItemStack reward = new ItemStack(waypoint.reward(), waypoint.count());
            if (!player.giveItemStack(reward)) player.dropItem(reward, false);
            PlayerSkillEvents.award(world, player,
                    io.github.lukvi.verdenworld.core.PlayerProgress.Skill.EXPLORATION,
                    waypoint.explorationXp());
            player.sendMessage(Text.literal("Novo marco descoberto: " + waypoint.title()
                    + " · recompensa recebida").formatted(Formatting.GOLD), false);
        }
    }

    public static int siteCount() { return SITES.size() + WAYPOINTS.size(); }
    public static int additionalWaypointCount() { return WAYPOINTS.size(); }
}
