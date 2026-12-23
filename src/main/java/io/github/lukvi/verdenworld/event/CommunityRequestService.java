package io.github.lukvi.verdenworld.event;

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
                    PlayerProgress.Skill.WOODCUTTING, 30)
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
