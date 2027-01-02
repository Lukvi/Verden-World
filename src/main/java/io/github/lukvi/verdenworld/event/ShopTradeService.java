package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.clothing.TailorGoods;
import io.github.lukvi.verdenworld.core.DailyRoutine;
import io.github.lukvi.verdenworld.core.DicePolicy;
import io.github.lukvi.verdenworld.core.GossipPolicy;
import io.github.lukvi.verdenworld.core.JobPolicy;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.RumorPolicy;
import io.github.lukvi.verdenworld.core.ShopCatalog;
import io.github.lukvi.verdenworld.core.ShopPolicy;
import io.github.lukvi.verdenworld.core.ShopUi;
import io.github.lukvi.verdenworld.core.TavernLifePolicy;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.network.VerdenJournalPayload;
import io.github.lukvi.verdenworld.core.QuestPolicy;
import io.github.lukvi.verdenworld.player.ErrandState;
import io.github.lukvi.verdenworld.player.ShopJobState;
import io.github.lukvi.verdenworld.world.ShopSpots;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Compra e venda no balcão. Tudo é conferido no servidor. */
public final class ShopTradeService {
    /** Prefixo dos pedidos vindos da tela da loja. */
    public static final String PREFIX = "loja:";
    static final String TRADE = "verden_oficio:";
    static final String SIGN = "verden_placa:";
    private static final String SOLD = "verden_vendas:";
    static final String SHOP = "verden_loja:";
    static final String TOWN = "verden_cidade:";
    static final String TAVERN = "verden_casa_de_bebida";
    /** Gente da taverna que não é o taverneiro: quem joga dados e quem pede ajuda. */
    static final String ROLE = "verden_papel:";
    static final String HOUSE = "verden_casa:";
    private static final String WON = "verden_dados:";

    private ShopTradeService() { }

    static void open(ServerPlayerEntity player, VerdenResidentEntity keeper, String message) {
        String role = tag(keeper, ROLE, "");
        StampService.visit(player, keeper);
        String view = role.equals("dados") ? "dados" : role.equals("pedido") ? "trabalho" : "balcao";
        // Há algo para resolver aqui: o balcão já abre no assunto.
        if (view.equals("balcao") && message.isEmpty() && tabs(player, keeper).contains("trabalho")
                && somethingHere(player, keeper)) view = "trabalho";
        open(player, keeper, view, message, null);
    }

    /** Quem atende no balcão: é a única pessoa que compra e vende. */
    private static boolean counterKeeper(VerdenResidentEntity keeper) {
        return !tag(keeper, SHOP, "").isEmpty() || keeper.getCommandTags().contains("verden_market_vendor");
    }

    /** Na loja o trabalho se pede no balcão; na taverna, só aparece lá o que já é para entregar ali. */
    private static List<String> tabs(ServerPlayerEntity player, VerdenResidentEntity keeper) {
        if (!counterKeeper(keeper)) return List.of();
        if (tag(keeper, TRADE, "").equals("TAILOR")) return List.of("balcao", "roupas", "atelie", "trabalho");
        if (keeper.getCommandTags().contains("verden_market_vendor")) return List.of();
        if (!keeper.getCommandTags().contains(TAVERN)) return List.of("balcao", "trabalho");
        ShopJobState.Worker worker = ShopJobState.get(player.getServerWorld()).of(player.getUuid());
        // A taverna recebe o que é para ela: encomendas e o pedido que saiu de uma das suas mesas.
        boolean delivery = worker.job != null && (worker.job.delivery() && worker.job.destination() == shop(keeper)
                || worker.origin == shop(keeper)) || pendingParcel(player, keeper) != null;
        List<String> tabs = new ArrayList<>(List.of("balcao"));
        if (rooms(keeper) != null) tabs.add("quarto");
        if (delivery) tabs.add("trabalho");
        tabs.add("propria");
        return tabs;
    }

