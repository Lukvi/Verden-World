package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.PlayerProgress;
import io.github.lukvi.verdenworld.core.VerdenCalendar;
import io.github.lukvi.verdenworld.core.WorldEvent;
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

    /** Um pedido adicional surge quando um acontecimento local cria uma necessidade concreta. */
    public static Request regionalRequest(String region, long day, PlayerProgressState state) {
        for (WorldEvent event : state.worldEvents().activeOn(day, region.toLowerCase(java.util.Locale.ROOT))) {
            String regionKey = region.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9]+", "_")
                    .replaceAll("^_+|_+$", "");
            String id = "regional_" + regionKey + "_" + event.id();
            Request request = switch (event.category()) {
                case TRADE -> new Request(id, "Preparar carga para os mercadores",
                        "Os comerciantes precisam de madeira para organizar as cargas.", Items.OAK_LOG, 10, 8,
                        PlayerProgress.Skill.WOODCUTTING, 35);
                case COMMUNITY -> new Request(id, "Reforçar a despensa comunitária",
                        "Os moradores pedem pão para o abastecimento local.", Items.BREAD, 8, 7,
                        PlayerProgress.Skill.COOKING, 35);
                case WEATHER -> new Request(id, "Ajudar a recuperar a colheita",
                        "A comunidade precisa de trigo após as condições difíceis.", Items.WHEAT, 12, 8,
                        PlayerProgress.Skill.FARMING, 40);
                case TRAVEL -> new Request(id, "Suprimentos para viajantes",
                        "A estalagem precisa preparar provisões para quem está na estrada.", Items.BREAD, 6, 5,
                        PlayerProgress.Skill.COOKING, 25);
                case DISCOVERY -> new Request(id, "Preparar material de exploração",
                        "A equipe local precisa de tochas para uma nova expedição.", Items.TORCH, 8, 6,
                        PlayerProgress.Skill.EXPLORATION, 30);
                default -> null;
            };
            if (request != null) return request;
        }
        return null;
    }

    public static String panelRegionalRequest(PlayerProgressState state, java.util.UUID playerId,
                                              String region, long day) {
        Request request = regionalRequest(region, day, state);
        if (request == null) return "";
        String title = request.title().replace('~', ' ').replace('|', ' ');
        String detail = request.amount() + " " + request.item().getName().getString()
                + " · " + request.emeralds() + " esmeraldas + " + request.experience() + " XP";
        detail = detail.replace('~', ' ').replace('|', ' ');
        return request.id() + "~" + title + "~" + detail + "~"
                + state.isRequestCompleted(playerId, request.id());
    }

    public static int completedMask(PlayerProgressState state, java.util.UUID playerId) {
        int mask = 0;
        for (int i = 0; i < REQUESTS.size(); i++) {
            if (state.isRequestCompleted(playerId, REQUESTS.get(i).id())) mask |= 1 << i;
        }
        return mask;
    }

    private static void complete(ServerPlayerEntity player, String requestId) {
        PlayerProgressState saved = PlayerProgressState.get(player.getServerWorld());
        Request request = REQUESTS.stream().filter(candidate -> candidate.id().equals(requestId))
                .findFirst().orElse(null);
        if (request == null) {
            Location nearest = VerdenWorldMod.terrain().nearestLocation(player.getBlockX(), player.getBlockZ());
            long day = VerdenCalendar.atWorldTicks(player.getServerWorld().getTime()).dayOfWorld();
            Request regional = regionalRequest(nearest.region, day, saved);
            if (regional == null || !regional.id().equals(requestId)) return;
            request = regional;
        }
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
