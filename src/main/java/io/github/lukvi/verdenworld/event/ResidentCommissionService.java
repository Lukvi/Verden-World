package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.PlayerProgress;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.player.ResidentCommissionState;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;

import java.util.List;

/** Cem encomendas de troca para os habitantes de Verden. Valores são adaptação de gameplay. */
public final class ResidentCommissionService {
    private record Offer(String residentId, String id, String description,
                         Item input, int inputCount, Item reward, int rewardCount,
                         PlayerProgress.Skill skill, int experience) { }

    private static Offer offer(String residentId, String id, String description,
                               Item input, int inputCount, Item reward, int rewardCount,
                               PlayerProgress.Skill skill, int experience) {
        return new Offer(residentId, id, description, input, inputCount, reward,
                rewardCount, skill, experience);
    }

    private static final List<Offer> OFFERS = List.of(
            offer("amalia", "padaria_trigo", "Trigo para a fornada", Items.WHEAT, 12, VerdenWorldMod.HONEY_OAT_BREAD, 2, PlayerProgress.Skill.COOKING, 8),
            offer("amalia", "padaria_cacau", "Cacau selecionado", Items.COCOA_BEANS, 8, VerdenWorldMod.OAT_COOKIES, 3, PlayerProgress.Skill.COOKING, 7),
            offer("amalia", "padaria_acucar", "Açúcar para confeitaria", Items.SUGAR, 8, VerdenWorldMod.WILD_BERRY_TART, 2, PlayerProgress.Skill.COOKING, 7),
            offer("amalia", "padaria_ovos", "Ovos frescos", Items.EGG, 6, VerdenWorldMod.CHEESE_TOAST, 2, PlayerProgress.Skill.COOKING, 7),
            offer("amalia", "padaria_mel", "Mel de abelha", Items.HONEY_BOTTLE, 2, VerdenWorldMod.APPLE_PRESERVES, 2, PlayerProgress.Skill.COOKING, 8),
            offer("amalia", "padaria_amoras", "Amoras silvestres", Items.SWEET_BERRIES, 12, VerdenWorldMod.BERRY_JUICE, 3, PlayerProgress.Skill.FORAGING, 6),
            offer("amalia", "padaria_brilhantes", "Bagas luminosas", Items.GLOW_BERRIES, 8, VerdenWorldMod.DRIED_BERRIES, 3, PlayerProgress.Skill.FORAGING, 6),
            offer("amalia", "padaria_macas", "Maçãs de pomar", Items.APPLE, 8, VerdenWorldMod.FARMER_STEW, 2, PlayerProgress.Skill.COOKING, 7),
            offer("amalia", "padaria_abobora", "Abóboras maduras", Items.PUMPKIN, 2, VerdenWorldMod.PUMPKIN_SOUP, 2, PlayerProgress.Skill.COOKING, 8),
            offer("amalia", "padaria_pao", "Pães para a despensa", Items.BREAD, 8, VerdenWorldMod.FIELD_RATIONS, 2, PlayerProgress.Skill.COOKING, 6),
            offer("amalia", "peixaria_bacalhau", "Bacalhau fresco", Items.COD, 8, VerdenWorldMod.HERB_ROASTED_FISH, 2, PlayerProgress.Skill.FISHING, 8),
            offer("amalia", "peixaria_salmao", "Salmão do rio", Items.SALMON, 6, VerdenWorldMod.SMOKED_TROUT, 2, PlayerProgress.Skill.FISHING, 8),
            offer("amalia", "peixaria_tropical", "Peixes tropicais", Items.TROPICAL_FISH, 4, VerdenWorldMod.FISH_CHOWDER, 2, PlayerProgress.Skill.FISHING, 7),
            offer("amalia", "peixaria_baiacu", "Baiacu para estudo", Items.PUFFERFISH, 2, VerdenWorldMod.HERB_TEA, 2, PlayerProgress.Skill.FISHING, 7),
            offer("amalia", "peixaria_tinta", "Tinta de lula", Items.INK_SAC, 4, VerdenWorldMod.BLANK_PARCHMENT, 2, PlayerProgress.Skill.FORAGING, 6),
            offer("amalia", "peixaria_tinta_luminosa", "Tinta luminosa", Items.GLOW_INK_SAC, 2, VerdenWorldMod.LAMP_OIL, 2, PlayerProgress.Skill.FORAGING, 7),
            offer("amalia", "peixaria_concha", "Concha de náutilo", Items.NAUTILUS_SHELL, 1, VerdenWorldMod.BAIT_BOX, 1, PlayerProgress.Skill.FISHING, 9),
            offer("amalia", "peixaria_prismarinho", "Fragmentos prismarinhos", Items.PRISMARINE_SHARD, 8, VerdenWorldMod.FISHING_BAIT, 4, PlayerProgress.Skill.FISHING, 7),
            offer("amalia", "peixaria_alga", "Algas frescas", Items.KELP, 16, VerdenWorldMod.TRAVELERS_TEA, 2, PlayerProgress.Skill.FISHING, 5),
            offer("amalia", "peixaria_alga_seca", "Algas secas", Items.DRIED_KELP, 12, VerdenWorldMod.CHARCOAL_POUCH, 2, PlayerProgress.Skill.FISHING, 5),
            offer("amalia", "ervas_dente_leao", "Flores de dente-de-leão", Items.DANDELION, 8, VerdenWorldMod.HERBAL_BUNDLE, 2, PlayerProgress.Skill.FORAGING, 6),
            offer("amalia", "ervas_papoila", "Papoilas para infusão", Items.POPPY, 8, VerdenWorldMod.HERB_TEA, 2, PlayerProgress.Skill.FORAGING, 6),
            offer("amalia", "ervas_cogumelo_castanho", "Cogumelos castanhos", Items.BROWN_MUSHROOM, 8, VerdenWorldMod.MUSHROOM_STEW, 2, PlayerProgress.Skill.FORAGING, 6),
            offer("amalia", "ervas_cogumelo_vermelho", "Cogumelos vermelhos", Items.RED_MUSHROOM, 8, VerdenWorldMod.MUSHROOM_STEW, 2, PlayerProgress.Skill.FORAGING, 6),
            offer("amalia", "ervas_garrafas", "Frascos de vidro", Items.GLASS_BOTTLE, 4, VerdenWorldMod.HERBAL_COMPRESS, 2, PlayerProgress.Skill.CRAFTING, 6),
            offer("amalia", "ervas_argila", "Argila para cataplasmas", Items.CLAY_BALL, 8, VerdenWorldMod.HEALING_BALM, 1, PlayerProgress.Skill.CRAFTING, 7),
            offer("amalia", "ervas_tijolos", "Tijolos para o fogareiro", Items.BRICK, 8, VerdenWorldMod.LAMP_OIL, 2, PlayerProgress.Skill.CRAFTING, 5),
            offer("amalia", "ervas_botoes", "Botões de pedra", Items.STONE_BUTTON, 4, VerdenWorldMod.LEATHER_POUCH, 1, PlayerProgress.Skill.CRAFTING, 5),
            offer("amalia", "ervas_botoes_ferro", "Pepitas de ferro", Items.IRON_NUGGET, 16, VerdenWorldMod.CHARCOAL_POUCH, 2, PlayerProgress.Skill.CRAFTING, 5),
            offer("amalia", "ervas_correntes", "Correntes de ferro", Items.CHAIN, 2, VerdenWorldMod.FIELD_REPAIR_KIT, 1, PlayerProgress.Skill.CRAFTING, 7),
            offer("tomas", "colheita_cenouras", "Cenouras da horta", Items.CARROT, 16, VerdenWorldMod.HONEYED_CARROTS, 2, PlayerProgress.Skill.FARMING, 7),
            offer("tomas", "colheita_batatas", "Batatas da plantação", Items.POTATO, 16, VerdenWorldMod.ROASTED_ROOTS, 2, PlayerProgress.Skill.FARMING, 7),
            offer("tomas", "colheita_beterrabas", "Beterrabas maduras", Items.BEETROOT, 16, VerdenWorldMod.ROOT_VEGETABLE_PIE, 2, PlayerProgress.Skill.FARMING, 7),
            offer("tomas", "colheita_fatias_melao", "Fatias de melão", Items.MELON_SLICE, 24, VerdenWorldMod.BERRY_PORRIDGE, 2, PlayerProgress.Skill.FARMING, 6),
            offer("tomas", "colheita_meloes", "Melões inteiros", Items.MELON, 4, VerdenWorldMod.FIELD_RATIONS, 2, PlayerProgress.Skill.FARMING, 6),
            offer("tomas", "colheita_sementes_abobora", "Sementes de abóbora", Items.PUMPKIN_SEEDS, 16, VerdenWorldMod.TRAIL_MARKER, 2, PlayerProgress.Skill.FARMING, 5),
            offer("tomas", "colheita_sementes_trigo", "Sementes de trigo", Items.WHEAT_SEEDS, 24, VerdenWorldMod.FISHING_BAIT, 3, PlayerProgress.Skill.FARMING, 5),
            offer("tomas", "colheita_sementes_beterraba", "Sementes de beterraba", Items.BEETROOT_SEEDS, 16, VerdenWorldMod.HERBAL_BUNDLE, 2, PlayerProgress.Skill.FARMING, 5),
            offer("tomas", "colheita_farelo", "Farinha de ossos", Items.BONE_MEAL, 16, VerdenWorldMod.CAMPFIRE_KIT, 1, PlayerProgress.Skill.FARMING, 6),
            offer("tomas", "colheita_fardos", "Fardos de feno", Items.HAY_BLOCK, 2, VerdenWorldMod.TRAVELER_ROPE, 2, PlayerProgress.Skill.FARMING, 7),
            offer("tomas", "rebanho_couro", "Couro curtido", Items.LEATHER, 6, VerdenWorldMod.LEATHER_POUCH, 2, PlayerProgress.Skill.ANIMAL_CARE, 8),
            offer("tomas", "rebanho_la_branca", "Lã branca", Items.WHITE_WOOL, 12, VerdenWorldMod.ROUGH_CLOTH, 3, PlayerProgress.Skill.ANIMAL_CARE, 6),
            offer("tomas", "rebanho_la_marrom", "Lã marrom", Items.BROWN_WOOL, 12, VerdenWorldMod.ROUGH_CLOTH, 3, PlayerProgress.Skill.ANIMAL_CARE, 6),
            offer("tomas", "rebanho_la_preta", "Lã preta", Items.BLACK_WOOL, 12, VerdenWorldMod.ROUGH_CLOTH, 3, PlayerProgress.Skill.ANIMAL_CARE, 6),
            offer("tomas", "rebanho_penas", "Penas de aves", Items.FEATHER, 16, VerdenWorldMod.BLANK_PARCHMENT, 3, PlayerProgress.Skill.ANIMAL_CARE, 6),
            offer("tomas", "rebanho_carne_bovina", "Carne bovina crua", Items.BEEF, 8, VerdenWorldMod.FARMER_STEW, 2, PlayerProgress.Skill.ANIMAL_CARE, 7),
            offer("tomas", "rebanho_carne_suina", "Carne suína crua", Items.PORKCHOP, 8, VerdenWorldMod.FIELD_RATIONS, 2, PlayerProgress.Skill.ANIMAL_CARE, 7),
            offer("tomas", "rebanho_frango", "Frango cru", Items.CHICKEN, 8, VerdenWorldMod.HONEY_OAT_BREAD, 2, PlayerProgress.Skill.ANIMAL_CARE, 7),
            offer("tomas", "rebanho_carne_ovina", "Carne ovina crua", Items.MUTTON, 8, VerdenWorldMod.ROASTED_ROOTS, 2, PlayerProgress.Skill.ANIMAL_CARE, 7),
            offer("tomas", "rebanho_couro_coelho", "Pele de coelho", Items.RABBIT_HIDE, 4, VerdenWorldMod.HUNTER_KNIFE, 1, PlayerProgress.Skill.ANIMAL_CARE, 8),
            offer("tomas", "cacada_fios", "Fios resistentes", Items.STRING, 12, VerdenWorldMod.TRAVELER_ROPE, 2, PlayerProgress.Skill.FORAGING, 6),
            offer("tomas", "cacada_ossos", "Ossos de caça", Items.BONE, 12, VerdenWorldMod.HERBAL_COMPRESS, 1, PlayerProgress.Skill.ANIMAL_CARE, 6),
            offer("tomas", "cacada_polvora", "Pólvora recolhida", Items.GUNPOWDER, 8, VerdenWorldMod.CAMPFIRE_KIT, 2, PlayerProgress.Skill.EXPLORATION, 7),
            offer("tomas", "cacada_olho_aranha", "Olhos de aranha", Items.SPIDER_EYE, 4, VerdenWorldMod.HEALING_BALM, 1, PlayerProgress.Skill.EXPLORATION, 7),
            offer("tomas", "cacada_carne_apodrecida", "Carne de criaturas", Items.ROTTEN_FLESH, 16, VerdenWorldMod.CHARCOAL_POUCH, 2, PlayerProgress.Skill.EXPLORATION, 5),
            offer("tomas", "cacada_flechas", "Flechas recuperadas", Items.ARROW, 16, VerdenWorldMod.FIELD_RATIONS, 2, PlayerProgress.Skill.EXPLORATION, 6),
            offer("tomas", "cacada_pe_de_coelho", "Pés de coelho", Items.RABBIT_FOOT, 2, VerdenWorldMod.MAP_CASE, 1, PlayerProgress.Skill.ANIMAL_CARE, 8),
            offer("tomas", "cacada_escamas", "Escamas de tartaruga", Items.TURTLE_SCUTE, 2, VerdenWorldMod.LEATHER_POUCH, 2, PlayerProgress.Skill.ANIMAL_CARE, 8),
            offer("tomas", "cacada_bolas_limo", "Bolas de slime", Items.SLIME_BALL, 8, VerdenWorldMod.TRAVELER_ROPE, 2, PlayerProgress.Skill.EXPLORATION, 7),
            offer("tomas", "cacada_perola", "Pérola do End", Items.ENDER_PEARL, 1, VerdenWorldMod.TRAIL_MARKER, 4, PlayerProgress.Skill.EXPLORATION, 10),
            offer("ivo", "carpintaria_carvalho", "Toros de carvalho", Items.OAK_LOG, 16, VerdenWorldMod.CAMPFIRE_KIT, 2, PlayerProgress.Skill.WOODCUTTING, 7),
            offer("ivo", "carpintaria_abeto", "Toros de pinheiro", Items.SPRUCE_LOG, 16, VerdenWorldMod.TRAVELER_ROPE, 2, PlayerProgress.Skill.WOODCUTTING, 7),
            offer("ivo", "carpintaria_betula", "Toros de bétula", Items.BIRCH_LOG, 16, VerdenWorldMod.TRAIL_MARKER, 4, PlayerProgress.Skill.WOODCUTTING, 7),
            offer("ivo", "carpintaria_selva", "Toros da selva", Items.JUNGLE_LOG, 12, VerdenWorldMod.MAP_CASE, 1, PlayerProgress.Skill.WOODCUTTING, 7),
            offer("ivo", "carpintaria_acacia", "Toros de acácia", Items.ACACIA_LOG, 12, VerdenWorldMod.CHARCOAL_POUCH, 3, PlayerProgress.Skill.WOODCUTTING, 7),
            offer("ivo", "carpintaria_carvalho_escuro", "Toros de carvalho escuro", Items.DARK_OAK_LOG, 12, VerdenWorldMod.REPAIR_KIT, 1, PlayerProgress.Skill.WOODCUTTING, 7),
            offer("ivo", "carpintaria_mangue", "Toros de mangue", Items.MANGROVE_LOG, 12, VerdenWorldMod.FIELD_REPAIR_KIT, 1, PlayerProgress.Skill.WOODCUTTING, 8),
            offer("ivo", "carpintaria_cerejeira", "Toros de cerejeira", Items.CHERRY_LOG, 12, VerdenWorldMod.LEATHER_POUCH, 2, PlayerProgress.Skill.WOODCUTTING, 7),
            offer("ivo", "carpintaria_bambu", "Bambu", Items.BAMBOO, 32, VerdenWorldMod.FISHING_BAIT, 4, PlayerProgress.Skill.WOODCUTTING, 5),
            offer("ivo", "carpintaria_bloco_bambu", "Blocos de bambu", Items.BAMBOO_BLOCK, 8, VerdenWorldMod.WOODCUTTER_AXE, 1, PlayerProgress.Skill.WOODCUTTING, 8),
            offer("ivo", "pedreira_cascalho", "Pedra de pedreira", Items.COBBLESTONE, 32, VerdenWorldMod.REPAIR_KIT, 1, PlayerProgress.Skill.MINING, 7),
            offer("ivo", "pedreira_pedra", "Pedra lisa", Items.STONE, 32, VerdenWorldMod.FIELD_REPAIR_KIT, 1, PlayerProgress.Skill.MINING, 7),
            offer("ivo", "pedreira_granito", "Granito", Items.GRANITE, 24, VerdenWorldMod.CAMPFIRE_KIT, 2, PlayerProgress.Skill.MINING, 6),
            offer("ivo", "pedreira_diorito", "Diorito", Items.DIORITE, 24, VerdenWorldMod.CHARCOAL_POUCH, 3, PlayerProgress.Skill.MINING, 6),
            offer("ivo", "pedreira_andesito", "Andesito", Items.ANDESITE, 24, VerdenWorldMod.TRAVELER_ROPE, 2, PlayerProgress.Skill.MINING, 6),
            offer("ivo", "pedreira_tufo", "Tufo", Items.TUFF, 24, VerdenWorldMod.MAP_CASE, 1, PlayerProgress.Skill.MINING, 6),
            offer("ivo", "pedreira_calcita", "Calcita", Items.CALCITE, 16, VerdenWorldMod.BLANK_PARCHMENT, 2, PlayerProgress.Skill.MINING, 6),
            offer("ivo", "pedreira_ferro_bruto", "Ferro bruto", Items.RAW_IRON, 12, VerdenWorldMod.FIELD_REPAIR_KIT, 2, PlayerProgress.Skill.MINING, 8),
            offer("ivo", "pedreira_cobre_bruto", "Cobre bruto", Items.RAW_COPPER, 12, VerdenWorldMod.LAMP_OIL, 3, PlayerProgress.Skill.MINING, 8),
            offer("ivo", "pedreira_ouro_bruto", "Ouro bruto", Items.RAW_GOLD, 8, VerdenWorldMod.LEATHER_POUCH, 2, PlayerProgress.Skill.MINING, 9),
            offer("ivo", "ferraria_ferro", "Lingotes de ferro", Items.IRON_INGOT, 8, VerdenWorldMod.REPAIR_KIT, 2, PlayerProgress.Skill.CRAFTING, 8),
            offer("ivo", "ferraria_cobre", "Lingotes de cobre", Items.COPPER_INGOT, 8, VerdenWorldMod.FIELD_REPAIR_KIT, 2, PlayerProgress.Skill.CRAFTING, 8),
            offer("ivo", "ferraria_ouro", "Lingotes de ouro", Items.GOLD_INGOT, 4, VerdenWorldMod.HEALING_BALM, 2, PlayerProgress.Skill.CRAFTING, 9),
            offer("ivo", "ferraria_carvao", "Carvão mineral", Items.COAL, 16, VerdenWorldMod.CHARCOAL_POUCH, 3, PlayerProgress.Skill.CRAFTING, 6),
            offer("ivo", "ferraria_carvao_vegetal", "Carvão vegetal", Items.CHARCOAL, 16, VerdenWorldMod.CAMPFIRE_KIT, 3, PlayerProgress.Skill.CRAFTING, 6),
            offer("ivo", "ferraria_pederneira", "Pederneira", Items.FLINT, 12, VerdenWorldMod.HUNTER_KNIFE, 1, PlayerProgress.Skill.CRAFTING, 7),
            offer("ivo", "ferraria_lapis", "Lápis-lazúli", Items.LAPIS_LAZULI, 8, VerdenWorldMod.BLANK_PARCHMENT, 2, PlayerProgress.Skill.CRAFTING, 7),
            offer("ivo", "ferraria_redstone", "Pó de redstone", Items.REDSTONE, 8, VerdenWorldMod.LAMP_OIL, 2, PlayerProgress.Skill.CRAFTING, 7),
            offer("ivo", "ferraria_ametista", "Fragmentos de ametista", Items.AMETHYST_SHARD, 6, VerdenWorldMod.ARCANE_SHARD, 1, PlayerProgress.Skill.CRAFTING, 8),
            offer("ivo", "ferraria_quartzo", "Quartzo do Nether", Items.QUARTZ, 8, VerdenWorldMod.RUNE_STAFF, 1, PlayerProgress.Skill.CRAFTING, 9),
            offer("ivo", "obra_tabuas_carvalho", "Tábuas de carvalho para obras", Items.OAK_PLANKS, 32, VerdenWorldMod.CAMPFIRE_KIT, 2, PlayerProgress.Skill.CRAFTING, 6),
            offer("ivo", "obra_tabuas_abeto", "Tábuas de abeto para obras", Items.SPRUCE_PLANKS, 32, VerdenWorldMod.TRAVELER_ROPE, 2, PlayerProgress.Skill.CRAFTING, 6),
            offer("ivo", "obra_tabuas_betula", "Tábuas de bétula para obras", Items.BIRCH_PLANKS, 32, VerdenWorldMod.TRAIL_MARKER, 4, PlayerProgress.Skill.CRAFTING, 6),
            offer("ivo", "obra_tabuas_selva", "Tábuas de madeira tropical", Items.JUNGLE_PLANKS, 24, VerdenWorldMod.MAP_CASE, 1, PlayerProgress.Skill.CRAFTING, 6),
            offer("ivo", "obra_tabuas_acacia", "Tábuas de acácia", Items.ACACIA_PLANKS, 24, VerdenWorldMod.CHARCOAL_POUCH, 3, PlayerProgress.Skill.CRAFTING, 6),
            offer("ivo", "obra_tabuas_carvalho_escuro", "Tábuas de carvalho escuro", Items.DARK_OAK_PLANKS, 24, VerdenWorldMod.REPAIR_KIT, 1, PlayerProgress.Skill.CRAFTING, 7),
            offer("ivo", "obra_tabuas_mangue", "Tábuas de mangue", Items.MANGROVE_PLANKS, 24, VerdenWorldMod.FIELD_REPAIR_KIT, 1, PlayerProgress.Skill.CRAFTING, 7),
            offer("ivo", "obra_tabuas_cerejeira", "Tábuas de cerejeira", Items.CHERRY_PLANKS, 24, VerdenWorldMod.LEATHER_POUCH, 2, PlayerProgress.Skill.CRAFTING, 6),
            offer("ivo", "obra_gravetos", "Feixes de gravetos", Items.STICK, 32, VerdenWorldMod.WOODCUTTER_AXE, 1, PlayerProgress.Skill.WOODCUTTING, 8),
            offer("ivo", "obra_escadas", "Escadas de obra", Items.LADDER, 8, VerdenWorldMod.CARGO_CART, 1, PlayerProgress.Skill.CRAFTING, 8)
    );

