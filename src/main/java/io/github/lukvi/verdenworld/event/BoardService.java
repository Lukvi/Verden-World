package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.block.VerdenNoticeBoardBlock;
import io.github.lukvi.verdenworld.core.CompanionPolicy;
import io.github.lukvi.verdenworld.core.FastTravelPolicy;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.QuestPolicy;
import io.github.lukvi.verdenworld.network.VerdenJournalPayload;
import io.github.lukvi.verdenworld.player.ErrandState;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import io.github.lukvi.verdenworld.player.PropertyState;
import io.github.lukvi.verdenworld.world.VerdenCommands;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.UUID;

/** O que se lê e se resolve nos quadros, cartazes e postos de diligência das cidades. */
public final class BoardService {
    /** Prefixo dos pedidos vindos dessas telas: {@code lugar:<tipo>:<posição>:<ação>:<alvo>}. */
    public static final String PREFIX = "lugar:";
    public static final String BOARD = "quadro", ESTATE = "cartaz", COACH = "posto", MIRROR = "espelho";
    private static final int CONTRACTS = 3;

    private BoardService() { }

    public static void open(ServerPlayerEntity player, BlockPos pos, String kind) {
        NbtCompound data = new NbtCompound();
        NbtList rows = new NbtList();
        String prefix = PREFIX + kind + ":" + pos.asLong() + ":";
        data.putString("screen", kind);
        if (MIRROR.equals(kind)) { // a tela de aparência é montada no próprio cliente
            ServerPlayNetworking.send(player, new VerdenJournalPayload(data));
            return;
        }
        switch (kind) {
            case ESTATE -> estate(player, data, rows, prefix);
            case COACH -> coach(player, data, rows, prefix);
            default -> board(player, pos, data, rows, prefix);
        }
        data.put("rows", rows);
        ServerPlayNetworking.send(player, new VerdenJournalPayload(data));
    }

    static void handle(ServerPlayerEntity player, String request) {
        String[] parts = request.split(":", 5);
        if (parts.length < 4) return;
        BlockPos pos;
        try {
            pos = BlockPos.fromLong(Long.parseLong(parts[2]));
        } catch (NumberFormatException invalid) {
            return;
        }
        // Só vale para quem está de fato diante do cartaz.
        if (player.squaredDistanceTo(pos.toCenterPos()) > 64
                || !(player.getServerWorld().getBlockState(pos).getBlock() instanceof VerdenNoticeBoardBlock block)
                || !block.kind().equals(parts[1])) return;
        String action = parts[3], target = parts.length > 4 ? parts[4] : "";
        switch (action) {
            case "aceitar" -> accept(player, pos, target);
            case "ceu" -> {
                SkyService.open(player);
                return;
            }
            case "guilda" -> {
                // A conversa toma a tela: o quadro não reabre por cima dela.
                GuildService.handle(player, place(pos), pos, target, parts[0] + ":" + parts[1] + ":" + parts[2] + ":");
                // Sair não abre conversa nenhuma: aí o quadro se atualiza.
                if (!target.equals("sair")) return;
            }
            case "oficio" -> CareerService.handle(player, place(pos), pos, target);
            case "contratar" -> CompanionService.hire(player, target);
            case "chamar" -> CompanionService.call(player);
            case "receber" -> turnIn(player, pos, target);
            case "comunidade" -> {
                VerdenCommands.sendPanel(player, 4);
                return;
            }
            case "comprar" -> PropertyService.buy(player, target);
            case "ir" -> {
                FastTravelService.travel(player, target);
                return;
            }
            case "casa" -> {
                PropertyService.go(player, target);
                return;
            }
            default -> { return; }
        }
        open(player, pos, parts[1]);
    }

    // ------------------------------------------------------------------ quadro de contratos

    private static Location place(BlockPos pos) {
        return VerdenWorldMod.terrain().locations.stream()
                .filter(l -> !l.pending && (l.isSettlement() || "intersecao_rios".equals(l.id)))
                .min(Comparator.comparingDouble(l -> Math.hypot(l.x - pos.getX(), l.z - pos.getZ())))
                .filter(l -> Math.hypot(l.x - pos.getX(), l.z - pos.getZ()) <= 1500)
                .orElse(null);
    }

