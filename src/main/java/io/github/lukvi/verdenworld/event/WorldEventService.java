package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.WorldEvent;
import io.github.lukvi.verdenworld.core.VerdenCalendar;
import io.github.lukvi.verdenworld.network.WorldEventCreatePayload;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import io.github.lukvi.verdenworld.world.VerdenCommands;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

/** Criação de avisos pelo painel central; validação e persistência sempre no servidor. */
public final class WorldEventService {
    private WorldEventService() { }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(WorldEventService::tickAutomaticEvents);
        ServerPlayNetworking.registerGlobalReceiver(WorldEventCreatePayload.ID, (payload, context) ->
                context.server().execute(() -> create(context.player(), payload)));
    }


    /**
     * Acontecimentos leves e raros surgem sem depender de um administrador.
     * São adaptações de gameplay: não criam fatos históricos nem alteram o clima.
     * A publicação é global/persistente e as notícias seguem a rede de viagem.
     */
    private static void tickAutomaticEvents(MinecraftServer server) {
        // O calendário e o estado são globais: processa o Overworld uma única vez
        // por tick, independentemente da dimensão em que os jogadores estejam.
        ServerWorld world = server.getOverworld();
        long worldTick = PlayerProgressState.persistentWorldTime(world);
        if (worldTick % VerdenCalendar.TICKS_PER_DAY != 0L
                || !(world.getChunkManager().getChunkGenerator()
                instanceof io.github.lukvi.verdenworld.world.VerdenChunkGenerator)) return;

        long day = VerdenCalendar.atWorldTicks(worldTick).dayOfWorld();
        PlayerProgressState saved = PlayerProgressState.get(world);
        if (!saved.markAutomaticEventDay(day)) return;
        saved.pruneExpiredWorldEvents(day);

        // Em média, um acontecimento a cada cinco dias; alguns dias permanecem tranquilos.
        if (world.random.nextInt(5) != 0) return;
        List<String> regions = VerdenWorldMod.terrain().locations.stream()
                .filter(location -> !location.pending && location.region != null
                        && !location.region.isBlank())
                .map(location -> location.region.trim().toLowerCase(Locale.ROOT))
                .distinct().sorted().toList();
        if (regions.isEmpty()) return;

        // Sorteio por região, não por quantidade de localidades cadastradas:
        // regiões com mais assentamentos não recebem peso artificial.
        String region = regions.get(world.random.nextInt(regions.size()));
        String regionKey = region.replaceAll("[^a-z0-9]+", "_")
                .replaceAll("^_+|_+$", "");
        if (regionKey.isBlank()) regionKey = "regiao_" + Integer.toUnsignedString(region.hashCode(), 36);
        WorldEvent.Category category = switch (world.random.nextInt(4)) {
            case 0 -> WorldEvent.Category.COMMUNITY;
            case 1 -> WorldEvent.Category.TRADE;
            case 2 -> WorldEvent.Category.TRAVEL;
            default -> WorldEvent.Category.DISCOVERY;
        };
        String title;
        String description;
        switch (category) {
            case COMMUNITY -> {
                title = "Atividade comunitária";
                description = "Moradores estão organizando uma tarefa coletiva na região.";
            }
            case TRADE -> {
                title = "Movimento de mercadorias";
                description = "Comerciantes estão reorganizando cargas e estoques na região.";
            }
            case TRAVEL -> {
                title = "Movimento de viajantes";
                description = "Viajantes passam pela região e procuram provisões para continuar.";
            }
            default -> {
                title = "Relato de descoberta";
                description = "Circulam relatos locais sobre um ponto de interesse a explorar.";
            }
        }

        String id = "world_day_" + day + "_" + regionKey;
        WorldEvent event = new WorldEvent(id, title, description, region, category,
                WorldEvent.Origin.GAMEPLAY_ADAPTATION,
                "Acontecimento espontâneo de gameplay", day, 2);
        if (saved.addWorldEvent(event)) {
            saved.addWorldNewsDeliveries(WorldNewsNetwork.dispatch(
                    event, VerdenWorldMod.terrain().locations, day));
            VerdenWorldMod.LOG.debug("Acontecimento espontâneo em {} no dia {}: {}",
                    region, day, title);
        }
    }

    private static void create(ServerPlayerEntity player, WorldEventCreatePayload payload) {
        if (!player.hasPermissionLevel(2)) {
            player.sendMessage(Text.literal("Você não tem permissão para publicar avisos."), true);
            VerdenCommands.sendPanel(player);
            return;
        }

        String title = payload.title() == null ? "" : payload.title().trim();
        String region = payload.region() == null ? "" : payload.region().trim();
        if (title.isBlank() || title.length() > 80 || region.isBlank() || region.length() > 48) {
            player.sendMessage(Text.literal("Título ou região inválidos. Use até 80 caracteres no título e 48 na região."), true);
            VerdenCommands.sendPanel(player);
            return;
        }

        long startDay;
        int duration;
        try {
            startDay = Long.parseLong(payload.startDay());
            duration = Integer.parseInt(payload.duration());
        } catch (NumberFormatException exception) {
            player.sendMessage(Text.literal("Dia e duração precisam ser números válidos."), true);
            VerdenCommands.sendPanel(player);
            return;
        }
        if (startDay < 1 || duration < 1 || duration > 3650 || startDay > Long.MAX_VALUE - duration) {
            player.sendMessage(Text.literal("O dia deve ser positivo e a duração deve ficar entre 1 e 3650 dias."), true);
            VerdenCommands.sendPanel(player);
            return;
        }

        WorldEvent.Category category;
        try {
            category = WorldEvent.Category.valueOf(payload.category() == null ? "WORLD_NOTICE"
                    : payload.category().trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            player.sendMessage(Text.literal("Tipo de acontecimento inválido."), true);
            VerdenCommands.sendPanel(player);
            return;
        }

        String normalizedRegion = region.toLowerCase(Locale.ROOT);
        boolean knownRegion = VerdenWorldMod.terrain().byId.values().stream()
                .map(location -> location.region)
                .anyMatch(candidate -> candidate.equalsIgnoreCase(normalizedRegion));
        if (!knownRegion) {
            player.sendMessage(Text.literal("Região não reconhecida pelo mapa de Verden."), true);
            VerdenCommands.sendPanel(player);
            return;
        }

        try {
            String id = "notice_" + UUID.randomUUID().toString().replace("-", "");
            WorldEvent event = new WorldEvent(id, title, title, normalizedRegion,
                    category, WorldEvent.Origin.GAMEPLAY_ADAPTATION,
                    "Publicado pelo painel administrativo", startDay, duration);
            PlayerProgressState saved = PlayerProgressState.get(player.getServerWorld());
            boolean added = saved.addWorldEvent(event);
            if (added) {
                long publishedDay = VerdenCalendar.atWorldTicks(PlayerProgressState.persistentWorldTime(player.getServerWorld())).dayOfWorld();
                saved.addWorldNewsDeliveries(WorldNewsNetwork.dispatch(event,
                        VerdenWorldMod.terrain().locations,
                        WorldNewsNetwork.departureDay(publishedDay, startDay)));
            }
            if (!added) {
                player.sendMessage(Text.literal("Não foi possível registrar o aviso; o calendário pode estar cheio."), true);
            } else {
                player.sendMessage(Text.literal("Aviso publicado em " + normalizedRegion + ": " + title)
                        .formatted(net.minecraft.util.Formatting.GREEN), true);
            }
        } catch (IllegalArgumentException exception) {
            player.sendMessage(Text.literal("Não foi possível publicar: " + exception.getMessage()), true);
        }
        VerdenCommands.sendPanel(player);
    }
}