    /** Entrega de quadro ou de morador destinada a esta cidade: qualquer balcão dela recebe. */
    private static ErrandState.Active pendingParcel(ServerPlayerEntity player, VerdenResidentEntity keeper) {
        String town = tag(keeper, TOWN, "");
        return ErrandState.get(player.getServerWorld()).active(player.getUuid()).stream()
                .filter(e -> QuestPolicy.DELIVERY.equals(e.kind()) && e.target().equals(town)).findFirst().orElse(null);
    }

    private static boolean somethingHere(ServerPlayerEntity player, VerdenResidentEntity keeper) {
        if (pendingParcel(player, keeper) != null) return true;
        ShopJobState.Worker worker = ShopJobState.get(player.getServerWorld()).of(player.getUuid());
        if (worker.job == null) return false;
        if (worker.job.delivery()) return worker.job.destination() == shop(keeper);
        Item item = item(worker.job.item());
        return worker.origin == shop(keeper) && item != null && count(player, item) >= worker.job.count();
    }

    private static ShopSpots.Rooms rooms(VerdenResidentEntity keeper) {
        BlockPos counter = BlockPos.fromLong(shop(keeper));
        return ShopSpots.rooms(VerdenWorldMod.terrain(), tag(keeper, TOWN, ""), counter.getX(), counter.getY(),
                counter.getZ());
    }

    private static long day(ServerPlayerEntity player) {
        return player.getServerWorld().getServer().getOverworld().getTimeOfDay() / 24000L;
    }

    private static long shop(VerdenResidentEntity keeper) {
        // A banca da praça não tem balcão de casa: o lugar dela a identifica.
        if (keeper.getCommandTags().contains("verden_market_vendor")) return keeper.getBlockPos().asLong();
        try {
            return Long.parseLong(tag(keeper, SHOP, tag(keeper, HOUSE, "0")));
        } catch (NumberFormatException invalid) {
            return 0;
        }
    }

    private static void open(ServerPlayerEntity player, VerdenResidentEntity keeper, String view, String message,
                             int[] dice) {
        ShopJobState.Worker worker = ShopJobState.get(player.getServerWorld()).of(player.getUuid());
        int done = worker.done.getOrDefault(shop(keeper), 0);
        NbtList goods = new NbtList();
        boolean shady = role(keeper, "contrabando");
        for (ShopCatalog.Good good : goods(keeper, view)) {
            Item item = item(good.item());
            NbtCompound e = new NbtCompound();
            e.putString("id", good.item());
            e.putInt("count", good.count());
            e.putInt("price", shady ? good.price() : JobPolicy.price(good, done));
            e.putInt("buyback", shady ? 0 : good.buyback());
            e.putInt("owned", count(player, item));
            goods.add(e);
        }
        List<String> text = new ArrayList<>();
        List<String[]> actions = new ArrayList<>();
        switch (view) {
            case "trabalho" -> work(player, keeper, worker, text, actions);
            case "dados" -> {
                text.add("Dois dados para cada um. Maior soma leva; empate é da casa. Quanto vai apostar?");
                for (int stake : DicePolicy.STAKES)
                    actions.add(new String[] {"apostar:" + stake, "Apostar " + stake});
            }
            case "roupas" -> {
                actions.add(new String[] {"conjunto@roupas:0", "Conjunto completo -15%"});
            }
            case "atelie" -> {
                actions.add(new String[] {"conjunto@atelie:0", "Conjunto -15%"});
                actions.add(new String[] {"retirar@atelie:0", "Retirar"});
                actions.add(new String[] {"cor@atelie:0", "Cor: " + TailorGoods.colorName(player)});
                if (message.isEmpty()) message = "Sob medida: pague agora, retire em 5 minutos.";
            }
            case "quarto" -> InnService.describe(player, BlockPos.fromLong(shop(keeper)), text, actions);
            case "propria" -> OwnTavernService.describe(player, text, actions);
            default -> { }
        }
        if (message.isEmpty() && view.equals("balcao") && keeper.getCommandTags().contains("verden_market_vendor")
                && !keeper.getCommandTags().contains(PeddlerService.TAG))
            message = "Agache e clique para o mercado regional.";
        if (message.isEmpty() && view.equals("balcao") && JobPolicy.discountPercent(done) > 0)
            message = "Freguês da casa: " + JobPolicy.discountPercent(done) + "% de desconto.";
        else if (message.isEmpty() && view.equals("balcao") && keeper.getCommandTags().contains(TAVERN)
                && counterKeeper(keeper) && OwnTavernService.inviting(player))
            message = "Quer uma taverna sua? Veja a aba Taverna.";
        else if (message.isEmpty() && view.equals("balcao") && keeper.getCommandTags().contains(TAVERN))
            message = "Dados e pedidos? Procure nas mesas.";
        if (message.isEmpty() && tag(keeper, TRADE, "").equals("TAILOR") && !view.equals("trabalho"))
            message = TailorGoods.comment(player, tag(keeper, TOWN, ""));
        if (message.isEmpty() && view.equals("balcao")) message = "Agache e clique para só conversar.";
        NbtCompound data = new NbtCompound();
        data.putString("screen", "comercio");
        data.putUuid("keeper", keeper.getUuid());
        data.putString("title", shady ? ShopUi.SHADY_TITLE : tag(keeper, SIGN, "Loja"));
        if (shady && message.isEmpty()) data.putString("message", "Fale baixo. Nada disso esteve aqui.");
        data.putString("name", keeper.getName().getString());
        if (!data.contains("message")) data.putString("message", message);
        data.putString("view", view);
        NbtList tabList = new NbtList();
        tabs(player, keeper).forEach(tab -> tabList.add(NbtString.of(tab)));
        data.put("tabs", tabList);
        data.putInt("money", count(player, VerdenWorldMod.MONTER));
        data.put("goods", goods);
        NbtList paragraphs = new NbtList();
        text.forEach(line -> paragraphs.add(NbtString.of(line)));
        data.put("text", paragraphs);
        NbtList buttons = new NbtList();
        for (String[] action : actions) {
            NbtCompound a2 = new NbtCompound();
            a2.putString("id", action[0]);
            a2.putString("label", action[1]);
            buttons.add(a2);
        }
        data.put("actions", buttons);
        if (dice != null) data.putIntArray("dice", dice);
        ServerPlayNetworking.send(player, new VerdenJournalPayload(data));
    }

