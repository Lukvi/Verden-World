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

    private static io.github.lukvi.verdenworld.player.CareerState.Worker worker(MinecraftServer server) {
        var p = player(server);
        return io.github.lukvi.verdenworld.player.CareerState.get(p.getServerWorld()).of(p.getUuid());
    }

    private static void career(MinecraftServer server, String tag) {
        var w = worker(server);
        VerdenWorldMod.LOG.info("SMOKE {} | oficio={} tarefas={} progresso={} pago={} feitos={} monters={} pos={}", tag,
                w.career, w.tasks.size(), w.progress, w.lastPaid, w.shifts, FastTravelService.money(player(server)),
                player(server).getBlockPos().toShortString());
    }

    private static void act(MinecraftServer server, String action) {
        var p = player(server);
        var town = VerdenWorldMod.terrain().byId.get("geerd");
        CareerService.handle(p, town, p.getBlockPos(), action);
        career(server, action);
    }

    /** Cumpre a próxima tarefa aberta, do jeito que o jogador faria. */
    private static void work(MinecraftServer server) {
        var p = player(server);
        var w = worker(server);
        for (int i = 0; i < w.tasks.size(); i++) {
            var task = w.tasks.get(i);
            if (w.progress.get(i) >= task.amount()) continue;
            VerdenWorldMod.LOG.info("SMOKE tarefa {}", task);
            switch (task.kind()) {
                case VISIT -> p.teleport(p.getServerWorld(), task.x() + 0.5, task.y(), task.z() + 1.5, 180.0F, 10.0F);
                case BRING -> {
                    p.giveItemStack(new ItemStack(Registries.ITEM.get(net.minecraft.util.Identifier.of(task.target())),
                            task.amount()));
                    act(server, "entregar");
                }
                case HUNT -> {
                    for (int n = 0; n < task.amount(); n++) {
                        EntityType<?> type = task.target().equals("esqueletos") ? EntityType.SKELETON
                                : task.target().equals("aranhas") ? EntityType.SPIDER : EntityType.ZOMBIE;
                        var mob = spawn(p.getServerWorld(), type, p.getX() + 2, p.getY(), p.getZ(), false);
                        mob.damage(p.getDamageSources().playerAttack(p), 500.0F);
                    }
                }
            }
            return;
        }
    }

    private static io.github.lukvi.verdenworld.player.GuildState.Member member(MinecraftServer server) {
        var p = player(server);
        return io.github.lukvi.verdenworld.player.GuildState.get(p.getServerWorld()).of(p.getUuid());
    }

    private static void guild(MinecraftServer server, String tag) {
        var m = member(server);
        var p = player(server);
        int prey = p.getServerWorld().getEntitiesByClass(net.minecraft.entity.mob.HostileEntity.class,
                p.getBoundingBox().expand(60.0), mob -> mob.isAlive() && !mob.getCommandTags().isEmpty()).size();
        VerdenWorldMod.LOG.info("SMOKE {} | guilda={} caps={} rep={} tarefas={} prog={} chefe={} presas={} monters={} vida={} pos={}",
                tag, m.guild, m.chapters, m.reputation, m.tasks.size(), m.progress, m.boss, prey,
                FastTravelService.money(p), p.getHealth(), p.getBlockPos().toShortString());
    }

    private static void ask(MinecraftServer server, String request) {
        var p = player(server);
        var town = VerdenWorldMod.terrain().byId.get("geerd");
        GuildService.handle(p, town, p.getBlockPos(), request, "x:y:z:");
        guild(server, request);
    }

    private static void ground(MinecraftServer server) {
        var p = player(server);
        var at = HuntGround.of(VerdenWorldMod.terrain().byId.get("geerd"));
        p.teleport(p.getServerWorld(), at.getX() + 0.5, at.getY() + 2, at.getZ() + 0.5, 0.0F, 15.0F);
        VerdenWorldMod.LOG.info("SMOKE campo {}", at.toShortString());
    }

    private static void slay(MinecraftServer server) {
        var p = player(server);
        var mobs = p.getServerWorld().getEntitiesByClass(net.minecraft.entity.mob.HostileEntity.class,
                p.getBoundingBox().expand(60.0), mob -> mob.isAlive() && !mob.getCommandTags().isEmpty());
        for (var mob : mobs) {
            VerdenWorldMod.LOG.info("SMOKE abate {} tags={} vida={}", mob.getType(), mob.getCommandTags(), mob.getHealth());
            mob.damage(p.getDamageSources().playerAttack(p), 500.0F);
        }
        guild(server, "abate");
    }

    /** Faz a próxima tarefa aberta do capítulo, do jeito que o jogador faria. */
    private static void play(MinecraftServer server) {
        var p = player(server);
        var m = member(server);
        for (int i = 0; i < m.tasks.size(); i++) {
            var task = m.tasks.get(i);
            if (m.progress.get(i) >= task.amount()) continue;
            switch (task.kind()) {
                case VISIT -> p.teleport(p.getServerWorld(), task.x() + 0.5, task.y(), task.z() + 1.5, 180.0F, 10.0F);
                case BRING -> p.giveItemStack(new ItemStack(
                        Registries.ITEM.get(net.minecraft.util.Identifier.of(task.target())), task.amount()));
                case HUNT -> {
                    ground(server);
                    slay(server);
                }
            }
            if (task.kind() != io.github.lukvi.verdenworld.core.CareerPolicy.Kind.BRING) return;
        }
    }

    private static void chapter(MinecraftServer server, String guild, int path, String name) {
        step(40, () -> ask(server, "aceitar:" + guild + ":" + path));
        shot(server, name + "-andando");
        for (int i = 0; i < 9; i++) step(100, () -> play(server));
        step(40, () -> guild(server, "antes-de-falar"));
        step(40, () -> ask(server, "falar"));
        shot(server, name + "-fim");
    }

    private static void heaven(MinecraftServer server, String tag) {
        var p = player(server);
        var sky = io.github.lukvi.verdenworld.player.SkyState.get(p.getServerWorld()).of(p.getUuid());
        VerdenWorldMod.LOG.info("SMOKE {} | acesas={} niveis={} dano={} armadura={} passo={} alcance={} vida={}/{} sorte={} efeitos={}",
                tag, sky.lit, io.github.lukvi.verdenworld.player.PlayerProgressState.get(p.getServerWorld())
                        .get(p.getUuid()).totalLevels(),
                p.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.GENERIC_ATTACK_DAMAGE),
                p.getArmor(),
                p.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MOVEMENT_SPEED),
                p.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.PLAYER_BLOCK_INTERACTION_RANGE),
                p.getHealth(), p.getMaxHealth(), p.getLuck(), p.getStatusEffects().size());
    }

    private static void heaven(MinecraftServer server, String tag) {
        var p = player(server);
        VerdenWorldMod.LOG.info("SMOKE {} | dano={} armadura={} alcance={} vida={}/{} absorcao={} efeitos={}", tag,
                p.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.GENERIC_ATTACK_DAMAGE),
                p.getArmor(),
                p.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.PLAYER_BLOCK_INTERACTION_RANGE),
                p.getHealth(), p.getMaxHealth(), p.getAbsorptionAmount(), p.getActiveStatusEffects().keySet().stream()
                        .map(effect -> effect.getIdAsString()).toList());
    }

    private static void hurt(MinecraftServer server) {
        var p = player(server);
        boolean hit = p.damage(p.getDamageSources().generic(), 18.0F);
        VerdenWorldMod.LOG.info("SMOKE golpe={} modo={} invulneravel={} criativo={} vida={}", hit,
                p.interactionManager.getGameMode(), p.isInvulnerable(), p.isCreative(), p.getHealth());
    }

    private static void script(MinecraftServer server) {
        step(20, () -> {
            var p = player(server);
            for (var skill : io.github.lukvi.verdenworld.core.PlayerProgress.Skill.values())
                PlayerSkillEvents.award(p.getServerWorld(), p, skill, 1100);
        });
        step(20, () -> hurt(server));
        step(40, () -> command(server, "gamemode survival @a"));
        for (var sign : io.github.lukvi.verdenworld.core.SkyPolicy.Sign.values())
            for (var star : sign.stars) step(5, () -> SkyService.light(player(server), star.id()));
        step(100, () -> hurt(server));
        step(30, () -> heaven(server, "ferido"));
        step(200, () -> command(server, "kill @a"));
        step(40, () -> server.getPlayerManager().respawnPlayer(player(server), false,
                Entity.RemovalReason.KILLED));
        step(60, () -> heaven(server, "renascido"));
        step(60, () -> tell(server, "stop"));
    }
}