    /** Cada lugar tem seus próprios contratos, iguais em todos os quadros dele. */
    private static UUID contractId(Location place, int slot) {
        return UUID.nameUUIDFromBytes(("quadro:" + place.id + ":" + slot).getBytes(StandardCharsets.UTF_8));
    }

    private static QuestPolicy.Quest contract(ServerPlayerEntity player, Location place, int slot) {
        return QuestPolicy.offer(place.id, contractId(place, slot), ResidentDialogueService.today(player),
                ResidentDialogueService.destinations(place));
    }

    private static void board(ServerPlayerEntity player, BlockPos pos, NbtCompound data, NbtList rows, String prefix) {
        Location place = place(pos);
        data.putString("title", place == null ? "Quadro de avisos" : "Quadro de " + place.name);
        ErrandState state = ErrandState.get(player.getServerWorld());
        int active = state.active(player.getUuid()).size();
        data.putString("subtitle", "Contratos em andamento: " + active + " de " + QuestPolicy.MAX_ACTIVE);
        if (place != null) {
            // Quem já tem ofício vê o expediente no alto; as vagas ficam depois dos contratos.
            if (CareerService.hired(player)) CareerService.rows(player, place, rows, prefix);
            if (GuildService.active(player)) GuildService.rows(player, place, rows, prefix);
            // Primeiro o que já dá para resolver aqui.
            for (ErrandState.Active errand : state.active(player.getUuid())) {
                if (QuestPolicy.DELIVERY.equals(errand.kind()) && errand.settlement().equals(place.id))
                    ParcelService.give(player, ParcelService.errandKey(errand), ParcelService.name(errand.target()),
                            place.name);
                if (!settledHere(errand, place)) continue;
                rows.add(row(QuestProgressService.describe(errand), "", QuestProgressService.describe(errand),
                        prefix + "receber:" + errand.giver(),
                        QuestPolicy.DELIVERY.equals(errand.kind()) ? "Entregar" : "Receber", 0xFFB9D99A));
            }
            long day = ResidentDialogueService.today(player);
            for (int slot = 0; slot < CONTRACTS; slot++) {
                UUID id = contractId(place, slot);
                if (state.from(player.getUuid(), id) != null || state.doneToday(player.getUuid(), id, day)) continue;
                QuestPolicy.Quest quest = contract(player, place, slot);
                rows.add(row(headline(quest), quest.monters() + " Mønters", quest.request(),
                        active < QuestPolicy.MAX_ACTIVE ? prefix + "aceitar:" + slot : "",
                        "Aceitar", 0xFFF0EEE8));
            }
            var news = PlayerProgressState.get(player.getServerWorld())
                    .regionalNews(place.region, ResidentDialogueService.today(player), 1);
            if (!news.isEmpty())
                rows.add(row("Aviso: " + news.get(0).event().title(), "", news.get(0).event().title(), "", "", 0xFFFFDFA2));
        }
        if (place != null && !GuildService.active(player)) GuildService.rows(player, place, rows, prefix);
        if (place != null && !CareerService.hired(player)) CareerService.rows(player, place, rows, prefix);
        if (place != null) rows.add(row("O Céu de Verden", "", "Suas habilidades acendem estrelas.",
                prefix + "ceu:abrir", "Olhar", 0xFF9CB8F0));
        companions(player, rows, prefix);
        if (place != null)
            for (var wanted : io.github.lukvi.verdenworld.player.CrimeState.get(player.getServerWorld())
                    .wantedIn(place.id))
                rows.add(row("PROCURADO: " + wanted.name(),
                        io.github.lukvi.verdenworld.core.CrimePolicy.fine(wanted.points()) + " Mønters",
                        io.github.lukvi.verdenworld.core.CrimePolicy.starsText(wanted.points())
                                + " Recompensa pela captura.", "", "", 0xFFFF8A8A));
        rows.add(row("Pedidos da comunidade", "", "Mantimentos e materiais que o povo está pedindo.",
                prefix + "comunidade", "Ver", 0xFFBFD9E5));
    }