    private static List<ShopCatalog.Good> goods(VerdenResidentEntity keeper) {
        return ShopCatalog.goods(tag(keeper, TRADE, "GROCER")).stream()
                .filter(good -> item(good.item()) != null).toList();
    }

    /** O balcão da casa ou, na alfaiataria, uma das araras de roupa. */
    private static List<ShopCatalog.Good> goods(VerdenResidentEntity keeper, String view) {
        if (role(keeper, "contrabando"))
            return TavernLifePolicy.contraband(shop(keeper),
                    TavernLifePolicy.night(keeper.getServer().getOverworld().getTimeOfDay()))
                    .stream().filter(good -> item(good.item()) != null).toList();
        if (view.equals("roupas") || view.equals("atelie"))
            return TailorGoods.goods(tag(keeper, TOWN, ""), view.equals("atelie"));
        if (!tag(keeper, TRADE, "").equals("TAILOR")) return goods(keeper);
        List<ShopCatalog.Good> counter = new java.util.ArrayList<>(goods(keeper));
        counter.addAll(TailorGoods.TRAVEL);
        return counter;
    }

    private static final String ORDER = "verden_encomenda|";

    /** Peça sob medida: fica anotada no jogador, com a hora em que estará pronta. */
    private static boolean order(ServerPlayerEntity player, String item) {
        if (player.getCommandTags().stream().anyMatch(t -> t.startsWith(ORDER + item + "|"))) return false;
        long ready = player.getServerWorld().getServer().getOverworld().getTime()
                + (player.getAbilities().creativeMode ? 0 : 6000);
        return player.addCommandTag(ORDER + item + "|" + ready + "|" + TailorGoods.color(player));
    }