    private ResidentCommissionService() { }

    public static int offerCount() { return OFFERS.size(); }

    public static void register() {
        UseEntityCallback.EVENT.register((player, world, hand, target, hit) -> {
            if (world.isClient || !(world instanceof ServerWorld serverWorld)
                    || !(player instanceof ServerPlayerEntity serverPlayer)
                    || !(target instanceof VerdenResidentEntity resident)
                    || player.isCreative() || player.isSpectator()
                    || !(serverWorld.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) {
                return ActionResult.PASS;
            }

            String residentId = resident.getProfileId();
            List<Offer> residentOffers = OFFERS.stream()
                    .filter(candidate -> candidate.residentId().equals(residentId)).toList();
            if (residentOffers.isEmpty()) return ActionResult.PASS;

            ItemStack held = player.getStackInHand(hand);
            if (held.isEmpty()) {
                player.sendMessage(Text.literal(resident.getResidentProfile().displayName()
                        + " oferece " + residentOffers.size()
                        + " encomendas. Materiais necessários → recompensas:")
                        .formatted(Formatting.GOLD), false);
                for (int offset = 0; offset < residentOffers.size(); offset += 10) {
                    String page = residentOffers.subList(offset, Math.min(offset + 10, residentOffers.size()))
                            .stream()
                            .map(offer -> offer.inputCount() + "x " + offer.input().getName().getString()
                                    + " → " + offer.rewardCount() + "x " + offer.reward().getName().getString())
                            .collect(java.util.stream.Collectors.joining(" · "));
                    player.sendMessage(Text.literal(page).formatted(Formatting.GRAY), false);
                }
                return ActionResult.PASS;
            }

            Offer selected = residentOffers.stream()
                    .filter(candidate -> candidate.input() == held.getItem())
                    .findFirst().orElse(null);
            if (selected == null) return ActionResult.PASS;

            long day = Math.max(0L, serverWorld.getTime() / 24000L);
            ResidentCommissionState state = ResidentCommissionState.get(serverWorld);
            if (state.completedToday(player.getUuid(), selected.id(), day)) {
                player.sendMessage(Text.literal("Esta encomenda já foi entregue hoje. Volte em outro dia.")
                        .formatted(Formatting.YELLOW), true);
                return ActionResult.SUCCESS;
            }
            if (held.getCount() < selected.inputCount()) {
                player.sendMessage(Text.literal("Encomenda: " + selected.description() + ". São necessários "
                        + selected.inputCount() + " itens; você tem " + held.getCount() + ".")
                        .formatted(Formatting.YELLOW), true);
                return ActionResult.SUCCESS;
            }

            state.markCompleted(player.getUuid(), selected.id(), day);
            held.decrement(selected.inputCount());
            ItemStack reward = new ItemStack(selected.reward(), selected.rewardCount());
            serverPlayer.getInventory().offerOrDrop(reward);
            PlayerSkillEvents.award(serverWorld, serverPlayer, selected.skill(), selected.experience());
            serverPlayer.sendMessage(Text.literal(resident.getResidentProfile().displayName()
                    + " aceitou a encomenda '" + selected.description() + "' e entregou "
                    + selected.rewardCount() + "x " + selected.reward().getName().getString() + ".")
                    .formatted(Formatting.GREEN), false);
            return ActionResult.SUCCESS;
        });
    }
}
