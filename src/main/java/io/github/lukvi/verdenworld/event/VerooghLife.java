package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.entity.FlerinDecorEntity;
import io.github.lukvi.verdenworld.entity.PeacockEntity;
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

/** Vida em Veroogh, a capital do Norte: pavões, estandartes e soldados junto à fogueira. */
public final class VerooghLife {
    public static final EntityType<PeacockEntity> PEACOCK = Registry.register(Registries.ENTITY_TYPE,
            Identifier.of("verden_world", "peacock"),
            EntityType.Builder.<PeacockEntity>create(PeacockEntity::new, SpawnGroup.MISC)
                    .dimensions(0.7F, 1.2F).build("peacock"));
    public static final EntityType<FlerinDecorEntity> BANNER = decor("peacock_banner", 1.0F, 2.8F);
    public static final EntityType<FlerinDecorEntity> BONFIRE = decor("north_bonfire", 0.9F, 0.8F);
    public static final EntityType<FlerinDecorEntity> SOLDIER = decor("north_soldier", 0.6F, 1.95F);
    public static final EntityType<FlerinDecorEntity> SOLDIER_WOMAN = decor("north_soldier_woman", 0.6F, 1.95F);
    private static final String OWN = "verden_veroogh";
    private static int readyChecks;

    private VerooghLife() { }

    private static EntityType<FlerinDecorEntity> decor(String id, float width, float height) {
        return Registry.register(Registries.ENTITY_TYPE, Identifier.of("verden_world", id),
                EntityType.Builder.<FlerinDecorEntity>create(FlerinDecorEntity::new, SpawnGroup.MISC)
                        .dimensions(width, height).build(id));
    }

    public static void register() {
        FabricDefaultAttributeRegistry.register(PEACOCK, MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 8.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.2));
        egg(PEACOCK, "peacock_spawn_egg", 0x1E48A8, 0x228064);
        for (var type : List.of(BANNER, BONFIRE, SOLDIER, SOLDIER_WOMAN)) {
            FabricDefaultAttributeRegistry.register(type, MobEntity.createMobAttributes());
        }
        egg(BANNER, "peacock_banner_spawn_egg", 0x602C84, 0xDEB84E);
        egg(BONFIRE, "north_bonfire_spawn_egg", 0x68442A, 0xF07622);
        egg(SOLDIER, "north_soldier_spawn_egg", 0xA682CC, 0xACB2BE);
        egg(SOLDIER_WOMAN, "north_soldier_woman_spawn_egg", 0xA682CC, 0x241C1E);
        ServerTickEvents.END_WORLD_TICK.register(VerooghLife::tick);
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
        if (world.getTime() % 100 != 60 || world.getRegistryKey() != World.OVERWORLD
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        Location city = VerdenWorldMod.terrain().byId.get("veroogh");
        if (city == null) return;
        boolean near = world.getPlayers().stream()
                .anyMatch(p -> Math.abs(p.getX() - city.x) < 48 && Math.abs(p.getZ() - city.z) < 48);
        if (!near || !world.shouldTickEntity(new BlockPos(city.x, 64, city.z))) {
            readyChecks = 0;
            return;
        }
        // Espera as entidades salvas carregarem antes de criar outras.
        if (++readyChecks < 3) return;
        ensure(world, BANNER, city.x - 5, city.z + 8, 180);
        ensure(world, BANNER, city.x + 5, city.z + 8, 180);
        ensure(world, BONFIRE, city.x + 12, city.z + 12, 180);
        // Cada soldado nasce de frente para o fogo.
        ensure(world, SOLDIER, city.x + 10, city.z + 12, -90);
        ensure(world, SOLDIER_WOMAN, city.x + 14, city.z + 12, 90);
        int present = world.getEntitiesByType(PEACOCK, PeacockEntity::isWild).size();
        for (int i = present; i < 3; i++) {
            int x = city.x - 10 + world.random.nextInt(9);
            int z = city.z + 10 + world.random.nextInt(9);
            BlockPos pos = ground(world, x, z);
            PeacockEntity peacock = pos == null ? null : PEACOCK.create(world);
            if (peacock == null) continue;
            peacock.refreshPositionAndAngles(x + 0.5, pos.getY(), z + 0.5, world.random.nextFloat() * 360, 0);
            peacock.setWild();
            world.spawnEntity(peacock);
        }
    }

    private static BlockPos ground(ServerWorld world, int x, int z) {
        BlockPos.Mutable pos = new BlockPos.Mutable(x, VerdenWorldMod.terrain().sample(x, z).surface, z);
        for (int up = 0; up < 24; up++, pos.move(0, 1, 0)) {
            if (!world.getBlockState(pos.down()).isAir() && world.isAir(pos) && world.isAir(pos.up())) return pos;
        }
        return null;
    }

    private static void ensure(ServerWorld world, EntityType<FlerinDecorEntity> type, int x, int z, float yaw) {
        if (!world.getEntitiesByType(type, new Box(x - 1, world.getBottomY(), z - 1, x + 2, world.getTopY(), z + 2),
                entity -> entity.getCommandTags().contains(OWN)).isEmpty()) return;
        BlockPos pos = ground(world, x, z);
        FlerinDecorEntity entity = pos == null ? null : type.create(world);
        if (entity == null) return;
        entity.refreshPositionAndAngles(x + 0.5, pos.getY(), z + 0.5, yaw, 0);
        entity.setBodyYaw(yaw);
        entity.setHeadYaw(yaw);
        entity.addCommandTag(OWN);
        entity.setAiDisabled(true);
        world.spawnEntity(entity);
    }
}
