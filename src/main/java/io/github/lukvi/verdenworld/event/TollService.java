package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.entity.VerdenLycanthropeEntity;
import io.github.lukvi.verdenworld.entity.VerdenMentorEntity;
import io.github.lukvi.verdenworld.world.CursedFields;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Box;
import net.minecraft.world.Difficulty;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

/**
 * O pedágio dos Campos Malditos. O ladrão encapuzado, a fera de pele quase impenetrável e
 * Franklin Kurt vêm de "Prelúdio e Agouro"; preço, prazos e o jeito de vencer são adaptação.
 */
public final class TollService {
    private TollService() { }

    public static final int PRICE = 5;
    /** Marca da fera: lâminas e flechas quase não a ferem. */
    public static final String CURSED = "verden_maldito";
    private static final String TAG = "verden_pedagio";

    public static final EntityType<VerdenMentorEntity> COLLECTOR = type("cobrador");
    public static final EntityType<VerdenMentorEntity> FRANKLIN = type("franklin");

    private enum Stage { IDLE, DEMAND, REFUSED, BEAST, RESCUE, DONE }

    private static Stage stage = Stage.IDLE;
    private static java.util.UUID player, collector, beast, franklin;
    private static long since, readyAt;

    private static EntityType<VerdenMentorEntity> type(String name) {
        return Registry.register(Registries.ENTITY_TYPE, VerdenWorldMod.id(name),
                EntityType.Builder.<VerdenMentorEntity>create(VerdenMentorEntity::new, SpawnGroup.MISC)
                        .dimensions(0.6F, 1.95F).build(name));
    }

    public static void register() {
        FabricDefaultAttributeRegistry.register(COLLECTOR, MobEntity.createMobAttributes());
        FabricDefaultAttributeRegistry.register(FRANKLIN, MobEntity.createMobAttributes());
        ServerTickEvents.END_WORLD_TICK.register(TollService::tick);
        UseEntityCallback.EVENT.register((user, world, hand, entity, hit) -> {
            if (entity.getType() != COLLECTOR && entity.getType() != FRANKLIN) return ActionResult.PASS;
            if (user instanceof ServerPlayerEntity server && entity.getType() == COLLECTOR && stage == Stage.DEMAND)
                pay(server);
            return ActionResult.SUCCESS;
        });
        AttackEntityCallback.EVENT.register((user, world, hand, entity, hit) -> {
            if (entity.getType() != COLLECTOR) return ActionResult.PASS;
            if (user instanceof ServerPlayerEntity server && stage == Stage.DEMAND) refuse(server);
            return ActionResult.SUCCESS;
        });
    }

    private static void say(ServerPlayerEntity to, String key, Formatting color, Object... args) {
        to.sendMessage(Text.translatable("message.verden_world.pedagio." + key, args).formatted(color), false);
    }

    private static void go(Stage next, long now) {
        stage = next;
        since = now;
    }

    private static int coins(ServerPlayerEntity from) {
        return from.getInventory().count(VerdenWorldMod.MONTER);
    }

    private static void pay(ServerPlayerEntity from) {
        if (!from.getUuid().equals(player)) return;
        if (coins(from) < PRICE && !from.isCreative()) {
            say(from, "sem_dinheiro", Formatting.GOLD, PRICE);
            return;
        }
        int left = from.isCreative() ? 0 : PRICE;
        for (int i = 0; i < from.getInventory().size() && left > 0; i++) {
            ItemStack stack = from.getInventory().getStack(i);
            if (!stack.isOf(VerdenWorldMod.MONTER)) continue;
            int take = Math.min(left, stack.getCount());
            stack.decrement(take);
            left -= take;
        }
        say(from, "pago", Formatting.GOLD);
        go(Stage.DONE, from.getServerWorld().getTime());
        readyAt = since + 24000L;
    }

