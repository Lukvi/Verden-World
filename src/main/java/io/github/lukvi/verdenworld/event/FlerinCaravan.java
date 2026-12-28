package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.entity.CaravanCamelEntity;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.attribute.EntityAttributes;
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
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.util.List;

/** A caravana parada na entrada de Flerin: dois camelos carregados. */
public final class FlerinCaravan {
    public static final EntityType<CaravanCamelEntity> CAMEL = Registry.register(Registries.ENTITY_TYPE,
            Identifier.of("verden_world", "caravan_camel"),
            EntityType.Builder.<CaravanCamelEntity>create(CaravanCamelEntity::new, SpawnGroup.MISC)
                    .dimensions(1.5F, 2.3F).build("caravan_camel"));
    private static final String OWN = "verden_caravan";
    private static int readyChecks;

    private FlerinCaravan() { }

    public static void register() {
        FabricDefaultAttributeRegistry.register(CAMEL, MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 30.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.2));
        Item egg = Registry.register(Registries.ITEM, Identifier.of("verden_world", "caravan_camel_spawn_egg"),
                new SpawnEggItem(CAMEL, 0xC69A64, 0x922E3E, new Item.Settings()));
        for (var group : List.of(ItemGroups.SPAWN_EGGS,
                RegistryKey.of(RegistryKeys.ITEM_GROUP, Identifier.of("verden_world", "verden")))) {
            ItemGroupEvents.modifyEntriesEvent(group).register(entries -> entries.add(egg));
        }
        ServerTickEvents.END_WORLD_TICK.register(FlerinCaravan::tick);
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 100 != 25 || world.getRegistryKey() != World.OVERWORLD
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        Location flerin = VerdenWorldMod.terrain().byId.get("flerin");
        if (flerin == null) return;
        int x = flerin.x + 18;
        int z = flerin.z - 14;
        boolean near = world.getPlayers().stream().anyMatch(p -> Math.abs(p.getX() - x) < 48 && Math.abs(p.getZ() - z) < 48);
        if (!near || !world.shouldTickEntity(new BlockPos(x, 64, z))) {
            readyChecks = 0;
            return;
        }
        // Espera as entidades salvas carregarem antes de criar outras.
        if (++readyChecks < 3) return;
        int present = world.getEntitiesByType(CAMEL,
                new Box(x - 40, world.getBottomY(), z - 40, x + 40, world.getTopY(), z + 40),
                camel -> camel.getCommandTags().contains(OWN)).size();
        for (int i = present; i < 2; i++) spawn(world, x + i * 4, z);
    }

    private static void spawn(ServerWorld world, int x, int z) {
        BlockPos.Mutable pos = new BlockPos.Mutable(x, VerdenWorldMod.terrain().sample(x, z).surface, z);
        for (int up = 0; up < 24; up++, pos.move(0, 1, 0)) {
            if (world.getBlockState(pos.down()).isAir() || !world.isAir(pos)
                    || !world.isAir(pos.up()) || !world.isAir(pos.up(2))) continue;
            CaravanCamelEntity camel = CAMEL.create(world);
            if (camel == null) return;
            camel.refreshPositionAndAngles(x + 0.5, pos.getY(), z + 0.5, world.random.nextFloat() * 360, 0);
            camel.addCommandTag(OWN);
            world.spawnEntity(camel);
            return;
        }
    }
}
