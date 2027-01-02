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

    private static void log(MinecraftServer server, String tag) {
        VerdenWorldMod.LOG.info("SMOKE {} | {}", tag, StreetEventService.smokeState(player(server)));
    }

    private static void shot(MinecraftServer server, String name) {
        step(2, () -> tell(server, "shot:" + name));
    }

    /** A rua aberta mais próxima do ponto. */
    private static void outdoors(MinecraftServer server, int cx, int cz) {
        ServerWorld world = server.getOverworld();
        for (int r = 4; r <= 60; r += 4)
            for (int a = 0; a < 16; a++) {
                int x = cx + (int) (Math.cos(a * Math.PI / 8) * r), z = cz + (int) (Math.sin(a * Math.PI / 8) * r);
                var feet = ResidentPopulationService.findSafeStandPosition(world, x, z);
                if (feet == null || !world.isSkyVisible(feet.up())) continue;
                player(server).teleport(world, x + 0.5, feet.getY(), z + 0.5, 0.0F, 10.0F);
                return;
            }
        VerdenWorldMod.LOG.error("SMOKE FALHA sem rua aberta");
    }

    /** Volta à rua e garante gente por perto. */
    private static void people(MinecraftServer server, int cx, int cz, String home) {
        outdoors(server, cx, cz);
        ServerWorld world = server.getOverworld();
        var p = player(server);
        for (int i = 0; i < 10; i++) {
            var feet = ResidentPopulationService.findSafeStandPosition(world,
                    p.getBlockX() - 8 + (i % 5) * 4, p.getBlockZ() + 4 + (i / 5) * 4);
            if (feet == null || !world.isSkyVisible(feet.up())) continue;
            var extra = VerdenWorldMod.RESIDENT.create(world);
            extra.assignProfile(io.github.lukvi.verdenworld.entity.ResidentProfile.ambientLocal(home, 100 + i));
            extra.assignIdentity(home);
            extra.refreshPositionAndAngles(feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5, 0.0F, 0.0F);
            world.spawnEntity(extra);
        }
    }

    private static void event(MinecraftServer server, String which) {
        server.getCommandManager().executeWithPrefix(server.getCommandSource(),
                "execute as @a at @a run verden_acontecimento " + which);
        VerdenWorldMod.LOG.info("SMOKE comando {} -> {}", which, StreetEventService.smokeState(player(server)));
    }

    private static void beside(MinecraftServer server, double reach) {
        var actor = StreetEventService.smokeActor(player(server));
        if (actor == null) return;
        var p = player(server);
        p.teleport(p.getServerWorld(), actor.getX() + reach, actor.getY(), actor.getZ(), 90.0F, 10.0F);
    }

    /** Olha para o alvo e golpeia se alcançar. */
    private static void strike(MinecraftServer server) {
        var p = player(server);
        var actor = StreetEventService.smokeActor(p);
        if (actor == null) return;
        double dx = actor.getX() - p.getX(), dz = actor.getZ() - p.getZ();
        float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        p.teleport(p.getServerWorld(), p.getX(), p.getY(), p.getZ(), yaw, 10.0F);
        if (p.distanceTo(actor) < 3.6F) {
            p.attack(actor);
            p.swingHand(Hand.MAIN_HAND, true);
        }
    }

    private static void journey(MinecraftServer server, String tag) {
        var p = player(server);
        var journey = io.github.lukvi.verdenworld.player.JourneyState.get(p.getServerWorld()).of(p.getUuid());
        var intro = io.github.lukvi.verdenworld.player.IntroductionProgressState.get(p.getServerWorld());
        VerdenWorldMod.LOG.info("SMOKE {} | etapa={} nome={} objetivo={} monters={} pos={} renasce={}", tag,
                intro.get(p.getUuid()).stage(), intro.characterName(p.getUuid()), journey,
                FastTravelService.money(p), p.getBlockPos().toShortString(),
                p.getSpawnPointPosition() == null ? "-" : p.getSpawnPointPosition().toShortString());
    }

    private static void script(MinecraftServer server) {
        // A abertura é conduzida pelo cliente (pular, nome, nascimento).
        step(200, () -> journey(server, "nasceu"));
        shot(server, "nasceu");
        step(40, () -> JourneyService.talked(player(server)));
        step(60, () -> journey(server, "conversou"));
        shot(server, "objetivo_trabalho");
        step(60, () -> {
            var p = player(server);
            io.github.lukvi.verdenworld.player.ShopJobState.get(p.getServerWorld()).of(p.getUuid()).done.put(1L, 1);
        });
        step(60, () -> journey(server, "trabalhou"));
        step(60, () -> {
            var p = player(server);
            InnState.get(server).room(p.getUuidAsString() + "|1").paidUntil = 1_000_000L;
        });
        step(60, () -> journey(server, "quarto"));
        step(20, () -> player(server).giveItemStack(new ItemStack(net.minecraft.item.Items.IRON_SWORD)));
        step(60, () -> journey(server, "armado"));
        step(20, () -> {
            var p = player(server);
            io.github.lukvi.verdenworld.player.ShopJobState.get(p.getServerWorld()).of(p.getUuid()).done.put(1L, 3);
        });
        step(60, () -> journey(server, "fim"));
        shot(server, "fim");
        step(60, () -> tell(server, "stop"));
    }
}
