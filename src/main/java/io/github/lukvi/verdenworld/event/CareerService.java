package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.CareerPolicy;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.network.VerdenEventPayload;
import io.github.lukvi.verdenworld.network.VerdenShiftPayload;
import io.github.lukvi.verdenworld.player.CareerState;
import io.github.lukvi.verdenworld.world.ShopSpots;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.mob.AbstractSkeletonEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;

/** Vagas pregadas no quadro, o expediente do dia e o pagamento. */
public final class CareerService {
    private CareerService() { }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 10 != 0) return;
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) tick(player);
        });
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (!(source.getAttacker() instanceof ServerPlayerEntity player) || !(entity instanceof HostileEntity))
                return;
            CareerState state = CareerState.get(player.getServerWorld());
            CareerState.Worker worker = state.of(player.getUuid());
            for (int i = 0; i < worker.tasks.size(); i++) {
                CareerPolicy.Task task = worker.tasks.get(i);
                if (task.kind() != CareerPolicy.Kind.HUNT || worker.progress.get(i) >= task.amount()) continue;
                boolean counts = switch (task.target()) {
                    case CareerPolicy.ZOMBIE -> entity instanceof ZombieEntity;
                    case CareerPolicy.SKELETON -> entity instanceof AbstractSkeletonEntity;
                    case CareerPolicy.SPIDER -> entity instanceof SpiderEntity;
                    default -> true;
                };
                if (!counts) continue;
                worker.progress.set(i, worker.progress.get(i) + 1);
                state.markDirty();
                break;
            }
        });
    }

    static boolean hired(ServerPlayerEntity player) {
        return !CareerState.get(player.getServerWorld()).of(player.getUuid()).career.isEmpty();
    }

    private static long today(ServerPlayerEntity player) {
        return player.getServerWorld().getServer().getOverworld().getTimeOfDay() / 24000L;
    }

    private static long now(ServerPlayerEntity player) {
        return player.getServerWorld().getServer().getOverworld().getTime();
    }

    // ------------------------------------------------------------------ o quadro

    /** As linhas do ofício no alto do quadro de avisos. */
    static void rows(ServerPlayerEntity player, Location place, NbtList rows, String prefix) {
        CareerState.Worker worker = CareerState.get(player.getServerWorld()).of(player.getUuid());
        String act = prefix + "oficio:";
        CareerPolicy.Career career = CareerPolicy.career(worker.career);
        if (career == null) {
            for (CareerPolicy.Career open : CareerPolicy.Career.values()) {
                int done = worker.shifts.getOrDefault(open.name(), 0);
                int wage = CareerPolicy.pay(open, CareerPolicy.rank(done), 0, false);
                rows.add(row("Vaga: " + open.title, wage + " Mønters/dia", open.pitch + (done > 0
                        ? " Você já foi " + CareerPolicy.rankName(CareerPolicy.rank(done)) + " disto." : ""),
                        act + "assinar:" + open.name(), "Assinar", open.color));
            }
            return;
        }
        if (!worker.town.equals(place.id)) {
            Location home = VerdenWorldMod.terrain().byId.get(worker.town);
            rows.add(row("Seu contrato é em " + (home == null ? "outra cidade" : home.name), "",
                    "Volte lá para trabalhar, ou peça demissão para assinar aqui.", act + "sair", "Sair",
                    career.color));
            return;
        }
        int done = worker.shifts.getOrDefault(career.name(), 0), rank = CareerPolicy.rank(done);
        int more = CareerPolicy.toNextRank(done);
        rows.add(row(CareerPolicy.rankName(rank) + ": " + career.title, done + " dias",
                more == 0 ? "Você chegou ao topo do ofício."
                        : "Faltam " + more + " expedientes pagos para subir de posto.", "", "", 0xFFFFDFA2));
        if (worker.working() && worker.day != today(player)) {
            worker.endShift();
        }
        if (!worker.working()) {
            if (worker.lastPaid == today(player))
                rows.add(row("Expediente de hoje encerrado", "", "Volte amanhã.", "", "", 0xFFB9D99A));
            else rows.add(row("Começar o expediente", "", "Receba as tarefas do dia.", act + "comecar",
                    "Começar", career.color));
        } else {
            boolean ready = complete(player, worker);
            boolean carrying = false;
            for (int i = 0; i < worker.tasks.size(); i++) {
                CareerPolicy.Task task = worker.tasks.get(i);
                if (task.kind() == CareerPolicy.Kind.BRING && worker.progress.get(i) < task.amount()
                        && held(player, task) > 0) carrying = true;
            }
            if (carrying) rows.add(row("Entregar o que você trouxe", "", "Deixa o material do expediente aqui.",
                    act + "entregar", "Entregar", 0xFFB9D99A));
            rows.add(row(ready ? "Receber o pagamento" : "Expediente em andamento", "",
                    ready ? "Tudo feito. O salário é seu." : "Cumpra a lista que está na tela.",
                    ready ? act + "receber" : "", "Receber", ready ? 0xFFB9D99A : 0xFFBFD9E5));
        }
        rows.add(row("Pedir demissão", "", "Seu tempo de casa fica guardado.", act + "sair", "Sair", 0xFFB9A9A9));
    }

    private static NbtCompound row(String text, String info, String detail, String request, String action, int color) {
        NbtCompound row = new NbtCompound();
        row.putString("text", text);
        row.putString("info", info);
        row.putString("detail", detail);
        row.putString("request", request);
        row.putString("action", action);
        row.putInt("color", color);
        return row;
    }

    static void handle(ServerPlayerEntity player, Location place, BlockPos board, String request) {
        if (place == null) return;
        CareerState state = CareerState.get(player.getServerWorld());
        CareerState.Worker worker = state.of(player.getUuid());
        String[] action = request.split(":", 2);
        switch (action[0]) {
            case "assinar" -> {
                CareerPolicy.Career career = action.length > 1 ? CareerPolicy.career(action[1]) : null;
                if (career == null || !worker.career.isEmpty()) return;
                worker.career = career.name();
                worker.town = place.id;
                worker.board = board.asLong();
                worker.streak = 0;
                banner(player, "CONTRATADO", career.title + " em " + place.name, career.color);
            }
            case "comecar" -> {
                CareerPolicy.Career career = CareerPolicy.career(worker.career);
                long day = today(player);
                if (career == null || !worker.town.equals(place.id) || worker.working() || worker.lastPaid == day)
                    return;
                int rank = CareerPolicy.rank(worker.shifts.getOrDefault(career.name(), 0));
                worker.endShift();
                for (CareerPolicy.Task task : CareerPolicy.shift(career, rank,
                        day * 31 + player.getUuid().getLeastSignificantBits(), points(place))) {
                    worker.tasks.add(task);
                    worker.progress.add(0);
                    if (task.urgent()) worker.deadline = now(player) + CareerPolicy.URGENT_TICKS;
                }
                worker.day = day;
                worker.board = board.asLong();
                banner(player, "EXPEDIENTE", worker.deadline > 0 ? "Há um chamado com pressa na lista"
                        : CareerPolicy.rankName(rank) + " " + career.title, career.color);
            }
            case "entregar" -> {
                for (int i = 0; i < worker.tasks.size(); i++) {
                    CareerPolicy.Task task = worker.tasks.get(i);
                    if (task.kind() != CareerPolicy.Kind.BRING) continue;
                    int give = Math.min(held(player, task), task.amount() - worker.progress.get(i));
                    if (give <= 0) continue;
                    ShopTradeService.remove(player, item(task), give);
                    worker.progress.set(i, worker.progress.get(i) + give);
                }
            }
            case "receber" -> pay(player, worker, place);
            case "sair" -> {
                worker.career = "";
                worker.town = "";
                worker.streak = 0;
                worker.endShift();
                ServerPlayNetworking.send(player, new VerdenShiftPayload(clear()));
            }
            default -> { return; }
        }
        state.markDirty();
    }

    private static void pay(ServerPlayerEntity player, CareerState.Worker worker, Location place) {
        CareerPolicy.Career career = CareerPolicy.career(worker.career);
        if (career == null || !worker.town.equals(place.id) || !complete(player, worker)) return;
        long day = today(player);
        int done = worker.shifts.getOrDefault(career.name(), 0), rank = CareerPolicy.rank(done);
        worker.streak = worker.lastPaid >= day - 1 ? worker.streak + 1 : 0;
        int pay = SkyService.wage(player,
                GuildService.wage(player, CareerPolicy.pay(career, rank, worker.streak, worker.quick)));
        ShopTradeService.give(player, VerdenWorldMod.MONTER, pay);
        worker.shifts.put(career.name(), done + 1);
        worker.lastPaid = day;
        worker.endShift();
        ServerPlayNetworking.send(player, new VerdenShiftPayload(clear()));
        int after = CareerPolicy.rank(done + 1);
        if (after > rank) {
            promote(player, career, after);
            ChronicleService.note(player.getServerWorld(), player,
                    "Passou a " + CareerPolicy.rankName(after) + " " + career.title + " em " + place.name + ".");
        } else banner(player, "PAGAMENTO", "+" + pay + " Monters"
                + (worker.streak > 0 ? "  ·  " + (worker.streak + 1) + " dias seguidos" : ""), career.color);
    }

    private static void promote(ServerPlayerEntity player, CareerPolicy.Career career, int rank) {
        banner(player, "PROMOÇÃO", CareerPolicy.rankName(rank) + " " + career.title, 0xFFF0C25C);
        player.getServerWorld().playSound(null, player.getBlockPos(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE,
                SoundCategory.PLAYERS, 0.8F, 1.0F);
        if (rank < 2) {
            ShopTradeService.give(player, Items.GOLDEN_CARROT, 12);
            return;
        }
        // O presente de mestre é a ferramenta do ofício.
        switch (career) {
            case MENSAGEIRO -> ShopTradeService.give(player, Items.SPYGLASS, 1);
            case COZINHEIRO -> ShopTradeService.give(player, Items.CAKE, 1);
            case FERREIRO -> ShopTradeService.give(player, Items.DIAMOND_PICKAXE, 1);
            case CACADOR -> {
                ShopTradeService.give(player, Items.BOW, 1);
                ShopTradeService.give(player, Items.ARROW, 48);
            }
            case GUARDA -> ShopTradeService.give(player, Items.IRON_CHESTPLATE, 1);
        }
    }

    /** Os balcões da cidade são os endereços do expediente. */
    static List<CareerPolicy.Point> points(Location place) {
        List<CareerPolicy.Point> points = new ArrayList<>();
        for (ShopSpots.Shop shop : ShopSpots.of(VerdenWorldMod.terrain(), place.id)) {
            if (shop.sign().isEmpty()) continue;
            var at = shop.attendant();
            points.add(new CareerPolicy.Point(shop.sign().replace('|', ' '), at.x(), at.y(), at.z()));
        }
        return points;
    }

    // ------------------------------------------------------------------ o expediente

    private static Item item(CareerPolicy.Task task) {
        return Registries.ITEM.get(Identifier.of(task.target()));
    }

    private static int held(ServerPlayerEntity player, CareerPolicy.Task task) {
        return ShopTradeService.count(player, item(task));
    }

    private static boolean complete(ServerPlayerEntity player, CareerState.Worker worker) {
        if (!worker.working()) return false;
        for (int i = 0; i < worker.tasks.size(); i++)
            if (worker.progress.get(i) < worker.tasks.get(i).amount()) return false;
        return true;
    }

    private static void tick(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        CareerState state = CareerState.get(world);
        CareerState.Worker worker = state.of(player.getUuid());
        CareerPolicy.Career career = CareerPolicy.career(worker.career);
        if (career == null || !worker.working()) return;
        if (worker.day != today(player)) {
            worker.endShift();
            state.markDirty();
            ServerPlayNetworking.send(player, new VerdenShiftPayload(clear()));
            player.sendMessage(Text.literal("O expediente acabou sem você terminar a lista."), true);
            return;
        }
        int seconds = -1;
        NbtList lines = new NbtList();
        CareerPolicy.Task next = null;
        for (int i = 0; i < worker.tasks.size(); i++) {
            CareerPolicy.Task task = worker.tasks.get(i);
            int progress = worker.progress.get(i);
            if (task.kind() == CareerPolicy.Kind.VISIT && progress < 1
                    && player.getBlockPos().getSquaredDistance(task.x(), task.y(), task.z()) <= 20.0) {
                progress = 1;
                worker.progress.set(i, 1);
                state.markDirty();
                if (task.urgent() && now(player) <= worker.deadline) worker.quick = true;
                world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP,
                        SoundCategory.PLAYERS, 0.8F, 1.2F);
            }
            boolean done = progress >= task.amount();
            boolean hurry = task.urgent() && !done && !worker.missed && worker.deadline > 0;
            if (hurry) {
                long left = worker.deadline - now(player);
                if (left <= 0) {
                    // Perdeu o extra, mas o recado continua de pé.
                    worker.missed = true;
                    state.markDirty();
                    hurry = false;
                } else seconds = (int) (left / 20);
            }
            if (!done && task.kind() == CareerPolicy.Kind.HUNT) {
                Location town = VerdenWorldMod.terrain().byId.get(worker.town);
                if (town != null) {
                    BlockPos ground = HuntGround.of(town);
                    HuntGround.feed(player, ground, task.target(), task.amount() - progress);
                    if (next == null) next = new CareerPolicy.Task(task.kind(), task.target(), task.amount(),
                            ground.getX(), ground.getY(), ground.getZ(), false);
                }
            }
            if (!done && task.kind() == CareerPolicy.Kind.VISIT
                    && (hurry || next == null || next.kind() != CareerPolicy.Kind.VISIT)) next = task;
            NbtCompound line = new NbtCompound();
            line.putString("text", describe(task));
            // O que está na mochila conta na tela, mas só vale depois de entregue no quadro.
            int shown = task.kind() == CareerPolicy.Kind.BRING ? Math.min(task.amount(), progress + held(player, task))
                    : progress;
            line.putString("count", task.kind() == CareerPolicy.Kind.VISIT ? "" : shown + "/" + task.amount());
            line.putBoolean("done", done);
            line.putBoolean("urgent", hurry);
            lines.add(line);
        }
        boolean ready = complete(player, worker);
        boolean deliver = false;
        for (int i = 0; i < worker.tasks.size(); i++) {
            CareerPolicy.Task task = worker.tasks.get(i);
            if (task.kind() == CareerPolicy.Kind.BRING && worker.progress.get(i) < task.amount()
                    && worker.progress.get(i) + held(player, task) >= task.amount()) deliver = true;
        }
        NbtCompound data = clear();
        data.putString("title", CareerPolicy.rankName(CareerPolicy.rank(
                worker.shifts.getOrDefault(career.name(), 0))) + " " + career.title);
        data.put("lines", lines);
        data.putString("foot", ready ? "Receba no quadro" : deliver ? "Entregue no quadro" : "");
        data.putInt("color", career.color);
        data.putInt("seconds", seconds);
        BlockPos target = ready || deliver ? BlockPos.fromLong(worker.board)
                : next == null ? null : new BlockPos(next.x(), next.y(), next.z());
        if (target != null) {
            data.putInt("x", target.getX());
            data.putInt("z", target.getZ());
        }
        ServerPlayNetworking.send(player, new VerdenShiftPayload(data));
    }

    private static String describe(CareerPolicy.Task task) {
        return switch (task.kind()) {
            case VISIT -> "Ir: " + task.target();
            case BRING -> item(task).getName().getString();
            case HUNT -> "Abater " + task.target() + " (campo de caça)";
        };
    }

    private static NbtCompound clear() {
        NbtCompound data = new NbtCompound();
        data.putString("slot", "oficio");
        return data;
    }

    private static void banner(ServerPlayerEntity player, String title, String sub, int color) {
        NbtCompound data = new NbtCompound();
        data.putString("banner", title);
        data.putString("sub", sub);
        data.putInt("color", color);
        data.putBoolean("good", true);
        ServerPlayNetworking.send(player, new VerdenEventPayload(data));
    }
}