    private static String collect(ServerPlayerEntity player) {
        long now = player.getServerWorld().getServer().getOverworld().getTime();
        int taken = 0, waiting = 0;
        for (String order : List.copyOf(player.getCommandTags())) {
            if (!order.startsWith(ORDER)) continue;
            String[] parts = order.split("\\|");
            if (Long.parseLong(parts[2]) > now) {
                waiting++;
                continue;
            }
            Item item = item(parts[1]);
            if (item != null) player.getInventory().offerOrDrop(TailorGoods.tailored(player, item,
                    parts.length > 3 ? Integer.parseInt(parts[3]) : 0xE2B446));
            player.removeCommandTag(order);
            taken++;
        }
        if (taken > 0) {
            sound(player);
            return "Aqui está, feito na sua medida!" + (waiting > 0 ? " Ainda costuro " + waiting + "." : "");
        }
        return waiting > 0 ? "Ainda estou costurando. Volte daqui a pouco." : "Você não tem encomendas.";
    }

    /** As quatro peças de uma vez, 15% mais baratas. */
    private static String outfit(ServerPlayerEntity player, VerdenResidentEntity keeper, String view) {
        boolean free = player.getAbilities().creativeMode, fine = view.equals("atelie");
        int done = ShopJobState.get(player.getServerWorld()).of(player.getUuid()).done.getOrDefault(shop(keeper), 0);
        List<ShopCatalog.Good> pieces = goods(keeper, view).subList(0, 4);
        int price = pieces.stream().mapToInt(good -> JobPolicy.price(good, done)).sum() * 85 / 100;
        if (fine && pieces.stream().anyMatch(good ->
                player.getCommandTags().stream().anyMatch(t -> t.startsWith(ORDER + good.item() + "|"))))
            return "Retire primeiro o que já encomendou.";
        if (!free && count(player, VerdenWorldMod.MONTER) < price) return "O conjunto sai por " + price + " Monters.";
        if (!free) remove(player, VerdenWorldMod.MONTER, price);
        for (ShopCatalog.Good good : pieces) {
            if (fine) order(player, good.item());
            else give(player, item(good.item()), 1);
        }
        sound(player);
        return fine ? "Medidas tiradas! O conjunto fica pronto em 5 minutos." : "Ficou ótimo em você!";
    }

    private static JobPolicy.Job offer(ServerPlayerEntity player, VerdenResidentEntity keeper) {
        long shop = shop(keeper);
        BlockPos here = BlockPos.fromLong(shop);
        List<JobPolicy.Destination> others = new ArrayList<>();
        for (ShopSpots.Shop other : ShopSpots.of(VerdenWorldMod.terrain(), tag(keeper, TOWN, ""))) {
            BlockPos there = new BlockPos(other.attendant().x(), other.attendant().y(), other.attendant().z());
            int distance = (int) Math.sqrt(here.getSquaredDistance(there));
            if (there.asLong() != shop && !other.sign().isEmpty() && distance < 260
                    && ShopPolicy.open(other.use().name(), DailyRoutine.minuteOfDay(player.getServerWorld().getTimeOfDay())))
                others.add(new JobPolicy.Destination(there.asLong(), other.sign().replace('|', ' '), distance));
        }
        return JobPolicy.offer(shop, day(player), tag(keeper, TRADE, "GROCER"), others);
    }

