package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.core.CutscenePath;
import io.github.lukvi.verdenworld.network.VerdenJournalPayload;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.IntConsumer;

/**
 * Dirige as cenas feitas dentro do mundo: a cada ato arruma o palco no servidor e manda o plano de
 * câmera ao cliente. O desfecho roda uma vez, seja a cena vista até o fim ou pulada.
 */
public final class CutsceneDirector {
    public static final String PREFIX = "cena:";

    /** @param setup arruma o palco ao começar; {@code during} recebe a idade do ato a cada tick. */
    public record Act(String title, List<String> lines, CutscenePath.Shot shot, Runnable setup, IntConsumer during) {
        public Act(String title, List<String> lines, CutscenePath.Shot shot, Runnable setup) {
            this(title, lines, shot, setup, age -> { });
        }
    }

    private static final class Play {
        final Deque<Act> acts;
        final Runnable finish;
        Act current;
        int age;

        Play(List<Act> acts, Runnable finish) {
            this.acts = new ArrayDeque<>(acts);
            this.finish = finish;
        }
    }

    private static final Map<UUID, Play> PLAYING = new HashMap<>();

    private CutsceneDirector() { }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (UUID id : new ArrayList<>(PLAYING.keySet())) {
                ServerPlayerEntity player = server.getPlayerManager().getPlayer(id);
                if (player == null) stop(id);
                else advance(player);
            }
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> stop(handler.player.getUuid()));
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> new ArrayList<>(PLAYING.keySet())
                .forEach(CutsceneDirector::stop));
    }

    static boolean busy(UUID player) {
        return PLAYING.containsKey(player);
    }

    static void play(ServerPlayerEntity player, List<Act> acts, Runnable finish) {
        stop(player.getUuid());
        player.closeHandledScreen();
        PLAYING.put(player.getUuid(), new Play(acts, finish));
        advance(player);
    }

    public static void handle(ServerPlayerEntity player, String request) {
        if (request.equals(PREFIX + "pular")) stop(player.getUuid());
    }

    private static void stop(UUID player) {
        Play play = PLAYING.remove(player);
        if (play != null) play.finish.run();
    }

    private static void advance(ServerPlayerEntity player) {
        Play play = PLAYING.get(player.getUuid());
        if (play.current != null && ++play.age < play.current.shot().ticks()) {
            play.current.during().accept(play.age);
            return;
        }
        play.current = play.acts.poll();
        play.age = 0;
        if (play.current == null) {
            stop(player.getUuid());
            return;
        }
        play.current.setup().run();
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE,
                play.current.shot().ticks() + 60, 4, false, false));
        send(player, play.current, play.acts.isEmpty());
    }

    private static void send(ServerPlayerEntity player, Act act, boolean last) {
        CutscenePath.Shot shot = act.shot();
        NbtCompound data = new NbtCompound();
        data.putString("screen", "cena");
        data.putString("title", act.title());
        NbtList lines = new NbtList();
        act.lines().forEach(line -> lines.add(NbtString.of(line)));
        data.put("lines", lines);
        data.putBoolean("last", last);
        data.putBoolean("follow", shot.follow());
        data.putDouble("cx", shot.cx());
        data.putDouble("cy", shot.cy());
        data.putDouble("cz", shot.cz());
        data.putFloat("a0", shot.angle0());
        data.putFloat("a1", shot.angle1());
        data.putFloat("r0", shot.radius0());
        data.putFloat("r1", shot.radius1());
        data.putFloat("h0", shot.height0());
        data.putFloat("h1", shot.height1());
        data.putFloat("lift", shot.lift());
        data.putInt("ticks", shot.ticks());
        ServerPlayNetworking.send(player, new VerdenJournalPayload(data));
    }
}
