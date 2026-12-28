package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.entity.CaravanCamelEntity;
import io.github.lukvi.verdenworld.entity.CaravanCampEntity;
import io.github.lukvi.verdenworld.entity.CaravanGuardEntity;
import io.github.lukvi.verdenworld.entity.CaravanMerchantEntity;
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

/** A caravana de Flerin: mercador, dois camelos carregados e o acampamento. */
public final class FlerinCaravan {
    public static final EntityType<CaravanCamelEntity> CAMEL = Registry.register(Registries.ENTITY_TYPE,
            Identifier.of("verden_world", "caravan_camel"),
            EntityType.Builder.<CaravanCamelEntity>create(CaravanCamelEntity::new, SpawnGroup.MISC)
                    .dimensions(1.5F, 2.3F).build("caravan_camel"));
    public static final EntityType<CaravanMerchantEntity> MERCHANT = Registry.register(Registries.ENTITY_TYPE,
            Identifier.of("verden_world", "caravan_merchant"),
            EntityType.Builder.<CaravanMerchantEntity>create(CaravanMerchantEntity::new, SpawnGroup.MISC)
                    .dimensions(0.6F, 1.95F).build("caravan_merchant"));
    public static final EntityType<CaravanCampEntity> CAMP = Registry.register(Registries.ENTITY_TYPE,
            Identifier.of("verden_world", "caravan_camp"),
            EntityType.Builder.<CaravanCampEntity>create(CaravanCampEntity::new, SpawnGroup.MISC)
                    .dimensions(2.4F, 2.4F).build("caravan_camp"));
    public static final EntityType<CaravanGuardEntity> SWORD_GUARD = Registry.register(Registries.ENTITY_TYPE,
            Identifier.of("verden_world", "guard_sword"),
            EntityType.Builder.<CaravanGuardEntity>create(CaravanGuardEntity::new, SpawnGroup.MISC)
                    .dimensions(0.6F, 1.95F).build("guard_sword"));
    public static final EntityType<CaravanGuardEntity> SPEAR_GUARD = Registry.register(Registries.ENTITY_TYPE,
            Identifier.of("verden_world", "guard_spear"),
            EntityType.Builder.<CaravanGuardEntity>create(CaravanGuardEntity::new, SpawnGroup.MISC)
                    .dimensions(0.6F, 1.95F).build("guard_spear"));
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
        FabricDefaultAttributeRegistry.register(MERCHANT, MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.22)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48.0));
        FabricDefaultAttributeRegistry.register(CAMP, MobEntity.createMobAttributes());
        egg("caravan_merchant_spawn_egg", MERCHANT, 0x96683C, 0xDED0B0);
        egg("caravan_camp_spawn_egg", CAMP, 0x2E7670, 0xDED0B0);
        for (var guard : List.of(SWORD_GUARD, SPEAR_GUARD)) {
            FabricDefaultAttributeRegistry.register(guard, MobEntity.createMobAttributes()
                    .add(EntityAttributes.GENERIC_MAX_HEALTH, 40.0)
                    .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.25)
                    .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 6.0)
                    .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32.0));
        }
        egg("guard_sword_spawn_egg", SWORD_GUARD, 0x684226, 0xB0B6C0);
        egg("guard_spear_spawn_egg", SPEAR_GUARD, 0x2E7670, 0xB0B6C0);
        ServerTickEvents.END_WORLD_TICK.register(FlerinCaravan::tick);
    }

    private static void egg(String path, EntityType<? extends MobEntity> type, int primary, int secondary) {
        Item egg = Registry.register(Registries.ITEM, Identifier.of("verden_world", path),
                new SpawnEggItem(type, primary, secondary, new Item.Settings()));
        for (var group : List.of(ItemGroups.SPAWN_EGGS,
                RegistryKey.of(RegistryKeys.ITEM_GROUP, Identifier.of("verden_world", "verden")))) {
            ItemGroupEvents.modifyEntriesEvent(group).register(entries -> entries.add(egg));
        }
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
        for (int i = present; i < 2; i++) spawn(world, CAMEL, x + i * 4, z);
        ensure(world, CAMP, x - 5, z + 4);
        ensure(world, MERCHANT, x - 2, z);
        ensure(world, SWORD_GUARD, x, z + 3);
        ensure(world, SPEAR_GUARD, x + 3, z - 3);
    }

    private static <T extends MobEntity> void ensure(ServerWorld world, EntityType<T> type, int x, int z) {
        boolean present = !world.getEntitiesByType(type,
                new Box(x - 48, world.getBottomY(), z - 48, x + 48, world.getTopY(), z + 48),
                entity -> entity.getCommandTags().contains(OWN)).isEmpty();
        if (!present) spawn(world, type, x, z);
    }

    private static <T extends MobEntity> void spawn(ServerWorld world, EntityType<T> type, int x, int z) {
        BlockPos.Mutable pos = new BlockPos.Mutable(x, VerdenWorldMod.terrain().sample(x, z).surface, z);
        for (int up = 0; up < 24; up++, pos.move(0, 1, 0)) {
            if (world.getBlockState(pos.down()).isAir() || !world.isAir(pos)
                    || !world.isAir(pos.up()) || !world.isAir(pos.up(2))) continue;
            T entity = type.create(world);
            if (entity == null) return;
            entity.refreshPositionAndAngles(x + 0.5, pos.getY(), z + 0.5, 180.0F, 0);
            entity.setBodyYaw(180.0F);
            entity.addCommandTag(OWN);
            if (type == CAMP) entity.setAiDisabled(true);
            world.spawnEntity(entity);
            return;
        }
    }
}
