package io.github.lukvi.verdenworld.client;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.CineShot;
import io.github.lukvi.verdenworld.core.LanternFestival;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.entity.VerdenLeviathanEntity;
import io.github.lukvi.verdenworld.entity.VerdenMentorEntity;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.BlockState;
import net.minecraft.block.CampfireBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * Decide quando rodar uma cena: primeiro encontro com um mestre (Dan, Yonjii) ou com o leviatã, e a Noite das
 * lanternas. /cena repete qualquer uma; /cena desligadas impede que comecem sozinhas.
 */
public final class CineDirector {
    private static final Set<String> SEEN = new HashSet<>();
    private static Path file;
    private static String requested;
    private static int wait;
    private static int resting;

    private CineDirector() { }

    public static void register() {
        file = FabricLoader.getInstance().getConfigDir().resolve("verden_cenas.txt");
        try {
            if (Files.exists(file)) SEEN.addAll(Files.readAllLines(file));
        } catch (IOException ignored) {
            // Sem a lista, as cenas apenas voltam a tocar uma vez.
        }
        ClientTickEvents.END_CLIENT_TICK.register(CineDirector::tick);
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> {
            var command = literal("cena");
            for (String name : List.of("panorama", "amanhecer", "personagem", "leviata", "lanternas", "acampamento")) {
                command.then(literal(name).executes(context -> {
                    requested = name;
                    wait = 5; // espera o chat fechar
                    return 1;
                }));
            }
            command.then(literal("desligadas").executes(context -> {
                remember("desligadas");
                context.getSource().sendFeedback(Text.literal("Cenas automáticas desligadas."));
                return 1;
            }));
            command.then(literal("ligadas").executes(context -> {
                SEEN.remove("desligadas");
                save();
                context.getSource().sendFeedback(Text.literal("Cenas automáticas ligadas."));
                return 1;
            }));
            dispatcher.register(command);
            dispatcher.register(literal("foto").executes(context -> {
                requested = "foto";
                wait = 5; // espera o chat fechar
                return 1;
            }));
        });
    }

    private static void tick(MinecraftClient client) {
        if (client.world == null || client.player == null || client.currentScreen != null) return;
        if (requested != null) {
            if (--wait > 0) return;
            String name = requested;
            requested = null;
            if (name.equals("foto")) {
                client.setScreen(new PhotoScreen());
                return;
            }
            if (!play(client, name)) {
                client.player.sendMessage(Text.literal("Não há nada por perto para essa cena."), true);
            }
            return;
        }
        // Descanso: agachado e parado junto a uma fogueira acesa, à noite, por três segundos.
        long now = client.world.getTimeOfDay() % 24000L;
        boolean calm = client.player.isSneaking() && now >= 13000L && now < 23000L && !SEEN.contains("desligadas")
                && client.player.getVelocity().horizontalLengthSquared() < 1.0E-4 && safe(client);
        resting = calm ? resting + 1 : 0;
        if (resting == 60) {
            String key = "acampamento:" + client.world.getTimeOfDay() / 24000L; // uma vez por noite
            if (!SEEN.contains(key) && campfire(client) != null) {
                remember(key);
                play(client, "acampamento");
                return;
            }
        }
        if (client.world.getTime() % 20 != 0 || SEEN.contains("desligadas") || !safe(client)) return;

        VerdenMentorEntity person = nearest(client, VerdenMentorEntity.class, 7);
        String who = person == null ? "" : "personagem:" + Registries.ENTITY_TYPE.getId(person.getType()).getPath();
        if (person != null && !SEEN.contains(who)) {
            remember(who);
            play(client, "personagem");
            return;
        }
        if (nearest(client, VerdenLeviathanEntity.class, 32) != null && !SEEN.contains("leviata")) {
            remember("leviata");
            play(client, "leviata");
            return;
        }
        // Primeiro amanhecer visto em cada capital.
        long hour = client.world.getTimeOfDay() % 24000L;
        Location sunrise = capitalAround(client, 160);
        if (sunrise != null && (hour >= 23200L || hour < 900L) && !client.world.isRaining()
                && client.world.isSkyVisible(client.player.getBlockPos().up())
                && !SEEN.contains("amanhecer:" + sunrise.id)) {
            remember("amanhecer:" + sunrise.id);
            play(client, "amanhecer");
            return;
        }
        Location city = festival(client);
        // Uma vez por noite de festa, só depois que o céu já se encheu.
        if (city != null && client.world.getTimeOfDay() % 24000L > 17200L) {
            String key = "lanternas:" + city.id + ":" + client.world.getTimeOfDay() / 24000L;
            if (!SEEN.contains(key)) {
                remember(key);
                play(client, "lanternas");
            }
        }
    }

    private static boolean play(MinecraftClient client, String name) {
        double behind = client.player.getYaw() - 90; // ângulo que põe a câmera às costas
        switch (name) {
            case "personagem" -> {
                VerdenMentorEntity person = nearest(client, VerdenMentorEntity.class, 24);
                if (person == null) return false;
                double front = person.bodyYaw + 90;
                client.setScreen(new CineScreen(List.of(
                        new CineShot(70, 5.5, 4, -35, -10, 0.5, 0.9, 1.3, 1.5),   // de baixo, subindo
                        new CineShot(60, 2.4, 1.8, 20, 8, 1.7, 1.7, 1.6, 1.6),    // aproxima do rosto
                        new CineShot(70, 4.5, 6, 30, 80, 2.2, 2.8, 1.2, 1.1)),    // abre em arco
                        () -> person.isAlive() ? person.getPos() : null, front, person.getDisplayName().getString()));
            }
            case "leviata" -> {
                VerdenLeviathanEntity beast = nearest(client, VerdenLeviathanEntity.class, 64);
                if (beast == null) return false;
                client.setScreen(new CineScreen(List.of(
                        new CineShot(90, 14, 10, -40, 20, 4, 3, 0.5, 1),
                        new CineShot(80, 8, 16, 60, 150, 1.5, 9, 1, 0.5)),
                        () -> beast.isAlive() ? beast.getPos() : null, behind, "Leviatã"));
            }
            case "lanternas" -> {
                Vec3d here = client.player.getPos();
                Location city = festival(client);
                client.setScreen(new CineScreen(List.of(
                        new CineShot(110, 9, 13, 0, 25, 1.6, 3, 4, 16),          // o olhar sobe com elas
                        new CineShot(140, 16, 26, -60, 30, 8, 30, 10, 20),       // grua por cima da cidade
                        new CineShot(90, 7, 7, 150, 190, 2, 2.5, 7, 12)),
                        () -> here, behind, city == null ? "Noite das lanternas" : "Noite das lanternas em " + city.name));
            }
            case "acampamento" -> {
                Vec3d fire = campfire(client);
                if (fire == null) return false;
                client.setScreen(new CineScreen(List.of(
                        new CineShot(130, 4.5, 3.8, -20, 45, 1.1, 1.4, 0.5, 0.7),  // junto ao fogo
                        new CineShot(110, 3.2, 3.6, 110, 160, 0.6, 1.0, 0.8, 0.9), // rente ao chão
                        new CineShot(170, 5, 11, 200, 260, 2, 7, 1, 14)),          // sobe até as estrelas
                        () -> fire, behind, "Descanso à beira do fogo"));
            }
            case "amanhecer" -> {
                Vec3d here = client.player.getPos();
                Location place = capitalAround(client, 300);
                client.setScreen(new CineScreen(List.of(
                        new CineShot(120, 5, 8, 160, 200, 1.2, 2.5, 1.6, 5),     // o herói diante do céu
                        new CineShot(160, 10, 30, -30, 60, 6, 34, 2, 0),         // sobe sobre os telhados
                        new CineShot(100, 24, 18, 100, 150, 20, 16, 3, 3)),
                        () -> here, behind, place == null ? "Amanhecer" : "Amanhece em " + place.name));
            }
            default -> {
                Vec3d here = client.player.getPos();
                client.setScreen(new CineScreen(List.of(
                        new CineShot(140, 6, 20, 0, 110, 2, 14, 1.5, 1),
                        new CineShot(140, 20, 20, 110, 250, 14, 11, 1, 2)),
                        () -> here, behind, ""));
            }
        }
        return true;
    }

    private static boolean safe(MinecraftClient client) {
        return client.player.isAlive() && client.player.hurtTime == 0
                && (client.player.isOnGround() || client.player.isTouchingWater() || client.player.hasVehicle())
                && client.world.getEntitiesByClass(HostileEntity.class,
                        client.player.getBoundingBox().expand(12), Entity::isAlive).isEmpty();
    }

    private static <E extends Entity> E nearest(MinecraftClient client, Class<E> type, double range) {
        E best = null;
        for (E entity : client.world.getEntitiesByClass(type,
                client.player.getBoundingBox().expand(range), Entity::isAlive)) {
            if (best == null || entity.squaredDistanceTo(client.player) < best.squaredDistanceTo(client.player)) {
                best = entity;
            }
        }
        return best;
    }

    private static Location festival(MinecraftClient client) {
        for (Location city : VerdenWorldMod.terrain().locations) {
            if (city.isCapital() && Math.hypot(client.player.getX() - city.x, client.player.getZ() - city.z) < 200
                    && LanternFestival.active(city.id, client.world.getTimeOfDay())) return city;
        }
        return null;
    }

    private static Vec3d campfire(MinecraftClient client) {
        BlockPos centre = client.player.getBlockPos();
        for (BlockPos pos : BlockPos.iterate(centre.add(-3, -1, -3), centre.add(3, 1, 3))) {
            BlockState state = client.world.getBlockState(pos);
            if (state.getBlock() instanceof CampfireBlock && state.get(CampfireBlock.LIT)) {
                return Vec3d.ofBottomCenter(pos);
            }
        }
        return null;
    }

    private static Location capitalAround(MinecraftClient client, double range) {
        for (Location city : VerdenWorldMod.terrain().locations) {
            if (city.isCapital()
                    && Math.hypot(client.player.getX() - city.x, client.player.getZ() - city.z) < range) return city;
        }
        return null;
    }

    private static void remember(String key) {
        SEEN.add(key);
        save();
    }

    private static void save() {
        try {
            Files.write(file, SEEN);
        } catch (IOException ignored) {
            // A escolha vale ao menos até fechar o jogo.
        }
    }
}