    /** Quem se oferece para viajar junto, ou o chamado para quem já acompanha. */
    private static void companions(ServerPlayerEntity player, NbtList rows, String prefix) {
        var mine = CompanionService.of(player);
        if (mine != null) {
            rows.add(row("Chamar " + mine.name(), "", "Se vocês se perderam um do outro, " + mine.name()
                    + " vem até aqui.", prefix + "chamar", "Chamar", 0xFFE8C7A0));
            return;
        }
        for (int i = 0; i < CompanionPolicy.ALL.size(); i++) {
            var companion = CompanionPolicy.ALL.get(i);
            rows.add(row("Companhia: " + companion.name() + ", " + companion.trade(),
                    CompanionPolicy.HIRE_PRICE + " Mønters", companion.pitch(), prefix + "contratar:" + i,
                    "Contratar", 0xFFE8C7A0));
        }
    }

    private static boolean settledHere(ErrandState.Active errand, Location place) {
        if (QuestPolicy.DELIVERY.equals(errand.kind())) return errand.target().equals(place.id);
        return errand.giver().equals(contractId(place, 0)) || errand.giver().equals(contractId(place, 1))
                || errand.giver().equals(contractId(place, 2));
    }

    private static String headline(QuestPolicy.Quest quest) {
        return switch (quest.kind()) {
            case QuestPolicy.HUNT -> "Caçada: " + quest.amount() + " " + QuestPolicy.preyName(quest.target());
            case QuestPolicy.DELIVERY -> {
                Location to = VerdenWorldMod.terrain().byId.get(quest.target());
                yield "Entrega para " + (to == null ? "outro povoado" : to.name);
            }
            default -> "Procura-se: " + quest.amount() + " × "
                    + Registries.ITEM.get(Identifier.of(quest.itemId())).getName().getString();
        };
    }

    private static void accept(ServerPlayerEntity player, BlockPos pos, String target) {
        Location place = place(pos);
        int slot = target.length() == 1 ? target.charAt(0) - '0' : -1;
        if (place == null || slot < 0 || slot >= CONTRACTS) return;
        ErrandState state = ErrandState.get(player.getServerWorld());
        UUID id = contractId(place, slot);
        if (state.from(player.getUuid(), id) != null || state.active(player.getUuid()).size() >= QuestPolicy.MAX_ACTIVE
                || state.doneToday(player.getUuid(), id, ResidentDialogueService.today(player))) return;
        QuestPolicy.Quest quest = contract(player, place, slot);
        state.accept(player.getUuid(), new ErrandState.Active(id, place.id, quest.kind(), quest.itemId(),
                quest.target(), quest.amount(), 0, quest.monters(), quest.experience()));
        if (QuestPolicy.DELIVERY.equals(quest.kind()))
            ParcelService.give(player, "encargo:" + id, ParcelService.name(quest.target()), place.name);
        player.sendMessage(Text.literal("Contrato aceito. " + (QuestPolicy.DELIVERY.equals(quest.kind())
                ? "A encomenda está com você: entregue num balcão, a um morador ou no quadro do destino."
                : QuestPolicy.HUNT.equals(quest.kind()) ? "As presas rondam o campo marcado; volte a este quadro depois."
                : "Volte a este quadro quando terminar.") + " Marcado no mapa (M)."), false);
    }

    private static void turnIn(ServerPlayerEntity player, BlockPos pos, String giver) {
        Location place = place(pos);
        if (place == null) return;
        ErrandState.Active errand = ErrandState.get(player.getServerWorld()).active(player.getUuid()).stream()
                .filter(e -> e.giver().toString().equals(giver) && settledHere(e, place)).findFirst().orElse(null);
        if (errand == null) return;
        if (QuestPolicy.HUNT.equals(errand.kind()) && errand.progress() < errand.amount()) {
            player.sendMessage(Text.literal("Ainda não. Você derrubou " + errand.progress() + " de "
                    + errand.amount() + "."), false);
            return;
        }
        if (QuestPolicy.DELIVERY.equals(errand.kind())
                && !ParcelService.has(player, ParcelService.errandKey(errand))) {
            player.sendMessage(Text.literal("Cadê o pacote? Pegue outro no quadro ou com quem o mandou."), false);
            return;
        }
        if (QuestPolicy.FETCH.equals(errand.kind())) {
            int available = ResidentDialogueService.available(player, errand);
            if (available < errand.amount()) {
                player.sendMessage(Text.literal("Ainda falta. Você tem " + available + " de " + errand.amount() + "."), false);
                return;
            }
            ResidentDialogueService.consume(player, errand);
        }
        int monters = ResidentDialogueService.reward(player, errand, place);
        player.sendMessage(Text.literal("Contrato cumprido: " + monters + " Mønters."), false);
        MailService.send(player, QuestPolicy.HUNT.equals(errand.kind()) ? io.github.lukvi.verdenworld.core.MailPolicy.Kind.HUNT
                        : QuestPolicy.DELIVERY.equals(errand.kind()) ? io.github.lukvi.verdenworld.core.MailPolicy.Kind.DELIVERY
                        : io.github.lukvi.verdenworld.core.MailPolicy.Kind.FETCH,
                "Um morador grato", place.name, "");
    }