    private static void work(ServerPlayerEntity player, VerdenResidentEntity keeper, ShopJobState.Worker worker,
                             List<String> text, List<String[]> actions) {
        long shop = shop(keeper);
        ErrandState.Active parcel = counterKeeper(keeper) ? pendingParcel(player, keeper) : null;
        if (parcel != null) {
            text.add("Uma encomenda de " + ParcelService.name(parcel.settlement()) + "? Pode deixar comigo.");
            actions.add(new String[] {"receber:0", "Entregar"});
        }
        if (worker.job != null) {
            boolean here = worker.job.delivery() ? worker.job.destination() == shop : worker.origin == shop;
            if (worker.job.delivery() && worker.origin == shop && ParcelService.give(player,
                    ParcelService.shopKey(shop), worker.job.destinationName(), worker.originName))
                text.add("Perdeu o pacote? Aqui está outro igual.");
            if (here) {
                text.add(worker.job.delivery() ? "Uma encomenda de " + worker.originName + "? Estava esperando por ela."
                        : JobPolicy.describe(worker.job));
                actions.add(new String[] {"entregar:0", "Entregar"});
            } else {
                text.add(worker.job.delivery()
                        ? "Você ainda leva uma encomenda de " + worker.originName + " para "
                                + worker.job.destinationName() + "."
                        : "Você ainda deve um pedido a " + worker.originName + ": " + worker.job.count() + " × "
                                + JobPolicy.itemName(worker.job.item()) + ".");
            }
            actions.add(new String[] {"desistir:0", "Desistir"});
            return;
        }
        if (worker.lastDay.getOrDefault(shop, -1L) == day(player)) {
            text.add("Por hoje está tudo em ordem, obrigado. Passe amanhã.");
        } else if (worker.day == day(player) && worker.today >= JobPolicy.PER_DAY) {
            text.add("Você já trabalhou bastante hoje. Descanse e volte amanhã.");
        } else {
            text.add(JobPolicy.describe(offer(player, keeper)));
            actions.add(new String[] {"aceitar:0", "Aceitar"});
        }
        int done = worker.done.getOrDefault(shop, 0);
        text.add("Trabalhos feitos para esta casa: " + done + ". Com 3 você ganha 10% de desconto; com 8, 20%.");
    }

    /** O boato que corre em {@code town} hoje; {@code seed} muda de boca em boca. */
    static String rumor(ServerPlayerEntity player, BlockPos here, String town, int seed) {
        List<Location> places = VerdenWorldMod.terrain().locations.stream()
                .filter(place -> !place.pending && !place.id.equals(town)
                        && Math.hypot(place.x - here.getX(), place.z - here.getZ()) < 4000).toList();
        if (places.isEmpty()) return "Hoje ninguém contou nada que preste.";
        int mix = seed * 31 + (int) day(player);
        Location place = places.get(Math.floorMod(mix, places.size()));
        return RumorPolicy.rumor(place.name, place.x - here.getX(), place.z - here.getZ(), mix);
    }

