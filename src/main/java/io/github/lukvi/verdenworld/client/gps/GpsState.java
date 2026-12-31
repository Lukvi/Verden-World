package io.github.lukvi.verdenworld.client.gps;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.client.CompassHud;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.world.MapData;
import net.minecraft.client.MinecraftClient;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/** O destino rastreado e a rota até ele. Sem destino escolhido, segue o objetivo da missão. */
final class GpsState {
    /** {@code entity} é quem se está seguindo, ou -1 quando o destino é um ponto parado. */
    record Target(String name, int x, int z, boolean mission, int entity) {
        Target(String name, int x, int z, boolean mission) { this(name, x, z, mission, -1); }
    }

    private static Target target;
    private static List<int[]> route = List.of();
    private static Set<Long> dismissed = Set.of();
    /** Objetivos já vistos; um novo passa a ser rastreado na hora. Nulo até o servidor responder. */
    private static Set<Long> known;
    private static CompletableFuture<List<int[]>> search;
    private static int routedX, routedZ, age;

    private GpsState() { }

    static Target target() { return target; }

    static List<int[]> route() { return route; }

    /** Quanto falta andando pela rota; em linha reta enquanto ela não fica pronta. */
    static double distance(double x, double z) {
        if (target == null) return 0;
        if (route.size() < 3) return Math.hypot(target.x() - x, target.z() - z);
        int nearest = 0;
        double best = Double.MAX_VALUE;
        for (int i = 0; i < route.size(); i++) {
            double d = Math.hypot(route.get(i)[0] - x, route.get(i)[1] - z);
            if (d < best) {
                best = d;
                nearest = i;
            }
        }
        // Parte do ponto seguinte, para não contar o trecho já andado.
        int next = Math.min(nearest + 1, route.size() - 1);
        double total = Math.hypot(route.get(next)[0] - x, route.get(next)[1] - z);
        for (int i = next + 1; i < route.size(); i++)
            total += Math.hypot(route.get(i)[0] - route.get(i - 1)[0], route.get(i)[1] - route.get(i - 1)[1]);
        return total;
    }

    static void track(Target next) {
        target = next;
        route = List.of();
        search = null;
        age = 0;
    }

    static void stop() {
        // Quem desliga o objetivo não o vê voltar até as missões mudarem.
        if (target != null && target.mission()) dismissed = keys();
        track(null);
    }

    static void forget() {
        dismissed = Set.of();
        known = null;
        track(null);
    }

    private static long key(int x, int z) { return ((long) x << 32) ^ (z & 0xffffffffL); }

    private static Set<Long> keys() {
        return CompassHud.missions().stream().map(m -> key(m.x(), m.z())).collect(java.util.stream.Collectors.toSet());
    }

    private static Target of(CompassHud.Mission mission) {
        return new Target(mission.name(), mission.x(), mission.z(), true);
    }

    /** O objetivo de missão mais próximo, ou nulo. */
    static Target mission(double x, double z) {
        return CompassHud.missions().stream()
                .min(java.util.Comparator.comparingDouble(m -> Math.hypot(m.x() - x, m.z() - z)))
                .map(GpsState::of).orElse(null);
    }

    static void tick(MinecraftClient client) {
        if (client.player == null) return;
        int x = client.player.getBlockX(), z = client.player.getBlockZ();
        Set<Long> current = keys();
        // Missão recém-aceita passa à frente, mesmo com outro destino marcado.
        if (known != null) for (CompassHud.Mission added : CompassHud.missions())
            if (!known.contains(key(added.x(), added.z())) && Math.hypot(added.x() - x, added.z() - z) > 7) {
                track(of(added));
                break;
            }
        if (CompassHud.ready()) known = current;
        if (target != null && target.mission()) {
            // Cumprida ou abandonada, sai do mapa; o texto acompanha o progresso.
            Target same = null;
            for (CompassHud.Mission m : CompassHud.missions())
                if (m.x() == target.x() && m.z() == target.z()) same = of(m);
            if (same == null) track(null);
            else target = same;
        }
        if (target == null && !current.equals(dismissed)) {
            Target mission = mission(x, z);
            // Já no lugar da missão não há o que rastrear.
            if (mission != null && Math.hypot(mission.x() - x, mission.z() - z) > 24) track(mission);
        }
        if (target == null) return;
        if (target.entity() >= 0) {
            var followed = client.world.getEntityById(target.entity());
            // Fora do alcance do jogo, fica o último lugar em que a pessoa foi vista.
            if (followed != null) target = new Target(target.name(), followed.getBlockX(), followed.getBlockZ(), false, target.entity());
        }
        if (Math.hypot(target.x() - x, target.z() - z) < (target.entity() >= 0 ? 4 : 7)) {
            client.player.sendMessage(net.minecraft.text.Text.literal("Você chegou: " + target.name()), true);
            if (target.mission()) dismissed = current;
            track(null);
            return;
        }
        if (search != null && search.isDone()) {
            route = search.join();
            search = null;
        }
        boolean moved = Math.hypot(x - routedX, z - routedZ) > 8 || target.entity() >= 0 && age++ % 40 == 0;
        if (search == null && (age++ == 0 || moved)) {
            Target to = target;
            routedX = x;
            routedZ = z;
            search = CompletableFuture.supplyAsync(() -> MapData.route(VerdenWorldMod.terrain(), x, z, to.x(), to.z()))
                    .exceptionally(error -> {
                        // Sem rota o jogo segue; o destino continua marcado.
                        VerdenWorldMod.LOG.warn("Falha ao traçar a rota do GPS", error);
                        return List.of();
                    });
        }
    }
}
