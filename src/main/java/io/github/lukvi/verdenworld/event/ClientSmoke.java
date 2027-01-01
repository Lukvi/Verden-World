package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.MedievalContent;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/** Só no ramo de teste: encena o conteúdo para um cliente de verdade renderizar. */
public final class ClientSmoke {
    private static final ArrayDeque<Object[]> STEPS = new ArrayDeque<>();
    private static final List<Entity> SPAWNED = new ArrayList<>();
    private static int wait = -1;

    private static void step(int after, Runnable action) {
        STEPS.add(new Object[] {after, action});
    }

    public static void register() {
        if (System.getenv("VERDEN_SMOKE") == null) return;
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getPlayerManager().getPlayerList().isEmpty()) return;
            ServerPlayerEntity player = server.getPlayerManager().getPlayerList().get(0);
            if (wait < 0) {
                script(server);
                wait = 200;
            }
            if (wait-- > 0 || STEPS.isEmpty()) return;
            Object[] next = STEPS.poll();
            try {
                ((Runnable) next[1]).run();
            } catch (Throwable t) {
                VerdenWorldMod.LOG.error("SMOKE FALHA passo", t);
            }
            wait = (Integer) next[0];
        });
    }

    private static ServerPlayerEntity player(MinecraftServer server) {
        return server.getPlayerManager().getPlayerList().get(0);
    }

    private static void command(MinecraftServer server, String line) {
        server.getCommandManager().executeWithPrefix(server.getCommandSource().withSilent(), line);
    }

    private static void tell(MinecraftServer server, String text) {
        VerdenWorldMod.LOG.info("SMOKE {}", text);
        player(server).sendMessage(Text.literal("SMOKE:" + text));
    }

    private static Entity spawn(ServerWorld world, EntityType<?> type, double x, double y, double z, boolean ai) {
        Entity entity = type.create(world);
        if (entity == null) return null;
        entity.refreshPositionAndAngles(x, y, z, 180.0F, 0.0F);
        if (entity instanceof MobEntity mob) {
            mob.initialize(world, world.getLocalDifficulty(BlockPos.ofFloored(x, y, z)), SpawnReason.COMMAND, null);
            mob.setAiDisabled(!ai);
            mob.setPersistent();
            mob.setHeadYaw(180.0F);
            mob.setBodyYaw(180.0F);
        }
        world.spawnEntity(entity);
        SPAWNED.add(entity);
        return entity;
    }

    private static void clear() {
        SPAWNED.forEach(Entity::discard);
        SPAWNED.clear();
    }

    private static int number;

    private static void script(MinecraftServer server) {
        ServerWorld world = server.getOverworld();
        var terrain = VerdenWorldMod.terrain();
        step(100, () -> {
            var intro = player(server);
            IntroductionCameraDirector.clear(intro);
            IntroductionCitySceneBuilder.clear(intro);
            IntroductionSceneBuilder.finish(intro);
            io.github.lukvi.verdenworld.player.IntroductionProgressState.get(world).set(intro.getUuid(), 99, -1);
            command(server, "time set 5000");
            command(server, "weather clear 1000000");
            command(server, "gamerule doDaylightCycle false");
            command(server, "gamerule doWeatherCycle false");
            command(server, "gamerule doMobSpawning false");
            intro.changeGameMode(GameMode.SPECTATOR);
            tell(server, "hud");
        });
        var campos = terrain.byId.get("campos_malditos");
        double cx = campos.x + 0.5, cz = campos.z + 0.5;
        int level = terrain.sample(campos.x, campos.z).surface + 1;
        shot(server, "1_posto_alto", cx + 22, level + 26, cz + 30, 143, 36);
        shot(server, "2_trilha", cx + 24, level + 4, cz + 6, 100, 6);
        step(20, () -> command(server, "gamemode creative @a"));
        shot(server, "3_cobrador", cx + 7, level, cz, 90, 0);
        step(400, () -> { });
        step(20, () -> command(server, "execute at @e[type=verden_world:lycanthrope,limit=1] run tp @a ~-5 ~1 ~4 facing ~ ~1.5 ~"));
        step(8, () -> tell(server, "shot:4_fera"));
        step(900, () -> command(server, "execute at @e[type=verden_world:franklin,limit=1] run tp @a ~-3 ~ ~-3 facing ~ ~1.2 ~"));
        step(8, () -> tell(server, "shot:5_franklin"));
        step(100, () -> tell(server, "stop"));
    }

    private static void shot(MinecraftServer server, String name, double x, double y, double z, float yaw, float pitch) {
        step(300, () -> {
            tell(server, "close");
            player(server).teleport(server.getOverworld(), x, y, z, yaw, pitch);
        });
        step(10, () -> tell(server, "shot:" + name));
    }

    private static void view(MinecraftServer server, String id, int x, int z) {
        ServerWorld world = server.getOverworld();
        String name = String.format("%02d_%s", ++number, id);
        step(260, () -> {
            tell(server, "close");
            int y = VerdenWorldMod.terrain().sample(x, z).surface;
            player(server).teleport(world, x + 0.5, y + 70, z - 85 + 0.5, 0.0F, 38.0F);
        });
        step(10, () -> tell(server, "shot:" + name + "_alto"));
        step(120, () -> {
            var terrain = VerdenWorldMod.terrain();
            int[] spot = null;
            // Um ponto ao ar livre, ao nível do chão, olhando para o centro.
            search:
            for (int radius = 28; radius <= 60; radius += 8)
                for (int angle = 180; angle < 540; angle += 30) {
                    int sx = x + (int) (Math.sin(Math.toRadians(angle)) * radius);
                    int sz = z + (int) (Math.cos(Math.toRadians(angle)) * radius);
                    int top = world.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, sx, sz);
                    if (top <= terrain.sample(sx, sz).surface + 2) {
                        spot = new int[] {sx, top, sz};
                        break search;
                    }
                }
            if (spot == null) spot = new int[] {x, world.getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, x, z - 40), z - 40};
            float yaw = (float) Math.toDegrees(Math.atan2(-(x - spot[0]), z - spot[2]));
            player(server).teleport(world, spot[0] + 0.5, spot[1] + 1.5, spot[2] + 0.5, yaw, -4.0F);
        });
        step(10, () -> tell(server, "shot:" + name + "_chao"));
    }
}
