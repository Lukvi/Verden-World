package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;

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

    private static VerdenResidentEntity npc;

    private static void shot(MinecraftServer server, int after, String name) {
        step(after, () -> tell(server, "shot:" + name));
    }

    private static void key(MinecraftServer server, int after, int code) {
        step(after, () -> tell(server, "key:" + code));
    }

    private static void script(MinecraftServer server) {
        ServerWorld world = server.getOverworld();
        step(160, () -> {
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
            intro.changeGameMode(GameMode.CREATIVE);
            for (int x = -12; x <= 12; x++) for (int z = -12; z <= 16; z++)
                world.setBlockState(new BlockPos(x, 219, z), Blocks.SMOOTH_STONE.getDefaultState(), 2);
            intro.teleport(world, 0.5, 220, 0.5, 0.0F, 8.0F);
            tell(server, "close");
        });
        step(60, () -> {
            String[] ids = {"flor_de_lunia", "papoula_rubra", "feixe_de_lenha", "feixe_de_trigo", "fieira_de_peixes",
                    "barra_forjada", "cantaro_dagua", "archote_vigia", "lanterna_votiva", "novelo_rubro"};
            var inventory = player(server).getInventory();
            for (int i = 0; i < ids.length; i++)
                inventory.setStack(i < 9 ? i : 40, new ItemStack(Registries.ITEM.get(VerdenWorldMod.id(ids[i]))));
        });
        shot(server, 40, "01_itens");
        step(20, () -> {
            player(server).getInventory().clear();
            npc = (VerdenResidentEntity) spawn(world, VerdenWorldMod.RESIDENT, 0.5, 220, 3.5, false);
        });
        step(100, () -> ResidentDialogueService.open(player(server), npc));
        key(server, 40, 32);
        shot(server, 60, "02_conversa_normal");
        step(10, () -> tell(server, "close"));
        step(30, () -> ProsaService.openFromDialogue(player(server), npc));
        shot(server, 80, "03_prosa_menu");
        key(server, 10, 49);
        shot(server, 25, "04_primeira_opcao");
        key(server, 30, 32);
        shot(server, 50, "05_resposta");
        key(server, 20, 49);
        shot(server, 25, "06_minha_fala");
        key(server, 30, 32);
        shot(server, 50, "07_replica");
        step(10, () -> tell(server, "close"));
        step(30, () -> {
            var marks = io.github.lukvi.verdenworld.player.ProsaState.get(world).of(player(server).getUuid());
            var mark = new io.github.lukvi.verdenworld.core.Prosa.Mark(npc.getUuid().toString(), 0);
            marks.put("a3.pedido", mark);
            marks.put("a4.vigia", mark);
            marks.put("m.pao", mark);
            command(server, "time set midnight");
            command(server, "weather rain 100000");
            ProsaService.openFromDialogue(player(server), npc);
        });
        shot(server, 90, "08_menu_noite_chuva");
        key(server, 5, 265);
        key(server, 5, 265);
        key(server, 5, 257);
        key(server, 20, 32);
        shot(server, 80, "09_diario");
        step(100, () -> tell(server, "stop"));
    }
}