    static void handle(ServerPlayerEntity player, String request) {
        String[] parts = request.substring(PREFIX.length()).split(":");
        if (parts.length != 3) return;
        try {
            if (!(player.getServerWorld().getEntity(UUID.fromString(parts[1])) instanceof VerdenResidentEntity keeper)
                    || !keeper.isAlive() || tag(keeper, TRADE, "").isEmpty()
                    || keeper.squaredDistanceTo(player) > 8 * 8) return;
            boolean dice = tag(keeper, ROLE, "").equals("dados");
            // "comprar@atelie": a ação e a arara de onde veio.
            String[] action = parts[0].split("@", 2);
            String view = action.length == 2 ? action[1] : "balcao";
            if (!view.equals("balcao") && !tabs(player, keeper).contains(view)) return;
            switch (action[0]) {
                case "conjunto" -> {
                    if (!view.equals("balcao")) open(player, keeper, view, outfit(player, keeper, view), null);
                }
                case "alugar" -> {
                    ShopSpots.Rooms place = view.equals("quarto") ? rooms(keeper) : null;
                    if (place != null) open(player, keeper, view,
                            InnService.rent(player, BlockPos.fromLong(shop(keeper)), place), null);
                }
                case "bau" -> {
                    if (view.equals("quarto")) InnService.openChest(player, BlockPos.fromLong(shop(keeper)));
                }
                case "cor" -> {
                    if (!view.equals("atelie")) return;
                    TailorGoods.nextColor(player);
                    open(player, keeper, view, "Detalhes em " + TailorGoods.colorName(player).toLowerCase(java.util.Locale.ROOT)
                            + " nas próximas encomendas.", null);
                }
                case "retirar" -> {
                    if (view.equals("atelie")) open(player, keeper, view, collect(player), null);
                }
                case "abrir" -> {
                    if (view.equals("propria"))
                        open(player, keeper, view, OwnTavernService.accept(player, tag(keeper, TOWN, "")), null);
                }
                case "tabuleta" -> {
                    if (view.equals("propria")) open(player, keeper, view, OwnTavernService.lend(player), null);
                }
                case "ver" -> {
                    if (tabs(player, keeper).contains(parts[2])) open(player, keeper, parts[2], "", null);
                }
                case "comprar", "vender" -> {
                    List<ShopCatalog.Good> goods = goods(keeper, view);
                    int index = Integer.parseInt(parts[2]);
                    boolean buying = action[0].equals("comprar"), shady = role(keeper, "contrabando") && buying;
                    if (!(counterKeeper(keeper) || shady) || index < 0 || index >= goods.size()) return;
                    keeper.swingHand(Hand.MAIN_HAND);
                    ShopCatalog.Good good = goods.get(index);
                    String reply = !buying ? sell(player, good)
                            : view.equals("atelie") ? commission(player, keeper, good) : buy(player, keeper, good);
                    boolean raid = shady && reply.startsWith("Feito") && TavernLifeService.raid(player, keeper);
                    open(player, keeper, view, raid ? "Batida! Some daqui!" : reply, null);
                    if (raid) keeper.discard();
                }
                case "aceitar" -> {
                    if (!dice) open(player, keeper, "trabalho", accept(player, keeper), null);
                }
                case "entregar" -> {
                    if (!dice) open(player, keeper, "trabalho", deliver(player, keeper), null);
                }
                case "receber" -> {
                    ErrandState.Active parcel = counterKeeper(keeper) ? pendingParcel(player, keeper) : null;
                    if (parcel == null) return;
                    String reply = !ParcelService.has(player, ParcelService.errandKey(parcel))
                            ? "Cadê o pacote? Volte a " + ParcelService.name(parcel.settlement()) + " que eles dão outro."
                            : "Chegou certinho. Aqui estão seus " + ResidentDialogueService.reward(player, parcel,
                                    VerdenWorldMod.terrain().byId.get(parcel.target())) + " Monters.";
                    open(player, keeper, "trabalho", reply, null);
                }
                case "desistir" -> {
                    if (dice) return;
                    ShopJobState state = ShopJobState.get(player.getServerWorld());
                    ShopJobState.Worker quitter = state.of(player.getUuid());
                    if (quitter.job != null && quitter.job.delivery())
                        ParcelService.take(player, ParcelService.shopKey(quitter.origin));
                    quitter.job = null;
                    state.markDirty();
                    open(player, keeper, "trabalho", "Tudo bem, fica para outra vez.", null);
                }
                case "apostar" -> {
                    if (dice) bet(player, keeper, Integer.parseInt(parts[2]));
                }
                default -> { }
            }
        } catch (IllegalArgumentException invalid) {
            // Pedido malformado: ignora.
        }
    }

    private static String accept(ServerPlayerEntity player, VerdenResidentEntity keeper) {
        ShopJobState state = ShopJobState.get(player.getServerWorld());
        ShopJobState.Worker worker = state.of(player.getUuid());
        long shop = shop(keeper), today = day(player);
        if (worker.day != today) {
            worker.day = today;
            worker.today = 0;
        }
        if (worker.job != null || worker.today >= JobPolicy.PER_DAY
                || worker.lastDay.getOrDefault(shop, -1L) == today) return "";
        worker.job = offer(player, keeper);
        worker.origin = shop;
        worker.originName = tag(keeper, SIGN, "Loja");
        worker.accepted = player.getServerWorld().getServer().getOverworld().getTime();
        worker.today++;
        state.markDirty();
        if (!worker.job.delivery()) return "Combinado! Marquei esta casa no seu mapa (M).";
        ParcelService.give(player, ParcelService.shopKey(shop), worker.job.destinationName(), worker.originName);
        return "A encomenda está com você, e o destino no mapa (M). Se chegar depressa, há gorjeta.";
    }

