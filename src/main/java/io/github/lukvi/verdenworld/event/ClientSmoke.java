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

    private static void script(MinecraftServer server) {
        ServerWorld world = server.getOverworld();
        step(100, () -> {
            tell(server, "shot:chegada");
        });
        step(60, () -> {
            var intro = player(server);
            IntroductionCameraDirector.clear(intro);
            IntroductionCitySceneBuilder.clear(intro);
            IntroductionSceneBuilder.finish(intro);
            io.github.lukvi.verdenworld.player.IntroductionProgressState.get(world).set(intro.getUuid(), 99, -1);
            intro.setInvulnerable(false);
            command(server, "time set noon");
            command(server, "weather clear 100000");
            command(server, "gamerule doDaylightCycle false");
            command(server, "gamerule doMobSpawning false");
            player(server).changeGameMode(GameMode.CREATIVE);
            for (int x = -30; x <= 30; x++) for (int z = -30; z <= 40; z++)
                world.setBlockState(new BlockPos(x, 219, z), Blocks.SMOOTH_STONE.getDefaultState(), 2);
            player(server).teleport(world, 0.5, 220, 0.5, 0.0F, 8.0F);
            tell(server, "close");
        });
        List<EntityType<?>> types = new ArrayList<>();
        for (EntityType<?> type : Registries.ENTITY_TYPE)
            if (Registries.ENTITY_TYPE.getId(type).getNamespace().equals("verden_world")) types.add(type);
        for (int from = 0; from < types.size(); from += 4) {
            List<EntityType<?>> group = types.subList(from, Math.min(types.size(), from + 4));
            String name = "bichos" + (from / 4);
            step(40, () -> {
                clear();
                StringBuilder names = new StringBuilder();
                for (int i = 0; i < group.size(); i++) {
                    spawn(world, group.get(i), 4.5 - i * 3.0, 220, 7.5, false);
                    names.append(' ').append(Registries.ENTITY_TYPE.getId(group.get(i)).getPath());
                }
                VerdenWorldMod.LOG.info("SMOKE {}:{}", name, names);
                tell(server, "close");
            });
            step(10, () -> tell(server, "shot:" + name));
        }
        step(20, () -> clear());
        for (var item : Registries.ITEM) {
            if (!Registries.ITEM.getId(item).getNamespace().equals("verden_world")) continue;
            step(1, () -> player(server).setStackInHand(Hand.MAIN_HAND, new ItemStack(item)));
        }
        step(20, () -> {
            player(server).setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            player(server).equipStack(EquipmentSlot.CHEST, new ItemStack(MedievalContent.ASAS_DE_FERRO));
            tell(server, "third");
        });
        step(30, () -> tell(server, "shot:asas_costas"));
        step(10, () -> {
            player(server).changeGameMode(GameMode.SURVIVAL);
            player(server).teleport(world, 0.5, 290, 0.5, 0.0F, 5.0F);
        });
        step(15, () -> tell(server, "fly"));
        for (int i = 0; i < 16; i++) step(5, () -> VerdenWorldMod.LOG.info("SMOKE pos voando={} {}",
                player(server).isFallFlying(), player(server).getPos()));
        step(5, () -> tell(server, "shot:asas_voo"));
        step(30, () -> {
            VerdenWorldMod.LOG.info("SMOKE voando={} y={} z={}", player(server).isFallFlying(),
                    player(server).getY(), player(server).getZ());
            tell(server, "shot:asas_voo2");
        });
        step(20, () -> {
            tell(server, "land");
            player(server).changeGameMode(GameMode.CREATIVE);
            player(server).teleport(world, 0.5, 220, 0.5, 0.0F, 0.0F);
        });
        step(60, () -> {
            clear();
            spawn(world, LegendService.DAN, 0.5, 220, 9.5, true);
            for (int i = 0; i < 3; i++) spawn(world, EntityType.HUSK, -4 + i * 4, 220, 20, true);
            tell(server, "close");
        });
        for (int i = 0; i < 6; i++) {
            String name = "dan" + i;
            step(25, () -> tell(server, "shot:" + name));
        }
        step(20, () -> {
            clear();
            player(server).teleport(world, 0.5, 220, 0.5, 0.0F, 0.0F);
            tell(server, "grimoire");
        });
        step(40, () -> tell(server, "shot:grimorio"));
        step(20, () -> tell(server, "close"));
        step(20, () -> tell(server, "journal"));
        step(40, () -> tell(server, "shot:diario"));
        step(20, () -> tell(server, "close"));
        var town = VerdenWorldMod.terrain().byId.get("karamarraw");
        if (town != null) {
            step(20, () -> {
                player(server).changeGameMode(GameMode.SURVIVAL);
                command(server, "effect give @a resistance infinite 4");
                command(server, "effect give @a slow_falling 30 0");
                int y = VerdenWorldMod.terrain().sample(town.x, town.z).surface + 6;
                player(server).teleport(world, town.x + 0.5, y, town.z + 0.5, 0.0F, 0.0F);
                VerdenWorldMod.LOG.info("SMOKE ilha {} {} {} {}", town.name, town.x, y, town.z);
            });
            for (int i = 0; i < 8; i++) {
                String name = "karamarraw" + i;
                step(100, () -> {
                    var near = world.getOtherEntities(player(server), player(server).getBoundingBox().expand(48));
                    VerdenWorldMod.LOG.info("SMOKE ilha pos={} chao={} perto={}", player(server).getBlockPos(),
                            player(server).isOnGround(), near.stream().map(e -> Registries.ENTITY_TYPE.getId(e.getType()).getPath()).toList());
                    tell(server, "shot:" + name);
                });
            }
        }
        step(100, () -> tell(server, "stop"));
    }
}
