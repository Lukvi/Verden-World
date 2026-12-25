package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.CommunitySupportPolicy;
import io.github.lukvi.verdenworld.core.PlayerProgress;
import io.github.lukvi.verdenworld.core.VerdenCalendar;
import io.github.lukvi.verdenworld.core.WorldEvent;
import io.github.lukvi.verdenworld.network.VerdenRequestPayload;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import net.minecraft.util.math.Box;
import io.github.lukvi.verdenworld.world.VerdenCommands;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.List;
import java.util.ArrayList;

/** Primeiros pedidos permanentes da comunidade; sem prazo ou penalidade por ignorá-los. */
public final class CommunityRequestService {
    public record Request(String id, String title, String description, Item item,
                          int amount, int monters, PlayerProgress.Skill skill, int experience) { }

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
        String normalizedRegion = region.toLowerCase(java.util.Locale.ROOT);
        String regionKey = normalizedRegion.replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
        // Se vários acontecimentos se sobrepõem, o pedido deve refletir o
        // mais recente, não ficar preso indefinidamente ao evento mais antigo.
        for (WorldEvent event : state.worldEvents().activeOn(day, normalizedRegion).stream()
                .sorted(io.github.lukvi.verdenworld.core.WorldNewsOrderingPolicy.mostRecentFirst()).toList()) {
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

        // Sem evento especial, a própria oscilação de estoque revela necessidades semanais.
        var quotes = io.github.lukvi.verdenworld.core.RegionalMarket.snapshot(normalizedRegion, day,
                state.worldEvents().activeOn(day, normalizedRegion)).stream()
                .map(quote -> io.github.lukvi.verdenworld.core.RegionalMarket.withStock(quote,
                        state.marketStock(normalizedRegion, quote.itemId(), day, quote.stock())))
                .toList();
        long week = Math.floorDiv(day - 1, 7);
        for (var quote : quotes) {
            String id = "need_" + regionKey + "_" + quote.itemId().substring(quote.itemId().indexOf(':') + 1)
                    + "_w" + week;
            if ("verden_world:travel_stew".equals(quote.itemId()) && quote.stock() <= 5)
                return new Request(id, "Preparar ensopado para a comunidade",
                        "O estoque de refeições prontas está baixo nesta região.", VerdenWorldMod.TRAVEL_STEW, 4, 7,
                        PlayerProgress.Skill.COOKING, 30);
            if ("minecraft:bread".equals(quote.itemId()) && quote.stock() <= 15)
                return new Request(id, "Reabastecer a despensa",
                        "O estoque de pão está baixo nesta região.", Items.BREAD, 6, 5,
                        PlayerProgress.Skill.COOKING, 25);
            if ("minecraft:wheat".equals(quote.itemId()) && quote.stock() <= 25)
                return new Request(id, "Apoiar os agricultores",
                        "O mercado precisa recompor o estoque de trigo.", Items.WHEAT, 10, 6,
                        PlayerProgress.Skill.FARMING, 25);
            if ("minecraft:oak_log".equals(quote.itemId()) && quote.stock() <= 13)
                return new Request(id, "Repor madeira no mercado",
                        "Os comerciantes precisam de madeira para reparos e cargas.", Items.OAK_LOG, 8, 6,
                        PlayerProgress.Skill.WOODCUTTING, 25);
            if ("minecraft:cod".equals(quote.itemId()) && quote.stock() <= 11)
                return new Request(id, "Ajudar os pescadores",
                        "O mercado local está com pouco peixe.", Items.COD, 6, 5,
                        PlayerProgress.Skill.FISHING, 25);
            if ("minecraft:carrot".equals(quote.itemId()) && quote.stock() <= 18)
                return new Request(id, "Repor a cesta de hortaliças",
                        "A comunidade precisa de cenouras frescas para a cozinha.", Items.CARROT, 8, 4,
                        PlayerProgress.Skill.FARMING, 25);
            if ("minecraft:cooked_chicken".equals(quote.itemId()) && quote.stock() <= 8)
                return new Request(id, "Preparar provisões de carne",
                        "A despensa local precisa de frango assado.", Items.COOKED_CHICKEN, 5, 6,
                        PlayerProgress.Skill.COOKING, 30);
            if ("minecraft:leather".equals(quote.itemId()) && quote.stock() <= 6)
                return new Request(id, "Materiais para reparos",
                        "Os artesãos precisam de couro para pequenos consertos.", Items.LEATHER, 4, 6,
                        PlayerProgress.Skill.CRAFTING, 30);
            if ("verden_world:wooden_crate".equals(quote.itemId()) && quote.stock() <= 4)
                return new Request(id, "Caixotes para transporte",
                        "O comércio local precisa organizar mercadorias e provisões.", VerdenWorldMod.WOODEN_CRATE_ITEM, 3, 5,
                        PlayerProgress.Skill.CRAFTING, 25);
        }
        return null;
    }

