package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.PlayerProgress;
import io.github.lukvi.verdenworld.network.VerdenRequestPayload;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import io.github.lukvi.verdenworld.world.VerdenCommands;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.List;

/** Primeiros pedidos permanentes da comunidade; sem prazo ou penalidade por ignorá-los. */
public final class CommunityRequestService {
    public record Request(String id, String title, String description, Item item,
                          int amount, int emeralds, PlayerProgress.Skill skill, int experience) { }

    private static final List<Request> REQUESTS = List.of(
            new Request("bakery_bread", "Pães para a estalagem",
                    "A estalagem precisa reabastecer a despensa.", Items.BREAD, 8, 6,
                    PlayerProgress.Skill.COOKING, 35),
            new Request("flerin_harvest", "Colheita para Flerin",
                    "Ajude a comunidade com uma cesta de trigo.", Items.WHEAT, 16, 5,
                    PlayerProgress.Skill.FARMING, 30),
            new Request("village_firewood", "Lenha para as casas",
                    "Os moradores estão preparando seus lares para a noite.", Items.OAK_LOG, 12, 5,
                    PlayerProgress.Skill.WOODCUTTING, 30),
            new Request("smoked_fish_stock", "Peixe para a despensa",
                    "A cozinha comunitária quer reforçar suas provisões.", VerdenWorldMod.SMOKED_TROUT, 4, 5,
                    PlayerProgress.Skill.FISHING, 30),
            new Request("mushroom_supper", "Jantar de cogumelos",
                    "Prepare refeições quentes para quem trabalha até tarde.", VerdenWorldMod.MUSHROOM_STEW, 4, 6,
                    PlayerProgress.Skill.COOKING, 35),
            new Request("foragers_basket", "Cesta de frutas secas",
                    "Frutas conservadas ajudam nas viagens e nos dias frios.", VerdenWorldMod.DRIED_BERRIES, 8, 4,
                    PlayerProgress.Skill.FORAGING, 25),
            new Request("healers_supplies", "Suprimentos para curandeiros",
                    "A comunidade precisa de ataduras para pequenos acidentes.", VerdenWorldMod.LINEN_BANDAGE, 3, 7,
                    PlayerProgress.Skill.CRAFTING, 40),
            new Request("toolmakers_repairs", "Ferramentas bem cuidadas",
                    "Reúna kits de reparo para os trabalhadores da vila.", VerdenWorldMod.REPAIR_KIT, 2, 8,
                    PlayerProgress.Skill.CRAFTING, 45),
            new Request("roadside_camps", "Apoio aos viajantes",
                    "Monte kits simples para quem percorre as estradas.", VerdenWorldMod.CAMPFIRE_KIT, 2, 6,
                    PlayerProgress.Skill.EXPLORATION, 35),
            new Request("anglers_bait", "Iscas para os pescadores",
                    "O grupo de pesca está ficando sem iscas.", VerdenWorldMod.FISHING_BAIT, 12, 4,
                    PlayerProgress.Skill.FISHING, 25),
            new Request("pumpkin_supper", "Sopa para a noite",
                    "Uma refeição quente sempre anima a vizinhança.", VerdenWorldMod.PUMPKIN_SOUP, 4, 6,
                    PlayerProgress.Skill.COOKING, 35),
            new Request("carpenter_stock", "Madeira para a oficina",
                    "A oficina precisa de tábuas para pequenos consertos.", Items.OAK_PLANKS, 32, 5,
                    PlayerProgress.Skill.CRAFTING, 30),
            new Request("stone_path", "Reparos nos caminhos",
                    "Forneça pedra para manter os caminhos da vila transitáveis.", Items.COBBLESTONE, 48, 5,
                    PlayerProgress.Skill.MINING, 30),
            new Request("stable_leather", "Material para os arreios",
                    "A equipe que cuida dos animais precisa de couro.", Items.LEATHER, 12, 6,
                    PlayerProgress.Skill.ANIMAL_CARE, 30),
            new Request("flower_gathering", "Flores para a praça",
                    "Flores silvestres vão deixar a praça mais acolhedora.", Items.POPPY, 12, 4,
                    PlayerProgress.Skill.FORAGING, 25),
            new Request("cheese_toast_supply", "Lanche para os trabalhadores",
                    "A oficina quer lanches simples para a pausa do meio do dia.", VerdenWorldMod.CHEESE_TOAST, 4, 5,
                    PlayerProgress.Skill.COOKING, 30),
            new Request("honey_carrots", "Colheita adocicada",
                    "Prepare uma pequena reserva de cenouras com mel.", VerdenWorldMod.HONEYED_CARROTS, 4, 5,
                    PlayerProgress.Skill.FARMING, 30),
            new Request("cloth_for_sewing", "Tecido para costura",
                    "A comunidade precisa de tecido rústico para remendos.", VerdenWorldMod.ROUGH_CLOTH, 8, 6,
                    PlayerProgress.Skill.CRAFTING, 35),
            new Request("lamp_oil_stock", "Óleo para as lamparinas",
                    "Reponha o óleo usado para iluminar casas e oficinas.", VerdenWorldMod.LAMP_OIL, 6, 5,
                    PlayerProgress.Skill.CRAFTING, 30),
            new Request("apple_basket", "Maçãs recém-colhidas",
                    "A cozinha da vila está preparando conservas.", Items.APPLE, 12, 4,
                    PlayerProgress.Skill.FORAGING, 25),
            new Request("tea_service", "Chá para a sala comum",
                    "Prepare uma bebida quente para a sala de convivência.", VerdenWorldMod.HERB_TEA, 4, 5,
                    PlayerProgress.Skill.COOKING, 30),
            new Request("fish_chowder", "Refeição dos pescadores",
                    "Uma panela de caldo reforçado para a equipe do rio.", VerdenWorldMod.FISH_CHOWDER, 4, 6,
                    PlayerProgress.Skill.COOKING, 35),
            new Request("berry_porridge", "Desjejum de frutas",
                    "A despensa precisa de porções para o começo do dia.", VerdenWorldMod.BERRY_PORRIDGE, 4, 5,
                    PlayerProgress.Skill.COOKING, 30),
            new Request("rope_stock", "Cordas para as trilhas",
                    "Viajantes pediram cordas resistentes para seus equipamentos.", VerdenWorldMod.TRAVELER_ROPE, 8, 6,
                    PlayerProgress.Skill.CRAFTING, 35),
            new Request("trail_markers", "Sinalização de caminhos",
                    "Ajude a preparar marcadores para trilhas já abertas.", VerdenWorldMod.TRAIL_MARKER, 12, 5,
                    PlayerProgress.Skill.EXPLORATION, 35),
            new Request("map_case_stock", "Estojos para mapas",
                    "Proteja os mapas usados pelos exploradores.", VerdenWorldMod.MAP_CASE, 2, 7,
                    PlayerProgress.Skill.CRAFTING, 40),
            new Request("herbal_compress_stock", "Compressas de ervas",
                    "Separe suprimentos de primeiros socorros para a vila.", VerdenWorldMod.HERBAL_COMPRESS, 3, 8,
                    PlayerProgress.Skill.CRAFTING, 45),
            new Request("field_repair_stock", "Reparos de campo",
                    "A equipe de manutenção precisa de kits reforçados.", VerdenWorldMod.FIELD_REPAIR_KIT, 2, 9,
                    PlayerProgress.Skill.CRAFTING, 45),
            new Request("bait_box_stock", "Caixas de iscas",
                    "Organize iscas para os próximos dias de pesca.", VerdenWorldMod.BAIT_BOX, 4, 5,
                    PlayerProgress.Skill.FISHING, 30),
            new Request("hunter_knives", "Lâminas para patrulha",
                    "Prepare uma faca resistente para quem percorre os arredores.", VerdenWorldMod.HUNTER_KNIFE, 1, 8,
                    PlayerProgress.Skill.CRAFTING, 45)
    );

