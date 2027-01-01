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

    private static void script(MinecraftServer server) {
        ServerWorld world = server.getOverworld();
        var town = VerdenWorldMod.terrain().locations.stream()
                .filter(l -> !l.pending && l.isSettlement() && !l.isCapital()
                        && !l.id.contains("karamarraw")).findFirst().orElseThrow();
        step(60, () -> {
            var intro = player(server);
            IntroductionCameraDirector.clear(intro);
            IntroductionCitySceneBuilder.clear(intro);
            IntroductionSceneBuilder.finish(intro);
            io.github.lukvi.verdenworld.player.IntroductionProgressState.get(world).set(intro.getUuid(), 99, -1);
            intro.setInvulnerable(false);
            command(server, "op Testador");
            command(server, "time set 2000");
            command(server, "weather clear 100000");
            command(server, "gamerule doDaylightCycle false");
            command(server, "gamerule doMobSpawning false");
            player(server).changeGameMode(GameMode.SURVIVAL);
            command(server, "effect give @a slow_falling 60 0");
            command(server, "effect give @a resistance 60 4");
            int y = VerdenWorldMod.terrain().sample(town.x, town.z).surface + 30;
            player(server).teleport(world, town.x + 0.5, y, town.z + 0.5, 0.0F, 20.0F);
            VerdenWorldMod.LOG.info("SMOKE cidade {} {} {}", town.id, town.x, town.z);
            tell(server, "close");
        });
        step(500, () -> {
            outdoors(server, town.x, town.z);
        });
        step(400, () -> {
            var p = player(server);
            var near = world.getEntitiesByType(VerdenWorldMod.RESIDENT, p.getBoundingBox().expand(32, 8, 32), r -> true);
            VerdenWorldMod.LOG.info("SMOKE moradores={} pos={} ceu={}", near.size(), p.getBlockPos(),
                    world.isSkyVisible(p.getBlockPos().up()));
            // Garante gente na rua para o teste.
            for (int i = 0; i < 10; i++) {
                var feet = ResidentPopulationService.findSafeStandPosition(world,
                        p.getBlockX() - 8 + (i % 5) * 4, p.getBlockZ() + 4 + (i / 5) * 4);
                if (feet == null || !world.isSkyVisible(feet.up())) continue;
                var extra = VerdenWorldMod.RESIDENT.create(world);
                extra.assignProfile(io.github.lukvi.verdenworld.entity.ResidentProfile.ambientLocal(town.id, i));
                extra.assignIdentity(town.id);
                extra.refreshPositionAndAngles(feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5, 0.0F, 0.0F);
                world.spawnEntity(extra);
            }
            var all = world.getEntitiesByType(VerdenWorldMod.RESIDENT, p.getBoundingBox().expand(20, 8, 20), r -> true);
            VerdenWorldMod.LOG.info("SMOKE na rua={} livres={}", all.size(), all.stream()
                    .filter(r -> world.isSkyVisible(r.getBlockPos().up()) && ShopLifeService.free(r, world.getTime()))
                    .count());
            command(server, "effect clear @a");
            tell(server, "third");
        });
        shot(server, "cidade");

        // Ladrão: vê se foge, depois apanha.
        step(10, () -> event(server, "ladrao"));
        step(20, () -> log(server, "ladrao"));
        shot(server, "ladrao");
        for (int i = 0; i < 10; i++) step(20, () -> log(server, "ladrao foge"));
        step(2, () -> beside(server, 1.8));
        step(4, () -> strike(server));
        step(10, () -> log(server, "ladrao apanhado"));
        shot(server, "ladrao_pego");

        // Duelo de verdade, com golpes dos dois lados.
        step(160, () -> {
            player(server).setStackInHand(Hand.MAIN_HAND, new ItemStack(net.minecraft.item.Items.IRON_SWORD));
            event(server, "duelo");
        });
        step(60, () -> log(server, "duelo oferta"));
        shot(server, "duelo_oferta");
        step(40, () -> StreetEventService.smokeTouch(player(server)));
        shot(server, "duelo_cutscene");
        step(115, () -> log(server, "duelo pos-cutscene"));
        shot(server, "duelo_confronto");
        step(60, () -> log(server, "duelo lutem"));
        for (int i = 0; i < 60; i++) {
            step(15, () -> {
                strike(server);
                log(server, "duelo");
            });
            if (i == 2 || i == 8) shot(server, "duelo_luta" + i);
        }
        shot(server, "duelo_fim");

        // Torneio: três lutas.
        step(100, () -> {
            player(server).setHealth(20.0F);
            event(server, "torneio");
        });
        step(60, () -> StreetEventService.smokeTouch(player(server)));
        step(180, () -> log(server, "torneio inicio"));
        shot(server, "torneio_confronto");
        for (int i = 0; i < 120; i++) {
            step(15, () -> {
                strike(server);
                log(server, "torneio");
            });
            if (i % 12 == 11 && i < 80) shot(server, "torneio" + i);
        }
        shot(server, "torneio_fim");

        // Criança e visita.
        step(60, () -> people(server, town.x + 24, town.z - 24, town.id));
        step(100, () -> {
            player(server).setHealth(20.0F);
            VerdenWorldMod.LOG.info("SMOKE diag {}", StreetEventService.smokeDiag(player(server)));
            event(server, "crianca");
        });
        step(30, () -> log(server, "crianca"));
        step(2, () -> beside(server, 1.5));
        step(20, () -> StreetEventService.smokeTouch(player(server)));
        shot(server, "crianca");
        step(20, () -> log(server, "crianca segue"));
        step(10, () -> {
            var parent = StreetEventService.smokeAsker(player(server));
            if (parent != null) player(server).teleport(world, parent.getX() + 1.5, parent.getY(), parent.getZ(), 90.0F, 10.0F);
            VerdenWorldMod.LOG.info("SMOKE levou ao pai={}", parent != null);
        });
        for (int i = 0; i < 6; i++) step(40, () -> log(server, "crianca segue"));
        step(100, () -> log(server, "crianca fim"));
        step(100, () -> event(server, "visita"));
        for (int i = 0; i < 8; i++) step(25, () -> log(server, "visita"));
        shot(server, "visita");

        step(60, () -> command(server, "execute as @a at @a run verden_cronica"));
        step(30, () -> tell(server, "shot:cronica"));
        step(20, () -> tell(server, "close"));
        step(60, () -> tell(server, "stop"));
    }
}