    private static String deliver(ServerPlayerEntity player, VerdenResidentEntity keeper) {
        ShopJobState state = ShopJobState.get(player.getServerWorld());
        ShopJobState.Worker worker = state.of(player.getUuid());
        JobPolicy.Job job = worker.job;
        if (job == null || (job.delivery() ? job.destination() : worker.origin) != shop(keeper)) return "";
        int tip = job.delivery() && expressLeft(player, worker) > 0 ? JobPolicy.tip(job.reward()) : 0;
        if (job.delivery()) {
            String key = ParcelService.shopKey(worker.origin);
            if (!ParcelService.has(player, key))
                return "Cadê o pacote? Volte a " + worker.originName + " que eles dão outro.";
            ParcelService.take(player, key);
        } else {
            Item item = item(job.item());
            if (item == null || count(player, item) < job.count()) return "Ainda falta mercadoria.";
            remove(player, item, job.count());
        }
        give(player, VerdenWorldMod.MONTER, job.reward() + tip);
        var town = VerdenWorldMod.terrain().byId.get(tag(keeper, TOWN, ""));
        MailService.send(player, job.delivery() ? io.github.lukvi.verdenworld.core.MailPolicy.Kind.SHOP_DELIVERY
                        : io.github.lukvi.verdenworld.core.MailPolicy.Kind.SHOP_GOODS,
                worker.originName, town == null ? "Verden" : town.name,
                job.delivery() ? job.destinationName() : "");
        // A fama vai para quem pediu o trabalho.
        worker.done.merge(worker.origin, 1, Integer::sum);
        worker.lastDay.put(worker.origin, day(player));
        worker.job = null;
        state.markDirty();
        sound(player);
        GossipService.record(player, keeper.getBlockPos(), GossipPolicy.Deed.JOB);
        return "Muito obrigado! Aqui estão seus " + job.reward() + " Monters"
                + (tip > 0 ? ", e mais " + tip + " pela pressa." : ".");
    }

    /** Quanto falta, em ticks, para a entrega ainda render gorjeta; zero ou menos quando passou. */
    static long expressLeft(ServerPlayerEntity player, ShopJobState.Worker worker) {
        if (worker.job == null || !worker.job.delivery() || worker.accepted == 0) return 0;
        double blocks = Math.sqrt(BlockPos.fromLong(worker.origin)
                .getSquaredDistance(BlockPos.fromLong(worker.job.destination())));
        return worker.accepted + JobPolicy.expressTicks(blocks)
                - player.getServerWorld().getServer().getOverworld().getTime();
    }

    private static void bet(ServerPlayerEntity player, VerdenResidentEntity keeper, int stake) {
        int won = counter(player, WON);
        if (!DicePolicy.allowed(stake, count(player, VerdenWorldMod.MONTER), won)) {
            open(player, keeper, "dados", won + stake > DicePolicy.DAILY_WINNINGS
                    ? "A banca não aceita mais suas apostas hoje." : "Faltam Monters.", null);
            return;
        }
        var random = player.getRandom();
        int[] dice = {1 + random.nextInt(6), 1 + random.nextInt(6), 1 + random.nextInt(6), 1 + random.nextInt(6)};
        boolean win = DicePolicy.wins(dice[0], dice[1], dice[2], dice[3]);
        if (win) {
            give(player, VerdenWorldMod.MONTER, stake);
            setCounter(player, WON, won + stake);
            if (won + stake >= DicePolicy.DAILY_WINNINGS / 2)
                GossipService.record(player, keeper.getBlockPos(), GossipPolicy.Deed.DICE);
        } else {
            remove(player, VerdenWorldMod.MONTER, stake);
        }
        player.playSoundToPlayer(SoundEvents.BLOCK_BONE_BLOCK_PLACE, SoundCategory.PLAYERS, 0.8F, 1.4F);
        open(player, keeper, "dados", win ? "Você ganhou " + stake + " Monters!" : "A casa leva " + stake + ".", dice);
    }

    /** Um total por dia do mundo, guardado no próprio jogador. */
    private static int counter(ServerPlayerEntity player, String prefix) {
        String[] last = tag(player.getCommandTags(), prefix, "").split("_");
        return last.length == 2 && last[0].equals(Long.toString(day(player))) ? Integer.parseInt(last[1]) : 0;
    }

    private static void setCounter(ServerPlayerEntity player, String prefix, int value) {
        player.getCommandTags().removeIf(old -> old.startsWith(prefix));
        player.addCommandTag(prefix + day(player) + "_" + value);
    }

