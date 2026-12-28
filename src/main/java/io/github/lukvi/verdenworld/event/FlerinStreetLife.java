package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.entity.FlerinDoveEntity;
import io.github.lukvi.verdenworld.entity.SnakeCharmerEntity;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.util.List;

/** Cenas de rua de Flerin. Por enquanto, o encantador de cobras. */
public final class FlerinStreetLife {
    public static final EntityType<SnakeCharmerEntity> SNAKE_CHARMER = Registry.register(Registries.ENTITY_TYPE,
            Identifier.of("verden_world", "snake_charmer"),
            EntityType.Builder.<SnakeCharmerEntity>create(SnakeCharmerEntity::new, SpawnGroup.MISC)
                    .dimensions(1.8F, 2.4F).build("snake_charmer"));
    public static final EntityType<FlerinDoveEntity> DOVE = Registry.register(Registries.ENTITY_TYPE,
            Identifier.of("verden_world", "flerin_dove"),
            EntityType.Builder.<FlerinDoveEntity>create(FlerinDoveEntity::new, SpawnGroup.MISC)
                    .dimensions(0.4F, 0.4F).build("flerin_dove"));
    private static final int FLOCK = 9;
    private static int readyChecks;

    private FlerinStreetLife() { }

    public static void register() {
        FabricDefaultAttributeRegistry.register(SNAKE_CHARMER, MobEntity.createMobAttributes());
        ServerTickEvents.END_WORLD_TICK.register(FlerinStreetLife::tick);
        FabricDefaultAttributeRegistry.register(DOVE, MobEntity.createMobAttributes());
        ServerTickEvents.END_WORLD_TICK.register(FlerinStreetLife::doves);
    }

    private static void doves(ServerWorld world) {
        if (world.getTime() % 100 != 50 || world.getRegistryKey() != World.OVERWORLD
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        Location flerin = VerdenWorldMod.terrain().byId.get("flerin");
        if (flerin == null) return;
        int x = flerin.x - 8;
        int z = flerin.z + 8;
        List<? extends FlerinDoveEntity> flock = world.getEntitiesByType(DOVE, dove -> true);
        if (world.getPlayers().stream().noneMatch(p -> Math.abs(p.getX() - x) < 64 && Math.abs(p.getZ() - z) < 64)) {
            flock.forEach(FlerinDoveEntity::discard);
            return;
        }
        // Só pousam de dia, e nunca em cima de quem está parado na praça.
        if (!world.isDay() || !world.shouldTickEntity(new BlockPos(x, 64, z))
                || world.getPlayers().stream().anyMatch(p -> Math.abs(p.getX() - x) < 10 && Math.abs(p.getZ() - z) < 10)) return;
        for (int i = flock.size(); i < FLOCK; i++) {
            int px = x + world.random.nextInt(7) - 3;
            int pz = z + world.random.nextInt(7) - 3;
            BlockPos.Mutable pos = new BlockPos.Mutable(px, VerdenWorldMod.terrain().sample(px, pz).surface, pz);
            for (int up = 0; up < 24; up++, pos.move(0, 1, 0)) {
                if (world.getBlockState(pos.down()).isAir() || !world.isAir(pos) || !world.isAir(pos.up())) continue;
                FlerinDoveEntity dove = DOVE.create(world);
                if (dove == null) return;
                dove.setHome(px + world.random.nextDouble(), pos.getY(), pz + world.random.nextDouble());
                dove.setAiDisabled(true);
                world.spawnEntity(dove);
                break;
            }
        }
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 100 != 0 || world.getRegistryKey() != World.OVERWORLD
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        Location flerin = VerdenWorldMod.terrain().byId.get("flerin");
        if (flerin == null) return;
        int x = flerin.x + 6;
        int z = flerin.z + 6;
        boolean near = world.getPlayers().stream().anyMatch(p -> Math.abs(p.getX() - x) < 48 && Math.abs(p.getZ() - z) < 48);
        if (!near || !world.shouldTickEntity(new BlockPos(x, 64, z))) {
            readyChecks = 0;
            return;
        }
        // Espera as entidades salvas carregarem antes de criar outra.
        if (++readyChecks < 3) return;
        List<SnakeCharmerEntity> found = world.getEntitiesByType(SNAKE_CHARMER,
                new Box(x - 24, world.getBottomY(), z - 24, x + 24, world.getTopY(), z + 24), entity -> true);
        if (!found.isEmpty()) {
            found.stream().skip(1).forEach(SnakeCharmerEntity::discard);
            return;
        }
        BlockPos.Mutable pos = new BlockPos.Mutable(x, VerdenWorldMod.terrain().sample(x, z).surface, z);
        for (int i = 0; i < 24; i++, pos.move(0, 1, 0)) {
            if (!world.getBlockState(pos.down()).isAir() && world.isAir(pos) && world.isAir(pos.up())) {
                SnakeCharmerEntity charmer = SNAKE_CHARMER.create(world);
                if (charmer == null) return;
                charmer.refreshPositionAndAngles(x + 0.5, pos.getY(), z + 0.5, 180.0F, 0.0F);
                charmer.setBodyYaw(180.0F);
                charmer.setHeadYaw(180.0F);
                charmer.setAiDisabled(true);
                world.spawnEntity(charmer);
                return;
            }
        }
    }
}
