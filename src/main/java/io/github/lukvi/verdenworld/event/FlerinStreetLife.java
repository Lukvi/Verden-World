package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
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
    private static int readyChecks;

    private FlerinStreetLife() { }

    public static void register() {
        FabricDefaultAttributeRegistry.register(SNAKE_CHARMER, MobEntity.createMobAttributes());
        ServerTickEvents.END_WORLD_TICK.register(FlerinStreetLife::tick);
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