    public static String panelRegionalRequest(PlayerProgressState state, java.util.UUID playerId,
                                              String region, long day) {
        Request request = regionalRequest(region, day, state);
        if (request == null) return "";
        String title = request.title().replace('~', ' ').replace('|', ' ');
        String detail = request.amount() + " " + request.item().getName().getString()
                + " · " + request.monters() + " Mønters + " + request.experience() + " XP";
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
            if (nearest == null) {
                player.sendMessage(Text.literal("Não foi possível identificar uma localidade para esse pedido."), true);
                VerdenCommands.sendPanel(player);
                return;
            }
            long day = VerdenCalendar.atWorldTicks(PlayerProgressState.persistentWorldTime(player.getServerWorld())).dayOfWorld();
            Request regional = regionalRequest(nearest.region, day, saved);
            if (regional == null || !regional.id().equals(requestId)) {
                player.sendMessage(Text.literal("Esse pedido não está mais disponível nesta região. Atualize o painel para ver os pedidos atuais."), true);
                VerdenCommands.sendPanel(player);
                return;
            }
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

        // Guarda uma cópia dos slots para que uma falha inesperada não consuma
        // materiais sem concluir o pedido (por exemplo, uma entrega concorrente).
        List<ItemStack> inventoryBefore = new ArrayList<>(player.getInventory().size());
        for (int slot = 0; slot < player.getInventory().size(); slot++) {
            inventoryBefore.add(player.getInventory().getStack(slot).copy());
        }

        int remaining = request.amount();
        for (int slot = 0; slot < player.getInventory().size() && remaining > 0; slot++) {
            ItemStack stack = player.getInventory().getStack(slot);
            if (!stack.isOf(request.item())) continue;
            int removed = Math.min(remaining, stack.getCount());
            stack.decrement(removed);
            if (stack.isEmpty()) player.getInventory().setStack(slot, ItemStack.EMPTY);
            remaining -= removed;
        }
        // O inventário precisa ser marcado após a remoção em lote para que
        // sincronização e salvamento persistam a entrega do pedido.
        if (remaining != 0) {
            restoreInventory(player, inventoryBefore);
            return;
        }

        if (!saved.completeRequest(player.getUuid(), request.id())) {
            restoreInventory(player, inventoryBefore);
            return;
        }
        player.getInventory().markDirty();
        Location supportedRegion = VerdenWorldMod.terrain().nearestLocation(
                player.getBlockX(), player.getBlockZ());
        if (supportedRegion != null) {
            int reputation = saved.earnRegionalReputation(player.getUuid(), supportedRegion.region,
                    io.github.lukvi.verdenworld.core.RegionalReputationPolicy.REQUEST_REWARD);
            player.sendMessage(Text.literal("Reputação em " + supportedRegion.region + ": +"
                    + io.github.lukvi.verdenworld.core.RegionalReputationPolicy.REQUEST_REWARD
                    + " (" + reputation + "/100).").formatted(net.minecraft.util.Formatting.AQUA), false);
        }
        player.getInventory().offerOrDrop(new ItemStack(VerdenWorldMod.MONTER, request.monters()));
        PlayerSkillEvents.award(player.getServerWorld(), player, request.skill(), request.experience());
        player.sendMessage(Text.literal("Pedido concluído: " + request.title()
                + "  ·  +" + request.monters() + " Mønters").formatted(net.minecraft.util.Formatting.GREEN), true);
        recognizeNearbyResidents(player, saved, VerdenCalendar.atWorldTicks(
                PlayerProgressState.persistentWorldTime(player.getServerWorld())).dayOfWorld());
        VerdenCommands.sendPanel(player);
    }

    private static void restoreInventory(ServerPlayerEntity player, List<ItemStack> snapshot) {
        for (int slot = 0; slot < snapshot.size(); slot++) {
            player.getInventory().setStack(slot, snapshot.get(slot).copy());
        }
        player.getInventory().markDirty();
    }

    /**
     * Habitantes próximos percebem a contribuição comunitária. O vínculo só
     * avança uma vez por dia, pela mesma regra das conversas; é gameplay,
     * não uma afirmação sobre relações canônicas dos livros.
     */
    private static void recognizeNearbyResidents(ServerPlayerEntity player,
                                                 PlayerProgressState state, long day) {
        Box witnesses = player.getBoundingBox().expand(24.0, 8.0, 24.0);
        var residents = player.getServerWorld().getEntitiesByType(
                VerdenWorldMod.RESIDENT, witnesses, VerdenResidentEntity::isAlive);
        int recognized = 0;
        for (VerdenResidentEntity resident : residents) {
            PlayerProgressState.VillagerBond previous =
                    state.villagerBond(player.getUuid(), resident.getUuid());
            if (!CommunitySupportPolicy.shouldRecognize(
                    player.squaredDistanceTo(resident), day, previous != null,
                    previous == null ? 0L : previous.lastInteractionDay())) {
                continue;
            }
            PlayerProgressState.VillagerBond previousBond =
                    ResidentConversationService.recordInteraction(player, resident, state, day);
            ResidentConversationService.announceMilestone(player, resident, previousBond);
            recognized++;
        }
        if (recognized > 0) {
            player.sendMessage(Text.literal(recognized == 1
                    ? "Um morador próximo percebeu sua ajuda. Seu vínculo se fortaleceu."
                    : recognized + " moradores próximos perceberam sua ajuda. Seus vínculos se fortaleceram.")
                    .formatted(net.minecraft.util.Formatting.AQUA), false);
        }
    }
}