    // ------------------------------------------------------------------ cartaz e posto

    private static void estate(ServerPlayerEntity player, NbtCompound data, NbtList rows, String prefix) {
        NbtCompound estate = new NbtCompound();
        PropertyService.describe(player, estate);
        String place = estate.getString("estate_place");
        data.putString("title", place.isEmpty() ? "Casas e lotes" : "Casas e lotes em " + place);
        data.putString("subtitle", "Clique numa linha para ver o preço");
        NbtList offers = estate.getList("estate", net.minecraft.nbt.NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < offers.size(); i++) {
            NbtCompound offer = offers.getCompound(i);
            boolean owned = offer.getBoolean("owned");
            rows.add(row(offer.getString("text"), owned ? "seu" : offer.getString("info"),
                    owned ? "Já é seu. Fica em " + offer.getString("info") + "; o posto da diligência leva até lá."
                            : offer.getString("text") + " — " + offer.getString("info"),
                    owned ? "" : prefix + "comprar:" + offer.getString("request").substring(PropertyService.BUY.length()),
                    "Comprar", owned ? 0xFFB9D99A : 0xFFF0EEE8));
        }
    }

    private static void coach(ServerPlayerEntity player, NbtCompound data, NbtList rows, String prefix) {
        data.putString("title", "Posto da diligência");
        data.putString("subtitle", "Escolha o destino. Não se viaja com perigo por perto.");
        for (PropertyState.Property property : PropertyState.get(player.getServerWorld()).ownedBy(player.getUuid())) {
            Location at = VerdenWorldMod.terrain().byId.get(property.settlement());
            String name = property.kind() + " em " + (at == null ? property.settlement() : at.name);
            rows.add(travelRow(player, "⌂ " + name, name, property.doorX(), property.doorZ(),
                    prefix + "casa:" + property.id(), 0xFFB9D99A));
        }
        PlayerProgressState progress = PlayerProgressState.get(player.getServerWorld());
        var discovered = java.util.Arrays.asList(progress.discoveredLocationIds(player.getUuid()));
        var targets = ErrandState.get(player.getServerWorld()).active(player.getUuid()).stream()
                .map(ErrandState.Active::destination).toList();
        VerdenWorldMod.terrain().locations.stream()
                .filter(l -> FastTravelPolicy.allowed(discovered.contains(l.id) || targets.contains(l.id),
                        l.isCapital(), l.pending))
                // O lugar onde o jogador já está não é destino.
                .filter(l -> Math.hypot(l.x - player.getX(), l.z - player.getZ()) > 150)
                .sorted(Comparator.comparingDouble(l -> Math.hypot(l.x - player.getX(), l.z - player.getZ())))
                .forEach(l -> rows.add(travelRow(player, (l.isCapital() ? "★ " : "• ") + l.name, l.name, l.x, l.z,
                        prefix + "ir:" + l.id, 0xFFF0EEE8)));
    }

    private static NbtCompound travelRow(ServerPlayerEntity player, String text, String name, int x, int z,
                                         String request, int color) {
        double metres = Math.hypot(x - player.getX(), z - player.getZ());
        int price = FastTravelPolicy.price(metres, player.isCreative());
        String info = (metres < 1000 ? Math.round(metres) + " m" : Math.round(metres / 1000) + " km")
                + " · " + (price == 0 ? "grátis" : price + " Mønters");
        NbtCompound row = row(text, info, name + " — " + info, request, "Viajar", color);
        row.putBoolean("close", true);
        return row;
    }

    private static NbtCompound row(String text, String info, String detail, String request, String action, int color) {
        NbtCompound row = new NbtCompound();
        row.putString("text", text);
        row.putString("info", info);
        row.putString("detail", detail);
        row.putString("request", request);
        row.putString("action", action);
        row.putInt("color", color);
        row.putBoolean("close", request.endsWith(":comunidade"));
        return row;
    }
}