    private static String buy(ServerPlayerEntity player, VerdenResidentEntity keeper, ShopCatalog.Good good) {
        boolean free = player.getAbilities().creativeMode;
        int price = role(keeper, "contrabando") ? good.price() : JobPolicy.price(good,
                ShopJobState.get(player.getServerWorld()).of(player.getUuid()).done.getOrDefault(shop(keeper), 0));
        if (!free && count(player, VerdenWorldMod.MONTER) < price) return "Faltam Monters.";
        if (!free) remove(player, VerdenWorldMod.MONTER, price);
        give(player, item(good.item()), good.count());
        sound(player);
        return "Feito! Volte sempre.";
    }

    private static String commission(ServerPlayerEntity player, VerdenResidentEntity keeper,
                                     ShopCatalog.Good good) {
        boolean free = player.getAbilities().creativeMode;
        int price = JobPolicy.price(good,
                ShopJobState.get(player.getServerWorld()).of(player.getUuid()).done.getOrDefault(shop(keeper), 0));
        if (!free && count(player, VerdenWorldMod.MONTER) < price) return "Faltam Monters.";
        if (!order(player, good.item())) return "Essa peça já está na minha mesa.";
        if (!free) remove(player, VerdenWorldMod.MONTER, price);
        sound(player);
        return "Medidas tiradas! Fica pronta em 5 minutos.";
    }

    private static String sell(ServerPlayerEntity player, ShopCatalog.Good good) {
        Item item = item(good.item());
        if (good.buyback() <= 0) return "Isso eu não compro.";
        if (count(player, item) < good.count()) return "Traga pelo menos " + good.count() + ".";
        int sold = counter(player, SOLD);
        if (sold + good.buyback() > ShopCatalog.DAILY_SALES) return "Por hoje já compramos demais de você.";
        remove(player, item, good.count());
        give(player, VerdenWorldMod.MONTER, good.buyback());
        setCounter(player, SOLD, sold + good.buyback());
        sound(player);
        return "Negócio fechado: " + good.buyback() + " Monters.";
    }

    private static void sound(ServerPlayerEntity player) {
        player.playSoundToPlayer(SoundEvents.ENTITY_VILLAGER_TRADE, SoundCategory.NEUTRAL, 0.5F, 1.1F);
    }

    private static boolean role(VerdenResidentEntity keeper, String role) {
        return tag(keeper, ROLE, "").equals(role);
    }

    private static String tag(VerdenResidentEntity keeper, String prefix, String fallback) {
        return tag(keeper.getCommandTags(), prefix, fallback);
    }

    private static String tag(java.util.Set<String> tags, String prefix, String fallback) {
        for (String tag : tags) if (tag.startsWith(prefix)) return tag.substring(prefix.length());
        return fallback;
    }

    private static Item item(String id) {
        return Registries.ITEM.getOrEmpty(Identifier.of(id)).orElse(null);
    }

    /** Peças gastas ou encantadas não entram na conta: ninguém as vende sem querer. */
    private static boolean plain(ItemStack stack, Item item) {
        return stack.isOf(item) && !stack.isDamaged() && !stack.hasEnchantments();
    }

    static int count(ServerPlayerEntity player, Item item) {
        int count = 0;
        for (int slot = 0; slot < player.getInventory().size(); slot++) {
            ItemStack stack = player.getInventory().getStack(slot);
            if (plain(stack, item)) count += stack.getCount();
        }
        return count;
    }

    static void remove(ServerPlayerEntity player, Item item, int amount) {
        for (int slot = 0; slot < player.getInventory().size() && amount > 0; slot++) {
            ItemStack stack = player.getInventory().getStack(slot);
            if (!plain(stack, item)) continue;
            int taken = Math.min(amount, stack.getCount());
            stack.decrement(taken);
            amount -= taken;
        }
        player.getInventory().markDirty();
    }

    static void give(ServerPlayerEntity player, Item item, int amount) {
        while (amount > 0) {
            ItemStack stack = new ItemStack(item);
            stack.setCount(Math.min(amount, stack.getMaxCount()));
            amount -= stack.getCount();
            player.getInventory().offerOrDrop(stack);
        }
    }
}