    private CommunityRequestService() { }

    public static void register() {
        ServerPlayNetworking.registerGlobalReceiver(VerdenRequestPayload.ID, (payload, context) ->
                context.server().execute(() -> complete(context.player(), payload.requestId())));
    }

    public static List<Request> requests() {
        return REQUESTS;
    }

    public static int completedMask(PlayerProgressState state, java.util.UUID playerId) {
        int mask = 0;
        for (int i = 0; i < REQUESTS.size(); i++) {
            if (state.isRequestCompleted(playerId, REQUESTS.get(i).id())) mask |= 1 << i;
        }
        return mask;
    }

    private static void complete(ServerPlayerEntity player, String requestId) {
        Request request = REQUESTS.stream().filter(candidate -> candidate.id().equals(requestId))
                .findFirst().orElse(null);
        if (request == null) return;

        PlayerProgressState saved = PlayerProgressState.get(player.getServerWorld());
        if (saved.isRequestCompleted(player.getUuid(), request.id())) {
            player.sendMessage(Text.literal("Esse pedido já foi concluído."), true);
            VerdenCommands.sendPanel(player);
            return;
        }

        int available = 0;
        for (int slot = 0; slot < player.getInventory().size(); slot++) {
            ItemStack stack = player.getInventory().getStack(slot);
            if (stack.isOf(request.item())) available += stack.getCount();
        }
        if (available < request.amount()) {
            player.sendMessage(Text.literal("Você precisa de mais "
                    + request.amount() + " " + request.item().getName().getString().toLowerCase()
                    + " para atender a esse pedido."), true);
            return;
        }

        int remaining = request.amount();
        for (int slot = 0; slot < player.getInventory().size() && remaining > 0; slot++) {
            ItemStack stack = player.getInventory().getStack(slot);
            if (!stack.isOf(request.item())) continue;
            int removed = Math.min(remaining, stack.getCount());
            stack.decrement(removed);
            remaining -= removed;
        }

        if (!saved.completeRequest(player.getUuid(), request.id())) return;
        player.getInventory().offerOrDrop(new ItemStack(Items.EMERALD, request.emeralds()));
        PlayerSkillEvents.award(player.getServerWorld(), player, request.skill(), request.experience());
        player.sendMessage(Text.literal("Pedido concluído: " + request.title()
                + "  ·  +" + request.emeralds() + " esmeraldas").formatted(net.minecraft.util.Formatting.GREEN), true);
        VerdenCommands.sendPanel(player);
    }
}
