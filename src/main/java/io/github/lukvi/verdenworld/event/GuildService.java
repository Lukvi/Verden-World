package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.CareerPolicy;
import io.github.lukvi.verdenworld.core.GuildPolicy;
import io.github.lukvi.verdenworld.core.GuildPolicy.Guild;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.network.VerdenEventPayload;
import io.github.lukvi.verdenworld.network.VerdenShiftPayload;
import io.github.lukvi.verdenworld.network.VerdenStoryPayload;
import io.github.lukvi.verdenworld.player.GuildState;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.item.Item;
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

import java.util.List;

/** As guildas: a conversa no quadro, os capítulos, o dilema, o chefe e o que fica depois. */
public final class GuildService {
    private GuildService() { }

    private static final String BOSS_TAG = "verden_guild_boss";

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 10 != 0) return;
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) tick(player);
        });
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (!(source.getAttacker() instanceof ServerPlayerEntity player) || !(entity instanceof HostileEntity))
                return;
            GuildState state = GuildState.get(player.getServerWorld());
            GuildState.Member member = state.of(player.getUuid());
            perks(player, member);
            for (int i = 0; i < member.tasks.size(); i++) {
                CareerPolicy.Task task = member.tasks.get(i);
                if (task.kind() != CareerPolicy.Kind.HUNT || member.progress.get(i) >= task.amount()) continue;
                boolean boss = task.target().equals(GuildPolicy.BOSS);
                if (boss && !entity.getUuid().equals(member.boss)) continue;
                member.progress.set(i, member.progress.get(i) + 1);
                state.markDirty();
                if (boss) banner(player, "CHEFE DERRUBADO", "Volte ao quadro", 0xFFF0C25C);
                break;
            }
        });
    }

    private static boolean master(GuildState.Member member, Guild guild) {
        return member.chapters.getOrDefault(guild.name(), 0) >= GuildPolicy.CHAPTERS;
    }

    /** O ofício de quem é mestre mercador paga mais. */
    static int wage(ServerPlayerEntity player, int pay) {
        return master(GuildState.get(player.getServerWorld()).of(player.getUuid()), Guild.MERCADORES)
                ? Math.round(pay * 1.2F) : pay;
    }

    private static void perks(ServerPlayerEntity player, GuildState.Member member) {
        if (master(member, Guild.VIGIAS)) player.heal(2.0F);
        if (master(member, Guild.CACADORES) && player.getRandom().nextInt(2) == 0)
            ShopTradeService.give(player, VerdenWorldMod.MONTER, 1);
    }

    // ------------------------------------------------------------------ o quadro

    static boolean active(ServerPlayerEntity player) {
        return !GuildState.get(player.getServerWorld()).of(player.getUuid()).guild.isEmpty();
    }

    static void rows(ServerPlayerEntity player, Location place, NbtList rows, String prefix) {
        GuildState.Member member = GuildState.get(player.getServerWorld()).of(player.getUuid());
        Guild current = GuildPolicy.guild(member.guild);
        String act = prefix + "guilda:";
        if (current != null) {
            int done = member.chapters.getOrDefault(current.name(), 0);
            var chapter = GuildPolicy.chapter(current, done);
            boolean here = member.town.equals(place.id);
            Location home = VerdenWorldMod.terrain().byId.get(member.town);
            rows.add(row(current.title + ": " + chapter.title(), (done + 1) + "/" + GuildPolicy.CHAPTERS,
                    here ? "Fale com " + current.master + "."
                            : "Seu capítulo está aberto em " + (home == null ? "outra cidade" : home.name) + ".",
                    here ? act + "falar" : "", "Falar", current.color));
            rows.add(row("Deixar a guilda", "", "Os capítulos concluídos ficam guardados.", act + "sair", "Sair",
                    0xFFB9A9A9));
            return;
        }
        for (Guild guild : Guild.values()) {
            int done = member.chapters.getOrDefault(guild.name(), 0);
            if (done >= GuildPolicy.CHAPTERS)
                rows.add(row(guild.title, "Mestre", guild.perk, "", "", guild.color));
            else if (member.reputation.getOrDefault(guild.name(), 0) <= GuildPolicy.CLOSED_AT)
                rows.add(row(guild.title, "portas fechadas",
                        "Suas escolhas fecharam esta porta.", "", "", 0xFF9A8A8A));
            else rows.add(row(guild.title, done == 0 ? "" : GuildPolicy.rankName(done),
                    guild.master + ", " + guild.role.toLowerCase(java.util.Locale.ROOT) + ".",
                    act + "ouvir:" + guild.name(), "Ouvir", guild.color));
        }
    }

    private static NbtCompound row(String text, String info, String detail, String request, String action, int color) {
        NbtCompound row = new NbtCompound();
        row.putString("text", text);
        row.putString("info", info);
        row.putString("detail", detail);
        row.putString("request", request);
        row.putString("action", action);
        row.putInt("color", color);
        row.putBoolean("close", true);
        return row;
    }

    // ------------------------------------------------------------------ a conversa

    private record Choice(String label, String request) { }

    private static void say(ServerPlayerEntity player, Guild guild, String heading, String text,
                            List<Choice> choices) {
        NbtCompound data = new NbtCompound();
        data.putString("speaker", guild.master);
        data.putString("role", guild.role);
        data.putString("heading", heading);
        data.putString("text", text);
        data.putInt("color", guild.color);
        NbtList list = new NbtList();
        for (Choice choice : choices) {
            NbtCompound entry = new NbtCompound();
            entry.putString("label", choice.label());
            entry.putString("request", choice.request());
            list.add(entry);
        }
        data.put("choices", list);
        ServerPlayNetworking.send(player, new VerdenStoryPayload(data));
    }

    /** Apresenta o capítulo: um botão por caminho, e o de recusar. */
    private static void offer(ServerPlayerEntity player, Guild guild, int index, String prefix, String before) {
        var chapter = GuildPolicy.chapter(guild, index);
        var choices = new java.util.ArrayList<Choice>();
        for (int i = 0; i < chapter.paths().size(); i++)
            choices.add(new Choice(chapter.paths().get(i).label(), prefix + "aceitar:" + guild.name() + ":" + i));
        choices.add(new Choice("Agora não", ""));
        say(player, guild, (index + 1) + ". " + chapter.title(), before + chapter.intro(), choices);
    }

    static void handle(ServerPlayerEntity player, Location place, BlockPos board, String request, String prefix) {
        if (place == null) return;
        GuildState state = GuildState.get(player.getServerWorld());
        GuildState.Member member = state.of(player.getUuid());
        String[] action = request.split(":");
        String act = prefix + "guilda:";
        switch (action[0]) {
            case "ouvir" -> {
                Guild guild = action.length > 1 ? GuildPolicy.guild(action[1]) : null;
                if (guild == null || !open(member, guild)) return;
                int done = member.chapters.getOrDefault(guild.name(), 0);
                offer(player, guild, done, act, GuildPolicy.greeting(member.reputation.getOrDefault(guild.name(), 0))
                        + (done == 0 ? guild.creed + " " : ""));
            }
            case "aceitar" -> {
                if (action.length < 3) return;
                Guild guild = GuildPolicy.guild(action[1]);
                if (guild == null || !open(member, guild)) return;
                accept(player, member, guild, place, board, "1".equals(action[2]) ? 1 : 0);
            }
            case "falar" -> {
                Guild guild = GuildPolicy.guild(member.guild);
                if (guild == null || !member.town.equals(place.id)) return;
                member.board = board.asLong();
                talk(player, member, guild, act);
            }
            case "sair" -> {
                member.guild = "";
                member.clearTasks();
                ServerPlayNetworking.send(player, new VerdenShiftPayload(clear()));
            }
            default -> { return; }
        }
        state.markDirty();
    }

    private static boolean open(GuildState.Member member, Guild guild) {
        return GuildPolicy.free(member.guild, !member.tasks.isEmpty(), guild) && !master(member, guild)
                && member.reputation.getOrDefault(guild.name(), 0) > GuildPolicy.CLOSED_AT;
    }

    private static void accept(ServerPlayerEntity player, GuildState.Member member, Guild guild, Location place,
                               BlockPos board, int path) {
        var chapter = GuildPolicy.chapter(guild, member.chapters.getOrDefault(guild.name(), 0));
        if (path >= chapter.paths().size()) return;
        member.guild = guild.name();
        member.town = place.id;
        member.board = board.asLong();
        member.clearTasks();
        member.path = path;
        List<CareerPolicy.Point> points = new java.util.ArrayList<>(CareerService.points(place));
        java.util.Collections.shuffle(points, new java.util.Random(player.getRandom().nextLong()));
        BlockPos ground = HuntGround.of(place);
        for (GuildPolicy.Goal goal : chapter.paths().get(path).goals()) {
            if (goal.kind() == CareerPolicy.Kind.VISIT) {
                for (int i = 0; i < goal.amount() && !points.isEmpty(); i++) {
                    var point = points.remove(0);
                    add(member, new CareerPolicy.Task(goal.kind(), point.name(), 1, point.x(), point.y(),
                            point.z(), false));
                }
                continue;
            }
            boolean hunt = goal.kind() == CareerPolicy.Kind.HUNT;
            add(member, new CareerPolicy.Task(goal.kind(), goal.target(), goal.amount(),
                    hunt ? ground.getX() : 0, hunt ? ground.getY() : 0, hunt ? ground.getZ() : 0, false));
        }
        banner(player, guild.title.toUpperCase(java.util.Locale.ROOT), chapter.title(), guild.color);
    }

    private static void add(GuildState.Member member, CareerPolicy.Task task) {
        member.tasks.add(task);
        member.progress.add(0);
    }

    /** No quadro: entrega o material e, com tudo feito, fecha o capítulo. */
    private static void talk(ServerPlayerEntity player, GuildState.Member member, Guild guild, String act) {
        int done = member.chapters.getOrDefault(guild.name(), 0);
        if (member.tasks.isEmpty()) {
            offer(player, guild, done, act, "");
            return;
        }
        for (int i = 0; i < member.tasks.size(); i++) {
            CareerPolicy.Task task = member.tasks.get(i);
            if (task.kind() != CareerPolicy.Kind.BRING) continue;
            int give = Math.min(ShopTradeService.count(player, item(task)), task.amount() - member.progress.get(i));
            if (give <= 0) continue;
            ShopTradeService.remove(player, item(task), give);
            member.progress.set(i, member.progress.get(i) + give);
        }
        var chapter = GuildPolicy.chapter(guild, done);
        if (!complete(member)) {
            say(player, guild, (done + 1) + ". " + chapter.title(),
                    "Ainda não acabou. A lista está aí na sua frente; volte quando riscar tudo.",
                    List.of(new Choice("Volto depois", "")));
            return;
        }
        GuildPolicy.Path path = chapter.paths().get(Math.min(member.path, chapter.paths().size() - 1));
        int reward = SkyService.wage(player, path.reward());
        ShopTradeService.give(player, VerdenWorldMod.MONTER, reward);
        if (path.favor() != null) member.reputation.merge(path.favor().name(), 1, Integer::sum);
        if (path.grudge() != null) member.reputation.merge(path.grudge().name(), -1, Integer::sum);
        member.chapters.put(guild.name(), done + 1);
        member.clearTasks();
        ServerPlayNetworking.send(player, new VerdenShiftPayload(clear()));
        player.getServerWorld().playSound(null, player.getBlockPos(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE,
                SoundCategory.PLAYERS, 0.8F, 1.0F);
        boolean last = done + 1 >= GuildPolicy.CHAPTERS;
        if (last) {
            member.guild = "";
            ChronicleService.note(player.getServerWorld(), player, "Tornou-se Mestre entre os " + guild.title + ".");
            banner(player, "MESTRE", guild.title, 0xFFF0C25C);
        }
        say(player, guild, "+" + reward + " Monters", path.outro() + (last ? " " + guild.perk : ""),
                last ? List.of(new Choice("Até a próxima", ""))
                        : List.of(new Choice("O que vem agora?", act + "falar"), new Choice("Até logo", "")));
    }

    private static boolean complete(GuildState.Member member) {
        for (int i = 0; i < member.tasks.size(); i++)
            if (member.progress.get(i) < member.tasks.get(i).amount()) return false;
        return !member.tasks.isEmpty();
    }

    // ------------------------------------------------------------------ o capítulo em andamento

    private static Item item(CareerPolicy.Task task) {
        return Registries.ITEM.get(Identifier.of(task.target()));
    }

    private static NbtCompound clear() {
        NbtCompound data = new NbtCompound();
        data.putString("slot", "guilda");
        return data;
    }

    private static void tick(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        GuildState state = GuildState.get(world);
        GuildState.Member member = state.of(player.getUuid());
        Guild guild = GuildPolicy.guild(member.guild);
        if (guild == null || member.tasks.isEmpty()) return;
        NbtList lines = new NbtList();
        CareerPolicy.Task next = null;
        boolean deliver = false;
        for (int i = 0; i < member.tasks.size(); i++) {
            CareerPolicy.Task task = member.tasks.get(i);
            int progress = member.progress.get(i);
            if (task.kind() == CareerPolicy.Kind.VISIT && progress < 1
                    && player.getBlockPos().getSquaredDistance(task.x(), task.y(), task.z()) <= 20.0) {
                progress = 1;
                member.progress.set(i, 1);
                state.markDirty();
                world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP,
                        SoundCategory.PLAYERS, 0.8F, 1.2F);
            }
            boolean done = progress >= task.amount();
            if (!done && task.kind() == CareerPolicy.Kind.HUNT) {
                BlockPos ground = new BlockPos(task.x(), task.y(), task.z());
                if (task.target().equals(GuildPolicy.BOSS)) boss(player, state, member, guild, ground);
                else HuntGround.feed(player, ground, task.target(), task.amount() - progress);
            }
            int shown = progress;
            if (task.kind() == CareerPolicy.Kind.BRING) {
                shown = Math.min(task.amount(), progress + ShopTradeService.count(player, item(task)));
                if (!done && shown >= task.amount()) deliver = true;
            } else if (!done && next == null) next = task;
            NbtCompound line = new NbtCompound();
            line.putString("text", describe(guild, task));
            line.putString("count", task.kind() == CareerPolicy.Kind.VISIT ? "" : shown + "/" + task.amount());
            line.putBoolean("done", done);
            lines.add(line);
        }
        boolean ready = complete(member);
        NbtCompound data = clear();
        data.putString("title", GuildPolicy.chapter(guild, member.chapters.getOrDefault(guild.name(), 0)).title());
        data.put("lines", lines);
        data.putString("foot", ready ? "Fale com " + guild.master : deliver ? "Entregue no quadro" : "");
        data.putInt("color", guild.color);
        data.putInt("seconds", -1);
        BlockPos target = ready || deliver ? BlockPos.fromLong(member.board)
                : next == null ? null : new BlockPos(next.x(), next.y(), next.z());
        if (target != null) {
            data.putInt("x", target.getX());
            data.putInt("z", target.getZ());
        }
        ServerPlayNetworking.send(player, new VerdenShiftPayload(data));
    }

    private static String describe(Guild guild, CareerPolicy.Task task) {
        return switch (task.kind()) {
            case VISIT -> "Ir: " + task.target();
            case BRING -> item(task).getName().getString();
            case HUNT -> task.target().equals(GuildPolicy.BOSS) ? GuildPolicy.bossName(guild)
                    : "Abater " + task.target();
        };
    }

    /** O chefe espera no campo de caça; se sumir, volta quando o jogador se aproximar de novo. */
    private static void boss(ServerPlayerEntity player, GuildState state, GuildState.Member member, Guild guild,
                             BlockPos ground) {
        double dx = player.getX() - ground.getX(), dz = player.getZ() - ground.getZ();
        if (dx * dx + dz * dz > 48.0 * 48.0) return;
        ServerWorld world = player.getServerWorld();
        if (member.boss != null && world.getEntity(member.boss) != null && world.getEntity(member.boss).isAlive())
            return;
        HostileEntity mob = switch (guild) {
            case CACADORES -> HuntGround.spawn(world, EntityType.SPIDER, ground, 8, BOSS_TAG);
            case MERCADORES -> HuntGround.spawn(world, EntityType.SKELETON, ground, 8, BOSS_TAG);
            case VIGIAS -> HuntGround.spawn(world, EntityType.ZOMBIE, ground, 8, BOSS_TAG);
        };
        if (mob == null) return;
        mob.setCustomName(Text.literal("§c" + GuildPolicy.bossName(guild)));
        mob.setCustomNameVisible(true);
        mob.setPersistent();
        stronger(mob.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH), 70.0);
        stronger(mob.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE), 5.0);
        stronger(mob.getAttributeInstance(EntityAttributes.GENERIC_SCALE), 1.35);
        mob.setHealth(mob.getMaxHealth());
        member.boss = mob.getUuid();
        state.markDirty();
        banner(player, GuildPolicy.bossName(guild).toUpperCase(java.util.Locale.ROOT), "Cuidado", 0xFFE8705C);
        world.playSound(null, mob.getBlockPos(), SoundEvents.EVENT_RAID_HORN.value(), SoundCategory.HOSTILE,
                1.0F, 0.8F);
    }

    private static void stronger(EntityAttributeInstance attribute, double value) {
        if (attribute != null) attribute.setBaseValue(value);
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
