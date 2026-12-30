package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.KaramarrawPolicy;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.AmbientEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AbstractHorseEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.SubtitleS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleFadeS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Karamarraw: nenhum bicho vive ali, e quem desembarca encontra um último enviado, já quase tomado.
 * Ele é dominado, fala com a voz de Razor e some na névoa; depois vêm as alucinações. A cena é uma
 * adaptação de gameplay e não mostra ninguém se ferindo.
 */
public final class KaramarrawService {
    private static final String TAG = "verden_enviado";
    /** Marcos da cena, em ticks desde o desembarque. */
    private static final int APPEAR = 120, TAKEN = 260, LEAVE = 360, GONE = 480, END = 760;

    private static final class Scene {
        int tick;
        VerdenResidentEntity envoy;
        Vec3d away;
    }

    private static final Map<UUID, Scene> SCENES = new HashMap<>();

    private static final String[] WHISPERS = {"...fique.", "Você já esteve aqui.", "Olhe para trás.",
            "Eles também acharam que iam voltar.", "A água leva. A ilha guarda.", "Que nome é o seu, mesmo?"};

    private KaramarrawService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(KaramarrawService::tick);
        UseEntityCallback.EVENT.register((player, world, hand, target, hit) ->
                target.getCommandTags().contains(TAG) ? ActionResult.FAIL : ActionResult.PASS);
    }

    private static void tick(ServerWorld world) {
        if (world.getRegistryKey() != World.OVERWORLD
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        Location island = VerdenWorldMod.terrain().byId.get("karamarraw");
        // Cena de quem saiu do jogo ou mudou de mundo termina ali.
        SCENES.entrySet().removeIf(entry -> {
            ServerPlayerEntity player = world.getServer().getPlayerManager().getPlayer(entry.getKey());
            if (player != null && player.getServerWorld() == world && player.isAlive()) return false;
            if (entry.getValue().envoy != null) entry.getValue().envoy.discard();
            return true;
        });
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isSpectator() || !player.isAlive()
                    || !KaramarrawPolicy.onIsland(island, player.getBlockX(), player.getBlockZ())) continue;
            if (world.getTime() % 40L == 0L) silence(world, player);
            Scene scene = SCENES.get(player.getUuid());
            if (scene != null) {
                play(world, player, scene);
                if (++scene.tick > END) SCENES.remove(player.getUuid());
                continue;
            }
            KaramarrawState state = KaramarrawState.get(world.getServer());
            if (!state.landed(player.getUuid())) {
                // Só com os pés na terra: de barco, ainda no mar, nada acontece.
                if (player.isOnGround() && !player.isTouchingWater()) {
                    state.markLanded(player.getUuid());
                    SCENES.put(player.getUuid(), new Scene());
                }
            } else if (world.getTime() % 200L == 0L && world.random.nextInt(12) == 0) {
                whisper(world, player);
            }
        }
    }

    /** Nada vive na ilha. Animais do jogador (domados, com nome, presos ou montados) ficam. */
    private static void silence(ServerWorld world, ServerPlayerEntity player) {
        Box around = player.getBoundingBox().expand(96.0D, 48.0D, 96.0D);
        for (MobEntity mob : world.getEntitiesByClass(MobEntity.class, around,
                m -> m instanceof PassiveEntity || m instanceof AmbientEntity)) {
            if (mob.hasCustomName() || mob.isLeashed() || mob.hasVehicle() || mob.hasPassengers() || mob.isPersistent()
                    || mob instanceof TameableEntity pet && pet.isTamed()
                    || mob instanceof AbstractHorseEntity horse && horse.isTame()
                    || mob instanceof VerdenResidentEntity) continue;
            mob.discard();
        }
        // Enviado que sobrou de um servidor fechado no meio da cena.
        for (VerdenResidentEntity left : world.getEntitiesByType(VerdenWorldMod.RESIDENT, around,
                r -> r.getCommandTags().contains(TAG)))
            if (SCENES.values().stream().noneMatch(s -> s.envoy == left)) left.discard();
    }

    private static void play(ServerWorld world, ServerPlayerEntity player, Scene scene) {
        int t = scene.tick;
        if (t == 0) {
            title(player, "Karamarraw", "Nenhum pássaro. Nenhum inseto.");
            effect(player, new StatusEffectInstance(StatusEffects.DARKNESS, 80, 0, false, false));
            sound(world, player, SoundEvents.AMBIENT_CAVE.value(), 1.0F, 0.6F);
        }
        if (t == 80) whisper(world, player);
        if (t == APPEAR) appear(world, player, scene);
        VerdenResidentEntity envoy = scene.envoy;
        if (envoy != null && envoy.isAlive()) {
            if (t == APPEAR + 20) envoy.say("Um navio? Não... não desça. Volte.", 70);
            if (t == APPEAR + 80) envoy.say("Ele fala quando a gente para de andar.", 60);
            if (t < LEAVE) look(envoy, player.getPos());
            if (t >= TAKEN && t < GONE && t % 4 == 0)
                world.spawnParticles(ParticleTypes.SQUID_INK, envoy.getX(), envoy.getEyeY(), envoy.getZ(), 3, 0.2D, 0.1D, 0.2D, 0.01D);
            if (t == TAKEN) {
                sound(world, player, SoundEvents.ENTITY_WARDEN_HEARTBEAT, 1.5F, 0.7F);
                tell(player, "Ele para no meio da frase. Os olhos ficam inteiros negros.", Formatting.DARK_GRAY);
            }
            if (t == TAKEN + 40) envoy.say("Bem-vindo. Sente-se. Temos todo o tempo.", 60);
            if (t >= LEAVE && t < GONE) walkAway(envoy, scene);
        }
        if (t == LEAVE) tell(player, "Sem olhar para você, ele caminha para dentro da névoa.", Formatting.DARK_GRAY);
        if (t == GONE) vanish(world, player, scene);
        if (t > GONE && t < END) hallucinate(world, player, t);
        if (t == END) {
            title(player, "", "O silêncio volta. A ilha espera.");
            tell(player, "No centro da ilha, a leste da clareira, há um círculo que ninguém deveria visitar.",
                    Formatting.GRAY);
        }
    }

    private static void appear(ServerWorld world, ServerPlayerEntity player, Scene scene) {
        Vec3d forward = Vec3d.fromPolar(0.0F, player.getYaw());
        BlockPos at = null;
        for (int distance = 6; distance >= 2 && at == null; distance--) {
            Vec3d spot = player.getPos().add(forward.multiply(distance));
            BlockPos column = BlockPos.ofFloored(spot);
            BlockPos ground = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, column);
            if (Math.abs(ground.getY() - player.getBlockY()) <= 4) at = ground;
        }
        if (at == null) at = player.getBlockPos();
        VerdenResidentEntity envoy = VerdenWorldMod.RESIDENT.create(world);
        if (envoy == null) return;
        envoy.refreshPositionAndAngles(at, 0.0F, 0.0F);
        envoy.assignProfile(ResidentProfile.ambientLocal("karamarraw", 0));
        envoy.assignIdentity("karamarraw");
        envoy.setCustomName(Text.literal("Enviado perdido"));
        envoy.setAiDisabled(true);
        envoy.setInvulnerable(true);
        envoy.setSilent(true);
        envoy.addCommandTag(TAG);
        if (!world.spawnEntity(envoy)) return;
        scene.envoy = envoy;
        scene.away = forward;
    }

    private static void walkAway(VerdenResidentEntity envoy, Scene scene) {
        Vec3d next = envoy.getPos().add(scene.away.multiply(0.07D));
        BlockPos ground = envoy.getWorld().getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, BlockPos.ofFloored(next));
        double y = Math.abs(ground.getY() - envoy.getY()) <= 1.5D ? ground.getY() : envoy.getY();
        look(envoy, next.add(scene.away));
        envoy.requestTeleport(next.x, y, next.z);
    }

    /** Some na névoa e deixa para trás o caderno. */
    private static void vanish(ServerWorld world, ServerPlayerEntity player, Scene scene) {
        Vec3d at = scene.envoy != null ? scene.envoy.getPos() : player.getPos();
        world.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x, at.y + 0.5D, at.z, 40, 0.6D, 0.8D, 0.6D, 0.01D);
        sound(world, player, SoundEvents.AMBIENT_SOUL_SAND_VALLEY_MOOD.value(), 2.0F, 0.6F);
        if (scene.envoy != null) scene.envoy.discard();
        scene.envoy = null;
        ItemStack diary = new ItemStack(Items.PAPER);
        diary.set(DataComponentTypes.CUSTOM_NAME, Text.literal("Folha de um diário encharcado"));
        diary.set(DataComponentTypes.LORE, new LoreComponent(List.of(
                Text.literal("Terceiro dia. Contei cinco homens. Somos quatro."),
                Text.literal("Não há bichos. Então quem anda à noite?"),
                Text.literal("Se ouvir o seu nome, não responda."))));
        ItemEntity drop = new ItemEntity(world, at.x, at.y + 0.3D, at.z, diary);
        drop.setNeverDespawn();
        world.spawnEntity(drop);
    }

    /** Vista escura, passos atrás, vultos que somem quando se olha. Nada causa dano. */
    private static void hallucinate(ServerWorld world, ServerPlayerEntity player, int t) {
        if (t == GONE + 20) {
            effect(player, new StatusEffectInstance(StatusEffects.DARKNESS, 240, 0, false, false));
            effect(player, new StatusEffectInstance(StatusEffects.NAUSEA, 140, 0, false, false));
        }
        if (t % 8 == 0) sound(world, player, SoundEvents.BLOCK_GRASS_STEP, 1.0F, 0.6F);
        if (t % 40 == 0) whisper(world, player);
        if (t % 30 == 0) {
            double angle = world.random.nextDouble() * MathHelper.TAU;
            double x = player.getX() + Math.cos(angle) * 7.0D, z = player.getZ() + Math.sin(angle) * 7.0D;
            for (double h = 0.1D; h < 2.2D; h += 0.2D)
                world.spawnParticles(player, ParticleTypes.SQUID_INK, true, x, player.getY() + h, z, 3, 0.15D, 0.05D, 0.15D, 0.0D);
        }
        if (t == GONE + 160) {
            title(player, "Razor", "\"Já vai embora?\"");
            sound(world, player, SoundEvents.ENTITY_WARDEN_EMERGE, 0.8F, 0.5F);
        }
    }

    private static void whisper(ServerWorld world, ServerPlayerEntity player) {
        player.sendMessage(Text.literal(WHISPERS[world.random.nextInt(WHISPERS.length)])
                .formatted(Formatting.DARK_RED, Formatting.ITALIC), true);
        sound(world, player, SoundEvents.PARTICLE_SOUL_ESCAPE.value(), 2.0F, 0.5F);
    }

    private static void effect(ServerPlayerEntity player, StatusEffectInstance effect) {
        player.addStatusEffect(effect);
    }

    private static void look(Entity envoy, Vec3d at) {
        float yaw = (float) (MathHelper.atan2(at.z - envoy.getZ(), at.x - envoy.getX()) * MathHelper.DEGREES_PER_RADIAN) - 90.0F;
        envoy.setYaw(yaw);
        envoy.setHeadYaw(yaw);
        envoy.setBodyYaw(yaw);
    }

    /** Som só para quem está vivendo a cena, vindo de trás. */
    private static void sound(ServerWorld world, ServerPlayerEntity player, SoundEvent event, float volume, float pitch) {
        Vec3d behind = player.getPos().subtract(Vec3d.fromPolar(0.0F, player.getYaw()).multiply(3.0D));
        player.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket(
                net.minecraft.registry.Registries.SOUND_EVENT.getEntry(event), SoundCategory.AMBIENT,
                behind.x, behind.y, behind.z, volume, pitch, world.random.nextLong()));
    }

    private static void tell(ServerPlayerEntity player, String text, Formatting color) {
        player.sendMessage(Text.literal(text).formatted(color), false);
    }

    private static void title(ServerPlayerEntity player, String main, String sub) {
        player.networkHandler.sendPacket(new TitleFadeS2CPacket(20, 60, 20));
        player.networkHandler.sendPacket(new SubtitleS2CPacket(Text.literal(sub).formatted(Formatting.GRAY)));
        player.networkHandler.sendPacket(new TitleS2CPacket(Text.literal(main).formatted(Formatting.DARK_RED)));
    }
}