    private static void refuse(ServerPlayerEntity from) {
        if (!from.getUuid().equals(player)) return;
        say(from, "recusado", Formatting.RED);
        go(Stage.REFUSED, from.getServerWorld().getTime());
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 10L != 3L || world.getRegistryKey() != World.OVERWORLD
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        Location at = VerdenWorldMod.terrain().byId.get("campos_malditos");
        if (at == null) return;
        long now = world.getTime();
        double gx = at.x + CursedFields.TOLL_X + 0.5, gz = at.z + CursedFields.TOLL_Z + 0.5;
        if (stage == Stage.IDLE) {
            if (now < readyAt) return;
            for (ServerPlayerEntity near : world.getPlayers()) {
                if (near.isSpectator() || distance(near, gx, gz) > 48
                        || !world.isChunkLoaded(((int) gx) >> 4, ((int) gz) >> 4)) continue;
                Entity man = world.getEntity(collector == null ? new java.util.UUID(0, 0) : collector);
                if (man == null) {
                    clear(world, gx, gz);
                    man = spawn(world, COLLECTOR, gx, gz, -90);
                    if (man == null) return;
                    collector = man.getUuid();
                }
                if (distance(near, gx, gz) < 9) {
                    player = near.getUuid();
                    go(Stage.DEMAND, now);
                    say(near, "cobranca", Formatting.GOLD);
                    say(near, "opcoes", Formatting.GRAY, PRICE);
                }
                return;
            }
            return;
        }
        if (stage == Stage.DONE) {
            if (now < readyAt) return;
            clear(world, gx, gz);
            go(Stage.IDLE, now);
            return;
        }
        ServerPlayerEntity target = world.getServer().getPlayerManager().getPlayer(player);
        if (target == null || !target.isAlive() || target.getServerWorld() != world || distance(target, gx, gz) > 96) {
            clear(world, gx, gz);
            go(Stage.IDLE, now);
            return;
        }
        switch (stage) {
            // Passar da cancela sem pagar, ou enrolar demais, é recusar.
            case DEMAND -> {
                if (now - since > 500 || distance(target, gx, gz) > 16) refuse(target);
            }
            case REFUSED -> {
                if (now - since < 60) return;
                if (world.getDifficulty() == Difficulty.PEACEFUL) {
                    say(target, "fugiu", Formatting.GRAY);
                    finish(world, now, gx, gz);
                    return;
                }
                VerdenLycanthropeEntity creature = VerdenWorldMod.LYCANTHROPE.create(world);
                if (creature == null) return;
                int bx = (int) gx + 6, bz = (int) gz - 12;
                creature.refreshPositionAndAngles(bx + 0.5,
                        world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, bx, bz), bz + 0.5, 0, 0);
                creature.addCommandTag(CURSED);
                creature.addCommandTag(TAG);
                var scale = creature.getAttributeInstance(EntityAttributes.GENERIC_SCALE);
                if (scale != null) scale.setBaseValue(1.7);
                var health = creature.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
                if (health != null) health.setBaseValue(80);
                creature.setHealth(creature.getMaxHealth());
                creature.setPersistent();
                if (!world.spawnEntity(creature)) return;
                beast = creature.getUuid();
                creature.setTarget(target);
                world.playSound(null, creature.getBlockPos(), SoundEvents.ENTITY_RAVAGER_ROAR, SoundCategory.HOSTILE, 2.0F, 0.7F);
                Entity man = world.getEntity(collector);
                if (man != null) {
                    world.spawnParticles(ParticleTypes.LARGE_SMOKE, man.getX(), man.getY() + 1, man.getZ(), 40, 0.4, 0.8, 0.4, 0.02);
                    man.discard();
                }
                say(target, "fera", Formatting.DARK_RED);
                say(target, "fera_dica", Formatting.GRAY);
                go(Stage.BEAST, now);
            }
            case BEAST -> {
                if (!(world.getEntity(beast) instanceof VerdenLycanthropeEntity creature) || !creature.isAlive()) {
                    finish(world, now, gx, gz);
                    return;
                }
                if (now - since < 900 && creature.getHealth() > creature.getMaxHealth() * 0.5F) return;
                Entity doctor = spawn(world, FRANKLIN, creature.getX() + 3, creature.getZ() + 2, 135);
                if (doctor == null) return;
                franklin = doctor.getUuid();
                // A manopla solta o gás verde e a fera adormece.
                world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, creature.getX(), creature.getY() + 1.5, creature.getZ(), 60, 1.2, 1.2, 1.2, 0.1);
                world.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, creature.getX(), creature.getY() + 1, creature.getZ(), 25, 0.8, 0.6, 0.8, 0.01);
                world.playSound(null, creature.getBlockPos(), SoundEvents.BLOCK_BEACON_DEACTIVATE, SoundCategory.NEUTRAL, 2.0F, 0.8F);
                creature.discard();
                say(target, "franklin", Formatting.AQUA);
                say(target, "antidoto", Formatting.AQUA);
                ItemStack gift = new ItemStack(VerdenWorldMod.LYCANTHROPY_ANTIDOTE);
                if (!target.getInventory().insertStack(gift)) target.dropItem(gift, false);
                go(Stage.RESCUE, now);
            }
            case RESCUE -> {
                if (now - since < 400) return;
                finish(world, now, gx, gz);
            }
            default -> { }
        }
    }

    private static void finish(ServerWorld world, long now, double gx, double gz) {
        clear(world, gx, gz);
        go(Stage.DONE, now);
        readyAt = now + 24000L;
    }

    private static double distance(Entity entity, double x, double z) {
        return Math.hypot(entity.getX() - x, entity.getZ() - z);
    }

    private static Entity spawn(ServerWorld world, EntityType<VerdenMentorEntity> type, double x, double z, float yaw) {
        VerdenMentorEntity entity = type.create(world);
        if (entity == null) return null;
        entity.refreshPositionAndAngles(x, world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                (int) Math.floor(x), (int) Math.floor(z)), z, yaw, 0);
        entity.setHeadYaw(yaw);
        entity.addCommandTag(TAG);
        return world.spawnEntity(entity) ? entity : null;
    }

    /** Remove atores de um encontro anterior, inclusive os que sobraram de antes de reiniciar. */
    private static void clear(ServerWorld world, double x, double z) {
        Box area = new Box(x - 96, world.getBottomY(), z - 96, x + 96, world.getTopY(), z + 96);
        for (Entity old : world.getOtherEntities(null, area, e -> e.getCommandTags().contains(TAG))) old.discard();
        collector = beast = franklin = null;
    }
}
