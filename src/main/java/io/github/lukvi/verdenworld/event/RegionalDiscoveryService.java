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
    }

    public static int siteCount() { return SITES.size(); }
}
