package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import io.github.lukvi.verdenworld.entity.KrakenArmEntity;
import io.github.lukvi.verdenworld.entity.NoronaGhostEntity;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.List;

/** Os mistérios de Maariz: um vulto na névoa de Norona e algo nas águas do Golfo de Davy. */
public final class MaarizMysteries {
    public static final EntityType<NoronaGhostEntity> GHOST = Registry.register(Registries.ENTITY_TYPE,
            Identifier.of("verden_world", "norona_ghost"),
            EntityType.Builder.<NoronaGhostEntity>create(NoronaGhostEntity::new, SpawnGroup.MISC)
                    .dimensions(0.7F, 2.0F).build("norona_ghost"));
    public static final EntityType<KrakenArmEntity> ARM = Registry.register(Registries.ENTITY_TYPE,
            Identifier.of("verden_world", "kraken_arm"),
            EntityType.Builder.<KrakenArmEntity>create(KrakenArmEntity::new, SpawnGroup.MISC)
                    .dimensions(2.0F, 6.0F).maxTrackingRange(8).build("kraken_arm"));

    private MaarizMysteries() { }

    public static void register() {
        FabricDefaultAttributeRegistry.register(GHOST, MobEntity.createMobAttributes());
        FabricDefaultAttributeRegistry.register(ARM, MobEntity.createMobAttributes());
        egg(GHOST, "norona_ghost_spawn_egg", 0x96B4BE, 0xAAFADC);
        egg(ARM, "kraken_arm_spawn_egg", 0x4A2C54, 0xC4828C);
        ServerTickEvents.END_WORLD_TICK.register(MaarizMysteries::tick);
    }

    private static void egg(EntityType<? extends MobEntity> type, String path, int primary, int secondary) {
        Item egg = Registry.register(Registries.ITEM, Identifier.of("verden_world", path),
                new SpawnEggItem(type, primary, secondary, new Item.Settings()));
        for (var group : List.of(ItemGroups.SPAWN_EGGS,
                RegistryKey.of(RegistryKeys.ITEM_GROUP, Identifier.of("verden_world", "verden")))) {
            ItemGroupEvents.modifyEntriesEvent(group).register(entries -> entries.add(egg));
        }
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 200 != 130 || world.getRegistryKey() != World.OVERWORLD || world.isDay()
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        Location norona = VerdenWorldMod.terrain().byId.get("norona");
        if (norona != null && near(world, norona.x, norona.z, 40) && world.getEntitiesByType(GHOST, e -> true).isEmpty()) {
            double angle = world.random.nextDouble() * Math.PI * 2;
            int x = norona.x + (int) (Math.cos(angle) * 16);
            int z = norona.z + (int) (Math.sin(angle) * 16);
            BlockPos.Mutable pos = new BlockPos.Mutable(x, VerdenWorldMod.terrain().sample(x, z).surface, z);
            for (int up = 0; up < 24; up++, pos.move(0, 1, 0)) {
                if (!world.isAir(pos) || !world.isAir(pos.up())) continue;
                NoronaGhostEntity ghost = GHOST.create(world);
                if (ghost != null) {
                    ghost.refreshPositionAndAngles(x + 0.5, pos.getY() + 0.3, z + 0.5, 0, 0);
                    world.spawnEntity(ghost);
                }
                break;
            }
        }
        Location golfo = VerdenWorldMod.terrain().byId.get("golfo_davy");
        // Raro de propósito: em média, um a cada meio minuto de vigília no trapiche.
        if (golfo != null && near(world, golfo.x, golfo.z + 40, 24) && world.random.nextInt(3) == 0
                && world.getEntitiesByType(ARM, e -> true).isEmpty()) {
            KrakenArmEntity arm = ARM.create(world);
            if (arm == null) return;
            int side = world.random.nextBoolean() ? 9 : -9;
            arm.refreshPositionAndAngles(golfo.x + side + 0.5, VerdenTerrain.SEA - 3, golfo.z + 38 + world.random.nextInt(14),
                    side > 0 ? 90 : -90, 0);
            world.spawnEntity(arm);
        }
    }

    private static boolean near(ServerWorld world, int x, int z, int reach) {
        return world.getPlayers().stream().anyMatch(p -> Math.abs(p.getX() - x) < reach && Math.abs(p.getZ() - z) < reach)
                && world.shouldTickEntity(new BlockPos(x, 64, z));
    }
}
