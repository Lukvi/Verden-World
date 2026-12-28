package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.DailyRoutine;
import io.github.lukvi.verdenworld.core.DicePolicy;
import io.github.lukvi.verdenworld.core.JobPolicy;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.RumorPolicy;
import io.github.lukvi.verdenworld.core.ShopCatalog;
import io.github.lukvi.verdenworld.core.ShopPolicy;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.network.VerdenJournalPayload;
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
        String view = role.equals("dados") ? "dados" : role.equals("pedido") ? "trabalho" : "balcao";
        open(player, keeper, view, message, null);
    }

    /** Quem atende no balcão: é a única pessoa que compra e vende. */
    private static boolean counterKeeper(VerdenResidentEntity keeper) {
        return !tag(keeper, SHOP, "").isEmpty();
    }

    /** Na loja o trabalho se pede no balcão; na taverna, só aparece lá o que já é para entregar ali. */
    private static List<String> tabs(ServerPlayerEntity player, VerdenResidentEntity keeper) {
        if (!counterKeeper(keeper)) return List.of();
        if (!keeper.getCommandTags().contains(TAVERN)) return List.of("balcao", "trabalho");
        ShopJobState.Worker worker = ShopJobState.get(player.getServerWorld()).of(player.getUuid());
        return worker.job != null && worker.job.delivery() && worker.job.destination() == shop(keeper)
                ? List.of("balcao", "trabalho") : List.of();
    }

    private static long day(ServerPlayerEntity player) {
        return player.getServerWorld().getServer().getOverworld().getTimeOfDay() / 24000L;
    }

    private static long shop(VerdenResidentEntity keeper) {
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
        for (ShopCatalog.Good good : goods(keeper)) {
            Item item = item(good.item());
            NbtCompound e = new NbtCompound();
            e.putString("id", good.item());
            e.putInt("count", good.count());
            e.putInt("price", JobPolicy.price(good, done));
            e.putInt("buyback", good.buyback());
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
            default -> { }
        }
        if (message.isEmpty() && view.equals("balcao") && JobPolicy.discountPercent(done) > 0)
            message = "Freguês da casa: " + JobPolicy.discountPercent(done) + "% de desconto.";
        else if (message.isEmpty() && view.equals("balcao") && keeper.getCommandTags().contains(TAVERN))
            message = "Dados e pedidos? Procure nas mesas.";
        NbtCompound data = new NbtCompound();
        data.putString("screen", "comercio");
        data.putUuid("keeper", keeper.getUuid());
        data.putString("title", tag(keeper, SIGN, "Loja"));
        data.putString("name", keeper.getName().getString());
        data.putString("message", message);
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
        if (worker.job != null) {
            boolean here = worker.job.delivery() ? worker.job.destination() == shop : worker.origin == shop;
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
            switch (parts[0]) {
                case "ver" -> {
                    if (tabs(player, keeper).contains(parts[2])) open(player, keeper, parts[2], "", null);
                }
                case "comprar", "vender" -> {
                    List<ShopCatalog.Good> goods = goods(keeper);
                    int index = Integer.parseInt(parts[2]);
                    if (!counterKeeper(keeper) || index < 0 || index >= goods.size()) return;
                    keeper.swingHand(Hand.MAIN_HAND);
                    open(player, keeper, "balcao", parts[0].equals("comprar") ? buy(player, keeper, goods.get(index))
                            : sell(player, goods.get(index)), null);
                }
                case "aceitar" -> {
                    if (!dice) open(player, keeper, "trabalho", accept(player, keeper), null);
                }
                case "entregar" -> {
                    if (!dice) open(player, keeper, "trabalho", deliver(player, keeper), null);
                }
                case "desistir" -> {
                    if (dice) return;
                    ShopJobState state = ShopJobState.get(player.getServerWorld());
                    state.of(player.getUuid()).job = null;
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
        worker.today++;
        state.markDirty();
        return "Combinado!";
    }

    private static String deliver(ServerPlayerEntity player, VerdenResidentEntity keeper) {
        ShopJobState state = ShopJobState.get(player.getServerWorld());
        ShopJobState.Worker worker = state.of(player.getUuid());
        JobPolicy.Job job = worker.job;
        if (job == null || (job.delivery() ? job.destination() : worker.origin) != shop(keeper)) return "";
        if (!job.delivery()) {
            Item item = item(job.item());
            if (item == null || count(player, item) < job.count()) return "Ainda falta mercadoria.";
            remove(player, item, job.count());
        }
        give(player, VerdenWorldMod.MONTER, job.reward());
        // A fama vai para quem pediu o trabalho.
        worker.done.merge(worker.origin, 1, Integer::sum);
        worker.lastDay.put(worker.origin, day(player));
        worker.job = null;
        state.markDirty();
        sound(player);
        return "Muito obrigado! Aqui estão seus " + job.reward() + " Monters.";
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
        int price = JobPolicy.price(good,
                ShopJobState.get(player.getServerWorld()).of(player.getUuid()).done.getOrDefault(shop(keeper), 0));
        if (!free && count(player, VerdenWorldMod.MONTER) < price) return "Faltam Monters.";
        if (!free) remove(player, VerdenWorldMod.MONTER, price);
        give(player, item(good.item()), good.count());
        sound(player);
        return "Feito! Volte sempre.";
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

    private static int count(ServerPlayerEntity player, Item item) {
        int count = 0;
        for (int slot = 0; slot < player.getInventory().size(); slot++) {
            ItemStack stack = player.getInventory().getStack(slot);
            if (plain(stack, item)) count += stack.getCount();
        }
        return count;
    }

    private static void remove(ServerPlayerEntity player, Item item, int amount) {
        for (int slot = 0; slot < player.getInventory().size() && amount > 0; slot++) {
            ItemStack stack = player.getInventory().getStack(slot);
            if (!plain(stack, item)) continue;
            int taken = Math.min(amount, stack.getCount());
            stack.decrement(taken);
            amount -= taken;
        }
        player.getInventory().markDirty();
    }

    private static void give(ServerPlayerEntity player, Item item, int amount) {
        while (amount > 0) {
            ItemStack stack = new ItemStack(item);
            stack.setCount(Math.min(amount, stack.getMaxCount()));
            amount -= stack.getCount();
            player.getInventory().offerOrDrop(stack);
        }
    }
}
